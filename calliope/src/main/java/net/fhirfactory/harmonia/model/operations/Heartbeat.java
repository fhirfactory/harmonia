/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Mutable, generic heartbeat assessment data for one owner-supplied opaque {@link Topic}.
 *
 * <p><strong>Framework-enforced invariants:</strong> construction and bound updates reject null or
 * invalid durations. All state-changing methods reject their required null inputs before changing
 * state. A pending challenge is independent of the last completed assessment: issuing a challenge
 * does not change its status, and invalid or expired assessments preserve the last verified
 * heartbeat instant.</p>
 *
 * <p><strong>Caller obligations:</strong> this object has no internal synchronization, scheduler,
 * transport, challenge generation, authentication, correlation, or lifecycle
 * sequencing. The owner must discard unrelated, duplicate and obsolete responses and only call
 * {@link #recordValidResponse(String, Instant, Instant)} after verifying it. No method checks that
 * supplied instants are chronological or that a response matches a pending challenge. For shared
 * access, perform <em>all</em> reads and writes, including getters and {@link #snapshot()}, through
 * the same {@link net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResource} and do not keep
 * or use another mutable alias to this object.</p>
 *
 * <p>Schedule every challenge, including the first, from lastAssessment. Its initial clock
 * reading is a scheduling reference only. Exceeding the upper scheduling bound leaves status
 * unchanged. The independent response window runs from issue until the deadline (exclusive).
 * The owner drives assessment, including calling recordExpiredAssessment on timeout. Repeated
 * assessments without a pending challenge have no effect.</p>
 *
 * <p>Challenge and response payloads may be sensitive. Their getters expose them directly; callers
 * must not log or export them. The snapshot and this object's diagnostic rendering omit the topic,
 * challenge, and response.</p>
 */
public class Heartbeat {
    private final Topic topic;
    private Duration minWaitForNext;
    private Duration maxWaitForNext;
    private Duration maxChallengeResponseWait;
    private Instant lastHeartbeat;
    private Instant challengeIssued;
    private Instant lastAssessment = Instant.now();
    private String challenge;
    private String response;
    private HeartbeatStatusEnum status = HeartbeatStatusEnum.UNKNOWN;
    private boolean awaitingResponse;

    /**
     * Creates independent heartbeat data for one owner-supplied opaque Topic.
     *
     * @param topic mandatory component- or activity-scope identity, retained without interpretation
     * @param minWaitForNext non-negative minimum cycle interval
     * @param maxWaitForNext positive maximum scheduling interval, not less than the minimum
     * @param maxChallengeResponseWait independent positive response window from issue
     * @throws NullPointerException if any required argument is null
     * @throws IllegalArgumentException if the minimum is negative, the maximum is not positive, or
     *     the minimum exceeds the maximum, or the response window is not positive
     */
    public Heartbeat(Topic topic, Duration minWaitForNext, Duration maxWaitForNext,
            Duration maxChallengeResponseWait) {
        this.topic = Objects.requireNonNull(topic, "topic");
        validateWaitBounds(minWaitForNext, maxWaitForNext);
        this.minWaitForNext = minWaitForNext;
        this.maxWaitForNext = maxWaitForNext;
        this.maxChallengeResponseWait = requireResponseWindow(maxChallengeResponseWait);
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
     * Returns the scheduling reference even before the first completed assessment.
     *
     * @return latest assessment time or the construction time while UNKNOWN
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

    /** {@return positive response window measured from issue, independent of cycle bounds} */
    public Duration getMaxChallengeResponseWait() {
        return maxChallengeResponseWait;
    }

    /**
     * Sets the response window, including for a pending challenge. Rejection preserves the old value.
     * @param wait positive duration from challenge issue
     * @throws NullPointerException if wait is absent
     * @throws IllegalArgumentException if wait is zero or negative
     */
    public void setMaxChallengeResponseWait(Duration wait) {
        maxChallengeResponseWait = requireResponseWindow(wait);
    }

    /** Shared by live data and snapshots so both enforce the same independent window. */
    static Duration requireResponseWindow(Duration wait) {
        if (!Objects.requireNonNull(wait, "maxChallengeResponseWait").isPositive()) {
            throw new IllegalArgumentException("Response window must be positive");
        }
        return wait;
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
     * Replaces both cycle bounds after validating the pair.
     *
     * <p>This method does not synchronize. When the instance is shared, the owner must call it
     * through the same {@code ProtectedResource} used for every other access.</p>
     *
     * @param minimum non-negative minimum cycle interval
     * @param maximum positive maximum scheduling interval, not less than the minimum
     * @throws NullPointerException if either bound is null
     * @throws IllegalArgumentException if the minimum is negative, the maximum is not positive, or
     *     the minimum exceeds the maximum; the previous pair is preserved
     */
    public void setWaitBounds(Duration minimum, Duration maximum) {
        validateWaitBounds(minimum, maximum);
        minWaitForNext = minimum;
        maxWaitForNext = maximum;
    }

    /**
     * Replaces the minimum bound only if the resulting pair remains valid. This method does not
     * synchronize; shared instances must be accessed through their owner's {@code ProtectedResource}.
     *
     * @param minimum non-negative minimum cycle interval
     * @throws NullPointerException if {@code minimum} is null
     * @throws IllegalArgumentException if it is negative or exceeds the maximum; the previous pair
     *     is preserved
     */
    public void setMinWaitForNext(Duration minimum) {
        setWaitBounds(minimum, maxWaitForNext);
    }

    /**
     * Replaces the maximum bound only if the resulting pair remains valid. This method does not
     * synchronize; shared instances must be accessed through their owner's {@code ProtectedResource}.
     *
     * @param maximum positive maximum scheduling interval, not less than the minimum
     * @throws NullPointerException if {@code maximum} is null
     * @throws IllegalArgumentException if it is zero, negative, or below the minimum; the old pair
     *     remains
     */
    public void setMaxWaitForNext(Duration maximum) {
        setWaitBounds(minWaitForNext, maximum);
    }

    /**
     * Records an owner-generated challenge without changing the prior assessment result.
     *
     * <p>This data operation rejects overlapping challenges. It does not check whether
     * {@code issuedAt} is later than a previously recorded instant. The owner must enforce any such
     * lifecycle and chronology rules.</p>
     *
     * @param challenge non-null owner-generated challenge payload
     * @param issuedAt non-null issue instant
     * @throws IllegalStateException if another challenge is outstanding
     * @throws NullPointerException if either argument is null
     */
    public void issueChallenge(String challenge, Instant issuedAt) {
        String acceptedChallenge = Objects.requireNonNull(challenge, "challenge");
        Instant acceptedIssueTime = Objects.requireNonNull(issuedAt, "issuedAt");
        if (awaitingResponse) {
            throw new IllegalStateException("Challenge still outstanding");
        }
        this.challenge = acceptedChallenge;
        challengeIssued = acceptedIssueTime;
        awaitingResponse = true;
    }

    /**
     * Records a response that the owner has already verified as valid.
     *
     * <p>This data operation performs no authentication, challenge correlation,
     * or timestamp-order validation. The owner must establish validity before calling it. Only a pending,
     * timely assessment updates the valid heartbeat instant and assessment result, then clears the pending flag for the
     * completed cycle. At or after the deadline it records expiry instead.</p>
     *
     * @param response non-null response payload, retained only in this mutable object
     * @param receivedAt instant the valid response was received
     * @param assessedAt instant the response was assessed
     * @throws NullPointerException if any argument is null; no state is changed
     */
    public void recordValidResponse(String response, Instant receivedAt, Instant assessedAt) {
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(receivedAt, "receivedAt");
        Objects.requireNonNull(assessedAt, "assessedAt");
        if (!canComplete(assessedAt)) {
            return;
        }
        this.response = response;
        lastHeartbeat = receivedAt;
        lastAssessment = assessedAt;
        status = HeartbeatStatusEnum.VALID;
        awaitingResponse = false;
    }

    /**
     * Records an owner-assessed invalid response without erasing the last verified heartbeat instant.
     *
     * <p>This data operation does not authenticate or correlate the response, or
     * validate timestamp order; the owner is responsible for those decisions. Completed cycles are
     * ignored. Assessment at or after the deadline records expiry instead.</p>
     *
     * @param response non-null response payload, retained only in this mutable object
     * @param assessedAt instant the response was assessed
     * @throws NullPointerException if an argument is null; no state is changed
     */
    public void recordInvalidResponse(String response, Instant assessedAt) {
        String acceptedResponse = Objects.requireNonNull(response, "response");
        Instant acceptedAssessment = Objects.requireNonNull(assessedAt, "assessedAt");
        if (!canComplete(assessedAt)) {
            return;
        }
        this.response = acceptedResponse;
        lastAssessment = acceptedAssessment;
        status = HeartbeatStatusEnum.INVALID;
        awaitingResponse = false;
    }

    /**
     * Records an owner-assessed expiry without erasing the last verified heartbeat instant.
     *
     * <p>Early checks and checks without a pending challenge have no effect. The actual
     * assessment instant becomes the next scheduling reference.</p>
     *
     * @param assessedAt instant the expiry was assessed
     * @throws NullPointerException if {@code assessedAt} is null; no state is changed
     */
    public void recordExpiredAssessment(Instant assessedAt) {
        Objects.requireNonNull(assessedAt, "assessedAt");
        if (!awaitingResponse || Duration.between(challengeIssued, assessedAt).compareTo(maxChallengeResponseWait) < 0) {
            return;
        }
        lastAssessment = assessedAt;
        status = HeartbeatStatusEnum.EXPIRED;
        awaitingResponse = false;
    }

    /** Expiry takes precedence over a response that was still unassessed at the deadline. */
    private boolean canComplete(Instant assessedAt) {
        recordExpiredAssessment(assessedAt);
        return awaitingResponse;
    }

    /**
     * Captures a detached immutable snapshot.
     *
     * <p>This method does not synchronize. When the instance is shared, call it through the same
     * {@code ProtectedResource} used for every other access.</p>
     *
     * @return immutable view without challenge or response payloads
     */
    public HeartbeatSnapshot snapshot() {
        return new HeartbeatSnapshot(topic, minWaitForNext, maxWaitForNext, maxChallengeResponseWait,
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