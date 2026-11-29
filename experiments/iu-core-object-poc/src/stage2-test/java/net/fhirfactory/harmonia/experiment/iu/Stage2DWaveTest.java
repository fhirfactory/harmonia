/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

import static net.fhirfactory.harmonia.experiment.iu.Stage2DIntent.Position;
import static net.fhirfactory.harmonia.experiment.iu.Stage2DWave.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the release and retry behaviour independently of JDBC, timing and transport. */
class Stage2DWaveTest {
    @Test
    void startsEverySubmissionTogetherAndReusesBarrier() throws Exception {
        try (var barrier = new Stage2DWave()) {
            for (int wave = 0; wave < 2; wave++) {
                var simultaneous = new CountDownLatch(WORKERS);
                var result = barrier.run(plans(lane -> request -> {
                    simultaneous.countDown();
                    try {
                        assertTrue(simultaneous.await(5, TimeUnit.SECONDS), "Every submission must overlap");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new AssertionError(e);
                    }
                    return reply(Status.LOCAL_COMMIT, request.expected() + 1, List.of());
                }), false, 17);
                assertEquals(WORKERS, result.activities().size());
                for (WorkerResult worker : result.activities()) {
                    assertEquals(End.ACCEPTED, worker.activity().end());
                    assertTrue(worker.activity().attempts().getFirst().submitted() >= result.release());
                    assertTrue(worker.activity().completed() <= result.completed());
                }
            }
        }
    }

    @Test
    void retriesWithTheSameIntentAfterReloadAndStopsOnUncertainty() throws Exception {
        var original = origin();
        var other = new Stage2DIntent(new UUID(500, 9), original, 1, false);
        var advanced = new Position(1, other.applyTo(original));
        var exhaustedVersion = new AtomicLong(0);
        try (var barrier = new Stage2DWave()) {
            var result = barrier.run(plans(lane -> request -> {
                if (lane == 0) { return reply(Status.CONFLICT, 0, List.of()); }
                if (lane == 2) { return reply(Status.INDETERMINATE, 0, List.of()); }
                if (lane == 3) {
                    // Another valid operation advances the head before every guarded retry.
                    if (request.op() == Op.READ_RECORD) {
                        long version = exhaustedVersion.incrementAndGet();
                        var image = original;
                        for (long sequence = 1; sequence <= version; sequence++) {
                            image = new Position(sequence, other.applyTo(image));
                        }
                        return reply(Status.OK, version,
                                List.of(new Row(other.key(), ObjectCodec.encodeObject(image.value()))));
                    }
                    return reply(Status.CONFLICT, request.expected(), List.of());
                }
                if (lane != 1) { return reply(Status.LOCAL_COMMIT, 1, List.of()); }
                if (request.op() == Op.READ_RECORD) {
                    return reply(Status.OK, advanced.version(),
                            List.of(new Row(other.key(), ObjectCodec.encodeObject(advanced.value()))));
                }
                if (request.expected() == 0) { return reply(Status.CONFLICT, 0, List.of()); }
                var proposed = Position.decode(other.key(), 2, request.rows().getFirst().body());
                assertEquals(new UUID(17, 1), proposed.value().state().operation());
                assertEquals(original.value().state().attributes().at(1), proposed.value().state().attributes().at(1));
                return reply(Status.LOCAL_COMMIT, 2, List.of());
            }), true, 17);
            assertEquals(End.PREDECESSOR_BOUND, result.activities().get(0).activity().end());
            var retried = result.activities().get(1).activity();
            assertEquals(End.ACCEPTED, retried.end());
            assertEquals(List.of(Kind.INITIAL, Kind.RELOAD, Kind.RETRY), retried.attempts().stream().map(Attempt::kind).toList());
            assertEquals(End.UNRESOLVED, result.activities().get(2).activity().end());
            assertEquals(1, result.activities().get(2).activity().attempts().size());
            assertEquals(End.RETRY_LIMIT, result.activities().get(3).activity().end());
            assertEquals(MAX_WRITES - 1, exhaustedVersion.get());
        }
    }

    private static List<Plan> plans(java.util.function.IntFunction<Stage2Service.Client> destinations) {
        Position initial = origin();
        List<Plan> plans = new ArrayList<>();
        for (int lane = 0; lane < WORKERS; lane++) {
            var intent = new Stage2DIntent(new UUID(17, lane), initial, lane % Fixtures.ATTRIBUTES, lane == 0);
            plans.add(new Plan(lane, intent, intent.request(initial), destinations.apply(lane)));
        }
        return plans;
    }

    private static Position origin() {
        return new Position(0, new Fixtures(17).pragmatosis(4096, Fixtures.ATTRIBUTES, Fixtures.REFERENCES));
    }

    private static Stage2Service.Call reply(Status status, long version, List<Row> rows) {
        return Stage2Service.Call.local(new Reply(status, version, rows, new Trace()));
    }
}
