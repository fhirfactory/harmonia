/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Database and loopback tests for the exact experimental schema and local receipt boundary. */
class Stage2DatabaseTest {
    private final Fixtures ids = new Fixtures(Fixtures.SEED);

    @BeforeEach
    void requireDisposableDatabaseAndClearFixtures() throws Exception {
        assumeTrue(System.getenv("STAGE2_PG_PORT") != null, "Run lab/run-stage2.sh for the PostgreSQL tests");
        try (var db = Stage2Database.observer(); var statement = db.createStatement()) {
            statement.execute("TRUNCATE primitive, documents, heads, history");
            try (var fsync = statement.executeQuery("SHOW fsync")) {
                assertTrue(fsync.next());
                assertEquals("on", fsync.getString(1));
            }
            try (var sync = statement.executeQuery("SHOW synchronous_commit")) {
                assertTrue(sync.next());
                assertEquals("on", sync.getString(1));
            }
        }
    }

    @Test
    void allPathsPreserveEquivalentOutcomesAndExactBytes() throws Exception {
        try (var db = new Stage2Database(3);
             var server = new Stage2Transport(new Stage2Service(db));
             var remote = Stage2Transport.connect(server.port())) {
            for (var path : List.of(Stage2Service.direct(db), new Stage2Service(db).inProcess(), remote)) {
                Row first = row(1);
                Row second = row(2);
                Reply written = path.request(Request.append(Op.APPEND, List.of(first, second))).reply();
                assertEquals(Status.LOCAL_COMMIT, written.status());
                assertEquals(2, written.trace().statements);
                assertEquals(1, written.trace().commits);
                Reply duplicate = path.request(Request.append(Op.APPEND, List.of(new Row(first.id(), new byte[] { 9 })))).reply();
                assertEquals(Status.CONFLICT, duplicate.status());
                for (Op fetch : List.of(Op.FETCH, Op.FETCH_BATCH)) {
                    Reply read = path.request(Request.fetch(fetch, List.of(second.id(), first.id()))).reply();
                    assertEquals(Status.OK, read.status());
                    assertArrayEquals(second.body(), read.rows().getFirst().body());
                    assertArrayEquals(first.body(), read.rows().getLast().body());
                    assertEquals(fetch == Op.FETCH ? 2 : 1, read.trace().statements);
                }
            }
        }
    }

    @Test
    void sequentialFailureRetainsOneReceiptWhereAtomicFailureRetainsNone() throws Exception {
        try (var db = new Stage2Database(2); var client = new Stage2Service(db).inProcess()) {
            Row existing = row(0);
            assertEquals(Status.LOCAL_COMMIT, client.request(Request.append(Op.APPEND, List.of(existing))).reply().status());
            Row atomic = row(1);
            Reply rolledBack = client.request(Request.append(Op.APPEND, List.of(atomic, existing))).reply();
            assertEquals(Status.CONFLICT, rolledBack.status());
            assertEquals(0, rolledBack.trace().commits);
            assertEquals(Status.MISSING, client.request(Request.fetch(Op.FETCH, List.of(atomic.id()))).reply().status());
            Row partial = row(2);
            Reply sequenced = client.request(Request.append(Op.APPEND_SEQUENTIAL, List.of(partial, existing))).reply();
            assertEquals(Status.PARTIAL_LOCAL, sequenced.status());
            assertEquals(2, sequenced.trace().transactions);
            assertEquals(1, sequenced.trace().commits);
            assertArrayEquals(partial.body(),
                    client.request(Request.fetch(Op.FETCH_BATCH, List.of(partial.id()))).reply().rows().getFirst().body());
        }
    }

    @Test
    void expectedVersionCompetitionPublishesOnlyOneImmutableSuccessor() throws Exception {
        try (var db = new Stage2Database(4); var observer = Stage2Database.observer();
             var executor = Executors.newFixedThreadPool(8)) {
            Row initial = row(0);
            Stage2Database.seedRecord(observer, initial);
            CountDownLatch start = new CountDownLatch(1);
            var tasks = new ArrayList<java.util.concurrent.Future<Status>>();
            for (int i = 0; i < 8; i++) {
                final byte variant = (byte) (i + 1);
                tasks.add(executor.submit(() -> {
                    assertTrue(start.await(5, TimeUnit.SECONDS));
                    var request = new Request(Op.ADVANCE_RECORD, initial.id(), 0,
                            List.of(new Row(initial.id(), new byte[] { variant })), List.of());
                    return new Stage2Service(db).invoke(request).status();
                }));
            }
            start.countDown();
            var dispositions = new ArrayList<Status>();
            for (var task : tasks) { dispositions.add(task.get(8, TimeUnit.SECONDS)); }
            assertEquals(1, dispositions.stream().filter(x -> x == Status.LOCAL_COMMIT).count());
            assertEquals(7, dispositions.stream().filter(x -> x == Status.CONFLICT).count());
            try (var statement = observer.createStatement();
                 var result = statement.executeQuery("SELECT count(*), max(version) FROM history")) {
                assertTrue(result.next());
                assertEquals(2, result.getInt(1));
                assertEquals(1, result.getLong(2));
            }
        }
    }

    @Test
    void invalidRequestIsRejectedBeforePoolAcquisitionAndNothingIsPersisted() throws Exception {
        try (var db = new Stage2Database(1); var client = new Stage2Service(db).inProcess()) {
            UUID id = ids.id();
            var invalid = new Request(Op.INSERT, id, 0, List.of(row(3)), List.of());
            Reply reply = client.request(invalid).reply();
            assertEquals(Status.FAILED, reply.status());
            assertEquals(0, reply.trace().transactions);
            assertEquals(Status.MISSING, client.request(Request.of(Op.SELECT, id)).reply().status());
        }
    }

    private Row row(int value) { return new Row(ids.id(), new byte[] { (byte) value }); }
}
