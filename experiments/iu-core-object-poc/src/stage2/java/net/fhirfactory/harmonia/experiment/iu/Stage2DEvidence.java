/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPOutputStream;

import static net.fhirfactory.harmonia.experiment.iu.Stage2DWave.*;

/** Persists per-attempt clocks, outcomes and independently sampled PostgreSQL activity. */
final class Stage2DEvidence implements AutoCloseable {
    private static final String ACTIVITY = """
            SELECT (extract(epoch FROM clock_timestamp())*1000000)::bigint,
                   count(*), count(*) FILTER (WHERE xact_start IS NOT NULL),
                   count(*) FILTER (WHERE state = 'active'),
                   count(*) FILTER (WHERE wait_event_type = 'Lock'),
                   count(*) FILTER (WHERE wait_event_type = 'IO'),
                   count(*) FILTER (WHERE state = 'active' AND upper(query) = 'COMMIT')
              FROM pg_stat_activity
             WHERE datname = current_database() AND application_name = 'stage2-worker'
            """;
    private static final String WAL = """
            SELECT pg_wal_lsn_diff(pg_current_wal_insert_lsn(),'0/0')::bigint,
                   blks_read, blks_hit, blk_read_time, blk_write_time
              FROM pg_stat_database WHERE datname=current_database()
            """;
    private final PrintWriter attempts;
    private final PrintWriter activities;
    private final PrintWriter waves;
    private final PrintWriter pg;
    private final long utcOffset = Stage2DWave.utcOffset();

    Stage2DEvidence(Path directory) throws IOException {
        Files.createDirectories(directory);
        attempts = csv(directory.resolve("attempts.csv.gz"));
        activities = csv(directory.resolve("activities.csv.gz"));
        waves = csv(directory.resolve("waves.csv"));
        pg = csv(directory.resolve("postgres-activity.csv.gz"));
        attempts.println("wave,lane,intent,key,predecessor_bound,attribute,kind,round,expected_version,"
                + "reply_version,status,submit_utc_ns,complete_utc_ns,cpu_ns,alloc_b,request_frame_b,response_frame_b,"
                + "tcp_ns,client_encode_ns,client_decode_ns,server_decode_ns,server_encode_ns,validation_ns,pool_ns,"
                + "select_ns,update_ns,insert_ns,commit_ns,service_ns,service_cpu_ns,service_alloc_b,statements,transactions,commits");
        activities.println("wave,lane,intent,key,original_version,end,release_utc_ns,submit_utc_ns,complete_utc_ns,"
                + "reconciliation_ns,backoff_ns,cpu_ns,alloc_b,physical_requests,write_attempts,reloads");
        waves.println("wave,phase,release_utc_ns,complete_utc_ns,accepted,initial_accepted,history_rows,oracle,"
                + "wal_b,db_blocks_read,db_blocks_hit,db_read_ms,db_write_ms,pg_cpu_us,pg_io_read_b,pg_io_write_b,"
                + "pg_memory_b,client_cpu_ns,client_heap_b,client_gc_count,client_gc_ms");
        pg.println("wave,utc_us,connections,open_transactions,active,lock_waiters,io_waiters,commit_active,status");
    }

    /** Forces current wave records out before reporting completion. */
    void wave(int wave, String phase, Result result, Stage2DOracle.Verification checked,
              Counters before, Counters after) {
        for (WorkerResult worker : result.activities()) {
            var value = worker.activity();
            var lane = value.plan();
            var intent = lane.intent();
            for (Attempt attempt : value.attempts()) {
                var call = attempt.call();
                var reply = call.reply();
                var spans = reply.trace();
                line(attempts, wave, lane.lane(), intent.operation(), intent.key(), intent.predecessorBound(),
                        intent.attribute(), attempt.kind(), attempt.round(), attempt.expected(), reply.version(),
                        reply.status(), utc(attempt.submitted()), utc(attempt.completed()), attempt.cpu(),
                        attempt.allocated(), call.requestBytes(), call.responseBytes(), call.roundTrip(),
                        call.clientEncode(), call.clientDecode(), call.serverDecode(), call.serverEncode(),
                        spans.validation, spans.acquire, spans.select, spans.update, spans.insert, spans.commit,
                        spans.serviceWall, spans.cpu, spans.allocation, spans.statements, spans.transactions, spans.commits);
            }
            long reloads = value.attempts().stream().filter(a -> a.kind() == Kind.RELOAD).count();
            line(activities, wave, lane.lane(), intent.operation(), intent.key(), intent.original().version(),
                    value.end(), utc(result.release()), utc(value.attempts().getFirst().submitted()),
                    utc(value.completed()), value.reconciliationNs(), value.backoffNs(), worker.cpu(), worker.allocated(),
                    value.attempts().size(), value.attempts().size() - reloads, reloads);
        }
        line(waves, wave, phase, utc(result.release()), utc(result.completed()), checked == null ? "" : checked.accepted(),
                checked == null ? "" : checked.initialAccepted(), checked == null ? "" : checked.historyRows(),
                checked == null ? "FAIL" : "PASS", after.wal() - before.wal(), after.reads() - before.reads(),
                after.hits() - before.hits(), after.readMs() - before.readMs(), after.writeMs() - before.writeMs(),
                delta(before.container().cpu(), after.container().cpu()),
                delta(before.container().read(), after.container().read()),
                delta(before.container().write(), after.container().write()), after.container().memory(),
                after.jvm().cpu() - before.jvm().cpu(), after.jvm().heap(),
                after.jvm().gcCount() - before.jvm().gcCount(), after.jvm().gcMs() - before.jvm().gcMs());
        waves.flush();
    }

    private long utc(long monotonic) { return monotonic + utcOffset; }

    record Counters(long wal, long reads, long hits, double readMs, double writeMs,
                    Stage2Stats.Jvm jvm, Container container) {
        static Counters sample(Connection observer) throws SQLException {
            try (var query = observer.createStatement(); var row = query.executeQuery(WAL)) {
                if (!row.next()) { throw new SQLException("Missing WAL observation"); }
                return new Counters(row.getLong(1), row.getLong(2), row.getLong(3), row.getDouble(4), row.getDouble(5),
                        Stage2Stats.javaProcess(), Container.sample());
            }
        }
    }

    /** Reads local container CPU and IO counters only when the disposable cgroup is exposed. */
    record Container(long cpu, long memory, long read, long write) {
        static Container sample() {
            String location = System.getenv("STAGE2D_PG_CGROUP");
            if (location == null || location.isEmpty()) { return new Container(-1, -1, -1, -1); }
            Path root = Path.of(location);
            try {
                long cpu = Files.readAllLines(root.resolve("cpu.stat")).stream()
                        .filter(line -> line.startsWith("usage_usec "))
                        .mapToLong(line -> Long.parseLong(line.substring(11))).findFirst().orElse(-1);
                long memory = Long.parseLong(Files.readString(root.resolve("memory.current")).strip());
                long read = 0;
                long write = 0;
                for (String entry : Files.readString(root.resolve("io.stat")).split("\\s+")) {
                    if (entry.startsWith("rbytes=")) { read += Long.parseLong(entry.substring(7)); }
                    if (entry.startsWith("wbytes=")) { write += Long.parseLong(entry.substring(7)); }
                }
                return new Container(cpu, memory, read, write);
            } catch (IOException | NumberFormatException unavailable) {
                return new Container(-1, -1, -1, -1);
            }
        }
    }

    private static Object delta(long before, long after) {
        return before < 0 || after < 0 ? "" : after - before;
    }

    Monitor monitor() throws SQLException {
        return new Monitor(Stage2DContention.observer());
    }

    /** Samples actual open transactions and wait events on its own connection during a tagged wave. */
    final class Monitor implements AutoCloseable {
        private final Connection observer;
        private final java.util.concurrent.ScheduledExecutorService samples = Executors.newSingleThreadScheduledExecutor();
        volatile int currentWave;

        Monitor(Connection observer) {
            this.observer = observer;
            samples.scheduleWithFixedDelay(this::observe, 0, 2, TimeUnit.MILLISECONDS);
        }

        private void observe() {
            int wave = currentWave;
            if (wave == 0) { return; }
            try (var query = observer.createStatement(); var row = query.executeQuery(ACTIVITY)) {
                if (!row.next()) { throw new SQLException("No activity sample"); }
                line(pg, wave, row.getLong(1), row.getLong(2), row.getLong(3), row.getLong(4), row.getLong(5),
                        row.getLong(6), row.getLong(7), "OK");
            } catch (SQLException unavailable) {
                line(pg, wave, System.currentTimeMillis() * 1000L, "", "", "", "", "", "", "UNAVAILABLE");
            }
        }

        @Override
        public void close() throws SQLException, InterruptedException {
            samples.shutdownNow();
            try {
                if (!samples.awaitTermination(6, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("PostgreSQL observer did not stop");
                }
            } finally {
                observer.close();
            }
        }
    }

    static PrintWriter csv(Path file) throws IOException {
        var target = Files.newOutputStream(file);
        return new PrintWriter(new BufferedWriter(new OutputStreamWriter(
                file.toString().endsWith(".gz") ? new GZIPOutputStream(target) : target, StandardCharsets.UTF_8)));
    }

    static void line(PrintWriter output, Object... values) {
        StringJoiner row = new StringJoiner(",");
        for (Object value : values) { row.add(value.toString()); }
        output.println(row);
    }

    @Override
    public void close() throws IOException {
        boolean failed = false;
        for (PrintWriter output : List.of(attempts, activities, waves, pg)) {
            output.close();
            failed |= output.checkError();
        }
        if (failed) { throw new IOException("Stage 2D evidence could not be fully written"); }
    }
}
