/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Detached immutable view of generic heartbeat assessment state, excluding challenge and response.
 *
 * <p><strong>Framework-enforced invariants:</strong> construction requires a non-null topic and
 * status, and valid wait bounds. Only lastHeartbeat and challengeIssued may be null. Their ordering and consistency
 * with one another or with {@code awaitingResponse} are not checked. All component values are
 * immutable, so the snapshot retains no mutable alias to its source {@link Heartbeat}.</p>
 *
 * <p>The topic value is intentionally omitted from {@link #toString()} along with challenge and
 * response payloads. Accessors still return the component values, so callers remain responsible for
 * treating the topic as opaque and for handling it appropriately.</p>
 *
 * @param topic non-null owner-supplied opaque heartbeat identity
 * @param minWaitForNext required non-negative lower cycle bound
 * @param maxWaitForNext required positive upper cycle bound
 * @param maxChallengeResponseWait positive independent window from challenge issue
 * @param lastHeartbeat time of the last verified valid response, or null if none
 * @param challengeIssued time the latest challenge was issued, or null if none
 * @param lastAssessment required scheduling reference, initially the construction time
 * @param status non-null latest completed assessment result
 * @param awaitingResponse whether a response is currently pending
 */
public record HeartbeatSnapshot(
        Topic topic,
        Duration minWaitForNext,
        Duration maxWaitForNext,
        Duration maxChallengeResponseWait,
        Instant lastHeartbeat,
        Instant challengeIssued,
        Instant lastAssessment,
        HeartbeatStatusEnum status,
        boolean awaitingResponse) {

    /**
     * Validates the immutable snapshot's required identity, cycle bounds, and status.
     *
     * <p>No chronology or cross-field consistency checks are performed on the optional timestamps,
     * status, and pending-response flag.</p>
     *
     * @throws NullPointerException if {@code topic}, any duration, {@code lastAssessment}, or {@code status} is null
     * @throws IllegalArgumentException if the wait bounds are invalid
     */
    public HeartbeatSnapshot {
        Objects.requireNonNull(topic, "topic");
        Heartbeat.validateWaitBounds(minWaitForNext, maxWaitForNext);
        Heartbeat.requireResponseWindow(maxChallengeResponseWait);
        Objects.requireNonNull(lastAssessment, "lastAssessment");
        Objects.requireNonNull(status, "status");
    }

    /**
     * Renders only assessment status fields rather than the Topic or heartbeat payload.
     *
     * @return a diagnostic representation containing no identity, challenge, or response text
     */
    @Override
    public String toString() {
        return "HeartbeatSnapshot[status=" + status + ", awaitingResponse=" + awaitingResponse + "]";
    }
}