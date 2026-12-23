/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.kleio.core.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Verify resource refusal independently of database provider and network timing. */
class AuditResourceBoundaryTest {
    /** Preparation consumes the original caller deadline even when the queue is empty. */
    @Test @Timeout(5)
    void expiredPreparation() {
        var limits = AuditTiming.supplied().dispatch();
        var source = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
        var sent = new CountDownLatch(1);
        try (var satellite = new AuditSatellite(limits, (batch, remaining) -> {
            sent.countDown();
            return Map.of();
        })) {
            var reply = satellite.submitFrom(source, null, AuditPriority.HIGH, false,
                    System.nanoTime() - limits.prepare().toNanos());
            assertEquals(AuditPersistenceResult.Status.UNCONFIRMED, reply.status());
            assertEquals(1, sent.getCount());
            satellite.submitFrom(source, null, AuditPriority.HIGH, false, System.nanoTime());
            assertEquals(0, sent.getCount());
        }
    }

    /** A locally unqueueable message still reaches an available direct slot, without implicit confirmation. */
    @Test @Timeout(10)
    void directHandoff() throws Exception {
        var limits = AuditTiming.supplied().dispatch();
        var tiny = new AuditSatellite.Limits(1, 1, limits.flush(), limits.deadline(), limits.shutdownGrace(),
                limits.lowDelay(), limits.idlePoll(), 1);
        var source = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
        var seen = new CountDownLatch(1);
        try (var satellite = new AuditSatellite(tiny, (batch, remaining) -> {
            if (source.sameAssertion(batch.getFirst().parcel())) seen.countDown();
            return Map.of();
        })) {
            var result = satellite.submit(source, null, AuditPriority.MANDATORY);
            assertEquals(0, seen.getCount());
            assertEquals(AuditPersistenceResult.Status.UNCONFIRMED, result.status());
        }
    }

    /** Timeouts interrupt the read worker and cannot be reported as missing evidence. */
    @Test @Timeout(5)
    void interruptedHistory() throws Exception {
        try (var xml = AuditTiming.class.getResourceAsStream("/kleio-timing.xml")) {
            String profile = new String(xml.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("lookup\" unit=\"ms\" value=\"3000", "lookup\" unit=\"ms\" value=\"100")
                    .replace("accessHistory\" unit=\"ms\" value=\"2000", "accessHistory\" unit=\"ms\" value=\"100");
            var budget = new ReadBudget(AuditTiming.read(new ByteArrayInputStream(profile.getBytes(StandardCharsets.UTF_8))));
            var interrupted = new CountDownLatch(1);
            assertThrows(AuditStoreException.class, () -> budget.history(() -> {
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException timeout) {
                    interrupted.countDown();
                    Thread.currentThread().interrupt();
                }
                return null;
            }));
            assertTrue(interrupted.await(1, TimeUnit.SECONDS));
            assertEquals("current", budget.history(() -> "current"));
            var completed = new CountDownLatch(1);
            assertThrows(AuditStoreException.class, () -> budget.record(end -> {
                try {
                    Thread.sleep(300);
                    completed.countDown();
                    return true;
                } catch (InterruptedException unexpected) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }));
            assertTrue(completed.await(1, TimeUnit.SECONDS));
            assertTrue(budget.record(end -> end - System.nanoTime() > 0));
        }
    }
}
