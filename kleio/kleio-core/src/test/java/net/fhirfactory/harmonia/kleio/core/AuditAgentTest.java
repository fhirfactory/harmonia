/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import static net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome.Status.*;
import static net.fhirfactory.harmonia.kleio.core.AuditGranularity.*;
import static net.fhirfactory.harmonia.kleio.core.AuditPriority.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.*;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.QualityGrade;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.Test;

/** Controlled unit checks only. No host grants, protected transport or live receipt are asserted here. */
class AuditAgentTest implements AuditAgent.Host, AuditAgent.Satellite {
    private static final Topic C = Topic.builder().addEntry("System", "Synthetic", "1")
            .addEntry("Concept", "Configuration", "2").build();
    private static final SoftwareComponentInstanceReference A =
            new SoftwareComponentInstanceReference("Alpha", C, new UUID(1, 2));
    private static final SoftwareComponentInstanceReference B =
            new SoftwareComponentInstanceReference("alpha", C, new UUID(1, 2));
    private static final ContainerMetadata BOX = ContainerMetadata.of(C, C, "text/plain");
    private static final ContentMetadata TEXT = ContentMetadata.of(C, C, "text/plain", ContentDetail.empty());
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T12:00:00.123456789Z"), ZoneOffset.UTC);
    private static final List<Topic> BOTH = List.of(AuditParcel.auditCompartmentTopic(),
            AuditParcel.assuranceCompartmentTopic());
    private final List<AuditPriority> calls = new ArrayList<>();
    private AuditAgent.Obligation obligation = AuditAgent.Obligation.OPTIONAL;
    private AuditLevelAssignment threshold = AuditLevelAssignment.NORMAL;
    private AuditPriority defaultPriority = MEDIUM;
    private AuditParcel last;
    private InformationUnit original;
    private boolean loseReply;
    private boolean wrongReply;

    /** Exercise instance-specific configuration lookup and snapshot semantics. */
    public AuditAgent.Configuration configuration(SoftwareComponentInstanceReference component) {
        return component.equals(A) ? new AuditAgent.Configuration(defaultPriority, threshold)
                : new AuditAgent.Configuration(LOW, AuditLevelAssignment.COARSE);
    }

    /** Controlled classification C is independent of the supplied value. */
    public AuditAgent.Decision decide(SoftwareComponentInstanceReference component, InformationUnit unit,
                                      InformationRepresentation source, Topic supplied, AuditPriority priority) {
        return new AuditAgent.Decision(obligation, C, true, BOTH);
    }

    /** Retain the original submission independently of the reply used to drive Agent branches. */
    public AuditPersistenceResult submit(AuditParcel parcel, InformationUnit unit, AuditPriority priority) {
        calls.add(priority);
        original = unit;
        last = parcel;
        if (loseReply) {
            throw new IllegalStateException();
        }
        if (wrongReply) {
            return AuditPersistenceResult.rejected(UUID.randomUUID(),
                    AuditPersistenceResult.FailureCode.CONFLICTING_ASSERTION);
        }
        return AuditPersistenceResult.committed(parcel.established(CLOCK.instant(), B));
    }

    @Test
    void allOverloadsKeepSourceAndPerInvocationPriority() {
        var a = new AuditAgent(A, this, this, CLOCK);
        var b = new AuditAgent(B, this, this, CLOCK);
        var unit = InformationUnit.builder().id(UUID.randomUUID()).description("").informationConcept(C)
                .quality(InformationQuality.of("synthetic", QualityGrade.INFORMATIONAL, Map.of()))
                .metadata(InformationMetadata.initial(C))
                .representation(InformationRepresentation.of(BOX, TEXT, Content.inlineText("Aé\n"))).build();
        assertEquals(CONFIRMED, a.auditContent(A, unit, COARSE, HIGH).status());
        assertSame(unit, original);
        assertEquals(CONFIRMED, b.auditContent(B, unit, COARSE).status());
        assertEquals(CONFIRMED, a.auditContent(A, BOX, TEXT, "Aé\n", COARSE, LOW).status());
        assertEquals(CONFIRMED, a.auditContent(A, BOX, TEXT, "Aé\n", COARSE).status());
        assertEquals(CONFIRMED, b.auditContent(B, BOX, TEXT, "Aé\n", C, COARSE, HIGH).status());
        var previous = last;
        assertEquals(CONFIRMED, b.auditContent(B, BOX, TEXT, "Aé\n", C, COARSE).status());
        assertNotEquals(previous.getIdentifier(), last.getIdentifier());
        assertEquals(List.of(HIGH, LOW, LOW, MEDIUM, HIGH, LOW), calls);
        assertEquals(CLOCK.instant(), last.getTimeCaptured());
        assertEquals(B, last.getOrigin());
        assertEquals(C, last.getClassification().orElseThrow());
        assertArrayEquals(new byte[]{65, -61, -87, 10}, last.getInformation().getContent().getData().orElseThrow());
        assertEquals(2, last.getSecurityMetadata().getRequirements().size());
    }

    @Test
    void thresholdMatrixAndMandatoryPrecedence() {
        for (var level : AuditLevelAssignment.values()) {
            threshold = level;
            var agent = new AuditAgent(A, this, this, CLOCK);
            for (var request : AuditGranularity.values()) {
                var expected = request.ordinal() < level.ordinal() ? FILTERED : CONFIRMED;
                assertEquals(expected, agent.auditContent(A, BOX, TEXT, "sample", request, HIGH).status());
            }
        }
        assertEquals(15, calls.size());
        defaultPriority = MANDATORY;
        var agent = new AuditAgent(A, this, this, CLOCK);
        assertEquals(FILTERED, agent.auditContent(A, BOX, TEXT, "sample", VERY_FINE, LOW).status());
        assertEquals(CONFIRMED, agent.auditContent(A, BOX, TEXT, "sample", VERY_FINE).status());
        obligation = AuditAgent.Obligation.MANDATORY;
        assertEquals(CONFIRMED, agent.auditContent(A, BOX, TEXT, "sample", VERY_FINE, LOW).status());
        assertEquals(List.of(MANDATORY, MANDATORY), calls.subList(15, calls.size()));
    }

    @Test
    void denialAndUncertaintyCannotBecomeFilteringOrConfirmation() {
        var agent = new AuditAgent(A, this, this, CLOCK);
        assertEquals(DENIED, agent.auditContent(B, BOX, TEXT, "x", NORMAL).status());
        assertEquals(FAILED, agent.auditContent(A, BOX, TEXT, "x", NORMAL, null).status());
        assertEquals(FAILED, agent.auditContent(A, BOX, TEXT, "x", (AuditGranularity) null, HIGH).status());
        assertEquals(FAILED, agent.auditContent(A, BOX, TEXT, "\ud800", NORMAL).status());
        assertEquals(FAILED, agent.auditContent(A, BOX, TEXT, "x", BOTH.getFirst(), NORMAL).status());
        obligation = AuditAgent.Obligation.DENIED;
        assertEquals(DENIED, agent.auditContent(A, BOX, TEXT, "x", VERY_FINE).status());
        obligation = AuditAgent.Obligation.UNKNOWN;
        assertEquals(INDETERMINATE, agent.auditContent(A, BOX, TEXT, "x", VERY_FINE).status());
        assertTrue(calls.isEmpty());
        obligation = AuditAgent.Obligation.MANDATORY;
        loseReply = true;
        var result = agent.auditContent(A, BOX, TEXT, "x", NORMAL);
        assertEquals(INDETERMINATE, result.status());
        assertEquals(last.getIdentifier(), result.occurrence());
        loseReply = false;
        wrongReply = true;
        assertEquals(INDETERMINATE, agent.auditContent(A, BOX, TEXT, "x", NORMAL).status());
    }

    @Test
    void rawDuplicatesCannotDisappearIntoSharedSetSemantics() {
        for (var list : List.of(List.of(BOTH.getFirst(), BOTH.getFirst()), List.of(BOTH.getLast()),
                List.of(BOTH.getFirst(), C), List.of(BOTH.getFirst(), BOTH.getLast(), BOTH.getLast()))) {
            assertThrows(IllegalArgumentException.class, () -> AuditMembership.checked(list));
        }
    }

    /** The host resolves only the authorised revision. An unavailable owner must never trigger URI fetching. */
    private byte[] history;

    /** Supply the fixture’s controlled historical view without dereferencing a caller locator. */
    @Override
    public java.util.Optional<byte[]> historicalBytes(InformationUnit unit) {
        return java.util.Optional.ofNullable(history);
    }

    @Test
    void referenceRequiresExactBytesAndKeepsOriginalLocator() {
        var agent = new AuditAgent(A, this, this, CLOCK);
        var carrier = Content.reference(java.net.URI.create("urn:example:history"));
        var unit = InformationUnit.builder().id(UUID.randomUUID()).description("").informationConcept(C)
                .quality(InformationQuality.of("synthetic", QualityGrade.INFORMATIONAL, Map.of()))
                .metadata(InformationMetadata.initial(C))
                .representation(InformationRepresentation.of(BOX, TEXT, carrier)).build();
        assertEquals(INDETERMINATE, agent.auditContent(A, unit, COARSE).status());
        assertTrue(calls.isEmpty());
        history = new byte[]{0, -1, -128, 65};
        assertEquals(CONFIRMED, agent.auditContent(A, unit, COARSE).status());
        assertEquals(carrier, last.getInformation().getContent());
        assertTrue(last.getInformation().getAuditChecksum()
                .endsWith("3507b01e644277ad3cd10dadd6e33cb801151e62e3cb899a67409ef701d6079c"));
    }

    @Test
    @org.junit.jupiter.api.Timeout(8)
    void shutdownSettlesBlockedDeliveryWithoutBlockingMandatoryLane() throws Exception {
        var started = new java.util.concurrent.CountDownLatch(1);
        var blocked = new java.util.concurrent.CountDownLatch(1);
        var limits = new AuditSatellite.Limits(1, 1, java.time.Duration.ZERO,
                java.time.Duration.ofSeconds(3), java.time.Duration.ZERO);
        try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor();
             var satellite = new AuditSatellite(limits, (batch, remaining) -> {
                 var item = batch.getFirst();
                 if (item.priority() == LOW) {
                     started.countDown();
                     blocked.await(4, java.util.concurrent.TimeUnit.SECONDS);
                 }
                 var parcel = item.parcel();
                 return Map.of(parcel.getIdentifier(),
                         AuditPersistenceResult.committed(parcel.established(CLOCK.instant(), B)));
             })) {
            var agent = new AuditAgent(A, this, satellite, CLOCK);
            var first = pool.submit(() -> agent.auditContent(A, BOX, TEXT, "slow", COARSE, LOW));
            assertTrue(started.await(1, java.util.concurrent.TimeUnit.SECONDS));
            assertEquals(CONFIRMED, agent.auditContent(A, BOX, TEXT, "urgent", COARSE, MANDATORY).status());
            var queue = new java.util.concurrent.ExecutorCompletionService<AuditCaptureOutcome>(pool);
            queue.submit(() -> agent.auditContent(A, BOX, TEXT, "queued", COARSE, LOW));
            queue.submit(() -> agent.auditContent(A, BOX, TEXT, "overflow", COARSE, LOW));
            assertEquals(FAILED, queue.poll(1, java.util.concurrent.TimeUnit.SECONDS).get().status());
            satellite.close();
            assertEquals(INDETERMINATE, queue.poll(1, java.util.concurrent.TimeUnit.SECONDS).get().status());
            assertEquals(INDETERMINATE, first.get().status());
            assertEquals(FAILED, agent.auditContent(A, BOX, TEXT, "closed", COARSE, HIGH).status());
        }
    }

    @Test
    @org.junit.jupiter.api.Timeout(6)
    void missingBatchMemberDoesNotInvalidateSibling() throws Exception {
        var limits = new AuditSatellite.Limits(2, 2, java.time.Duration.ofMillis(500),
                java.time.Duration.ofSeconds(2), java.time.Duration.ZERO);
        try (var pool = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor();
             var satellite = new AuditSatellite(limits, (batch, remaining) -> {
                 if (batch.size() != 2) {
                     return Map.of();
                 }
                 var parcel = batch.getFirst().parcel();
                 return Map.of(parcel.getIdentifier(),
                         AuditPersistenceResult.committed(parcel.established(CLOCK.instant(), B)));
             })) {
            var agent = new AuditAgent(A, this, satellite, CLOCK);
            var first = pool.submit(() -> agent.auditContent(A, BOX, TEXT, "one", COARSE, LOW));
            var second = agent.auditContent(A, BOX, TEXT, "two", COARSE, LOW);
            assertEquals(java.util.Set.of(CONFIRMED, INDETERMINATE),
                    java.util.Set.of(first.get().status(), second.status()));
        }
    }

    @Test
    void deliveryInstructionsNeverEnterTheAssertionOrItsEncoding() {
        var agent = new AuditAgent(A, this, this, CLOCK);
        var codec = new AuditParcelCodec(8192);
        assertEquals(CONFIRMED, agent.auditContent(A, BOX, TEXT, "sample", COARSE, LOW).status());
        var one = last;
        threshold = AuditLevelAssignment.VERY_FINE;
        assertEquals(CONFIRMED, new AuditAgent(A, this, this, CLOCK)
                .auditContent(A, BOX, TEXT, "sample", VERY_FINE, HIGH).status());
        var normalised = AuditParcel.captured(one.getIdentifier(), last.getTimeCaptured(), last.getOrigin(),
                last.getRouting(), last.getClassification().orElseThrow(), last.getSecurityMetadata(), last.getInformation());
        assertEquals(one, normalised);
        assertArrayEquals(codec.encode(one), codec.encode(normalised));
        for (var field : AuditParcel.class.getDeclaredFields()) {
            assertFalse(java.util.Set.of(AuditGranularity.class, AuditPriority.class, AuditLevelAssignment.class)
                    .contains(field.getType()));
        }
    }
}
