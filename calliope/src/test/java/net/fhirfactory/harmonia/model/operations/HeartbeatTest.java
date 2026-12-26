/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    private static final Duration WINDOW = Duration.ofSeconds(30);
    private static final Topic TOPIC = topic("Opaque", "component-A");

    private static ProtectedResource<Heartbeat> owner(Topic topic) {
        return new ProtectedResource<>(new Heartbeat(topic, Duration.ZERO, Duration.ofSeconds(8), WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.01")
    void initialReferenceDoesNotImplyAssessment() throws Exception {
        Instant before = Instant.now();
        var component = owner(TOPIC);
        var activity = owner(topic("Activity", "process.MixedCase"));
        var initial = component.read(Heartbeat::snapshot);
        assertFalse(initial.lastAssessment().isBefore(before));
        assertFalse(initial.lastAssessment().isAfter(Instant.now()));
        assertEquals(HeartbeatStatusEnum.UNKNOWN, initial.status());
        assertFalse(initial.awaitingResponse());
        assertNull(initial.lastHeartbeat());
        assertNull(initial.challengeIssued());
        assertEquals(WINDOW, initial.maxChallengeResponseWait());
        component.update(h -> h.issueChallenge("late", initial.lastAssessment().plusSeconds(9)));
        assertEquals(HeartbeatStatusEnum.UNKNOWN, component.read(Heartbeat::getStatus));
        assertFalse(activity.read(Heartbeat::isAwaitingResponse));
        assertEquals(Set.of("UNKNOWN", "VALID", "INVALID", "EXPIRED"),
                Arrays.stream(HeartbeatStatusEnum.values()).map(Enum::name).collect(Collectors.toSet()));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.03")
    void snapshotsAndDiagnosticsExcludeOldAndNewPayloads() throws Exception {
        var owner = validHeartbeat();
        var snapshot = owner.read(Heartbeat::snapshot);
        String before = owner.read(Heartbeat::toString);
        owner.update(h -> {
            h.issueChallenge("new-challenge", snapshot.lastAssessment());
            h.recordInvalidResponse("new-response", snapshot.lastAssessment().plusSeconds(1));
            h.setMaxChallengeResponseWait(Duration.ofNanos(1));
        });
        assertSame(TOPIC, snapshot.topic());
        assertEquals(WINDOW, snapshot.maxChallengeResponseWait());
        assertEquals(HeartbeatStatusEnum.VALID, snapshot.status());
        assertEquals(HeartbeatStatusEnum.INVALID, owner.read(Heartbeat::getStatus));
        assertEquals(Set.of("topic", "minWaitForNext", "maxWaitForNext", "maxChallengeResponseWait",
                        "lastHeartbeat", "challengeIssued", "lastAssessment", "status", "awaitingResponse"),
                Arrays.stream(HeartbeatSnapshot.class.getRecordComponents())
                        .map(RecordComponent::getName).collect(Collectors.toSet()));
        String diagnostics = before + snapshot + owner.read(Heartbeat::snapshot) + owner.read(Heartbeat::toString);
        for (String marker : Set.of("old-response", "old-challenge", "new-response", "new-challenge", "component-A")) {
            assertFalse(diagnostics.contains(marker));
        }
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.04")
    void rejectedUpdatesPreserveEveryBound() throws Exception {
        Duration min = Duration.ofSeconds(2);
        Duration max = Duration.ofSeconds(8);
        assertThrows(IllegalArgumentException.class, () -> new Heartbeat(TOPIC, max, min, WINDOW));
        var owner = new ProtectedResource<>(new Heartbeat(TOPIC, min, max, WINDOW));
        var before = owner.read(Heartbeat::snapshot);
        assertThrows(IllegalArgumentException.class, () -> owner.update(h -> h.setWaitBounds(max, min)));
        assertThrows(IllegalArgumentException.class, () -> owner.update(h -> h.setMinWaitForNext(max.plusNanos(1))));
        assertThrows(IllegalArgumentException.class, () -> owner.update(h -> h.setMaxWaitForNext(min.minusNanos(1))));
        assertThrows(NullPointerException.class, () -> owner.update(h -> h.setMaxChallengeResponseWait(null)));
        assertThrows(NullPointerException.class, () -> new Heartbeat(TOPIC, min, max, null));
        for (Duration invalid : Set.of(Duration.ZERO, Duration.ofNanos(-1))) {
            assertThrows(IllegalArgumentException.class, () -> new Heartbeat(TOPIC, min, max, invalid));
            assertThrows(IllegalArgumentException.class, () -> owner.update(h -> h.setMaxChallengeResponseWait(invalid)));
        }
        assertEquals(before, owner.read(Heartbeat::snapshot));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.05")
    void equalBoundsAndIndependentWindow() throws Exception {
        var owner = new ProtectedResource<>(new Heartbeat(TOPIC, WINDOW, WINDOW, Duration.ofNanos(1)));
        assertEquals(WINDOW, owner.read(Heartbeat::getMinWaitForNext));
        assertEquals(WINDOW, owner.read(Heartbeat::getMaxWaitForNext));
        assertEquals(Duration.ofNanos(1), owner.read(Heartbeat::getMaxChallengeResponseWait));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.06")
    void calliopeHB0001_06_nullMinimumIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(topic("Opaque", "null-min"), null, Duration.ofSeconds(2), WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.07")
    void calliopeHB0001_07_nullMaximumIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(topic("Opaque", "null-max"), Duration.ZERO, null, WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.08")
    void calliopeHB0001_08_negativeMinimumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "negative-min"), Duration.ofNanos(-1), Duration.ofSeconds(2), WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.09")
    void calliopeHB0001_09_zeroBoundsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "zero-bounds"), Duration.ZERO, Duration.ZERO, WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.10")
    void calliopeHB0001_10_negativeMaximumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Heartbeat(topic("Opaque", "negative-max"), Duration.ZERO, Duration.ofNanos(-1), WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.11")
    void calliopeHB0001_11_missingTopicIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Heartbeat(null, Duration.ZERO, Duration.ofSeconds(1), WINDOW));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.12")
    void opaqueTopicsRemainUnchanged() throws Exception {
        for (Topic value : Set.of(TOPIC, Topic.builder().addEntry("Owner", "Harmonia")
                .addEntry("Component", "Calliope.MixedCase").build())) {
            var owner = owner(value);
            assertSame(value, owner.read(Heartbeat::getTopic));
            assertSame(value, owner.read(Heartbeat::snapshot).topic());
        }
        assertTrue(Arrays.stream(Heartbeat.class.getDeclaredFields())
                .noneMatch(field -> field.getName().toLowerCase().contains("uuid")));
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.13")
    void invalidAssessmentPreservesLastVerifiedTime() throws Exception {
        var owner = validHeartbeat();
        Instant issued = owner.read(Heartbeat::getLastAssessment);
        owner.update(h -> h.issueChallenge("next", issued));
        assertEquals(HeartbeatStatusEnum.VALID, owner.read(Heartbeat::getStatus));
        assertTrue(owner.read(Heartbeat::isAwaitingResponse));
        Instant assessed = issued.plusSeconds(1);
        owner.update(h -> h.recordInvalidResponse("bad", assessed));
        assertFailure(owner, issued.minusSeconds(1), assessed, HeartbeatStatusEnum.INVALID);
    }

    @Test
    @DisplayName("CALLIOPE-HB-0001.14")
    void deadlineIsInclusiveAndMeasuredFromIssue() throws Exception {
        var owner = validHeartbeat();
        Instant previous = owner.read(Heartbeat::getLastHeartbeat);
        Instant issued = previous.plusSeconds(7);
        Instant deadline = issued.plus(WINDOW);
        owner.update(h -> h.issueChallenge("next", issued));
        assertThrows(IllegalStateException.class, () -> owner.update(h -> h.issueChallenge("another", issued)));
        owner.update(h -> h.recordExpiredAssessment(deadline.minusNanos(1)));
        assertTrue(owner.read(Heartbeat::isAwaitingResponse));
        owner.update(h -> h.recordExpiredAssessment(deadline));
        assertFailure(owner, previous, deadline, HeartbeatStatusEnum.EXPIRED);
        owner.update(h -> h.issueChallenge("late", deadline));
        Instant late = deadline.plus(WINDOW).plusSeconds(1);
        owner.update(h -> h.recordValidResponse("late", deadline.plusSeconds(1), late));
        assertFailure(owner, previous, late, HeartbeatStatusEnum.EXPIRED);
    }

    private static void assertFailure(ProtectedResource<Heartbeat> owner, Instant last, Instant assessed,
            HeartbeatStatusEnum status) throws Exception {
        var snapshot = owner.read(Heartbeat::snapshot);
        assertEquals(last, snapshot.lastHeartbeat());
        assertEquals(assessed, snapshot.lastAssessment());
        assertEquals(status, snapshot.status());
        assertFalse(snapshot.awaitingResponse());
        owner.update(h -> h.recordValidResponse("duplicate", assessed, assessed));
        assertEquals(snapshot, owner.read(Heartbeat::snapshot));
    }

    private static ProtectedResource<Heartbeat> validHeartbeat() throws Exception {
        var owner = owner(TOPIC);
        Instant start = owner.read(Heartbeat::getLastAssessment);
        owner.update(h -> {
            h.issueChallenge("old-challenge", start);
            h.recordValidResponse("old-response", start.plusSeconds(1), start.plusSeconds(2));
        });
        return owner;
    }

    @Test
    void directSnapshotRejectsMissingReferenceAndInvalidWindows() {
        assertThrows(NullPointerException.class, () -> new HeartbeatSnapshot(TOPIC, Duration.ZERO, WINDOW,
                WINDOW, null, null, null, HeartbeatStatusEnum.UNKNOWN, false));
        assertThrows(NullPointerException.class, () -> new HeartbeatSnapshot(TOPIC, Duration.ZERO, WINDOW,
                null, null, null, Instant.now(), HeartbeatStatusEnum.UNKNOWN, false));
        assertThrows(IllegalArgumentException.class, () -> new HeartbeatSnapshot(TOPIC, Duration.ZERO, WINDOW,
                Duration.ZERO, null, null, Instant.now(), HeartbeatStatusEnum.UNKNOWN, false));
    }

    private static Topic topic(String qualifier, String value) {
        return Topic.builder().addEntry(qualifier, value).build();
    }
}