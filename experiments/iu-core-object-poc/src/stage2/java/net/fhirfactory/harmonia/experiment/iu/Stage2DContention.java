/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static net.fhirfactory.harmonia.experiment.iu.Stage2DIntent.Position;
import static net.fhirfactory.harmonia.experiment.iu.Stage2DOracle.check;
import static net.fhirfactory.harmonia.experiment.iu.Stage2DWave.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.Row;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Trials.Route;

/** Stage 2D matrix entry point with unchanged comparator, service facade and TCP server. */
public final class Stage2DContention {
    private Stage2DContention() {}

    /** Runs one route/pool group, or hosts its TCP service until the launcher signals shutdown. */
    public static void main(String[] args) throws Exception {
        if (args.length == 5 && args[0].equals("server")) {
            server(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]), pool(args[4]));
        } else if (args.length == 8 && args[0].equals("run")) {
            Path output = Path.of(args[1]);
            Route route = Route.valueOf(args[2]);
            int warm = Integer.parseInt(args[4]);
            int measured = Integer.parseInt(args[5]);
            if (warm < 0 || measured < 1) {
                throw new IllegalArgumentException("Warm-up must be non-negative and measurement positive");
            }
            run(output, route, pool(args[3]), warm, measured, Long.parseLong(args[6]), Integer.parseInt(args[7]));
        } else {
            throw new IllegalArgumentException("Use server <port-file> <stop-file> <out> <pool> or "
                    + "run <out> <route> <pool> <warm-waves> <measured-waves> <seed> <TCP-port>");
        }
    }

    private static int pool(String configured) {
        int size = Integer.parseInt(configured);
        if (size != 8 && size != 32 && size != 100) {
            throw new IllegalArgumentException("Use an experimental pool size of 8, 32 or 100");
        }
        return size;
    }

    static Connection observer() throws SQLException {
        Connection connection = Stage2Database.observer();
        try (var setup = connection.createStatement()) {
            setup.execute("SET log_statement=none");
            return connection;
        } catch (SQLException failure) {
            connection.close();
            throw failure;
        }
    }

    private static void server(Path ready, Path stop, Path output, int pool) throws Exception {
        try (var database = new Stage2Database(pool);
             var tcp = new Stage2Transport(new Stage2Service(database));
             var parks = new Stage2DParks(output.resolve("pool-parks.csv.gz"));
             var samples = Stage2DEvidence.csv(output.resolve("service-jvm.csv"))) {
            samples.println("utc_ms,cpu_ns,heap_b,gc_count,gc_ms");
            Files.writeString(ready, Integer.toString(tcp.port()));
            while (!Files.exists(stop)) {
                var jvm = Stage2Stats.javaProcess();
                Stage2DEvidence.line(samples, System.currentTimeMillis(), jvm.cpu(), jvm.heap(), jvm.gcCount(), jvm.gcMs());
                samples.flush();
                if (samples.checkError()) { throw new IllegalStateException("Service telemetry write failed"); }
                Thread.sleep(250);
            }
        }
    }

    private static void run(Path output, Route route, int size, int warm, int measured, long seed, int port)
            throws Exception {
        Files.createDirectories(output);
        boolean local = route != Route.TCP;
        try (var database = local ? new Stage2Database(size) : null;
             var parks = local ? new Stage2DParks(output.resolve("pool-parks.csv.gz")) : null;
             var observer = observer();
             var wave = new Stage2DWave()) {
            var facade = local ? new Stage2Service(database) : null;
            for (Scenario scenario : Scenario.values()) {
                runCase(output.resolve(scenario.name()), route, size, scenario, warm, measured, seed, port,
                        observer, database, facade, wave);
            }
        }
    }

    private static void runCase(Path output, Route route, int size, Scenario scenario, int warm, int measured,
                                long seed, int port, Connection observer, Stage2Database database,
                                Stage2Service facade, Stage2DWave engine) throws Exception {
        boolean independent = scenario == Scenario.INDEPENDENT;
        List<UUID> keys = seed(observer, independent, seed);
        Map<UUID, Position> checkedHeads = Stage2DOracle.heads(observer);
        check(checkedHeads.size() == keys.size() && checkedHeads.values().stream().allMatch(p -> p.version() == 0),
                "Seed head population or versions differ");
        try (var destinations = new Clients(route, port, database, facade);
             var evidence = new Stage2DEvidence(output);
             var monitor = evidence.monitor()) {
            long lastCompletion = 0;
            for (int index = 1; index <= Math.addExact(warm, measured); index++) {
                if (lastCompletion != 0) { Stage2EnduranceWorker.waitUntil(lastCompletion + GAP_NS); }
                var before = Stage2DOracle.heads(observer);
                check(checkedHeads.equals(before), "Authoritative predecessor changed between waves");
                var plans = prepare(keys, before, destinations.paths, seed, index);
                var counters = Stage2DEvidence.Counters.sample(observer);
                monitor.currentWave = index;
                Result outcomes;
                try {
                    outcomes = engine.run(plans, scenario == Scenario.RETRY, seed + index * 131L);
                } finally {
                    monitor.currentWave = 0;
                }
                lastCompletion = outcomes.completed();
                var after = Stage2DEvidence.Counters.sample(observer);
                String phase = index <= warm ? "WARMUP" : "MEASURE";
                Stage2DOracle.Verification verified;
                try {
                    verified = Stage2DOracle.verify(observer, before, outcomes, scenario);
                } catch (SQLException | RuntimeException discrepancy) {
                    evidence.wave(index, phase, outcomes, null, counters, after);
                    throw discrepancy;
                }
                checkedHeads = verified.heads();
                evidence.wave(index, phase, outcomes, verified, counters, after);
                if (index == 1 || index % 10 == 0 || index == warm + measured) {
                    System.out.printf("%s p%d %s wave %d/%d verified, accepted %d (%d initial)%n",
                            route, size, scenario, index, warm + measured, verified.accepted(), verified.initialAccepted());
                }
            }
        }
    }

    private static List<UUID> seed(Connection observer, boolean independent, long seed) throws SQLException {
        try (var reset = observer.createStatement()) {
            reset.execute("TRUNCATE heads, history");
        }
        var fixtures = new Fixtures(seed);
        List<UUID> keys = new ArrayList<>();
        for (int i = 0; i < (independent ? WORKERS : 1); i++) {
            var value = fixtures.pragmatosis(4096, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
            Stage2Database.seedRecord(observer, new Row(value.id(), ObjectCodec.encodeObject(value)));
            keys.add(value.id());
        }
        return keys;
    }

    private static List<Plan> prepare(List<UUID> keys, Map<UUID, Position> heads, List<Stage2Service.Client> paths,
                                      long seed, int index) {
        List<Plan> operations = new ArrayList<>(WORKERS);
        for (int lane = 0; lane < WORKERS; lane++) {
            UUID key = keys.get(keys.size() == 1 ? 0 : lane);
            UUID operation = new UUID(seed, (long) index * WORKERS + lane);
            Position current = heads.get(key);
            var intent = new Stage2DIntent(operation, current, lane % Fixtures.ATTRIBUTES, lane % 5 == 0);
            operations.add(new Plan(lane, intent, intent.request(current), paths.get(lane)));
        }
        return operations;
    }

    /** Gives each worker its own transport connection and closes partially established client sets on failure. */
    private static final class Clients implements AutoCloseable {
        final List<Stage2Service.Client> paths = new ArrayList<>(WORKERS);

        Clients(Route route, int port, Stage2Database database, Stage2Service facade) throws Exception {
            try {
                for (int i = 0; i < WORKERS; i++) {
                    paths.add(switch (route) {
                        case DIRECT -> Stage2Service.direct(database);
                        case IN_PROCESS -> facade.inProcess();
                        case TCP -> Stage2Transport.connect(port);
                    });
                }
            } catch (Exception failure) {
                close();
                throw failure;
            }
        }

        @Override
        public void close() { paths.forEach(Stage2Service.Client::close); }
    }
}
