/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Supplier;
import java.util.zip.GZIPOutputStream;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** Runs one bounded case at a time and writes one correlated row per caller operation. */
final class Stage2Trials implements AutoCloseable {
    enum Route { DIRECT, IN_PROCESS, TCP }

    /** Positive offered rate schedules known arrival slots. Duration sets a closed-loop capacity window. */
    record Cell(String group, Route route, String operation, String representation, String format,
                int edits, int depth, int workers, String identity, int readPercent,
                int warmup, int count, int offeredRate, long durationMs) {}

    @FunctionalInterface
    interface Operation {
        Status run(Context context, int ticket, int lane) throws Exception;
    }

    /** Records local phases and service counters without composing the caller's elapsed time. */
    static final class Context {
        private final Stage2Service.Client client;
        final Trace trace = new Trace();
        long encode;
        long reconstruct;
        long transport;
        long clientEncode;
        long clientDecode;
        long serverEncode;
        long serverDecode;
        long transmitted;
        long received;
        long documentIn;
        long documentOut;
        int calls;

        Context(Stage2Service.Client client) { this.client = client; }

        Reply call(Request request) {
            var call = client.request(request);
            calls++;
            trace.merge(call.reply().trace());
            transport += call.roundTrip();
            clientEncode += call.clientEncode();
            clientDecode += call.clientDecode();
            serverEncode += call.serverEncode();
            serverDecode += call.serverDecode();
            transmitted += call.requestBytes();
            received += call.responseBytes();
            for (Row row : request.rows()) { documentIn += row.body().length; }
            for (Row row : call.reply().rows()) { documentOut += row.body().length; }
            return call.reply();
        }

        <T> T encoded(Supplier<T> value) {
            long start = System.nanoTime();
            try { return value.get(); } finally { encode += System.nanoTime() - start; }
        }

        <T> T reconstructed(Supplier<T> value) {
            long start = System.nanoTime();
            try { return value.get(); } finally { reconstruct += System.nanoTime() - start; }
        }
    }

    private record Sample(int ticket, int lane, Status status, long elapsed, long queue, long completed,
                          long cpu, long allocated, Context context) {}

    private final Stage2Database database;
    private final Stage2Service local;
    private final Connection observer;
    private final int port;
    private final PrintWriter raw;
    private final PrintWriter cases;
    private int cellId;

    Stage2Trials(Stage2Database database, Connection observer, int port, Path output) throws IOException {
        this.database = database;
        local = new Stage2Service(database);
        this.observer = observer;
        this.port = port;
        raw = new PrintWriter(new OutputStreamWriter(new GZIPOutputStream(
                Files.newOutputStream(output.resolve("samples.csv.gz"))), StandardCharsets.UTF_8));
        cases = new PrintWriter(Files.newBufferedWriter(output.resolve("cases.csv")));
        raw.println("case,ticket,lane,status,elapsed_ns,queue_ns,caller_cpu_ns,caller_alloc_b,document_encode_ns,"
                + "reconstruct_ns,calls,document_in_b,document_out_b,request_b,response_b,transport_ns,request_encode_ns,"
                + "response_decode_ns,server_decode_ns,server_encode_ns,validation_ns,pool_ns,select_ns,insert_ns,"
                + "update_ns,commit_ns,service_wall_ns,service_cpu_ns,service_alloc_b,statements,transactions,commits");
        cases.println("case,group,route,operation,representation,format,edits,depth,workers,identity,read_percent,"
                + "warmup,offered_rate,duration_ms,attempts,succeeded,conflict,timeout,indeterminate,failed,wall_ns,"
                + "wal_b,relation_delta_b,logical_delta_b,history_delta,disk_blocks_delta,buffer_hits_delta,"
                + "io_read_ms_delta,io_write_ms_delta,db_commits_delta,db_rollbacks_delta,lock_samples,peak_lock_waiters,"
                + "client_process_cpu_ns,client_heap_before_b,client_heap_after_b,client_gc_count,client_gc_ms");
    }

    private Stage2Service.Client client(Route route) throws IOException {
        return switch (route) {
            case DIRECT -> Stage2Service.direct(database);
            case IN_PROCESS -> local.inProcess();
            case TCP -> Stage2Transport.connect(port);
        };
    }

    /**
     * Worker connections and warm-up finish before storage and timing baselines.
     * Fixed offered-load and saturated runs use distinct arrival policies.
     */
    void run(Cell cell, Operation operation) throws Exception {
        int id = ++cellId;
        CountDownLatch ready = new CountDownLatch(cell.workers());
        CountDownLatch go = new CountDownLatch(1);
        long[] start = {0};
        var executor = Executors.newFixedThreadPool(cell.workers());
        List<Future<List<Sample>>> results = new ArrayList<>(cell.workers());
        try (var locks = new Stage2Stats.LockSamples()) {
            for (int worker = 0; worker < cell.workers(); worker++) {
                final int lane = worker;
                results.add(executor.submit(() -> drive(cell, operation, lane, ready, go, start)));
            }
            if (!ready.await(25, TimeUnit.SECONDS)) { throw new IllegalStateException("Stage 2 warm-up timed out"); }
            Stage2Stats.Pg before = Stage2Stats.postgres(observer);
            Stage2Stats.Jvm jvmBefore = Stage2Stats.javaProcess();
            if (cell.workers() > 1 && cell.group().equals("concurrency")) { locks.start(); }
            start[0] = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(10);
            go.countDown();
            List<Sample> samples = new ArrayList<>();
            for (Future<List<Sample>> result : results) {
                samples.addAll(result.get(35, TimeUnit.SECONDS));
            }
            Stage2Stats.Jvm jvmAfter = Stage2Stats.javaProcess();
            Stage2Stats.Pg after = Stage2Stats.postgres(observer);
            if (samples.isEmpty()) { throw new IllegalStateException("Stage 2 cell produced no samples"); }
            for (Sample sample : samples) { write(id, sample); }
            report(id, cell, samples, before, after, jvmBefore, jvmAfter, start[0], locks);
        } finally {
            go.countDown();
            executor.shutdownNow();
        }
    }

    private List<Sample> drive(Cell cell, Operation operation, int lane, CountDownLatch ready,
                               CountDownLatch go, long[] start) throws Exception {
        try (Stage2Service.Client client = client(cell.route())) {
            try {
                for (int i = lane; i < cell.warmup(); i += cell.workers()) {
                    operation.run(new Context(client), i, lane);
                }
            } finally {
                ready.countDown();
            }
            if (!go.await(30, TimeUnit.SECONDS)) { throw new IllegalStateException("No trial start"); }
            await(start[0]);
            List<Sample> samples = new ArrayList<>();
            for (int i = lane; i < cell.count(); i += cell.workers()) {
                if (cell.durationMs() > 0
                        && System.nanoTime() - start[0] >= TimeUnit.MILLISECONDS.toNanos(cell.durationMs())) { break; }
                long due = cell.offeredRate() > 0
                        ? start[0] + (long) i * 1_000_000_000L / cell.offeredRate() : 0;
                if (due > 0) { await(due); }
                Context context = new Context(client);
                long cpuStart = cpu();
                long allocationStart = allocation();
                long started = System.nanoTime();
                Status status = operation.run(context, cell.warmup() + i, lane);
                long ended = System.nanoTime();
                samples.add(new Sample(i, lane, status, ended - started, due == 0 ? 0 : started - due, ended,
                        cpu() - cpuStart, allocation() - allocationStart, context));
            }
            return samples;
        }
    }

    private static void await(long due) throws InterruptedException {
        long remaining;
        while ((remaining = due - System.nanoTime()) > 0) {
            if (Thread.interrupted()) { throw new InterruptedException(); }
            LockSupport.parkNanos(remaining);
        }
    }

    private void write(int id, Sample sample) {
        Context c = sample.context();
        Trace t = c.trace;
        raw.printf(Locale.ROOT, "%d,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
                id, sample.ticket(), sample.lane(), sample.status(), sample.elapsed(), sample.queue(), sample.cpu(),
                sample.allocated(), c.encode, c.reconstruct, c.calls, c.documentIn, c.documentOut, c.transmitted,
                c.received, c.transport, c.clientEncode, c.clientDecode, c.serverDecode, c.serverEncode,
                t.validation, t.acquire, t.select, t.insert, t.update, t.commit, t.serviceWall, t.cpu, t.allocation,
                t.statements, t.transactions, t.commits);
    }

    private void report(int id, Cell c, List<Sample> samples, Stage2Stats.Pg before, Stage2Stats.Pg after,
                        Stage2Stats.Jvm jvmBefore, Stage2Stats.Jvm jvmAfter, long started, Stage2Stats.LockSamples locks) {
        long succeeded = samples.stream().filter(s -> s.status() == Status.OK || s.status() == Status.LOCAL_COMMIT).count();
        long conflict = count(samples, Status.CONFLICT);
        long timeout = count(samples, Status.TIMEOUT);
        long unknown = count(samples, Status.INDETERMINATE);
        long wall = samples.stream().mapToLong(Sample::completed).max().orElseThrow() - started;
        cases.printf(Locale.ROOT, "%d,%s,%s,%s,%s,%s,%d,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,"
                        + "%d,%d,%d,%d,%d,%d,%.6f,%.6f,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
                id, c.group(), c.route(), c.operation(), c.representation(), c.format(), c.edits(), c.depth(),
                c.workers(), c.identity(), c.readPercent(), c.warmup(), c.offeredRate(), c.durationMs(), samples.size(),
                succeeded, conflict, timeout, unknown, samples.size() - succeeded - conflict - timeout - unknown, wall,
                after.wal() - before.wal(), after.relationBytes() - before.relationBytes(),
                after.logicalBytes() - before.logicalBytes(), after.historyRows() - before.historyRows(),
                after.diskBlocks() - before.diskBlocks(), after.hits() - before.hits(), after.readMs() - before.readMs(),
                after.writeMs() - before.writeMs(), after.commits() - before.commits(), after.rollbacks() - before.rollbacks(),
                locks.samples.get(), locks.maximum.get(), jvmAfter.cpu() - jvmBefore.cpu(),
                jvmBefore.heap(), jvmAfter.heap(), jvmAfter.gcCount() - jvmBefore.gcCount(), jvmAfter.gcMs() - jvmBefore.gcMs());
        cases.flush();
        raw.flush();
        if (raw.checkError() || cases.checkError()) { throw new IllegalStateException("Stage 2 evidence write failed"); }
        System.out.printf("Case %d %s %s %s %s %s: %d attempts, %d success, %d conflicts%n",
                id, c.group(), c.route(), c.operation(), c.representation(), c.format(), samples.size(), succeeded, conflict);
    }

    private static long count(List<Sample> samples, Status status) {
        return samples.stream().filter(s -> s.status() == status).count();
    }

    @Override
    public void close() {
        raw.close();
        cases.close();
        if (raw.checkError() || cases.checkError()) { throw new IllegalStateException("Stage 2 evidence close failed"); }
    }
}
