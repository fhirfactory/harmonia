/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Before/after observations from the disposable database and benchmark JVM. */
final class Stage2Stats {
    private static final String IO = "SELECT blks_read, blks_hit, blk_read_time, blk_write_time, "
            + "xact_commit, xact_rollback FROM pg_stat_database WHERE datname=current_database()";
    private static final String STORAGE = """
            SELECT pg_wal_lsn_diff(pg_current_wal_insert_lsn(), '0/0')::bigint,
              pg_total_relation_size('primitive') + pg_total_relation_size('documents')
                + pg_total_relation_size('heads') + pg_total_relation_size('history'),
              (SELECT coalesce(sum(octet_length(body)), 0) FROM primitive)
                + (SELECT coalesce(sum(octet_length(body)), 0) FROM documents)
                + (SELECT coalesce(sum(octet_length(body)), 0) FROM heads)
                + (SELECT coalesce(sum(octet_length(body)), 0) FROM history),
              (SELECT count(*) FROM documents) + (SELECT count(*) FROM history)
            """;

    record Pg(long wal, long relationBytes, long logicalBytes, long historyRows, long diskBlocks, long hits,
              double readMs, double writeMs, long commits, long rollbacks) {}
    record Jvm(long cpu, long heap, long gcCount, long gcMs) {}

    private Stage2Stats() {}

    static Pg postgres(Connection connection) throws SQLException {
        // LSN and physical size are measured before the logical row census completes.
        try (var statement = connection.createStatement();
             var storage = statement.executeQuery(STORAGE);
             var ioStatement = connection.createStatement();
             var io = ioStatement.executeQuery(IO)) {
            storage.next();
            io.next();
            return new Pg(storage.getLong(1), storage.getLong(2), storage.getLong(3), storage.getLong(4),
                    io.getLong(1), io.getLong(2), io.getDouble(3), io.getDouble(4), io.getLong(5), io.getLong(6));
        }
    }

    static Jvm javaProcess() {
        var gc = ManagementFactory.getGarbageCollectorMXBeans();
        var operatingSystem = ManagementFactory.getPlatformMXBean(com.sun.management.OperatingSystemMXBean.class);
        return new Jvm(operatingSystem.getProcessCpuTime(),
                ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed(),
                gc.stream().mapToLong(b -> Math.max(0, b.getCollectionCount())).sum(),
                gc.stream().mapToLong(b -> Math.max(0, b.getCollectionTime())).sum());
    }

    /** Samples observed PostgreSQL lock waits and reports maximum simultaneous sampled waiters. */
    static final class LockSamples implements AutoCloseable {
        private final Connection connection;
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        final AtomicInteger samples = new AtomicInteger();
        final AtomicInteger maximum = new AtomicInteger();

        LockSamples() throws SQLException { connection = Stage2Database.observer(); }

        void start() {
            scheduler.scheduleAtFixedRate(this::sample, 20, 40, TimeUnit.MILLISECONDS);
        }

        private void sample() {
            try (var statement = connection.createStatement();
                 var rs = statement.executeQuery("""
                         SELECT count(*) FROM pg_stat_activity
                         WHERE application_name='stage2-worker' AND wait_event_type='Lock'
                         """)) {
                rs.next();
                maximum.accumulateAndGet(rs.getInt(1), Math::max);
                samples.incrementAndGet();
            } catch (SQLException ignored) { /* The sample count exposes unavailable observations. */ }
        }

        @Override
        public void close() throws SQLException {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) { scheduler.shutdownNow(); }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            } finally {
                connection.close();
            }
        }
    }
}
