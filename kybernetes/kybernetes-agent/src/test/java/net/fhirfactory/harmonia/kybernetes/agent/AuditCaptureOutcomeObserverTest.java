/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves capture-result reporting is payload-free and cannot rewrite the authoritative capture decision. */
class AuditCaptureOutcomeObserverTest {
    private static final Instant NOW = Instant.parse("2026-12-15T08:00:00Z");

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 observer reports only the boolean capture outcome")
    void reportsPayloadFreeCaptureOutcome() {
        AtomicReference<ServiceMemberObservation> observed = new AtomicReference<>();
        AuditCaptureOutcomeObserver observer = observer((identity, componentId, observation) -> {
            observed.set(observation);
            return true;
        });

        assertTrue(observer.capture(() -> true));

        assertTrue(observer.lastObservationAccepted());
        assertEquals("audit-capture", observed.get().serviceId());
        assertEquals(ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME, observed.get().evidenceType());
        assertTrue(observed.get().functional());
        assertEquals(ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH, observed.get().capabilityPath());
        assertEquals(7, observed.get().decisionEpoch());
        assertEquals(NOW, observed.get().observedAt());
        assertEquals(NOW.plusSeconds(10), observed.get().validUntil());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 failed capture remains failed and is reported as nonfunctional")
    void reportsFailedCaptureWithoutChangingItsResult() {
        AtomicReference<ServiceMemberObservation> observed = new AtomicReference<>();
        AuditCaptureOutcomeObserver observer = observer((identity, componentId, observation) -> {
            observed.set(observation);
            return false;
        });

        assertFalse(observer.capture(() -> false));

        assertFalse(observer.lastObservationAccepted());
        assertFalse(observed.get().functional());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 observation failure preserves capture exceptions")
    void reportingFailureDoesNotReplaceCaptureFailure() {
        AtomicReference<ServiceMemberObservation> observed = new AtomicReference<>();
        AuditCaptureOutcomeObserver observer = observer((identity, componentId, observation) -> {
            observed.set(observation);
            throw new IllegalStateException("report unavailable");
        });

        assertThrows(IllegalArgumentException.class,
                () -> observer.capture(() -> { throw new IllegalArgumentException("capture unavailable"); }));

        assertFalse(observer.lastObservationAccepted());
        assertFalse(observed.get().functional());
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 capture result is not relabelled across a control decision change")
    void decisionEpochChangeDuringCaptureSuppressesRecoveryEvidence() {
        AtomicInteger epochReads = new AtomicInteger();
        AtomicReference<ServiceMemberObservation> observed = new AtomicReference<>();
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=themis-central-a"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 3);
        AuditCaptureOutcomeObserver observer = new AuditCaptureOutcomeObserver(identity, "themis-central-a",
                "Harmonia", "themis-central-a", Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(10),
                () -> epochReads.incrementAndGet() == 1 ? 7 : 8,
                (reportedIdentity, componentId, observation) -> {
                    observed.set(observation);
                    return true;
                });

        assertTrue(observer.capture(() -> true));

        assertFalse(observer.lastObservationAccepted());
        org.junit.jupiter.api.Assertions.assertNull(observed.get(),
                "an outcome spanning control epochs is not valid recovery evidence");
    }

    private static AuditCaptureOutcomeObserver observer(AuditCaptureOutcomeObserver.ObservationReporter reporter) {
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=themis-central-a"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174211")), 3);
        return new AuditCaptureOutcomeObserver(identity, "themis-central-a", "Harmonia", "themis-central-a",
                Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(10), () -> 7, reporter);
    }
}