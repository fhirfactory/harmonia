/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.time.Instant;
import java.util.Objects;

/**
 * Local request-order and negative-decision fence owned by one {@link HostProcessingGate}. The gate serializes access;
 * this helper keeps delayed-poll ordering distinct from authoritative Central decision epochs.
 */
final class HostAuthorityPollFence {
    private long activeSequence;
    private long appliedSequence = -1;
    private long withdrawnControlEpoch = -1;
    private long withdrawnStateEpoch = -1;
    private Instant withdrawnAt;

    /** Starts a new local request order, failing rather than wrapping onto an earlier request identity. */
    long begin() {
        activeSequence = Math.incrementExact(activeSequence);
        return activeSequence;
    }

    /** Checks whether a response still belongs to the newest request. */
    boolean isLatest(long sequence) {
        return sequence == activeSequence;
    }

    /** Returns the current sequence for the synchronized convenience overloads on the owning gate. */
    long currentSequence() {
        return activeSequence;
    }

    /** Checks whether the newest response also applied verified authority. */
    boolean isApplied(long sequence) {
        return sequence == activeSequence && sequence == appliedSequence;
    }

    /** Records a verified authority response after the owning gate has applied its tuple. */
    void markApplied(long sequence) {
        appliedSequence = sequence;
    }

    /** Clears response eligibility while preserving the explicit negative-decision epochs. */
    void clearApplied() {
        appliedSequence = -1;
    }

    /**
     * Records a negative decision only when it came from the current applied poll and verified authority.
     *
     * @return true when the withdrawal fence was advanced
     */
    boolean withdraw(long sequence, boolean authorityVerified, long controlEpoch, long stateEpoch,
                     Instant observedAt) {
        Objects.requireNonNull(observedAt, "observedAt");
        if (!isApplied(sequence) || !authorityVerified) {
            return false;
        }
        if (withdrawnControlEpoch >= 0) {
            if (controlEpoch < withdrawnControlEpoch
                    || controlEpoch == withdrawnControlEpoch && stateEpoch < withdrawnStateEpoch) {
                return false;
            }
            if (controlEpoch == withdrawnControlEpoch && stateEpoch == withdrawnStateEpoch
                    && withdrawnAt != null && !observedAt.isAfter(withdrawnAt)) {
                return false;
            }
        }
        withdrawnControlEpoch = controlEpoch;
        withdrawnStateEpoch = stateEpoch;
        withdrawnAt = observedAt;
        return true;
    }

    /** Rejects older authority tuples and same-tuple grants issued no later than the negative decision. */
    boolean atOrBeforeWithdrawal(long candidateControlEpoch, long candidateStateEpoch, Instant grantIssuedAt) {
        if (withdrawnControlEpoch < 0) {
            return false;
        }
        if (candidateControlEpoch < withdrawnControlEpoch
                || candidateControlEpoch == withdrawnControlEpoch && candidateStateEpoch < withdrawnStateEpoch) {
            return true;
        }
        return candidateControlEpoch == withdrawnControlEpoch && candidateStateEpoch == withdrawnStateEpoch
                && (withdrawnAt == null || !grantIssuedAt.isAfter(withdrawnAt));
    }

    /** Invalidates requests already in flight; exhaustion is handled fail-closed by the owning gate. */
    boolean invalidateInFlight() {
        if (activeSequence == Long.MAX_VALUE) {
            return false;
        }
        activeSequence++;
        return true;
    }
}