/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Fixtures.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Trials.Cell;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Trials.Route;

/** Entry point for the single service JVM and the bounded Stage 2 experiment matrix. */
public final class Stage2Benchmark {
    static final int POOL = 8;
    private static final int PAYLOAD = 4096;
    private static final int WRITE_WARMUP = 24;
    private static final int WRITE_SAMPLES = 80;
    private final Stage2Trials trials;
    private final Stage2Service.Client seed;
    private final Connection observer;

    private Stage2Benchmark(Stage2Trials trials, Stage2Service.Client seed, Connection observer) {
        this.trials = trials;
        this.seed = seed;
        this.observer = observer;
    }

    /** Runs the server, the complete matrix, or a small end-to-end smoke matrix. */
    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("server")) {
            try (var database = new Stage2Database(POOL);
                 var server = new Stage2Transport(new Stage2Service(database))) {
                Files.writeString(Path.of(args[1]), Integer.toString(server.port()));
                new CountDownLatch(1).await();
            }
            return;
        }
        if (args.length != 3 || !(args[0].equals("measure") || args[0].equals("smoke"))) {
            throw new IllegalArgumentException("Use server <port-file> or measure|smoke <server-port> <output-directory>");
        }
        boolean smoke = args[0].equals("smoke");
        Path output = Path.of(args[2]);
        try (var database = new Stage2Database(POOL); var observer = Stage2Database.observer();
             var trials = new Stage2Trials(database, observer, Integer.parseInt(args[1]), output)) {
            var benchmark = new Stage2Benchmark(trials, Stage2Service.direct(database), observer);
            benchmark.primitives(smoke);
            benchmark.representations(smoke);
            benchmark.transactions(smoke);
            if (!smoke) {
                benchmark.factDepth();
                benchmark.concurrency();
                Stage2CodecProbe.run(output.resolve("codecs.csv.gz"));
            }
        }
    }

    private void primitives(boolean smoke) throws Exception {
        for (int repeat = 0; repeat < (smoke ? 1 : 3); repeat++) {
            for (int position = 0; position < Route.values().length; position++) {
                Route route = Route.values()[(repeat + position) % Route.values().length];
                for (Op operation : List.of(Op.NOOP, Op.SELECT, Op.INSERT, Op.UPDATE, Op.WRITE_READ)) {
                    reset();
                    var rng = new Fixtures(Fixtures.SEED);
                    byte[] body = ObjectCodec.encodeObject(rng.object("pragmatosis", PAYLOAD, 32, 4));
                    byte[] changed = body.clone();
                    changed[changed.length - 1] ^= 1;
                    UUID primary = rng.id();
                    require(seed.request(Request.write(Op.INSERT, new Row(primary, body))).reply(), Status.LOCAL_COMMIT);
                    trials.run(simple("primitive", route, operation.name(), "-", "-", -1, -1,
                            smoke ? 3 : 50, smoke ? 7 : 220), (context, ticket, lane) -> {
                        UUID key = operation == Op.INSERT ? new UUID(7, ticket + 1L) : primary;
                        Request request = switch (operation) {
                            case INSERT -> Request.write(operation, new Row(key, body));
                            case UPDATE, WRITE_READ -> Request.write(operation,
                                    new Row(key, ticket % 2 == 0 ? changed : body));
                            default -> Request.of(operation, key);
                        };
                        return context.call(request).status();
                    });
                }
            }
        }
    }

    private void representations(boolean smoke) throws Exception {
        int warm = smoke ? 2 : WRITE_WARMUP;
        int count = smoke ? 3 : WRITE_SAMPLES;
        for (Representation representation : Representation.values()) {
            for (int edits : smoke ? new int[] {0, 1} : new int[] {0, 1, 4, 32}) {
                History history = history(representation, PAYLOAD, edits, warm + count, Fixtures.SEED);
                for (Format format : Format.values()) {
                    for (Route route : Route.values()) {
                        reset();
                        appendSeed(history.initial(), format);
                        trials.run(simple("mutations", route, "ENCODE_APPEND", representation.name(), format.name(),
                                edits, -1, warm, count), (context, ticket, lane) -> {
                            Step step = history.changes().get(ticket);
                            if (step.additions().isEmpty()) { return context.call(Request.of(Op.NOOP, NO_KEY)).status(); }
                            return context.call(context.encoded(() -> append(Op.APPEND, step.additions(), format))).status();
                        });
                        verifyAndRead(route, representation, format, edits, edits == 0 ? 0 : warm + count,
                                history.current(), Op.FETCH_BATCH, warm, count, "mutation-read");
                    }
                }
            }
        }
    }

    private void factDepth() throws Exception {
        for (int depth : new int[] {10, 100}) {
            History history = history(Representation.FACTS, PAYLOAD, 1, depth, Fixtures.SEED);
            for (Format format : Format.values()) {
                reset();
                List<Material> all = new ArrayList<>(history.initial());
                history.changes().forEach(step -> all.addAll(step.additions()));
                appendSeed(all, format);
                for (Route route : Route.values()) {
                    for (Op read : List.of(Op.FETCH, Op.FETCH_BATCH)) {
                        verifyAndRead(route, Representation.FACTS, format, 1, depth, history.current(), read,
                                18, 72, "fact-depth");
                    }
                }
            }
        }
    }

    private void verifyAndRead(Route route, Representation representation, Format format, int edits, int depth,
                               Step current, Op read, int warm, int count, String group) throws Exception {
        Request request = Request.fetch(read, current.references());
        Reply expected = seed.request(request).reply();
        require(expected, Status.OK);
        if (!restore(representation, format, expected.rows()).equals(current.value())) {
            throw new IllegalStateException("Persisted history differs from the common fixture");
        }
        trials.run(simple(group, route, read.name(), representation.name(), format.name(), edits, depth, warm, count),
                (context, ticket, lane) -> {
                    Reply rows = context.call(request);
                    if (rows.status() == Status.OK) {
                        Pragmatosis actual = context.reconstructed(() -> restore(representation, format, rows.rows()));
                        if (!actual.id().equals(current.value().id())
                                || actual.state().sequence() != current.value().state().sequence()) {
                            throw new IllegalStateException("Timed request reconstructed a different occurrence");
                        }
                    }
                    return rows.status();
                });
    }

    private void transactions(boolean smoke) throws Exception {
        int warm = smoke ? 2 : 30;
        int count = smoke ? 4 : 120;
        for (Route route : Route.values()) {
            for (Op op : List.of(Op.APPEND, Op.APPEND_SEQUENTIAL)) {
                reset();
                List<Request> requests = new ArrayList<>(warm + count);
                for (int i = 0; i < warm + count; i++) {
                    History split = history(Representation.SPLIT, PAYLOAD, 1, 0, Fixtures.SEED + i);
                    requests.add(append(op, split.initial(), Format.BINARY));
                }
                trials.run(simple("transactions", route, op.name(), "SPLIT", "BINARY", 0, 0, warm, count),
                        (context, ticket, lane) -> context.call(requests.get(ticket)).status());
            }
        }
    }

    private void concurrency() throws Exception {
        for (int workers : new int[] {1, 4, 16, 64}) {
            for (boolean hot : new boolean[] {false, true}) {
                for (int reads : new int[] {90, 20}) {
                    for (Format format : workers == 16 ? Format.values() : new Format[] {Format.BINARY}) {
                        for (Route route : Route.values()) {
                            for (boolean saturated : new boolean[] {false, true}) {
                                converge(route, workers, hot, reads, format, saturated);
                            }
                        }
                    }
                }
            }
        }
    }

    private void converge(Route route, int workers, boolean hot, int reads, Format format, boolean saturated)
            throws Exception {
        reset();
        Fixtures fixtures = new Fixtures(Fixtures.SEED);
        UUID[] keys = new UUID[hot ? 1 : workers];
        for (int i = 0; i < keys.length; i++) {
            Pragmatosis value = fixtures.pragmatosis(PAYLOAD, 32, 4);
            keys[i] = value.id();
            Stage2Database.seedRecord(observer, new Row(value.id(), format.typed(value)));
        }
        trials.run(new Cell("concurrency", route, saturated ? "CAPACITY" : "FIXED", "RECORD", format.name(),
                1, -1, workers, hot ? "HOT" : "INDEPENDENT", reads, Math.max(72, workers * 3),
                saturated ? 200_000 : 600, saturated ? 0 : 1200, saturated ? 600 : 0),
                (context, ticket, lane) -> {
                    UUID key = keys[hot ? 0 : lane];
                    Reply reply = context.call(Request.of(Op.READ_RECORD, key));
                    if (reply.status() != Status.OK) { return reply.status(); }
                    Pragmatosis before = context.reconstructed(() -> (Pragmatosis) format.typed(reply.rows().getFirst().body()));
                    if (!before.id().equals(key) || before.state().sequence() != reply.version()) {
                        throw new IllegalStateException("Comparator head/version mismatch");
                    }
                    if (Math.floorMod(Integer.rotateLeft(ticket * 0x9e3779b9, 13), 100) < reads) { return Status.OK; }
                    Change mutation = new Change(new UUID(9, ticket + 1L),
                            List.of(new Edit(0, before.state().attributes().at(0) ^ 1)), false);
                    byte[] bytes = context.encoded(() -> format.typed(mutation.apply(before)));
                    Reply result = context.call(new Request(Op.ADVANCE_RECORD, key, reply.version(),
                            List.of(new Row(key, bytes)), List.of()));
                    if (result.status() == Status.LOCAL_COMMIT && result.version() != reply.version() + 1) {
                        throw new IllegalStateException("Comparator returned a wrong local version");
                    }
                    return result.status();
                });
    }

    private static Cell simple(String group, Route route, String operation, String representation, String format,
                               int edits, int depth, int warm, int count) {
        return new Cell(group, route, operation, representation, format, edits, depth, 1, "-", -1, warm, count, 0, 0);
    }

    private static Request append(Op operation, List<Material> material, Format format) {
        return Request.append(operation, material.stream().map(value -> value.encode(format)).toList());
    }

    private void appendSeed(List<Material> material, Format format) {
        require(seed.request(append(Op.APPEND, material, format)).reply(), Status.LOCAL_COMMIT);
    }

    private static void require(Reply reply, Status expected) {
        if (reply.status() != expected) {
            throw new IllegalStateException("Expected " + expected + " but got " + reply.status());
        }
    }

    private void reset() throws Exception {
        try (var statement = observer.createStatement()) {
            statement.execute("TRUNCATE primitive, documents, heads, history");
        }
    }
}
