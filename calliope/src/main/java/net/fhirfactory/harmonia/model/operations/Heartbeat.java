/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Mutable, generic heartbeat data owned and protected externally by its component or activity owner.
 *
 * <p>This object has no internal lock, scheduler, transport, challenge generator, or correlation
 * logic. The owner must use a {@code ProtectedResource<Heartbeat>} for shared access. A challenge
 * may be pending while the status still reports the previous completed assessment. Only the owner,
 * after verifying a response, should call {@link #recordValidResponse(String, Instant, Instant)}.
 * Invalid and expired assessments preserve the last verified heartbeat time.</p>
 *
 * <p>Challenge and response are potentially sensitive payloads. Do not log them or retain mutable
 * aliases to this object; its snapshot and string rendering deliberately omit those values.</p>
 */
public class Heartbeat {
    private final Topic topic;
    private Duration minWaitForNext;
    private Duration maxWaitForNext;
    private Instant lastHeartbeat;
    private Instant challengeIssued;
    private Instant lastAssessment;
    private String challenge;
    private String response;
    private HeartbeatStatusEnum status = HeartbeatStatusEnum.UNKNOWN;
    private boolean awaitingResponse;

    /**
     * Creates independent heartbeat data for one owner-supplied opaque Topic.
     *
     * @param topic mandatory component- or activity-scope identity, retained without interpretation
     * @param minWaitForNext non-negative minimum cycle interval
     * @param maxWaitForNext positive maximum response interval, not less than the minimum
     * @throws NullPointerException if any required argument is null
     * @throws IllegalArgumentException if the cycle bounds are invalid
     */
    public Heartbeat(Topic topic, Duration minWaitForNext, Duration maxWaitForNext) {
        this.topic = Objects.requireNonNull(topic, "topic");
        validateWaitBounds(minWaitForNext, maxWaitForNext);
        this.minWaitForNext = minWaitForNext;
        this.maxWaitForNext = maxWaitForNext;
    }

    /**
     * Returns the exact immutable Topic instance supplied by the owner.
     *
     * @return owner-supplied opaque heartbeat identity
     */
    public Topic getTopic() {
        return topic;
    }

    /**
     * Returns the time of the last verified valid response, or null before one exists.
     *
     * @return last verified response time, or null if no valid response has been assessed
     */
    public Instant getLastHeartbeat() {
        return lastHeartbeat;
    }

    /**
     * Returns the issue time of the current or most recently recorded challenge, if any.
     *
     * @return challenge issue instant, or null if no challenge has been recorded
     */
    public Instant getChallengeIssued() {
        return challengeIssued;
    }

    /**
     * Returns the time of the most recently completed assessment, or null before one exists.
     *
     * @return most recent assessment instant, or null if none has completed
     */
    public Instant getLastAssessment() {
        return lastAssessment;
    }

    /**
     * Returns the configured non-negative lower cycle bound.
     *
     * @return minimum wait duration
     */
    public Duration getMinWaitForNext() {
        return minWaitForNext;
    }

    /**
     * Returns the configured positive upper cycle bound.
     *
     * @return maximum wait duration
     */
    public Duration getMaxWaitForNext() {
        return maxWaitForNext;
    }

    /**
     * Returns the owner-managed challenge payload; callers must not log or export it.
     *
     * @return current or most recently recorded challenge, or null if none was recorded
     */
    public String getChallenge() {
        return challenge;
    }

    /**
     * Returns the owner-managed response payload; callers must not log or export it.
     *
     * @return current or most recently recorded response, or null if none was recorded
     */
    public String getResponse() {
        return response;
    }

    /**
     * Returns the latest completed assessment result, initially {@link HeartbeatStatusEnum#UNKNOWN}.
     *
     * @return latest completed assessment status
     */
    public HeartbeatStatusEnum getStatus() {
        return status;
    }

    /**
     * Returns whether the owner currently considers a response pending, independently of status.
     *
     * @return true if an owner-issued challenge awaits a response
     */
    public boolean isAwaitingResponse() {
        return awaitingResponse;
    }

    /**
     * Atomically replaces both validated cycle bounds while the owner holds its external protection.
     *
     * @param minimum non-negative minimum cycle interval
     * @param maximum positive maximum response interval, not less than the minimum
     * @throws NullPointerException if either bound is null
     * @throws IllegalArgumentException if either bound is invalid; the previous pair is preserved
     */
    public void setWaitBounds(Duration minimum, Duration maximum) {
        validateWaitBounds(minimum, maximum);
        minWaitForNext = minimum;
        maxWaitForNext = maximum;
    }

    /**
     * Replaces the minimum bound only if the resulting pair remains valid.
     *
     * @param minimum non-negative minimum cycle interval
     * @throws NullPointerException if {@code minimum} is null
     * @throws IllegalArgumentException if it exceeds the maximum; the previous pair is preserved
     */
    public void setMinWaitForNext(Duration minimum) {
        setWaitBounds(minimum, maxWaitForNext);
    }

    /**
     * Replaces the maximum bound only if the resulting pair remains valid.
     *
     * @param maximum positive maximum response interval, not less than the minimum
     * @throws NullPointerException if {@code maximum} is null
     * @throws IllegalArgumentException if it is zero, negative, or below the minimum; the old pair remains
     */
    public void setMaxWaitForNext(Duration maximum) {
        setWaitBounds(minWaitForNext, maximum);
    }

    /**
     * Records an owner-generated challenge without changing the prior assessment result.
     *
     * @param challenge non-null owner-generated challenge payload
     * @param issuedAt non-null issue instant
     * @throws NullPointerException if either argument is null
     */
    public void issueChallenge(String challenge, Instant issuedAt) {
        String acceptedChallenge = Objects.requireNonNull(challenge, "challenge");
        Instant acceptedIssueTime = Objects.requireNonNull(issuedAt, "issuedAt");
        this.challenge = acceptedChallenge;
        challengeIssued = acceptedIssueTime;
        awaitingResponse = true;
    }

    /**
     * Records a response that the owner has already verified as valid.
     *
     * <p>This data operation performs no authentication or correlation. It updates the valid
     * heartbeat instant and assessment result, then clears the pending flag for the completed cycle.</p>
     *
     * @param response non-null response payload, retained only in this mutable object
     * @param receivedAt instant the valid response was received
     * @param assessedAt instant the response was assessed
     * @throws NullPointerException if an argument is null
     */
    public void recordValidResponse(String response, Instant receivedAt, Instant assessedAt) {
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(receivedAt, "receivedAt");
        Objects.requireNonNull(assessedAt, "assessedAt");
        this.response = response;
        lastHeartbeat = receivedAt;
        lastAssessment = assessedAt;
        status = HeartbeatStatusEnum.VALID;
        awaitingResponse = false;
    }

    /**
     * Records an invalid response assessment without erasing the last verified heartbeat instant.
     *
     * @param response non-null response payload, retained only in this mutable object
     * @param assessedAt instant the response was assessed
     * @throws NullPointerException if an argument is null
     */
    public void recordInvalidResponse(String response, Instant assessedAt) {
        String acceptedResponse = Objects.requireNonNull(response, "response");
        Instant acceptedAssessment = Objects.requireNonNull(assessedAt, "assessedAt");
        this.response = acceptedResponse;
        lastAssessment = acceptedAssessment;
        status = HeartbeatStatusEnum.INVALID;
        awaitingResponse = false;
    }

    /**
     * Records an expired assessment without erasing the last verified heartbeat instant.
     *
     * @param assessedAt instant the expiry was assessed
     * @throws NullPointerException if {@code assessedAt} is null
     */
    public void recordExpiredAssessment(Instant assessedAt) {
        lastAssessment = Objects.requireNonNull(assessedAt, "assessedAt");
        status = HeartbeatStatusEnum.EXPIRED;
        awaitingResponse = false;
    }

    /**
     * Captures a detached immutable snapshot while the owner holds its external protection.
     *
     * @return immutable view without challenge or response payloads
     */
    public HeartbeatSnapshot snapshot() {
        return new HeartbeatSnapshot(topic, minWaitForNext, maxWaitForNext,
                lastHeartbeat, challengeIssued, lastAssessment, status, awaitingResponse);
    }

    /**
     * Validates bounds before they are installed, so a failed update leaves the prior pair intact.
     *
     * @param minimum non-negative lower bound
     * @param maximum positive upper bound, not less than the minimum
     * @throws NullPointerException if either bound is null
     * @throws IllegalArgumentException if the bounds violate the heartbeat interval contract
     */
    static void validateWaitBounds(Duration minimum, Duration maximum) {
        Objects.requireNonNull(minimum, "minWaitForNext");
        Objects.requireNonNull(maximum, "maxWaitForNext");
        if (minimum.isNegative() || maximum.isNegative() || maximum.isZero()
                || minimum.compareTo(maximum) > 0) {
            throw new IllegalArgumentException("Heartbeat cycle bounds are invalid");
        }
    }

    /** Renders only assessment fields and never includes Topic, challenge, or response data. */
    @Override
    public String toString() {
        return "Heartbeat[status=" + status + ", awaitingResponse=" + awaitingResponse + "]";
    }
}