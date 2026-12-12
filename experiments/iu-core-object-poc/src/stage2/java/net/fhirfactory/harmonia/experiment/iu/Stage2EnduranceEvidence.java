/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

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

import static net.fhirfactory.harmonia.experiment.iu.Stage2EnduranceWorker.*;

/** Emits separate raw operation, database and JVM timelines for the endurance harness. */
final class Stage2EnduranceEvidence implements AutoCloseable {
    private static final String TELEMETRY = """
            SELECT pg_wal_lsn_diff(pg_current_wal_insert_lsn(),'0/0')::bigint,
                   checkpoints_timed, checkpoints_req, buffers_checkpoint, b.blks_read, b.blks_hit,
                   (SELECT count(*) FROM pg_stat_activity WHERE application_name='stage2-worker' AND state='active'),
                   (SELECT count(*) FROM pg_stat_activity WHERE application_name='stage2-worker' AND wait_event_type='Lock')
              FROM pg_stat_bgwriter
              CROSS JOIN pg_stat_database b WHERE b.datname=current_database()
            """;
    private final PrintWriter observations;
    private final PrintWriter windows;
    private final PrintWriter samples;
    private final PrintWriter checks;

    Stage2EnduranceEvidence(Path output) throws IOException {
        observations = writer(output, "observations.csv");
        windows = writer(output, "windows.csv");
        checks = writer(output, "verification.csv");
        samples = new PrintWriter(new OutputStreamWriter(
                new GZIPOutputStream(Files.newOutputStream(output.resolve("operations.csv.gz"))), StandardCharsets.UTF_8));
        observations.println("case,phase,utc_ms,offset_ns,client_cpu_ns,client_heap_b,client_gc_count,client_gc_ms,"
                + "wal_lsn,checkpoints_timed,checkpoints_requested,checkpoint_buffers,disk_blocks,buffer_hits,"
                + "active_backends,lock_waiters,observation_status");
        windows.println("case,phase,path,representation,codec,workers,utc_start_ms,window_ns,drained_ns,"
                + "attempts,wal_b,relation_delta_b,logical_delta_b,history_delta,db_commits,db_rollbacks,"
                + "client_cpu_ns,client_heap_before_b,client_heap_after_b,client_gc_count,client_gc_ms");
        checks.println("case,lane,core_object,expected_sequence,reconstructed_sequence,known_refs,status,worker_stop");
        samples.println("case,phase,lane,ordinal,operation,start_ns,end_ns,gap_ns,expected_sequence,refs,status,problem,"
                + "caller_cpu_ns,caller_alloc_b,encode_ns,reconstruct_ns,calls,document_in_b,document_out_b,request_b,"
                + "response_b,transport_ns,pool_ns,select_ns,insert_ns,commit_ns,validation_ns,service_wall_ns,"
                + "service_cpu_ns,service_alloc_b,client_request_encode_ns,client_response_decode_ns,"
                + "server_request_decode_ns,server_response_encode_ns,statements,transactions,commits");
    }

    static PrintWriter writer(Path directory, String name) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(directory.resolve(name)));
    }

    void window(int id, String phase, Enum<?> route, Enum<?> shape, Enum<?> format, int count, long utc,
                Window window, long drained, int attempts, Stage2Stats.Pg before, Stage2Stats.Pg after,
                Stage2Stats.Jvm clientBefore, Stage2Stats.Jvm clientAfter) {
        line(windows, id, phase, route, shape, format, count, utc, window.duration(), drained, attempts,
                after.wal() - before.wal(), after.relationBytes() - before.relationBytes(),
                after.logicalBytes() - before.logicalBytes(), after.historyRows() - before.historyRows(),
                after.commits() - before.commits(), after.rollbacks() - before.rollbacks(),
                clientAfter.cpu() - clientBefore.cpu(), clientBefore.heap(), clientAfter.heap(),
                clientAfter.gcCount() - clientBefore.gcCount(), clientAfter.gcMs() - clientBefore.gcMs());
        windows.flush();
    }

    void operations(int id, String phase, List<List<Sample>> workerSamples) {
        for (List<Sample> thread : workerSamples) {
            for (Sample s : thread) {
                var c = s.context();
                var t = c.trace;
                line(samples, id, phase, s.lane(), s.ordinal(), s.kind(), s.start(), s.end(), s.previousGap(),
                        s.expectedSequence(), s.references(), s.status(), s.problem(), s.cpu(), s.allocated(),
                        c.encode, c.reconstruct, c.calls, c.documentIn, c.documentOut, c.transmitted, c.received,
                        c.transport, t.acquire, t.select, t.insert, t.commit, t.validation, t.serviceWall,
                        t.cpu, t.allocation, c.clientEncode, c.clientDecode, c.serverDecode, c.serverEncode,
                        t.statements, t.transactions, t.commits);
            }
        }
        samples.flush();
    }

    void verified(int id, Stage2EnduranceWorker worker, Inspection inspection) {
        line(checks, id, worker.lane, worker.id(), worker.expectedSequence(),
                inspection.actual() == null ? -1 : inspection.actual().state().sequence(),
                inspection.references(), inspection.status(), worker.stopped());
        checks.flush();
    }

    /**
     * One disposable observer connection per active window. Uses cumulative
     * counters and an activity sample, leaving table-size censuses to phase edges.
     */
    AutoCloseable monitor(int id, String phase, Window window) throws SQLException {
        Connection observer = Stage2Database.observer();
        var executor = Executors.newSingleThreadScheduledExecutor();
        long delay = Math.max(0, window.since() - System.nanoTime());
        executor.scheduleAtFixedRate(() -> {
            long now = System.nanoTime();
            if (now >= window.until()) { return; }
            long utc = System.currentTimeMillis();
            var process = Stage2Stats.javaProcess();
            try (var statement = observer.createStatement(); var data = statement.executeQuery(TELEMETRY)) {
                if (!data.next()) { throw new SQLException("Empty endurance observation"); }
                line(observations, id, phase, utc, now - window.since(), process.cpu(), process.heap(),
                        process.gcCount(), process.gcMs(), data.getLong(1), data.getLong(2), data.getLong(3),
                        data.getLong(4), data.getLong(5), data.getLong(6), data.getInt(7), data.getInt(8), "OK");
            } catch (SQLException unavailable) {
                line(observations, id, phase, utc, now - window.since(), process.cpu(), process.heap(),
                        process.gcCount(), process.gcMs(), "", "", "", "", "", "", "", "", "UNAVAILABLE");
            }
            observations.flush();
        }, delay, TimeUnit.SECONDS.toNanos(1), TimeUnit.NANOSECONDS);
        return () -> {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(6, TimeUnit.SECONDS)) { executor.shutdownNow(); }
            } finally {
                observer.close();
            }
        };
    }

    static void line(PrintWriter writer, Object... fields) {
        StringJoiner row = new StringJoiner(",");
        for (Object value : fields) { row.add(value.toString()); }
        writer.println(row);
    }

    @Override
    public void close() {
        for (PrintWriter output : List.of(observations, windows, samples, checks)) { output.close(); }
        if (observations.checkError() || windows.checkError() || samples.checkError() || checks.checkError()) {
            throw new IllegalStateException("Endurance evidence write failed");
        }
    }
}
