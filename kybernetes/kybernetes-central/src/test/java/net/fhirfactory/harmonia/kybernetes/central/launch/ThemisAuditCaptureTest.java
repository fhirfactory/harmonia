/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.central.journal.*;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** Reject an unsigned local result with actual protected journal, adapter and mandatory dispatch. */
class ThemisAuditCaptureTest {
    /** Even a locally accepted assignment cannot change the repository operation or committed revision. */
    @Test
    @Timeout(10)
    void releaseRequiresExactCommittedOperationAndRevision() {
        var type = Topic.builder().addEntry("Component", "Central", "1").build();
        var origin = new SoftwareComponentInstanceReference("Synthetic", type, UUID.randomUUID());
        var id = UUID.randomUUID();
        var release = new Occurrence(UUID.randomUUID(), Instant.EPOCH, "actor", id + ":2",
                "POLICY_REPOSITORY_LOAD_COMMITTED");
        var assigned = new AtomicReference<AuditOperation>();
        var host = new ThemisAuditCapture.Host() {
            /** Constrain the test to its own protected source or reject unexpected journal use. */
            public SourceJournal authorisedJournal(UUID occurrence) { throw new AssertionError(); }

            /** Supply the controlled assignment independently of the bytes submitted on the wire. */
            public ThemisAuditCapture.Assignment authorise(Occurrence source, boolean importing) {
                return new ThemisAuditCapture.Assignment(assigned.get(), origin, Instant.EPOCH,
                        ContainerMetadata.of(type, type, "application/json"),
                        ContentMetadata.of(type, type, "application/json", ContentDetail.empty()), null,
                        List.of(AuditParcel.auditCompartmentTopic()));
            }
        };
        var sent = new java.util.concurrent.atomic.AtomicInteger();
        var limits = new AuditSatellite.Limits(2, 1, Duration.ZERO, Duration.ofSeconds(2), Duration.ZERO);
        try (var satellite = new AuditSatellite(limits, (batch, remaining) -> {
            sent.incrementAndGet();
            return Map.of();
        })) {
            var adapter = new ThemisAuditCapture(host, satellite);
            for (var operation : List.of(UUID.randomUUID(), id)) {
                for (long revision : List.of(3L, 2L)) {
                    assigned.set(new AuditOperation(operation, "release", "assignment", null, revision,
                            "actor", Instant.EPOCH, release.outcomeCode(), null));
                    assertFalse(adapter.captureConfirmed(release));
                    assertEquals(operation.equals(id) && revision == 2 ? 1 : 0, sent.get());
                }
            }
        }
    }

    @Test
    @Timeout(10)
    void importReusesExactLiveAssertionAndCannotCreditUnattributedFacts(@TempDir Path directory) throws Exception {
        var type = Topic.builder().addEntry("Component", "Central", "1").build();
        var origin = new SoftwareComponentInstanceReference("Synthetic", type, UUID.randomUUID());
        var writer = new SoftwareComponentInstanceReference("Synthetic", type, UUID.randomUUID());
        var captured = Instant.parse("2026-01-02T01:02:03Z");
        var custody = new FileOccurrenceJournal(directory.resolve("protected/source"), new byte[32],
                new CanonicalJsonCodec());
        var journal = new SourceJournal(custody, origin, Clock.fixed(captured, ZoneOffset.UTC));
        var legacy = new Occurrence(UUID.randomUUID(), Instant.EPOCH, "actor", "old", "recorded");
        custody.append(legacy);
        var event = journal.appendForCapture(new Occurrence(UUID.randomUUID(), Instant.EPOCH,
                "actor", "context", "recorded"));
        var operation = new AuditOperation(UUID.randomUUID(), "synthetic", "assignment", null,
                1L, "actor", Instant.EPOCH, "recorded", null);
        var host = new ThemisAuditCapture.Host() {
            /** Constrain the test to its own protected source or reject unexpected journal use. */
            public SourceJournal authorisedJournal(UUID id) { return journal; }

            /** Supply the controlled assignment independently of the bytes submitted on the wire. */
            public ThemisAuditCapture.Assignment authorise(Occurrence source, boolean importing) {
                return new ThemisAuditCapture.Assignment(operation, origin, captured,
                        ContainerMetadata.of(type, type, "application/json"),
                        ContentMetadata.of(type, type, "application/json", ContentDetail.empty()), null,
                        List.of(AuditParcel.auditCompartmentTopic()));
            }
        };
        var purposes = new java.util.concurrent.ConcurrentLinkedQueue<Boolean>();
        var accepted = new AtomicReference<AuditParcel>();
        var limits = new AuditSatellite.Limits(2, 1, Duration.ZERO, Duration.ofSeconds(2), Duration.ZERO);
        try (var satellite = new AuditSatellite(limits, (batch, remaining) -> {
            var submission = batch.getFirst();
            if (submission.priority() != AuditPriority.MANDATORY || !operation.equals(submission.operation())) {
                return Map.of();
            }
            purposes.add(submission.journalImport());
            var parcel = submission.parcel();
            var prior = accepted.compareAndExchange(null, parcel);
            if (prior != null && !prior.equals(parcel)) {
                return Map.of();
            }
            return Map.of(parcel.getIdentifier(), AuditPersistenceResult.committed(parcel.established(captured, writer)));
        })) {
            var adapter = new ThemisAuditCapture(host, satellite);
            assertEquals(AuditCaptureOutcome.Status.INDETERMINATE, adapter.importOccurrence(legacy.occurrenceId()).status());
            assertNull(accepted.get());
            assertFalse(adapter.captureConfirmed(event), "A local parcel cannot stand in for a signed receipt");
            assertEquals(event.occurrenceId(), accepted.get().getIdentifier());
            assertEquals(captured, accepted.get().getTimeCaptured());
            assertEquals(AuditCaptureOutcome.Status.INDETERMINATE, adapter.importOccurrence(event.occurrenceId()).status());
            assertEquals(List.of(false, true), List.copyOf(purposes));
            assertFalse(adapter.captureConfirmed(new Occurrence(event.occurrenceId(), Instant.EPOCH,
                    "actor", "changed", "recorded")));
            var permitted = new java.util.concurrent.atomic.AtomicBoolean();
            var deployment = new ThemisAuditCapture.Deployment() {
                /** Keep the synthetic component identity stable across the custody check. */
                public SoftwareComponentInstanceReference authenticatedOrigin(String node) { return origin; }
                /** Gate the exact journal ID separately from ordinary submission. */
                public boolean mayReadForImport(UUID id) { return permitted.get() && event.occurrenceId().equals(id); }
                /** Supply the controlled assignment independently of the bytes submitted on the wire. */
                public ThemisAuditCapture.Assignment authorise(Occurrence source, boolean importing) {
                    return host.authorise(source, importing);
                }
            };
            var bindings = ThemisAuditCapture.bindings(deployment, satellite, () -> false, (signal, reason) -> fail());
            var bound = bindings.capture().apply(journal);
            int before = purposes.size();
            assertFalse(bound.importConfirmed(event));
            permitted.set(true);
            assertFalse(bound.importConfirmed(new Occurrence(event.occurrenceId(), event.originalTime(),
                    event.actorIdentity(), "different", event.outcomeCode(), origin, captured)));
            assertEquals(before, purposes.size(), "Denied or mismatched replay must not leave custody");
            assertFalse(bound.importConfirmed(event), "Local commit alone cannot release a revision");
            assertEquals(before + 1, purposes.size());
            assertTrue(List.copyOf(purposes).getLast());
            satellite.close();
            assertFalse(adapter.captureConfirmed(event));
            assertEquals(List.of(legacy, event), journal.replay());
        }
    }
}
