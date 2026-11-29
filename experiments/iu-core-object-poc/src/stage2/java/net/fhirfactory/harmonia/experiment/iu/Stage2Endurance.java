/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static net.fhirfactory.harmonia.experiment.iu.Stage2EnduranceWorker.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Fixtures.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Trials.Route;

/** Stage 2C entry point for paced endurance trials using the existing Stage 2 server and adapter. */
public final class Stage2Endurance {
    private static final int WORKERS = 100;
    private static final long LAUNCH_NS = TimeUnit.MILLISECONDS.toNanos(100);
    private final Stage2Database database;
    private final Stage2Service facade;
    private final Connection observer;
    private final Stage2EnduranceEvidence evidence;
    private final int port;

    private Stage2Endurance(Stage2Database database, Connection observer, Stage2EnduranceEvidence evidence, int port) {
        this.database = database;
        this.facade = new Stage2Service(database);
        this.observer = observer;
        this.evidence = evidence;
        this.port = port;
    }

    /** Runs all paired cases or the TCP fact smoke case. The same seed and windows apply to every case. */
    public static void main(String[] args) throws Exception {
        if (args.length == 3 && args[0].equals("server")) {
            server(Path.of(args[1]), Path.of(args[2]));
            return;
        }
        if (args.length != 6 || !(args[0].equals("measure") || args[0].equals("smoke"))) {
            throw new IllegalArgumentException("Use server <port-file> <server-metrics> or "
                    + "measure|smoke <port> <output> <warm-seconds> <timed-seconds> <seed>");
        }
        int warm = Integer.parseInt(args[3]);
        int duration = Integer.parseInt(args[4]);
        long seed = Long.parseLong(args[5]);
        if (warm < 1 || duration < 1) { throw new IllegalArgumentException("Both windows must be positive"); }
        try (var database = new Stage2Database(Stage2Benchmark.POOL);
             var observer = Stage2Database.observer();
             var evidence = new Stage2EnduranceEvidence(Path.of(args[2]))) {
            var run = new Stage2Endurance(database, observer, evidence, Integer.parseInt(args[1]));
            run.matrix(warm, duration, seed, args[0].equals("smoke"));
        }
    }

    private static void server(Path ready, Path metrics) throws Exception {
        try (var database = new Stage2Database(Stage2Benchmark.POOL);
             var transport = new Stage2Transport(new Stage2Service(database));
             var samples = new PrintWriter(Files.newBufferedWriter(metrics), true)) {
            samples.println("utc_ms,service_cpu_ns,service_heap_b,service_gc_count,service_gc_ms");
            Files.writeString(ready, Integer.toString(transport.port()));
            while (!Thread.currentThread().isInterrupted()) {
                var jvm = Stage2Stats.javaProcess();
                Stage2EnduranceEvidence.line(samples, System.currentTimeMillis(), jvm.cpu(), jvm.heap(),
                        jvm.gcCount(), jvm.gcMs());
                if (samples.checkError()) { throw new IllegalStateException("Service metrics write failed"); }
                Thread.sleep(1000);
            }
        }
    }

    private void matrix(int warm, int duration, long seed, boolean smoke) throws Exception {
        int id = 0;
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < WORKERS; i++) { order.add(i); }
        Collections.shuffle(order, new Random(seed));
        for (Representation shape : List.of(Representation.WHOLE, Representation.SPLIT, Representation.FACTS)) {
            for (Route route : Route.values()) {
                if (smoke && (route != Route.TCP || shape != Representation.FACTS)) { continue; }
                // Alternate the codec order between pairs to reduce a fixed first/second bias.
                List<Format> formats = ((shape.ordinal() + route.ordinal()) % 2 == 0)
                        ? List.of(Format.BINARY, Format.XML) : List.of(Format.XML, Format.BINARY);
                for (Format format : formats) {
                    runCase(++id, route, shape, format, warm, duration, seed, order);
                }
            }
        }
    }

    private void runCase(int id, Route route, Representation shape, Format format, int warm, int duration,
                         long seed, List<Integer> order) throws Exception {
        try (var statement = observer.createStatement()) {
            statement.execute("TRUNCATE primitive, documents, heads, history");
            statement.execute("CHECKPOINT");
        }
        List<Stage2EnduranceWorker> workers = new ArrayList<>(WORKERS);
        HashSet<java.util.UUID> identities = new HashSet<>();
        try (var control = Stage2Service.direct(database);
             var executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(WORKERS)) {
            for (int i = 0; i < WORKERS; i++) {
                var worker = new Stage2EnduranceWorker(i, TimeUnit.MILLISECONDS.toNanos(5L * order.get(i)),
                        seed + i, shape, format, client(route));
                workers.add(worker);
                if (!identities.add(worker.id())) { throw new IllegalStateException("Duplicate fixture identity"); }
                worker.seed(control);
            }
            executor.prestartAllCoreThreads();
            System.out.printf("Case %d %s %s %s: %d workers, warm-up %ds, measurement %ds%n",
                    id, route, shape, format, workers.size(), warm, duration);
            phase(id, "WARMUP", route, shape, format, warm, workers, executor);
            phase(id, "MEASURE", route, shape, format, duration, workers, executor);
            int failures = 0;
            for (var worker : workers) {
                Inspection inspected = worker.verify(control);
                evidence.verified(id, worker, inspected);
                if (inspected.status() != Stage2Protocol.Status.OK || !worker.stopped().isEmpty()) { failures++; }
            }
            System.out.printf("Case %d verification: %d of %d workers completed with their exact expected state%n",
                    id, workers.size() - failures, workers.size());
        } finally {
            workers.forEach(Stage2EnduranceWorker::close);
        }
    }

    private void phase(int id, String phase, Route route, Representation shape, Format format, int seconds,
                       List<Stage2EnduranceWorker> workers, ThreadPoolExecutor executor) throws Exception {
        var before = Stage2Stats.postgres(observer);
        var javaBefore = Stage2Stats.javaProcess();
        long epoch = System.currentTimeMillis() + TimeUnit.NANOSECONDS.toMillis(LAUNCH_NS);
        Window window = new Window(System.nanoTime() + LAUNCH_NS, TimeUnit.SECONDS.toNanos(seconds));
        List<List<Sample>> traces = new ArrayList<>(workers.size());
        try (var telemetry = evidence.monitor(id, phase, window)) {
            List<Future<List<Sample>>> pending = new ArrayList<>(workers.size());
            for (var worker : workers) { pending.add(executor.submit(() -> worker.run(window))); }
            long cutoff = window.until() + TimeUnit.SECONDS.toNanos(15);
            for (var worker : pending) {
                long limit = Math.max(1, cutoff - System.nanoTime());
                traces.add(worker.get(limit, TimeUnit.NANOSECONDS));
            }
            // Workers can return before the window closes when their next start would be too late.
            waitUntil(window.until());
        }
        long latest = traces.stream().flatMap(List::stream).mapToLong(Sample::end).max().orElse(0);
        var javaAfter = Stage2Stats.javaProcess();
        var after = Stage2Stats.postgres(observer);
        int attempts = traces.stream().mapToInt(List::size).sum();
        evidence.operations(id, phase, traces);
        evidence.window(id, phase, route, shape, format, workers.size(), epoch, window,
                Math.max(0, latest - window.duration()), attempts, before, after, javaBefore, javaAfter);
        System.out.printf("Case %d %s: %d caller operations%n", id, phase, attempts);
    }

    private Stage2Service.Client client(Route route) throws Exception {
        return switch (route) {
            case DIRECT -> Stage2Service.direct(database);
            case IN_PROCESS -> facade.inProcess();
            case TCP -> Stage2Transport.connect(port);
        };
    }
}
