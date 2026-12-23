/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.model.core.information.entity.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

/** Verify real file recovery independently of transport confirmation and database availability. */
class AuditCustodyTest {
    /** Suspension preserves original age. A new owner can retry exact protected facts only. */
    @Test @Timeout(20)
    void restartAndCorruption(@TempDir Path directory) throws Exception {
        var key = KeyGenerator.getInstance("AES").generateKey();
        var original = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
        var op = new AuditOperation(UUID.randomUUID(), "audit", "protected-reference", null, null,
                null, null, null, null);
        var enabled = new AtomicBoolean();
        var escalation = new CountDownLatch(1);
        var delivered = new CompletableFuture<AuditSatellite.Submission>();
        var control = new AuditReconciliation.Host() {
            /** Use fixed independent facts. */
            public AuditOperation operation(AuditParcel p, InformationUnit unit) { return op; }
            /** Simulate participation withheld through restart. */
            public boolean permitted(AuditSatellite.Submission s) { return enabled.get(); }
            /** Observe age even during an outage. */
            public void escalate(UUID id, long age) {
                if (id.equals(original.getIdentifier()) && age >= 60000) escalation.countDown();
            }
            /** Any silent recovery failure invalidates this witness. */
            public void fault() { fail("Unexpected custody fault"); }
        };
        var timing = AuditTiming.supplied();
        var clock = Clock.systemUTC();
        try (var satellite = new AuditSatellite(timing.dispatch(), (batch, duration) -> {
            delivered.complete(batch.getFirst());
            return Map.of();
        })) {
            try (var recovery = new AuditReconciliation(directory, key, timing, clock, satellite, control)) {
                recovery.submitFrom(original, null, AuditPriority.LOW, true,
                        System.nanoTime() - timing.duration("agent.submission").toNanos());
                assertEquals(1, recovery.outstanding());
                assertThrows(java.nio.channels.OverlappingFileLockException.class,
                        () -> new AuditReconciliation(directory, key, timing, clock, satellite, control));
                assertFalse(delivered.isDone());
            }
            var file = directory.resolve(original.getIdentifier() + ".pending");
            assertFalse(new String(Files.readAllBytes(file), java.nio.charset.StandardCharsets.ISO_8859_1)
                    .contains(op.assignmentReference()));
            var later = Clock.offset(clock, Duration.ofMinutes(2));
            try (var recovery = new AuditReconciliation(directory, key, timing, later, satellite, control)) {
                assertTrue(escalation.await(3, TimeUnit.SECONDS));
                assertFalse(delivered.isDone());
                enabled.set(true);
                var attempt = delivered.get(9, TimeUnit.SECONDS);
                assertTrue(original.sameAssertion(attempt.parcel()));
                assertEquals(op, attempt.operation());
                assertFalse(attempt.journalImport());
                assertEquals(1, recovery.outstanding());
            }
            Files.write(file, new byte[]{1}, StandardOpenOption.APPEND);
            assertThrows(IOException.class, () -> new AuditReconciliation(directory, key, timing, later, satellite, control));
            assertTrue(Files.exists(file));
        }
    }
}
