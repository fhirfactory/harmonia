/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.FailureCode;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.Status;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Supplemental public-result constructor regressions for committed and non-committed outcomes. */
class AuditPersistenceResultTest {
    @Test
    @DisplayName("KLEIO-CONTEXT-0001.03 rejects COMMITTED without persisted time in public factory and constructor")
    void committedResultRequiresPersistenceFacts() {
        AuditParcel captured = parcel();
        AuditParcel established = captured.established(Instant.parse("2026-12-19T02:00:02Z"), component());

        AuditPersistenceResult result = AuditPersistenceResult.committed(established);

        assertEquals(Status.COMMITTED, result.status());
        assertEquals(established, result.persistedParcel().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> AuditPersistenceResult.committed(captured));
        assertThrows(IllegalArgumentException.class, () -> new AuditPersistenceResult(captured.getIdentifier(),
                Status.COMMITTED, java.util.Optional.of(captured), java.util.Optional.empty()));
    }

    @Test
    @DisplayName("Non-committed outcomes keep conflict and uncertainty distinct from success")
    void nonCommittedOutcomesCannotCarryAParcel() {
        UUID identifier = UUID.randomUUID();

        AuditPersistenceResult unresolved = AuditPersistenceResult.unresolved(identifier,
                FailureCode.COMMIT_OUTCOME_UNCERTAIN);
        AuditPersistenceResult rejected = AuditPersistenceResult.rejected(identifier,
                FailureCode.CONFLICTING_ASSERTION);

        assertEquals(Status.UNCONFIRMED, unresolved.status());
        assertEquals(Status.DEFINITIVE_FAILURE, rejected.status());
        assertEquals(FailureCode.COMMIT_OUTCOME_UNCERTAIN, unresolved.failureCode().orElseThrow());
        assertEquals(FailureCode.CONFLICTING_ASSERTION, rejected.failureCode().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> new AuditPersistenceResult(identifier, Status.COMMITTED,
                java.util.Optional.empty(), java.util.Optional.empty()));
    }

    private static AuditParcel parcel() {
        byte[] bytes = {1, 2, 3};
        Topic contentTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Content", "Raw").build();
        Topic containerTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Container", "Raw").build();
        ContentMetadata contentMetadata = ContentMetadata.of(contentTopic, contentTopic,
                "application/octet-stream", ContentDetail.empty());
        ContainerMetadata container = ContainerMetadata.of(containerTopic, containerTopic,
                "application/octet-stream");
        AuditParcelContent information = AuditParcelContent.of(container, contentMetadata, Content.inline(bytes),
                AuditParcelContent.checksum(bytes));
        Topic classification = Topic.builder().addEntry("Domain", "Test")
                .addEntry("Classification", "Capture", "1").build();
        return AuditParcel.captured(UUID.fromString("8a4487cb-8aa4-402c-8610-55c30160c333"),
                Instant.parse("2026-12-19T02:00:00Z"), component(), Map.of(), classification,
                SecurityMetadata.of(java.util.List.of(AuditParcel.auditCompartmentTopic())), information);
    }

    private static SoftwareComponentInstanceReference component() {
        Topic concept = Topic.builder().addEntry("System", "Harmonia").addEntry("Component", "kleio-test").build();
        return new SoftwareComponentInstanceReference("Harmonia", concept,
                UUID.fromString("ef27611c-8a3c-4e16-a111-28582b267e77"));
    }
}