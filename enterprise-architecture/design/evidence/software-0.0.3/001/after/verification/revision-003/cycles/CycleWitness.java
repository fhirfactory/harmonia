/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.model.core.information.entity.*;

/** Observe real elapsed scheduling and custody. An empty recording exchange never establishes an event. */
public final class CycleWitness {
    /** Exhaust a complete retry cycle, reopen the directory, hold processing and resume under the original age. */
    public static void main(String[] args) throws Exception {
        var directory = Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")), "cycle-");
        var timing = AuditTiming.supplied();
        var key = KeyGenerator.getInstance("AES").generateKey();
        var clock = Clock.systemUTC();
        var id = UUID.randomUUID();
        var seed = parcel(id, PAYLOAD, Map.of());
        var original = AuditParcel.captured(id, clock.instant(), seed.getOrigin(), Map.of(), classification(),
                seed.getSecurityMetadata(), seed.getInformation());
        var operation = new AuditOperation(id, "audit", "assigned", null, null, null, null, null, null);
        var allowed = new AtomicBoolean(true);
        var fault = new AtomicBoolean();
        var attempts = new LinkedBlockingQueue<Long>();
        var escalation = new CompletableFuture<Long>();
        var suspended = new CountDownLatch(1);
        var host = new AuditReconciliation.Host() {
            public AuditOperation operation(AuditParcel p, InformationUnit u) { return operation; }
            public boolean permitted(AuditSatellite.Submission request) {
                boolean enabled = allowed.get();
                if (!enabled) suspended.countDown();
                return enabled;
            }
            public void escalate(UUID occurrence, long age) {
                if (!id.equals(occurrence)) fault.set(true);
                escalation.complete(age);
            }
            public void fault() { fault.set(true); }
        };
        long start = System.nanoTime();
        try (var satellite = new AuditSatellite(timing.dispatch(), (batch, budget) -> {
            var item = batch.getFirst();
            if (batch.size() != 1 || !original.sameAssertion(item.parcel())
                    || !operation.equals(item.operation()) || item.journalImport()) fault.set(true);
            attempts.add(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            return Map.of();
        })) {
            long last = 0;
            try (var first = new AuditReconciliation(directory, key, timing, clock, satellite, host)) {
                assertEquals(AuditPersistenceResult.Status.UNCONFIRMED, first.capture(original, operation, false).status());
                for (int i = 0; i <= 3; i++) {
                    var next = attempts.poll(13, TimeUnit.SECONDS);
                    assertNotNull(next);
                    if (i > 0) assertTrue(next - last >= (1000L << (i - 1)));
                    System.out.println("Observed attempt=" + i + " elapsedMs=" + next);
                    last = next;
                }
                allowed.set(false);
                assertEquals(1, first.outstanding());
            }
            try (var second = new AuditReconciliation(directory, key, timing, clock, satellite, host)) {
                assertTrue(original.sameAssertion(second.outstanding(id).parcel()));
                assertTrue(suspended.await(49, TimeUnit.SECONDS));
                long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                assertTrue(elapsed - last >= 30000);
                var age = escalation.get(12, TimeUnit.SECONDS);
                assertTrue(age >= 60000 && age < 70000);
                assertTrue(attempts.isEmpty());
                System.out.println("PASS backoff survived reopen, suspended elapsedMs=" + elapsed + " originalAgeMs=" + age);
                allowed.set(true);
                var resumed = attempts.poll(9, TimeUnit.SECONDS);
                assertNotNull(resumed);
                assertFalse(fault.get());
                assertEquals(1, second.outstanding());
                assertTrue(original.sameAssertion(second.outstanding(id).parcel()));
                System.out.println("PASS exact recovery attempt elapsedMs=" + resumed + " unconfirmed obligation preserved");
            }
        }
    }
}
