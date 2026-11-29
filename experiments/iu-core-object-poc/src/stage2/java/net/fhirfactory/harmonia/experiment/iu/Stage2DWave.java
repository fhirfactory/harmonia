/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static net.fhirfactory.harmonia.experiment.iu.Stage2DIntent.Position;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** Reusable release barrier and receipt-aware retry policy. All initial requests exist before release. */
final class Stage2DWave implements AutoCloseable {
    static final int WORKERS = 100;
    static final long GAP_NS = TimeUnit.MILLISECONDS.toNanos(500);
    static final int MAX_WRITES = 8;
    private static final long WAVE_BOUND_NS = TimeUnit.SECONDS.toNanos(75);

    enum Scenario { INDEPENDENT, CONFLICT, RETRY }
    enum Kind { INITIAL, RETRY, RELOAD }
    enum End {
        ACCEPTED, TERMINAL_CONFLICT, PREDECESSOR_BOUND, RETRY_LIMIT,
        INVALID_PREDECESSOR, ERROR, UNRESOLVED
    }

    record Plan(int lane, Stage2DIntent intent, Request initial, Stage2Service.Client client) {}
    record Attempt(Kind kind, int round, long expected, long submitted, long completed,
                   long cpu, long allocated, Stage2Service.Call call) {}
    record Activity(Plan plan, List<Attempt> attempts, End end, long completed,
                    long reconciliationNs, long backoffNs) {}
    record WorkerResult(Activity activity, long cpu, long allocated) {}
    record Result(long release, long completed, List<WorkerResult> activities) {}

    private final ThreadPoolExecutor workers = (ThreadPoolExecutor) Executors.newFixedThreadPool(WORKERS);
    private final CyclicBarrier barrier = new CyclicBarrier(WORKERS + 1, () -> release = System.nanoTime());
    private long release;

    Stage2DWave() { workers.prestartAllCoreThreads(); }

    /** Waits for the 100 ready workers and the coordinator, then drains all logical outcomes. */
    Result run(List<Plan> plans, boolean retry, long seed) throws Exception {
        if (plans.size() != WORKERS) { throw new IllegalArgumentException("Exactly 100 prepared requests required"); }
        List<Future<WorkerResult>> pending = new ArrayList<>(WORKERS);
        for (Plan plan : plans) {
            pending.add(workers.submit(() -> {
                barrier.await(15, TimeUnit.SECONDS);
                long beforeCpu = cpu();
                long beforeAllocation = allocation();
                Activity result = execute(plan, retry, seed);
                return new WorkerResult(result, cpu() - beforeCpu, allocation() - beforeAllocation);
            }));
        }
        barrier.await(15, TimeUnit.SECONDS);
        long deadline = release + WAVE_BOUND_NS;
        List<WorkerResult> outcomes = new ArrayList<>(WORKERS);
        for (var future : pending) {
            outcomes.add(future.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS));
        }
        long completed = outcomes.stream().mapToLong(result -> result.activity().completed()).max().orElseThrow();
        return new Result(release, completed, outcomes);
    }

    /** A confirmed guard rejection is the sole trigger for retry. Every retry reloads and reapplies the intent. */
    private static Activity execute(Plan plan, boolean retry, long seed) throws InterruptedException {
        List<Attempt> attempts = new ArrayList<>();
        SplittableRandom jitter = new SplittableRandom(seed + plan.lane());
        long reconciliation = 0;
        long backoff = 0;
        Request write = plan.initial();
        for (int round = 1; round <= MAX_WRITES; round++) {
            Attempt attempt = call(plan, write, round == 1 ? Kind.INITIAL : Kind.RETRY, round);
            attempts.add(attempt);
            Status status = attempt.call().reply().status();
            if (status != Status.CONFLICT) {
                End result = switch (status) {
                    case LOCAL_COMMIT -> End.ACCEPTED;
                    case INDETERMINATE, PARTIAL_LOCAL -> End.UNRESOLVED;
                    default -> End.ERROR;
                };
                return done(plan, attempts, result, reconciliation, backoff);
            }
            if (!retry) { return done(plan, attempts, End.TERMINAL_CONFLICT, reconciliation, backoff); }
            if (plan.intent().predecessorBound()) {
                return done(plan, attempts, End.PREDECESSOR_BOUND, reconciliation, backoff);
            }
            if (round == MAX_WRITES) { break; }

            // Jitter spreads repeat contenders. The authoritative read occurs after the delay.
            long sleeping = System.nanoTime();
            TimeUnit.MILLISECONDS.sleep(jitter.nextInt(2, 121));
            backoff += System.nanoTime() - sleeping;
            long reloading = System.nanoTime();
            Attempt read = call(plan, Request.of(Op.READ_RECORD, plan.intent().key()), Kind.RELOAD, round + 1);
            attempts.add(read);
            Reply receipt = read.call().reply();
            if (receipt.status() != Status.OK) {
                return done(plan, attempts, End.ERROR, reconciliation + System.nanoTime() - reloading, backoff);
            }
            try {
                if (receipt.rows().size() != 1 || receipt.version() <= write.expected()
                        || !receipt.rows().getFirst().id().equals(plan.intent().key())) {
                    throw new IllegalArgumentException("A conflict requires a newer matching head");
                }
                Position current = Position.decode(plan.intent().key(), receipt.version(), receipt.rows().getFirst().body());
                write = plan.intent().request(current);
            } catch (IllegalArgumentException invalid) {
                return done(plan, attempts, End.INVALID_PREDECESSOR, reconciliation + System.nanoTime() - reloading, backoff);
            }
            reconciliation += System.nanoTime() - reloading;
        }
        return done(plan, attempts, End.RETRY_LIMIT, reconciliation, backoff);
    }

    private static Activity done(Plan plan, List<Attempt> attempts, End end, long reconciliation, long backoff) {
        return new Activity(plan, attempts, end, System.nanoTime(), reconciliation, backoff);
    }

    private static Attempt call(Plan plan, Request request, Kind kind, int round) {
        long beforeCpu = cpu();
        long beforeAllocation = allocation();
        long submitted = System.nanoTime();
        var result = plan.client().request(request);
        long completed = System.nanoTime();
        long usedCpu = cpu() - beforeCpu;
        long usedAllocation = allocation() - beforeAllocation;
        return new Attempt(kind, round, request.expected(), submitted, completed, usedCpu, usedAllocation, result);
    }

    /** Estimates UTC in nanoseconds from the nearest paired wall and monotonic readings. */
    static long utcOffset() {
        long shortest = Long.MAX_VALUE;
        long result = 0;
        for (int i = 0; i < 16; i++) {
            long before = System.nanoTime();
            Instant utc = Instant.now();
            long after = System.nanoTime();
            if (after - before < shortest) {
                shortest = after - before;
                result = TimeUnit.SECONDS.toNanos(utc.getEpochSecond()) + utc.getNano() - before - shortest / 2;
            }
        }
        return result;
    }

    @Override
    public void close() {
        workers.shutdownNow();
        try {
            if (!workers.awaitTermination(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Stage 2D workers did not terminate");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted draining Stage 2D workers", e);
        }
    }
}
