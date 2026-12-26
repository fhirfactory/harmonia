/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies generic heartbeat data, owner-supplied Topic preservation and detached secret-free snapshots. */
class HeartbeatTest {
    private static final Instant LAST_VALID = Instant.parse("2026-01-02T03:04:05Z");
    private static final Instant ISSUE = Instant.parse("2026-01-02T03:05:00Z");
    private static final Instant ASSESSMENT = Instant.parse("2026-01-02T03:05:01Z");

    @Test
    @DisplayName("CALLIOPE-HB-0001.01")
    void calliopeHB0001_01_componentAndActivityDataStartIndependentlyUnknown() {
        Topic componentTopic = topic("Component", "component-A");
        Topic activityTopic = topic("Activity", "process.MixedCase");
        Heartbeat component = new Heartbeat(componentTopic, Duration.ZERO, Duration.ofSeconds(8));
        Heartbeat activity = new Heartbeat(activityTopic, Duration.ofSeconds(2), Duration.ofSeconds(8));

        assertNotSame(component, activity);
        assertSame(componentTopic, component.getTopic());
        assertSame(activityTopic, activity.getTopic());
        assertEquals(HeartbeatStatusEnum.UNKNOWN, component.getStatus());
        assertEquals(HeartbeatStatusEnum.UNKNOWN, activity.getStatus());
        assertFalse(component.isAwaitingResponse());
        assertFalse(activity.isAwaitingResponse());
        assertNull(component.getLastHeartbeat());
        assertNull(component.getChallengeIssued());
        assertNull(component.getLastAssessment());
        assertEquals(Set.of("UNKNOWN", "VALID", "INVALID", "EXPIRED"),
                Arrays.stream(HeartbeatStatusEnum.values()).map(Enum::name).collect(Collectors.toSet()));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.03")
    void calliopeHB0001_03_snapshotIsDetachedImmutableAndExcludesPayloads() throws Exception {
        Topic topic = topic("Opaque", "Owner.MixedCase");
        Heartbeat heartbeat = new Heartbeat(topic, Duration.ofSeconds(2), Duration.ofSeconds(8));
        heartbeat.recordValidResponse("response-secret", LAST_VALID, ASSESSMENT);
        heartbeat.issueChallenge("challenge-secret", ISSUE);
        ProtectedResource<Heartbeat> owner = new ProtectedResource<>(heartbeat);

        HeartbeatSnapshot snapshot = owner.read(Heartbeat::snapshot);
        owner.update(value -> value.recordInvalidResponse("changed-response", Instant.parse("2026-01-02T03:06:00Z")));

        assertSame(topic, snapshot.topic());
        assertEquals(Duration.ofSeconds(2), snapshot.minWaitForNext());
        assertEquals(Duration.ofSeconds(8), snapshot.maxWaitForNext());
        assertEquals(LAST_VALID, snapshot.lastHeartbeat());
        assertEquals(ISSUE, snapshot.challengeIssued());
        assertEquals(ASSESSMENT, snapshot.lastAssessment());
        assertEquals(HeartbeatStatusEnum.VALID, snapshot.status());
        assertTrue(snapshot.awaitingResponse());
        assertEquals(Set.of("topic", "minWaitForNext", "maxWaitForNext", "lastHeartbeat", "challengeIssued",
                        "lastAssessment", "status", "awaitingResponse"),
                Arrays.stream(HeartbeatSnapshot.class.getRecordComponents())
                        .map(RecordComponent::getName).collect(Collectors.toSet()));
        assertFalse(snapshot.toString().contains("challenge-secret"));
        assertFalse(snapshot.toString().contains("response-secret"));
        assertFalse(heartbeat.toString().contains("challenge-secret"));
        assertFalse(heartbeat.toString().contains("response-secret"));
        assertEquals(HeartbeatStatusEnum.INVALID, heartbeat.getStatus());
        assertEquals(LAST_VALID, heartbeat.getLastHeartbeat());
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.04")
    void calliopeHB0001_04_reversedBoundsAreRejectedWithoutReplacingValidPair() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "bounds"), Duration.ofSeconds(8), Duration.ofSeconds(2)));
        Heartbeat heartbeat = new Heartbeat(topic("Opaque", "bounds"), Duration.ofSeconds(2), Duration.ofSeconds(8));

        assertThrows(IllegalArgumentException.class,
                () -> heartbeat.setWaitBounds(Duration.ofSeconds(8), Duration.ofSeconds(2)));
        assertThrows(IllegalArgumentException.class, () -> heartbeat.setMinWaitForNext(Duration.ofSeconds(9)));
        assertThrows(IllegalArgumentException.class, () -> heartbeat.setMaxWaitForNext(Duration.ofSeconds(1)));
        assertEquals(Duration.ofSeconds(2), heartbeat.getMinWaitForNext());
        assertEquals(Duration.ofSeconds(8), heartbeat.getMaxWaitForNext());
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.05")
    void calliopeHB0001_05_equalPositiveBoundsAreAccepted() {
        Heartbeat heartbeat = new Heartbeat(topic("Opaque", "equal"), Duration.ofSeconds(2), Duration.ofSeconds(2));
        assertEquals(Duration.ofSeconds(2), heartbeat.getMinWaitForNext());
        assertEquals(Duration.ofSeconds(2), heartbeat.getMaxWaitForNext());
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.06")
    void calliopeHB0001_06_nullMinimumIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(topic("Opaque", "null-min"), null, Duration.ofSeconds(2)));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.07")
    void calliopeHB0001_07_nullMaximumIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(topic("Opaque", "null-max"), Duration.ZERO, null));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.08")
    void calliopeHB0001_08_negativeMinimumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "negative-min"), Duration.ofNanos(-1), Duration.ofSeconds(2)));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.09")
    void calliopeHB0001_09_zeroBoundsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "zero-bounds"), Duration.ZERO, Duration.ZERO));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.10")
    void calliopeHB0001_10_negativeMaximumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "negative-max"), Duration.ZERO, Duration.ofNanos(-1)));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.11")
    void calliopeHB0001_11_missingTopicIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(null, Duration.ZERO, Duration.ofSeconds(1)));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.12")
    void calliopeHB0001_12_ownerSuppliedTopicShapesRemainOpaqueAndUnchanged() {
        Topic single = topic("Opaque", "not-a-uuid");
        Topic mixedPath = Topic.builder().addEntry("Owner", "Harmonia")
                .addEntry("Component", "Calliope.MixedCase").build();
        Heartbeat first = new Heartbeat(single, Duration.ZERO, Duration.ofSeconds(1));
        Heartbeat second = new Heartbeat(mixedPath, Duration.ZERO, Duration.ofSeconds(1));

        assertSame(single, first.getTopic());
        assertSame(mixedPath, second.getTopic());
        assertSame(single, first.snapshot().topic());
        assertSame(mixedPath, second.snapshot().topic());
        assertTrue(Arrays.stream(Heartbeat.class.getDeclaredFields())
                .noneMatch(field -> field.getName().toLowerCase().contains("uuid")));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.13")
    void calliopeHB0001_13_invalidAssessmentPreservesVerifiedTimeAndUpdatesAssessment() {
        Heartbeat heartbeat = validHeartbeat();
        Instant invalidAt = Instant.parse("2026-01-02T03:06:00Z");
        heartbeat.issueChallenge("next-challenge", ISSUE);
        assertEquals(HeartbeatStatusEnum.VALID, heartbeat.getStatus());
        assertTrue(heartbeat.isAwaitingResponse());

        heartbeat.recordInvalidResponse("bad-response", invalidAt);

        assertEquals(LAST_VALID, heartbeat.getLastHeartbeat());
        assertEquals(invalidAt, heartbeat.getLastAssessment());
        assertEquals(HeartbeatStatusEnum.INVALID, heartbeat.getStatus());
        assertFalse(heartbeat.isAwaitingResponse());
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.14")
    void calliopeHB0001_14_expiredAssessmentPreservesVerifiedTimeAndUpdatesAssessment() {
        Heartbeat heartbeat = validHeartbeat();
        Instant expiredAt = Instant.parse("2026-01-02T03:07:00Z");
        heartbeat.issueChallenge("expiring-challenge", ISSUE);
        assertTrue(heartbeat.isAwaitingResponse());

        heartbeat.recordExpiredAssessment(expiredAt);

        assertEquals(LAST_VALID, heartbeat.getLastHeartbeat());
        assertEquals(expiredAt, heartbeat.getLastAssessment());
        assertEquals(HeartbeatStatusEnum.EXPIRED, heartbeat.getStatus());
        assertFalse(heartbeat.isAwaitingResponse());
    }

    private static Heartbeat validHeartbeat() {
        Heartbeat heartbeat = new Heartbeat(topic("Opaque", "assessment"), Duration.ZERO, Duration.ofSeconds(8));
        heartbeat.recordValidResponse("verified-response", LAST_VALID, ASSESSMENT);
        return heartbeat;
    }

    private static Topic topic(String qualifier, String value) {
        return Topic.builder().addEntry(qualifier, value).build();
    }
}