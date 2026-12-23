/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;

/**
 * Monotonic per-attempt PostgreSQL budget. Never retry a write after losing
 * commit acknowledgement. Local capacity remains charged to an acquisition
 * even when a late pool response can no longer be used by its caller.
 */
final class PersistenceBudget {
    private final AuditTiming timing;
    private final Semaphore capacity;
    private final LongAdder overdue = new LongAdder();

    PersistenceBudget(AuditTiming timing) {
        this.timing = timing;
        capacity = new Semaphore(timing.values().get("central.connections"), true);
    }

    long cleanupOverruns() { return overdue.sum(); }

    private long nanos(String phase) {
        return timing.duration("persistence." + phase).toNanos();
    }

    /** Each use has its own immutable outer deadline, including time spent checking source facts. */
    final class Attempt {
        private final long end = System.nanoTime() + nanos("overall");
        private long transactionEnd;
        private long commitEnd;
        private int originalTimeout;

        /** Hand off a connection once. The producer disposes of a connection arriving after cancellation. */
        Connection acquire(DataSource source) throws SQLException {
            long start = System.nanoTime();
            long budget = Math.min(nanos("acquire"), end - start - nanos("cleanup"));
            var handoff = new CompletableFuture<Connection>();
            boolean received = false;
            try {
                if (budget <= 0 || !capacity.tryAcquire(budget, TimeUnit.NANOSECONDS)) {
                    throw new SQLTimeoutException();
                }
                Thread.startVirtualThread(() -> {
                    try {
                        Connection c = source.getConnection();
                        if (!handoff.complete(c)) {
                            release(c);
                        }
                    } catch (Exception failed) {
                        capacity.release();
                        handoff.completeExceptionally(failed);
                    }
                });
                var acquired = handoff.get(Math.max(0, budget - (System.nanoTime() - start)), TimeUnit.NANOSECONDS);
                received = true;
                return acquired;
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new SQLTimeoutException();
            } catch (java.util.concurrent.TimeoutException timeout) {
                throw new SQLTimeoutException();
            } catch (java.util.concurrent.ExecutionException failed) {
                throw new SQLException("Audit connection unavailable");
            } finally {
                if (!received && !handoff.cancel(false)) {
                    handoff.thenAccept(this::release);
                }
            }
        }

        /** Apply transaction-local PostgreSQL limits without modifying shared pool defaults. */
        void begin(Connection c) throws SQLException {
            long now = System.nanoTime();
            transactionEnd = now + Math.min(nanos("transaction"), end - now - nanos("commit") - nanos("cleanup"));
            originalTimeout = c.getNetworkTimeout();
            c.setNetworkTimeout(Runnable::run, remaining(transactionEnd));
            c.setAutoCommit(false);
            try (var stmt = c.createStatement()) {
                stmt.execute("SET LOCAL lock_timeout = " + timing.values().get("persistence.lock"));
                stmt.execute("SET LOCAL statement_timeout = " + Math.min(remaining(transactionEnd),
                        timing.values().get("persistence.statement")));
            }
        }

        /** Never begin COMMIT after the aggregate transaction deadline, even if every statement was quick. */
        void prepareCommit(Connection c) throws SQLException {
            remaining(transactionEnd);
            long now = System.nanoTime();
            // JDBC exposes one acknowledgement for commit and synchronous replication.
            long acknowledgement = Math.min(nanos("commit"), nanos("replication"));
            commitEnd = now + Math.min(acknowledgement, end - now - nanos("cleanup"));
            c.setNetworkTimeout(Runnable::run, remaining(commitEnd));
        }

        /** Called immediately before the commit request leaves Kleio. */
        void checkTransaction() throws SQLException {
            remaining(transactionEnd);
            remaining(commitEnd);
        }

        private int remaining(long deadline) throws SQLTimeoutException {
            long millis = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
            if (millis < 1) {
                throw new SQLTimeoutException();
            }
            return Math.toIntExact(millis);
        }

        /** Cleanup failure cannot undo commit. Expose overruns without logging protected data. */
        void release(Connection c) {
            if (c == null) {
                return;
            }
            long start = System.nanoTime();
            try (c) {
                if (!c.isClosed()) {
                    c.setNetworkTimeout(Runnable::run, originalTimeout);
                }
            } catch (SQLException unavailable) {
                overdue.increment();
            } finally {
                long now = System.nanoTime();
                if (now - start > nanos("cleanup") || now - end > 0) {
                    overdue.increment();
                }
                capacity.release();
            }
        }
    }
}
