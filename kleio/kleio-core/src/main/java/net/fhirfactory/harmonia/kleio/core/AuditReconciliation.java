/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.*;
import javax.crypto.SecretKey;
import net.fhirfactory.harmonia.kleio.core.ProtectedPending.Entry;
import net.fhirfactory.harmonia.kleio.core.transport.JGroupsAuditExchange.VerifiedReceipt;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;

/**
 * Producer-owned mandatory work. Only an independently established obligation
 * enters custody. Each retry goes through the normal protected Satellite and
 * its current host checks. No local timeout can discharge the obligation.
 */
public final class AuditReconciliation implements AuditAgent.Satellite, AutoCloseable {
    /** Host callbacks must be local, bounded and safe to repeat after a restart. */
    public interface Host {
        /** Recover independently verified operation facts for the original mandatory capture. */
        AuditOperation operation(AuditParcel parcel, InformationUnit unit);

        /** Check current participation, destination and purpose, including any suspension. */
        boolean permitted(AuditSatellite.Submission request);

        /** Report the outstanding obligation through the protected operational boundary. */
        void escalate(UUID occurrence, long ageMillis);

        /** Signal failed custody or scheduling without exporting protected exception contents. */
        void fault();
    }

    /** Only schedule metadata stays resident between attempts. */
    private record Due(long since, long nanoDeadline, long originalTick, long cycleTick) { }
    private final Map<UUID, Due> pending = new LinkedHashMap<>();
    private final Set<UUID> active = new HashSet<>();
    private final Set<UUID> escalated = new HashSet<>();
    private final ProtectedPending storage;
    private final AuditSatellite satellite;
    private final Host host;
    private final AuditTiming timing;
    private final Clock clock;
    private final ScheduledExecutorService monitor = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("kleio-supervision").factory());
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();
    private final Set<UUID> suspended = new HashSet<>();
    private int retrying;
    private boolean closed;

    /** Open existing protected custody before accepting new submissions. The host owns the Satellite. */
    public AuditReconciliation(Path directory, SecretKey key, AuditTiming timing, Clock clock,
                               AuditSatellite satellite, Host host) throws IOException {
        this.host = Objects.requireNonNull(host);
        this.timing = Objects.requireNonNull(timing);
        this.clock = Objects.requireNonNull(clock);
        this.satellite = Objects.requireNonNull(satellite);
        storage = new ProtectedPending(directory, key);
        try {
            for (UUID id : storage.ids()) {
                var entry = storage.read(id);
                schedule(entry, Math.max(0, entry.next() - clock.millis()) + jitter("agent.recoveryJitter"));
            }
            monitor.scheduleWithFixedDelay(this::scan, 0, n("central.backlogCheck"), TimeUnit.MILLISECONDS);
        } catch (IOException | RuntimeException failure) {
            storage.close();
            throw failure;
        }
    }

    /** Optional work, even at caller-selected mandatory priority, has no recovery privilege. */
    @Override public AuditPersistenceResult submit(AuditParcel parcel, InformationUnit unit, AuditPriority priority) {
        return satellite.submit(parcel, unit, priority);
    }

    /** Late preparation withholds initial dispatch but cannot erase a mandatory occurrence. */
    @Override public AuditPersistenceResult submitFrom(AuditParcel parcel, InformationUnit unit, AuditPriority priority,
                                                       boolean required, long started) {
        return required ? retain(parcel, host.operation(parcel, unit), false, started)
                : satellite.submitFrom(parcel, unit, priority, false, started);
    }

    /** Called by the Agent only for a host-established mandatory obligation. */
    @Override public AuditPersistenceResult mandatory(AuditParcel parcel, InformationUnit unit) {
        long start = System.nanoTime();
        return retain(parcel, host.operation(parcel, unit), false, start);
    }

    /** A trusted port may supply already verified original facts. Import never inherits ordinary rights. */
    public AuditPersistenceResult capture(AuditParcel parcel, AuditOperation operation, boolean importing) {
        return retain(parcel, Objects.requireNonNull(operation), importing, System.nanoTime());
    }

    /** Include the originating port's assignment and protected journal selection in this attempt. */
    public AuditPersistenceResult captureFrom(AuditParcel parcel, AuditOperation operation, boolean importing, long started) {
        return retain(parcel, Objects.requireNonNull(operation), importing, started);
    }

    /** Reserve retry time before dispatch. Concurrent callers cannot replace custody or reset backoff. */
    private AuditPersistenceResult retain(AuditParcel parcel, AuditOperation operation, boolean importing, long start) {
        UUID id = parcel.getIdentifier();
        var request = new AuditSatellite.Submission(parcel, null, AuditPriority.MANDATORY,
                Objects.requireNonNull(operation), importing);
        synchronized (this) {
            if (closed || !active.add(id)) return uncertain(id);
        }
        try {
            long now = clock.millis();
            long delay = n("agent.submission") + delay(0, false);
            long since = Math.min(parcel.getTimeCaptured().toEpochMilli(),
                    now - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            var entry = new Entry(request, since, now + delay, 0, 0, 0);
            synchronized (this) {
                if (closed) return uncertain(id);
                if (pending.containsKey(id)) {
                    // A journal owner may explicitly reselect an ordinary pending occurrence
                    // under a separately verified grant. Never reset its age, cycle or delay.
                    var prior = storage.read(id);
                    if (importing && !prior.request().journalImport() && prior.request().parcel().sameAssertion(parcel)
                            && prior.request().operation().equals(operation) && host.permitted(request)) {
                        storage.save(new Entry(request, prior.since(), prior.next(), prior.cycle(),
                                prior.attempt(), prior.rounds()));
                    }
                    return uncertain(id);
                }
                storage.save(entry);
                schedule(entry, delay);
            }
            if (System.nanoTime() - start < timing.duration("agent.prepare").toNanos()) return send(request, start);
        } catch (IOException | RuntimeException unavailable) {
            host.fault();
        } finally {
            finish(id);
        }
        return uncertain(id);
    }

    /** No authority is cached across attempts. A verified late callback can settle independently. */
    private AuditPersistenceResult send(AuditSatellite.Submission request, long start) throws IOException {
        var id = request.parcel().getIdentifier();
        if (!host.permitted(request)) return uncertain(id);
        synchronized (this) {
            if (closed || !pending.containsKey(id)) return uncertain(id);
        }
        var result = satellite.dispatchUntil(request, start + timing.duration("agent.submission").toNanos());
        if (result.receipt().isPresent() && matches(result.receipt().get(), request)) {
            verified(result.receipt().get());
            return result;
        }
        // Admission pressure concerns this attempt. An earlier send may still have committed.
        // Keep the original obligation and its retry schedule until exact settlement.
        if (result.failureCode().orElse(null) == AuditPersistenceResult.FailureCode.DISPATCH_FULL) {
            return AuditPersistenceResult.unresolved(id, AuditPersistenceResult.FailureCode.DISPATCH_FULL);
        }
        return uncertain(id);
    }

    /** Reconstruct an exact request for authenticated receipts after volatile correlation expires. */
    public synchronized AuditSatellite.Submission outstanding(UUID id) throws IOException {
        return !closed && pending.containsKey(id) ? storage.read(id).request() : null;
    }

    /** Wire to the authenticated exchange callback for out-of-band late confirmation. */
    public synchronized void verified(VerifiedReceipt receipt) {
        UUID id = receipt.identifier();
        if (closed || !pending.containsKey(id)) return;
        try {
            if (matches(receipt, storage.read(id).request())) {
                storage.settle(id);
                pending.remove(id);
                escalated.remove(id);
                suspended.remove(id);
            }
        } catch (IOException failure) {
            host.fault();
        }
    }

    /** An import receipt cannot settle an unrelated submission with the same identifier. */
    private static boolean matches(VerifiedReceipt receipt, AuditSatellite.Submission request) {
        return receipt.matches(request.parcel())
                && receipt.matchesOperation(request.operation().binding(), request.journalImport());
    }

    /** Count outstanding work, including suspended and currently executing attempts. */
    public synchronized int outstanding() { return pending.size(); }

    /** Supervise age even when participation is suspended. Rotate selected entries behind older waiters. */
    private void scan() {
        try {
            synchronized (this) {
                if (closed) return;
                for (UUID id : List.copyOf(pending.keySet())) {
                    Due due = pending.get(id);
                    if (due == null) continue;
                    long age = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - due.originalTick());
                    if (age >= n("agent.escalation") && !escalated.contains(id)) {
                        try {
                            host.escalate(id, age);
                            escalated.add(id);
                        } catch (RuntimeException unavailable) {
                            // Leave the notification due. One unavailable observer must not block other retries.
                            host.fault();
                        }
                    }
                    if (retrying < n("agent.concurrent") && System.nanoTime() - due.nanoDeadline() >= 0
                            && active.add(id)) {
                        pending.remove(id);
                        pending.put(id, due);
                        retrying++;
                        workers.submit(() -> retry(id));
                    }
                }
            }
        } catch (RuntimeException unavailable) {
            host.fault();
        }
    }

    /** One active retry per occurrence. Exhausted or expired cycles enter persistent backoff. */
    private void retry(UUID id) {
        try {
            Entry entry;
            synchronized (this) {
                if (closed || !pending.containsKey(id)) return;
                entry = storage.read(id);
            }
            boolean allowed = host.permitted(entry.request());
            synchronized (this) {
                if (closed || !pending.containsKey(id)) return;
                if (!allowed) {
                    suspended.add(id);
                    return;
                }
                if (suspended.remove(id)) {
                    schedule(entry, jitter("agent.recoveryJitter"));
                    return;
                }
            }
            long start = System.nanoTime();
            long now = clock.millis();
            long cycle = entry.attempt() == 0 ? now : entry.cycle();
            boolean expired;
            synchronized (this) {
                var due = pending.get(id);
                if (closed || due == null) return;
                long elapsed = entry.attempt() == 0 ? 0 : TimeUnit.NANOSECONDS.toMillis(start - due.cycleTick());
                expired = elapsed < 0 || elapsed + n("agent.submission") > n("agent.retryCycle");
            }
            int attempt = entry.attempt() + 1;
            boolean rest = expired || attempt >= n("agent.attempts");
            long delay = (expired ? 0 : n("agent.submission")) + delay(rest ? entry.rounds() : attempt, rest);
            var next = new Entry(entry.request(), entry.since(), now + delay, rest ? 0 : cycle,
                    rest ? 0 : attempt, rest ? Math.min(63, entry.rounds() + 1) : entry.rounds());
            synchronized (this) {
                if (closed || !pending.containsKey(id)) return;
                storage.save(next);
                schedule(next, delay);
            }
            if (!expired) send(entry.request(), start);
        } catch (IOException | RuntimeException failure) {
            host.fault();
        } finally {
            synchronized (this) {
                retrying--;
                finish(id);
            }
        }
    }

    /** Use monotonic deadlines locally. UTC reconstructs the remaining delay only on process restart. */
    private void schedule(Entry entry, long delay) {
        long tick = System.nanoTime();
        long now = clock.millis();
        Due prior = pending.get(entry.id());
        long origin = prior == null ? tick - TimeUnit.MILLISECONDS.toNanos(Math.max(0, now - entry.since()))
                : prior.originalTick();
        long cycle = entry.attempt() == 0 ? 0 : prior != null && prior.cycleTick() != 0 ? prior.cycleTick()
                : tick - TimeUnit.MILLISECONDS.toNanos(Math.max(0, now - entry.cycle()));
        pending.put(entry.id(), new Due(entry.since(), tick + TimeUnit.MILLISECONDS.toNanos(delay), origin, cycle));
    }

    /** Release an attempt without releasing custody. */
    private synchronized void finish(UUID id) { active.remove(id); }

    /** Compute capped exponential backoff with independent jitter for attempts and cycles. */
    private long delay(int exponent, boolean cycle) {
        String prefix = cycle ? "agent.cycle" : "agent.retry";
        long delay = n(prefix + "Initial");
        for (int i = 0; i < exponent; i++) delay = Math.min(n(prefix + "Cap"), delay * n(prefix + "Factor"));
        return delay + jitter(prefix + "Jitter");
    }

    private long jitter(String key) { return ThreadLocalRandom.current().nextLong(1L + n(key)); }
    private int n(String key) { return timing.values().get(key); }

    /** A missing or ambiguous receipt never proves rollback. */
    private static AuditPersistenceResult uncertain(UUID id) {
        return AuditPersistenceResult.unresolved(id, AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN);
    }

    /** Stop admission before surrendering ownership. An interrupted dispatch may have committed. */
    @Override public synchronized void close() throws IOException {
        closed = true;
        monitor.shutdownNow();
        workers.shutdownNow();
        storage.close();
    }
}
