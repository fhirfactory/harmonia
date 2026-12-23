/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.policy.SecurityContext;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import org.junit.jupiter.api.Test;
/** Verifies defensive construction and explicit authority distinctions in Calliope's Themis values. */
class ThemisSecurityModelTest {
    @Test
    void policyEnvelopeRequiresExplicitNonemptyMaskAlternatives() {
        assertThrows(IllegalArgumentException.class,
                () -> new SecurityContext(List.of(), List.of(TopicMask.all()),
                        TemporalBoundary.universal(), LocationBoundary.universal()));
        assertThrows(NullPointerException.class,
                () -> new SecurityContext(null, List.of(TopicMask.all()),
                        TemporalBoundary.universal(), LocationBoundary.universal()));
    }

    @Test
    void topicMaskMatchesTheConcreteTopicVersion() {
        Topic versionOne = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Concept:2=Observation");
        Topic versionTwo = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Concept:3=Observation");
        TopicMask exactVersion = TopicMask.fromCanonicalExpression("System:1=Harmonia.Concept:2=Observation", false);
        SecurityContext context = new SecurityContext(List.of(exactVersion), List.of(TopicMask.all()),
                TemporalBoundary.universal(), LocationBoundary.universal());

        assertTrue(context.matchesInformation(versionOne));
        assertFalse(context.matchesInformation(versionTwo));
        assertFalse(context.matchesInformation(null));
    }

    @Test
    void constrainedBoundariesAreRetainedButNeverAdvertisedAsR1R2Supported() {
        TemporalBoundary temporal = TemporalBoundary.constrained("uninterpreted-temporal-form");
        LocationBoundary location = LocationBoundary.constrained("uninterpreted-location-form");

        assertTrue(TemporalBoundary.universal().isSupportedForR1R2());
        assertTrue(LocationBoundary.universal().isSupportedForR1R2());
        assertFalse(temporal.isSupportedForR1R2());
        assertFalse(location.isSupportedForR1R2());
        assertThrows(IllegalArgumentException.class, () -> TemporalBoundary.constrained(" "));
        assertThrows(IllegalArgumentException.class, () -> LocationBoundary.constrained(null));
    }

    @Test
    void requestAndConcernCopyCallerCollections() {
        ArrayList<Topic> requirements = new ArrayList<>();
        requirements.add(Topic.fromCanonicalName("Security=Confidential"));
        AuthorisationRequestItem item = new AuthorisationRequestItem(
                Topic.fromCanonicalName("Resource=Patient"), requirements, null,
                Topic.fromCanonicalName("Function=ACCESS"), Instant.parse("2026-01-01T00:00:00Z"), "opaque-location");
        requirements.clear();
        AuthorisationRequest request = new AuthorisationRequest(UUID.randomUUID(), "test.context", List.of(item));

        assertEquals(1, item.dataSecurityRequirements().size());
        assertEquals(1, request.items().size());
        assertThrows(UnsupportedOperationException.class, () -> item.dataSecurityRequirements().clear());
        assertThrows(UnsupportedOperationException.class, () -> request.items().clear());
    }

    @Test
    void permitDecisionRequiresRevisionAndSelectedRole() {
        RepositoryRevision revision = new RepositoryRevision(3, "a".repeat(64));

        assertThrows(IllegalArgumentException.class, () -> new AuthorisationDecision(
                DecisionOutcome.PERMIT, ReasonCode.PERMITTED, null, "role", Instant.EPOCH));
        AuthorisationDecision decision = new AuthorisationDecision(
                DecisionOutcome.PERMIT, ReasonCode.PERMITTED, revision, "role", Instant.EPOCH);

        assertTrue(decision.permits());
        assertEquals(revision, decision.effectiveRevision().orElseThrow());
        assertEquals("role", decision.selectedRole().orElseThrow());
    }

    @Test
    void signedSnapshotCopiesContentAndSignatureOnBothSides() {
        byte[] content = {1, 2, 3};
        byte[] signature = {4, 5, 6};
        SignedSnapshot snapshot = new SignedSnapshot(new RepositoryRevision(1, "b".repeat(64)), "key-1",
                content, signature);
        content[0] = 9;
        signature[0] = 9;
        byte[] returnedContent = snapshot.canonicalContent();
        byte[] returnedSignature = snapshot.signature();
        returnedContent[1] = 9;
        returnedSignature[1] = 9;

        assertArrayEquals(new byte[]{1, 2, 3}, snapshot.canonicalContent());
        assertArrayEquals(new byte[]{4, 5, 6}, snapshot.signature());
    }
}