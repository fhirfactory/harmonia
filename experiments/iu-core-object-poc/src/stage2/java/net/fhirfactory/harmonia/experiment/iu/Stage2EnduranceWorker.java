/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.Pragmatosis;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Fixtures.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Trials.Context;

/** One paced platform worker with one typed occurrence and its caller-owned exact references. */
final class Stage2EnduranceWorker implements AutoCloseable {
    static final long DELAY_NS = TimeUnit.MILLISECONDS.toNanos(500);

    enum Kind { READ, WRITE }
    record Window(long since, long duration) {
        long until() { return since + duration; }
    }

    /** A complete caller observation, including status and the exact-read verification result. */
    record Sample(int lane, long ordinal, Kind kind, long start, long end, long previousGap,
                  long expectedSequence, int references, Status status, String problem,
                  long cpu, long allocated, Context context) {}

    record Inspection(Status status, Pragmatosis actual, int references) {}

    final int lane;
    final long stagger;
    private final Representation representation;
    private final Format format;
    private final Stage2Service.Client path;
    private final Fixtures fixtures;
    private Pragmatosis expected;
    private IuRepresentations.Units exact;
    private Kind next = Kind.READ;
    private long ordinal;
    private long previousEnd;
    private String stopped = "";

    Stage2EnduranceWorker(int lane, long stagger, long seed, Representation representation,
                          Format format, Stage2Service.Client path) {
        this.lane = lane;
        this.stagger = stagger;
        this.representation = representation;
        this.format = format;
        this.path = path;
        fixtures = new Fixtures(seed);
        expected = fixtures.pragmatosis(4096, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
        exact = IuRepresentations.initial(IuRepresentations.Shape.valueOf(representation.name()),
                expected, fixtures.id(), fixtures.id());
    }

    UUID id() { return expected.id(); }
    long expectedSequence() { return expected.state().sequence(); }
    String stopped() { return stopped; }

    /** Seeds exact immutable documents outside measurement and collects no benchmark timing. */
    void seed(Stage2Service.Client control) {
        List<Row> rows = exact.values().stream().map(unit -> Material.unit(unit).encode(format)).toList();
        var reply = control.request(Request.append(Op.APPEND, rows)).reply();
        if (reply.status() != Status.LOCAL_COMMIT) {
            throw new IllegalStateException("Worker " + lane + " seed failed: " + reply.status());
        }
    }

    /**
     * Starts each operation at least 500 ms after the previous result. The common
     * window stops new starts, then lets already submitted operations finish.
     */
    List<Sample> run(Window window) throws InterruptedException {
        List<Sample> samples = new ArrayList<>();
        long due = Math.max(window.since() + stagger, previousEnd == 0 ? 0 : previousEnd + DELAY_NS);
        while (due < window.until() && stopped.isEmpty()) {
            waitUntil(due);
            if (System.nanoTime() >= window.until()) { break; }
            Context context = new Context(path);
            long cpuBefore = cpu();
            long allocBefore = allocation();
            long started = System.nanoTime();
            long sequenceBefore = expectedSequence();
            int refs = exact.values().size();
            Status status;
            String problem = "";
            try {
                if (next == Kind.READ) {
                    Inspection inspected = inspect(context);
                    status = inspected.status();
                    if (status == Status.OK && !expected.equals(inspected.actual())) {
                        status = Status.FAILED;
                        problem = "CONTENT_MISMATCH";
                    }
                } else {
                    status = write(context);
                }
            } catch (RuntimeException invalid) {
                status = Status.FAILED;
                problem = invalid.getClass().getSimpleName();
            }
            long ended = System.nanoTime();
            Status wanted = next == Kind.READ ? Status.OK : Status.LOCAL_COMMIT;
            if (status != wanted) {
                // A lost receipt leaves the transition unresolved. A worker never retries or advances on that basis.
                stopped = problem.isEmpty() ? status.name() : problem;
            }
            samples.add(new Sample(lane, ordinal++, next, started - window.since(), ended - window.since(),
                    previousEnd == 0 ? -1 : started - previousEnd, sequenceBefore, refs, status, problem,
                    cpu() - cpuBefore, allocation() - allocBefore, context));
            previousEnd = ended;
            next = next == Kind.READ ? Kind.WRITE : Kind.READ;
            due = ended + DELAY_NS;
        }
        return samples;
    }

    private Status write(Context context) {
        var change = fixtures.change(expected, 1);
        Pragmatosis candidate = change.apply(expected);
        IuRepresentations.Units newReferences = IuRepresentations.change(exact, expected, change, fixtures.id());
        Row row = context.encoded(() -> Material.unit(newReferences.last()).encode(format));
        Reply reply = context.call(Request.append(Op.APPEND, List.of(row)));
        if (reply.status() == Status.LOCAL_COMMIT) {
            expected = candidate;
            exact = newReferences;
        }
        return reply.status();
    }

    private Inspection inspect(Context context) {
        List<UUID> references = exact.values().stream().map(InformationUnit::getId).toList();
        List<Row> documents = new ArrayList<>(references.size());
        for (int index = 0; index < references.size(); index += MAX_ROWS) {
            List<UUID> batch = references.subList(index, Math.min(references.size(), index + MAX_ROWS));
            Reply reply = context.call(Request.fetch(Op.FETCH_BATCH, batch));
            if (reply.status() != Status.OK) {
                return new Inspection(reply.status(), null, references.size());
            }
            documents.addAll(reply.rows());
        }
        Pragmatosis actual = context.reconstructed(() -> restore(representation, format, documents));
        return new Inspection(Status.OK, actual, references.size());
    }

    /** Verifies the latest acknowledged exact value after all timed operations have drained. */
    Inspection verify(Stage2Service.Client control) {
        Inspection result = inspect(new Context(control));
        if (result.status() == Status.OK && !expected.equals(result.actual())) {
            return new Inspection(Status.FAILED, result.actual(), result.references());
        }
        return result;
    }

    static void waitUntil(long due) throws InterruptedException {
        long remaining;
        while ((remaining = due - System.nanoTime()) > 0) {
            if (Thread.interrupted()) { throw new InterruptedException(); }
            LockSupport.parkNanos(remaining);
        }
    }

    @Override
    public void close() { path.close(); }
}
