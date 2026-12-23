/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;

/**
 * Immutable shares of one target's credits. Deployment must fence duplicate
 * holders of a slot. Losing a peer never increases our allocation. Reconfigure
 * only after prior holders have drained and been fenced. The writer additionally
 * takes a transaction-scoped lock for each execution slot on the current primary.
 */
public final class CentralCapacity {
    /** Derived from trusted admission facts, never from a wire priority. */
    public enum Work { LIVE, RECOVERY, OPTIONAL }
    private final AuditTiming timing;
    private final BooleanSupplier owner;
    private final int index, members, active, live, recovery, optional, queue;
    private final long content, memory, buffer;
    private final List<Ticket> waiting = new ArrayList<>();
    private final BitSet used = new BitSet();
    private final EnumMap<Work, Integer> running = new EnumMap<>(Work.class);
    private long queued, executing;
    private Work turn = Work.LIVE;

    /** Reject profiles that cannot give each provisioned holder its reserved opportunities. */
    public CentralCapacity(AuditTiming timing, int index, int members, BooleanSupplier owner) {
        this.timing = Objects.requireNonNull(timing);
        this.owner = Objects.requireNonNull(owner);
        if (members < 1 || index < 0 || index >= members) throw new IllegalArgumentException("Invalid HA slot");
        this.index = index;
        this.members = members;
        active = share("active");
        live = share("liveReserve");
        recovery = share("retryReserve");
        optional = share("optionalCap");
        queue = share("queue");
        content = Math.min(timing.bytes("central.queuedContent"),
                timing.bytes("central.queueMemory") - timing.bytes("central.overhead")) / members;
        memory = timing.bytes("central.executionMemory") / members;
        buffer = timing.bytes("central.bufferPerWorker");
        if (live < 1 || recovery < 1 || optional < 1 || queue < 1 || active < live + recovery + optional) {
            throw new IllegalArgumentException("Insufficient capacity per Central");
        }
        for (var work : Work.values()) running.put(work, 0);
    }

    /** Leave indivisible surplus unused. Never redistribute based on the current network view. */
    private int share(String name) { return timing.values().get("central." + name) / members; }

    /** The same monotonic budget covers dispatch into the queue and waiting for a worker. */
    long validationNanos() { return timing.duration("central.validate").toNanos(); }

    /** Bound the aggregate ingress share by the same fixed membership as execution. */
    public int members() { return members; }

    /** A request is eligible only when both memory and class reservations fit. */
    private boolean fits(Ticket ticket) {
        if (ticket.charge > memory - executing || ticket.work == Work.OPTIONAL && running.get(Work.OPTIONAL) >= optional)
            return false;
        int reserved = ticket.work == Work.LIVE ? 0 : Math.max(0, live - running.get(Work.LIVE));
        if (ticket.work != Work.RECOVERY) reserved += Math.max(0, recovery - running.get(Work.RECOVERY));
        return used.cardinality() + reserved < active;
    }

    /** FIFO among eligible peers, alternating new and recovery work before optional dispatch. */
    private Ticket select() {
        Ticket alternative = null, other = null;
        for (var ticket : waiting) {
            if (!fits(ticket)) continue;
            if (ticket.work == turn) return ticket;
            if (ticket.work == Work.OPTIONAL) {
                if (other == null) other = ticket;
            } else if (alternative == null) alternative = ticket;
        }
        return alternative == null ? other : alternative;
    }

    /** Refuse unaffordable work without truncation. Direct work never waits in an uncharged queue. */
    synchronized Ticket enter(Work work, long bytes) {
        if (bytes < 0 || bytes > memory || !owner.getAsBoolean()) return null;
        long deadline = System.nanoTime() + Math.min(timing.duration("central.fairWait").toNanos(),
                timing.duration("central.admission").minus(timing.duration("central.retrySignal")).toNanos());
        var ticket = new Ticket(Objects.requireNonNull(work), Math.max(buffer, bytes * 3));
        if (ticket.charge > memory) return null;
        boolean direct = waiting.size() >= queue || bytes > content - queued;
        waiting.add(ticket);
        if (!direct) queued += bytes;
        try {
            while (select() != ticket) {
                long remaining = deadline - System.nanoTime();
                if (direct || remaining <= 0) return null;
                TimeUnit.NANOSECONDS.timedWait(this, remaining);
            }
            if (!owner.getAsBoolean() || deadline - System.nanoTime() <= 0) return null;
            ticket.slot = used.nextClearBit(0);
            used.set(ticket.slot);
            executing += ticket.charge;
            running.merge(work, 1, Integer::sum);
            if (work != Work.OPTIONAL) turn = work == Work.LIVE ? Work.RECOVERY : Work.LIVE;
            return ticket;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            waiting.remove(ticket);
            if (!direct) queued -= bytes;
            notifyAll();
        }
    }

    /** The caller can retry under pressure. This is never evidence of an invalid assertion. */
    static final class Pressure extends IllegalStateException { }

    /** Nontransferable charge retained through persistence and cleanup, even after caller timeout. */
    final class Ticket implements AutoCloseable {
        private final Work work;
        private long charge;
        private int resolutions;
        private boolean released;
        private int slot = -1;

        private Ticket(Work work, long charge) { this.work = work; this.charge = charge; }

        /** Refuse an uncertain holder before establishment and again before commitment. */
        void check() {
            if (slot < 0 || !owner.getAsBoolean()) throw new SecurityException("Capacity ownership unavailable");
        }

        /** No waiting for another holder. The PostgreSQL transaction owns the lock until completion. */
        void fence(java.sql.Connection connection) throws java.sql.SQLException {
            check();
            try (var statement = connection.prepareStatement("SELECT pg_try_advisory_xact_lock(1263289673, ?)")) {
                statement.setInt(1, index * active + slot);
                try (var result = statement.executeQuery()) {
                    if (!result.next() || !result.getBoolean(1)) throw new java.sql.SQLException("Credit already held");
                }
            }
        }

        /**
         * Charge before requesting a historical body. Unknown size requires exclusive memory
         * within this fixed share. A late provider keeps its charge after the caller times out.
         * Never wait here while holding an authoritative database transaction.
         */
        <T> T resolve(java.util.OptionalLong length, java.util.function.LongFunction<T> action) {
            long limit = length.orElse(memory / 3);
            synchronized (CentralCapacity.this) {
                check();
                if (released || limit < 0 || limit > memory / 3) throw new Pressure();
                long extra = Math.max(0, limit * 3 - charge);
                if (extra > memory - executing) throw new Pressure();
                executing += extra;
                charge += extra;
                resolutions++;
            }
            try {
                return action.apply(limit);
            } finally {
                synchronized (CentralCapacity.this) {
                    resolutions--;
                    releaseIfIdle();
                }
            }
        }

        /** A timed-out caller and the last resolution worker can finish in either order. */
        private void releaseIfIdle() {
            if (released && resolutions == 0 && slot >= 0) {
                used.clear(slot);
                slot = -1;
                executing -= charge;
                running.merge(work, -1, Integer::sum);
                CentralCapacity.this.notifyAll();
            }
        }

        /** Return the credit exactly once after both the provider and the caller have finished. */
        @Override public void close() {
            synchronized (CentralCapacity.this) {
                released = true;
                releaseIfIdle();
            }
        }
    }
}
