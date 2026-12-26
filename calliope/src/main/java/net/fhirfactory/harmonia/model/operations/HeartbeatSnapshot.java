/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Detached immutable view of generic heartbeat state, intentionally excluding challenge and response.
 *
 * <p>Topic, Duration, Instant, and enum values are immutable. The record's generated diagnostic
 * rendering is overridden so even the owner-supplied Topic value is not echoed.</p>
 *
 * @param topic owner-supplied opaque heartbeat identity
 * @param minWaitForNext required non-negative lower cycle bound
 * @param maxWaitForNext required positive upper cycle bound
 * @param lastHeartbeat time of the last verified valid response, if any
 * @param challengeIssued time the current challenge was issued, if any
 * @param lastAssessment time of the most recently completed assessment, if any
 * @param status latest completed assessment result
 * @param awaitingResponse whether a response is currently pending
 */
public record HeartbeatSnapshot(
        Topic topic,
        Duration minWaitForNext,
        Duration maxWaitForNext,
        Instant lastHeartbeat,
        Instant challengeIssued,
        Instant lastAssessment,
        HeartbeatStatusEnum status,
        boolean awaitingResponse) {

    /** Validates the immutable snapshot's required identity, cycle bounds, and status. */
    public HeartbeatSnapshot {
        Objects.requireNonNull(topic, "topic");
        Heartbeat.validateWaitBounds(minWaitForNext, maxWaitForNext);
        Objects.requireNonNull(status, "status");
    }

    /**
     * Renders only non-sensitive status fields rather than the Topic or heartbeat payload.
     *
     * @return a diagnostic representation containing no identity, challenge, or response text
     */
    @Override
    public String toString() {
        return "HeartbeatSnapshot[status=" + status + ", awaitingResponse=" + awaitingResponse + "]";
    }
}