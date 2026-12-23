/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;

/**
 * Owns one host's mutable Kybernetes authority tuple, poll ordering, grant and retained essential designation.
 * Callers serialize transitions at {@link HostProcessingGate}; this object never evaluates Themis or work readiness.
 */
final class HostAuthorityState {
    private ComponentIdentity self;
    private final Clock clock;
    private final Duration maximumGrantLifetime;
    private final HostAuthorityPollFence pollFence = new HostAuthorityPollFence();
    private PermissionGrant grant;
    private ControlState controlState = ControlState.NONE;
    private long targetRevision;
    private long controlEpoch;
    private long stateEpoch;
    private boolean authorityVerified;
    private boolean rejoinPending;
    private boolean transportLost;
    private boolean essentialDesignated;
    private String lastGrantRejectionReason = "NOT_ATTEMPTED";

    /** Binds the authoritative identity and the local clock/lease bounds for host decisions. */
    HostAuthorityState(ComponentIdentity self, Clock clock, Duration maximumGrantLifetime) {
        this.self = Objects.requireNonNull(self, "self");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumGrantLifetime = Objects.requireNonNull(maximumGrantLifetime, "maximumGrantLifetime");
    }

    /** Starts a current decision request and fails closed rather than wrapping sequence identity. */
    long beginAuthorityPoll() {
        try {
            return pollFence.begin();
        } catch (ArithmeticException exhausted) {
            authorityVerified = false;
            rejoinPending = true;
            grant = null;
            throw new IllegalStateException("authority poll sequence exhausted");
        }
    }

    /** Checks whether a response still belongs to the newest request. */
    boolean isLatestAuthorityPoll(long pollSequence) {
        return pollFence.isLatest(pollSequence);
    }

    /** Applies a current target/control tuple only after poll, freshness and monotonicity checks succeed. */
    boolean applyAuthority(long activeTargetRevision, long activeControlEpoch, long activeStateEpoch,
                           ControlState state, boolean verified, long pollSequence, SystemHaltLatch haltLatch) {
        Objects.requireNonNull(state, "state");
        if (!pollFence.isLatest(pollSequence)) {
            return false;
        }
        if (!verified) {
            rejoinPending = true;
            authorityVerified = false;
            grant = null;
            return false;
        }
        if (activeTargetRevision < 1 || activeControlEpoch < 1 || activeStateEpoch < 0
                || activeControlEpoch < controlEpoch
                || activeControlEpoch == controlEpoch && activeStateEpoch < stateEpoch
                || activeControlEpoch == controlEpoch
                && (activeTargetRevision != targetRevision || state != controlState)) {
            return false;
        }
        if (activeTargetRevision != targetRevision || activeControlEpoch != controlEpoch
                || activeStateEpoch != stateEpoch || state != controlState) {
            grant = null;
            essentialDesignated = false;
        }
        targetRevision = activeTargetRevision;
        controlEpoch = activeControlEpoch;
        stateEpoch = activeStateEpoch;
        controlState = state;
        authorityVerified = true;
        rejoinPending = false;
        transportLost = false;
        pollFence.markApplied(pollSequence);
        if (state == ControlState.SYSTEM_HALT) {
            haltLatch.confirmDurable(clock.instant());
        }
        return true;
    }

    /** Applies an explicit no-target result and records its negative permission fence. */
    boolean applyNoTarget(long activeControlEpoch, long activeStateEpoch, ControlState state, boolean verified,
                          long pollSequence, SystemHaltLatch haltLatch) {
        Objects.requireNonNull(state, "state");
        if (!pollFence.isLatest(pollSequence)) {
            return false;
        }
        if (!verified) {
            rejoinPending = true;
            authorityVerified = false;
            grant = null;
            return false;
        }
        if (activeControlEpoch < 1 || activeStateEpoch < 0 || activeControlEpoch < controlEpoch
                || activeControlEpoch == controlEpoch && activeStateEpoch < stateEpoch
                || activeControlEpoch == controlEpoch && targetRevision != 0
                || activeControlEpoch == controlEpoch && state != controlState) {
            return false;
        }
        targetRevision = 0;
        controlEpoch = activeControlEpoch;
        stateEpoch = activeStateEpoch;
        controlState = state;
        authorityVerified = true;
        rejoinPending = false;
        transportLost = false;
        grant = null;
        essentialDesignated = false;
        pollFence.markApplied(pollSequence);
        if (state == ControlState.SYSTEM_HALT) {
            haltLatch.confirmDurable(clock.instant());
        }
        pollFence.withdraw(pollSequence, authorityVerified, controlEpoch, stateEpoch, clock.instant());
        return true;
    }

    /** Rebinds only to a later incarnation of the same component and invalidates every prior grant. */
    void rebind(ComponentIdentity replacement) {
        Objects.requireNonNull(replacement, "replacement");
        if (!self.reference().equals(replacement.reference()) || replacement.incarnation() <= self.incarnation()) {
            throw new IllegalArgumentException("replacement identity must be a later incarnation of this host");
        }
        self = replacement;
        essentialDesignated = false;
        beginRejoin();
        transportLost = false;
    }

    /** Applies a trusted, monotonically newer control signal after authenticating the halt issue time. */
    boolean applyControlSignal(ControlState state, long epoch, Instant issuedAt, SystemHaltLatch haltLatch) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(issuedAt, "issuedAt");
        if (epoch <= controlEpoch) {
            return false;
        }
        Instant now = clock.instant();
        if (state == ControlState.SYSTEM_HALT
                && !haltLatch.latch(epoch, epoch, stateEpoch, issuedAt, now, maximumGrantLifetime)) {
            return false;
        }
        controlEpoch = epoch;
        controlState = state;
        grant = null;
        return true;
    }

    /** Installs only a current, scope-appropriate grant from the latest verified authority poll. */
    boolean installGrant(PermissionGrant candidate, long candidateStateEpoch, long pollSequence,
                         SystemHaltLatch haltLatch) {
        Objects.requireNonNull(candidate, "candidate");
        Instant now = clock.instant();
        Duration lifetime = Duration.between(candidate.issuedAt(), candidate.validUntil());
        if (!authorityVerified) {
            return rejectGrant("HOST_AUTHORITY_UNVERIFIED");
        }
        if (rejoinPending) {
            return rejectGrant("HOST_REJOIN_PENDING");
        }
        if (transportLost) {
            return rejectGrant("HOST_TRANSPORT_LOST");
        }
        if ((controlState == ControlState.HOLD_GLOBAL || controlState == ControlState.SYSTEM_HALT
                || haltLatch.isLatched()) && candidate.scope() != PermissionScope.ESSENTIAL) {
            return rejectGrant("HOST_CONTROL_SCOPE_RESTRICTED");
        }
        if (!pollFence.isLatest(pollSequence) || !pollFence.isApplied(pollSequence)) {
            return rejectGrant("HOST_POLL_SUPERSEDED");
        }
        if (candidateStateEpoch != stateEpoch) {
            return rejectGrant("HOST_STATE_EPOCH_MISMATCH");
        }
        if (!candidate.participant().equals(self)) {
            return rejectGrant("HOST_PARTICIPANT_IDENTITY_MISMATCH");
        }
        if (!candidate.isCurrentAt(now, targetRevision, controlEpoch)) {
            return rejectGrant("HOST_GRANT_STALE");
        }
        if (pollFence.atOrBeforeWithdrawal(candidate.controlEpoch(), candidateStateEpoch, candidate.issuedAt())) {
            return rejectGrant("HOST_NEGATIVE_DECISION_FENCE");
        }
        if (lifetime.isNegative() || lifetime.compareTo(maximumGrantLifetime) > 0) {
            return rejectGrant("HOST_GRANT_LIFETIME_INVALID");
        }
        grant = candidate;
        essentialDesignated = candidate.essentialDesignated();
        lastGrantRejectionReason = "NONE";
        return true;
    }

    /** Returns the latest safe reason code from a failed grant-installation attempt. */
    String lastGrantRejectionReason() {
        return lastGrantRejectionReason;
    }

    private boolean rejectGrant(String reason) {
        lastGrantRejectionReason = reason;
        return false;
    }

    /** Withdraws the exact grant and designation only for a current, applied authoritative poll. */
    boolean withdrawGrant(long pollSequence) {
        return withdrawGrant(pollSequence, clock.instant());
    }

    /** Withdraws authority at the authoritative observation time carried by the accepted response. */
    boolean withdrawGrant(long pollSequence, Instant observedAt) {
        Objects.requireNonNull(observedAt, "observedAt");
        if (!pollFence.withdraw(pollSequence, authorityVerified, controlEpoch, stateEpoch, observedAt)) {
            return false;
        }
        discardGrant();
        essentialDesignated = false;
        return true;
    }

    /** Marks transport loss without extending or clearing the existing grant. */
    void markTransportLost() {
        transportLost = true;
    }

    /** Requires a fresh authority read and invalidates prior poll responses and grants. */
    void beginRejoin() {
        rejoinPending = true;
        authorityVerified = false;
        grant = null;
        pollFence.clearApplied();
        invalidateInFlightPolls();
    }

    /** Clears only the currently installed grant, preserving the halt designation where required. */
    void discardGrant() {
        grant = null;
    }

    /** Latches integrity denial and clears designation before invalidating prior polls. */
    void reportIntegrityFailure() {
        grant = null;
        essentialDesignated = false;
        pollFence.clearApplied();
        invalidateInFlightPolls();
    }

    /** Revokes the installed grant and invalidates prior responses without clearing the retained designation. */
    void invalidateForThemisRevocation() {
        grant = null;
        pollFence.clearApplied();
        invalidateInFlightPolls();
    }

    /** Clears the installed grant and applied response after independently verified integrity recovery. */
    void clearIntegrityFailure() {
        grant = null;
        pollFence.clearApplied();
        invalidateInFlightPolls();
    }

    /** Clears the grant without changing the positive/negative authority epochs. */
    private void invalidateInFlightPolls() {
        if (!pollFence.invalidateInFlight()) {
            authorityVerified = false;
            rejoinPending = true;
            grant = null;
        }
    }

    long currentSequence() {
        return pollFence.currentSequence();
    }

    boolean isAuthorityVerified() {
        return authorityVerified;
    }

    boolean isRejoinPending() {
        return rejoinPending;
    }

    boolean isTransportLost() {
        return transportLost;
    }

    boolean isEssentialDesignated() {
        return essentialDesignated;
    }

    long targetRevision() {
        return targetRevision;
    }

    long controlEpoch() {
        return controlEpoch;
    }

    long stateEpoch() {
        return stateEpoch;
    }

    ControlState controlState() {
        return controlState;
    }

    ComponentIdentity identity() {
        return self;
    }

    PermissionGrant grant() {
        return grant;
    }

    String grantScope() {
        return grant == null ? "NONE" : grant.scope().name();
    }

    boolean hasCurrentAuthority(long clearedControlEpoch, long clearedStateEpoch) {
        return clearedControlEpoch == controlEpoch && controlState == ControlState.NONE
                && stateEpoch >= clearedStateEpoch && authorityVerified && !rejoinPending && !transportLost;
    }
}