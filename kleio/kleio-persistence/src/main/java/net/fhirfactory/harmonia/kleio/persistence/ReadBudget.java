/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.util.concurrent.*;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;

/**
 * Bound retrieval and the associated release decision including pool waits, provider retrieval and reconstruction.
 * A caller timeout cannot turn missing evidence into absence. A non-cooperative
 * owner remains charged until its worker really exits. Never cancel a ledger commit on caller timeout.
 */
final class ReadBudget {
    private final AuditTiming timing;
    private final Semaphore lookups;
    private final Semaphore owners;
    private final Semaphore records;

    /** Use independent bounds so a full set of reads can still consult historical owners. */
    ReadBudget(AuditTiming timing) {
        this.timing = timing;
        lookups = new Semaphore(timing.values().get("central.connections"), true);
        records = new Semaphore(timing.values().get("central.connections"), true);
        owners = new Semaphore(timing.values().get("central.active"), true);
    }

    /** The public lookup includes time spent in any nested owner resolution. */
    <T> T lookup(Supplier<T> read) { return bounded(read, lookups, "central.lookup", true); }

    /** Apply the historical access ceiling even inside a write transaction or a longer lookup. */
    <T> T history(Supplier<T> read) { return bounded(read, owners, "central.lookup", true); }

    /** The independent access record has its own deadline. Its worker owns any uncertain commit. */
    boolean record(java.util.function.LongPredicate append) {
        long end = System.nanoTime() + timing.duration("central.accessHistory").toNanos();
        return bounded(() -> append.test(end), records, "central.accessHistory", false)
                && end - System.nanoTime() > 0;
    }

    /** Return exactly one verified result, preserving corruption diagnostics and interrupt status. */
    private <T> T bounded(Supplier<T> read, Semaphore permits, String key, boolean interruptible) {
        long end = System.nanoTime() + timing.duration(key).toNanos();
        if (!permits.tryAcquire()) throw unavailable();
        var task = new FutureTask<T>(read::get);
        Thread worker = Thread.ofVirtual().unstarted(() -> {
            try {
                task.run();
            } finally {
                permits.release();
            }
        });
        try {
            worker.start();
        } catch (RuntimeException failed) {
            permits.release();
            throw unavailable();
        }
        try {
            T result = task.get(Math.max(0, end - System.nanoTime()), TimeUnit.NANOSECONDS);
            if (end - System.nanoTime() <= 0) throw unavailable();
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw unavailable();
        } catch (TimeoutException timeout) {
            throw unavailable();
        } catch (ExecutionException failed) {
            if (failed.getCause() instanceof RuntimeException reason) throw reason;
            if (failed.getCause() instanceof Error error) throw error;
            throw unavailable();
        } finally {
            if (interruptible) task.cancel(true);
        }
    }

    /** Withhold protected provider and JDBC details from caller diagnostics. */
    private static AuditStoreException unavailable() {
        return new AuditStoreException(AuditStoreException.Code.STORAGE_UNAVAILABLE);
    }
}
