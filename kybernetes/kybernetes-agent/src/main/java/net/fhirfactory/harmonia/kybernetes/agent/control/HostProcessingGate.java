/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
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
 * Enforces processing permission at the component host. A positive control message is never sufficient by itself:
 * identity, current authority epochs, grant expiry, local readiness and Themis must all permit the requested work.
 *
 * <p><b>Essential work during restrictions (HCRL software-0.0.2 DR-8.2).</b> During HOLD_GLOBAL only
 * {@link ProcessingWorkClass#ESSENTIAL} work is admitted under a current ESSENTIAL-scope grant. During SYSTEM_HALT,
 * ordinary work is refused; ESSENTIAL continuation uses a current grant or a retained essential designation plus a
 * recent authenticated halt confirmation. The latter requires no PostgreSQL and expires after
 * {@code maximumGrantLifetime}. A {@code NORMAL} grant, however, admits every work class, including ESSENTIAL, while
 * unrestricted. The work-class label alone therefore does not establish essential designation.</p>
 *
 * <p><b>Designation limitation.</b> The current implementation clears the grant in {@code applyAuthority},
 * {@code applyNoTarget} and {@code withdrawGrant} without clearing {@code essentialDesignated}. A newer authority
 * tuple that removes designation, a no-target result or a no-grant decision can therefore leave a stale designation
 * available to the SYSTEM_HALT continuation check. Rebind and integrity failure do clear it; the other paths do not.</p>
 *
 * <p><b>Halt freshness limitation.</b> This gate checks halt epochs only against its local latch and relies on the
 * caller to authenticate the Central source. Same-epoch confirmations refresh the local receipt-time window; this
 * gate does not validate directive issuance age or sequence, reconstruct the latch across process restart, or establish
 * transport replay protection. The local latch also does not fence Central grant issuance.</p>
 */
public final class HostProcessingGate {
    private ComponentIdentity self;
    private final Clock clock;
    private final Duration maximumGrantLifetime;
    private final LocalProcessingReadiness readiness;
    private final ProcessingAuthorizer authorizer;
    private PermissionGrant grant;
    private ControlState controlState = ControlState.NONE;
    private long targetRevision;
    private long controlEpoch;
    private long stateEpoch;
    private long activePollSequence;
    private long lastAuthorityPollSequence = -1;
    private long withdrawnControlEpoch = -1;
    private long withdrawnStateEpoch = -1;
    private boolean authorityVerified;
    private boolean rejoinPending;
    private boolean transportLost;
    private boolean themisRevoked;
    private boolean integrityHold;
    private boolean essentialDesignated;
    private final SystemHaltLatch haltLatch = new SystemHaltLatch();

    /**
     * Creates a default-deny gate for one deployment-local component incarnation.
     *
     * @param self this host's Calliope identity and incarnation
     * @param clock trusted host clock
     * @param maximumGrantLifetime maximum heartbeat-bounded permission interval
     * @param readiness host-local admission and readiness boundary
     * @param authorizer fail-closed Themis policy boundary
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException for a zero or negative grant lifetime
     */
    public HostProcessingGate(ComponentIdentity self, Clock clock, Duration maximumGrantLifetime,
                              LocalProcessingReadiness readiness, ProcessingAuthorizer authorizer) {
        this.self = Objects.requireNonNull(self, "self");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumGrantLifetime = Objects.requireNonNull(maximumGrantLifetime, "maximumGrantLifetime");
        this.readiness = Objects.requireNonNull(readiness, "readiness");
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        if (maximumGrantLifetime.isZero() || maximumGrantLifetime.isNegative()) {
            throw new IllegalArgumentException("maximumGrantLifetime must be positive");
        }
    }

    /**
     * Starts a new authority read. Only a response for the most recently started
     * read may update permission, preventing delayed concurrent responses from
     * restoring superseded authority.
     *
     * @return the monotonically increasing local authority-poll sequence
     * @throws IllegalStateException when the sequence has been exhausted
     */
    public synchronized long beginAuthorityPoll() {
        try {
            activePollSequence = Math.incrementExact(activePollSequence);
            return activePollSequence;
        } catch (ArithmeticException exhausted) {
            authorityVerified = false;
            rejoinPending = true;
            grant = null;
            throw new IllegalStateException("authority poll sequence exhausted");
        }
    }

    /**
     * Returns whether a response still belongs to the newest in-flight poll.
     *
     * @param pollSequence sequence captured when the request began
     * @return true only while no later poll or local revocation has superseded that sequence
     */
    public synchronized boolean isLatestAuthorityPoll(long pollSequence) {
        return pollSequence == activePollSequence;
    }

    /**
     * Applies a verified authoritative snapshot after registration or rejoin.
     * Changed target/control epochs invalidate prior permission before new work
     * can be admitted.
     *
     * @param activeTargetRevision current target revision, positive when a target is active
     * @param activeControlEpoch current monotonic control epoch
     * @param state authoritative global hold/halt state
     * @param verified true only for an authenticated current Central response
     * @return true when a non-stale authoritative state was applied
     */
    public synchronized boolean applyAuthority(long activeTargetRevision, long activeControlEpoch,
                                               ControlState state, boolean verified) {
        return applyAuthority(activeTargetRevision, activeControlEpoch, stateEpoch, state, verified,
                activePollSequence);
    }

    /**
     * Applies a verified snapshot only when its authority tuple and local poll are current. A failed verification
     * withdraws the existing grant; stale or superseded responses cannot restore it. When a newer tuple invalidates a
     * grant, this implementation does not clear the prior {@code essentialDesignated} flag, so that flag is not proof
     * that the latest authority still designates this host.
     *
     * @param activeTargetRevision current active target revision, positive when a target is active
     * @param activeControlEpoch authoritative monotonic control epoch
     * @param activeStateEpoch authoritative state snapshot epoch
     * @param state authoritative global control state
     * @param verified whether the response passed the caller's authentication, freshness and shape checks
     * @param pollSequence sequence returned by {@link #beginAuthorityPoll()}
     * @return true when the current verified authority tuple was applied
     * @throws NullPointerException if {@code state} is null
     */
    public synchronized boolean applyAuthority(long activeTargetRevision, long activeControlEpoch,
                                               long activeStateEpoch, ControlState state, boolean verified,
                                               long pollSequence) {
        Objects.requireNonNull(state, "state");
        if (pollSequence != activePollSequence) {
            return false;
        }
        if (!verified) {
            rejoinPending = true;
            authorityVerified = false;
            grant = null;
            return false;
        }
        if (activeTargetRevision < 1 || activeControlEpoch < 1 || activeStateEpoch < 0) {
            return false;
        }
        if (activeControlEpoch < controlEpoch
                || activeControlEpoch == controlEpoch && activeStateEpoch < stateEpoch) {
            return false;
        }
        if (activeControlEpoch == controlEpoch
                && (activeTargetRevision != targetRevision || state != controlState)) {
            return false;
        }
        if (activeTargetRevision != targetRevision || activeControlEpoch != controlEpoch
                || activeStateEpoch != stateEpoch || state != controlState) {
            grant = null;
        }
        targetRevision = activeTargetRevision;
        controlEpoch = activeControlEpoch;
        stateEpoch = activeStateEpoch;
        controlState = state;
        authorityVerified = true;
        rejoinPending = false;
        transportLost = false;
        lastAuthorityPollSequence = pollSequence;
        if (state == ControlState.SYSTEM_HALT) {
            haltLatch.confirmDurable(clock.instant());
        }
        return true;
    }

    /**
     * Applies a fresh authoritative no-target result and clears any prior grant. A no-target response is an explicit
     * current state, not permission to retain a grant from a formerly active target. The current implementation does
     * not clear {@code essentialDesignated}; a designation from a former grant can remain stale for halt continuation.
     *
     * @param activeControlEpoch authoritative monotonic control epoch
     * @param activeStateEpoch authoritative state snapshot epoch
     * @param state current global control state
     * @param verified whether the response passed the caller's authentication and freshness checks
     * @param pollSequence sequence returned by {@link #beginAuthorityPoll()}
     * @return true when the current no-target result was applied
     * @throws NullPointerException if {@code state} is null
     */
    public synchronized boolean applyNoTarget(long activeControlEpoch, long activeStateEpoch, ControlState state,
                                              boolean verified, long pollSequence) {
        Objects.requireNonNull(state, "state");
        if (pollSequence != activePollSequence) {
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
                || activeControlEpoch == controlEpoch && targetRevision != 0) {
            return false;
        }
        if (activeControlEpoch == controlEpoch && state != controlState) {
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
        lastAuthorityPollSequence = pollSequence;
        if (state == ControlState.SYSTEM_HALT) {
            haltLatch.confirmDurable(clock.instant());
        }
        withdrawnControlEpoch = controlEpoch;
        withdrawnStateEpoch = stateEpoch;
        return true;
    }

    /**
     * Rebinds this gate to a later incarnation of the same host identity.
     * Existing control, Themis and integrity restrictions are deliberately retained.
     *
     * @param replacement later incarnation of the same canonical component reference
     * @throws NullPointerException if {@code replacement} is null
     * @throws IllegalArgumentException if the canonical identity changes or incarnation does not increase
     */
    public synchronized void rebind(ComponentIdentity replacement) {
        Objects.requireNonNull(replacement, "replacement");
        if (!self.reference().equals(replacement.reference()) || replacement.incarnation() <= self.incarnation()) {
            throw new IllegalArgumentException("replacement identity must be a later incarnation of this host");
        }
        self = replacement;
        // A new incarnation has not yet been designated essential by Kybernetes.
        essentialDesignated = false;
        beginRejoin();
        transportLost = false;
    }

    /**
     * Applies a trusted, monotonically newer control signal from the authenticated control mesh.
     * Any old grant is invalidated before the signal becomes visible to host checks.
     *
     * @param state new system control state
     * @param epoch strictly newer control epoch
     * @return true when the signal was applied
     * @throws NullPointerException if {@code state} is null
     */
    public synchronized boolean applyControlSignal(ControlState state, long epoch) {
        Objects.requireNonNull(state, "state");
        if (epoch <= controlEpoch) {
            return false;
        }
        controlEpoch = epoch;
        controlState = state;
        grant = null;
        if (state == ControlState.SYSTEM_HALT) {
            haltLatch.latchFromControlSignal(epoch, stateEpoch, clock.instant());
        }
        return true;
    }

    /**
     * Accepts a grant only for this exact incarnation and the established current authority. This convenience form
     * binds the grant to the gate's latest known state epoch and active poll sequence.
     *
     * @param candidate candidate grant received from the authority poll
     * @return true only when the grant is current and passes every local identity, epoch, freshness and withdrawal
     *         fence
     * @throws NullPointerException if {@code candidate} is null
     */
    public synchronized boolean installGrant(PermissionGrant candidate) {
        return installGrant(candidate, stateEpoch, activePollSequence);
    }

    /**
     * Accepts a grant only from the latest verified authority poll and beyond any withdrawal fence. A latched
     * SYSTEM_HALT is an additional rejection condition, even when the same response also carries recovery proof; the
     * HTTP client then reports the grant rejected without preserving that proof. This contributes to the current
     * host-side halt-clear deadlock.
     *
     * @param candidate candidate grant for this incarnation
     * @param candidateStateEpoch snapshot epoch associated with the candidate
     * @param pollSequence poll sequence that produced the candidate
     * @return true if installed; false for stale, expired, wrong-identity, superseded or unverified authority
     * @throws NullPointerException if {@code candidate} is null
     */
    public synchronized boolean installGrant(PermissionGrant candidate, long candidateStateEpoch,
                                             long pollSequence) {
        Objects.requireNonNull(candidate, "candidate");
        Instant now = clock.instant();
        Duration lifetime = Duration.between(candidate.issuedAt(), candidate.validUntil());
        if (!authorityVerified || rejoinPending || transportLost || haltLatch.isLatched()
                || pollSequence != activePollSequence || lastAuthorityPollSequence != pollSequence
                || candidateStateEpoch != stateEpoch
                || !candidate.participant().equals(self)
                || !candidate.isCurrentAt(now, targetRevision, controlEpoch)
                || atOrBeforeWithdrawal(candidate.controlEpoch(), candidateStateEpoch)
                || lifetime.isNegative() || lifetime.compareTo(maximumGrantLifetime) > 0) {
            return false;
        }
        grant = candidate;
        essentialDesignated = candidate.essentialDesignated();
        return true;
    }

    /**
     * Immediately removes a grant after a fresh authoritative negative decision and fences older responses. It does
     * not clear the current {@code essentialDesignated} flag, which can remain stale after a no-grant decision.
     *
     * @param pollSequence sequence of the authoritative poll that produced the negative decision
     * @return true when the current poll withdrew permission
     */
    public synchronized boolean withdrawGrant(long pollSequence) {
        if (pollSequence != activePollSequence || lastAuthorityPollSequence != pollSequence || !authorityVerified) {
            return false;
        }
        grant = null;
        withdrawnControlEpoch = controlEpoch;
        withdrawnStateEpoch = stateEpoch;
        return true;
    }

    /** Prevents a delayed grant from undoing a later explicit no-permission decision at the same authority epochs. */
    private boolean atOrBeforeWithdrawal(long candidateControlEpoch, long candidateStateEpoch) {
        return withdrawnControlEpoch >= 0 && (candidateControlEpoch < withdrawnControlEpoch
                || candidateControlEpoch == withdrawnControlEpoch && candidateStateEpoch <= withdrawnStateEpoch);
    }

    /**
     * Marks a lost control connection without extending the existing grant.
     * The host may continue only until the original heartbeat deadline.
     * Local admission deliberately remains bounded by that grant; new grants still require a fresh successful poll.
     */
    public synchronized void markTransportLost() {
        transportLost = true;
    }

    /**
     * Requires a fresh authoritative read before accepting a new permission after transport returns; an old
     * in-flight poll and its grant are invalidated immediately.
     */
    public synchronized void beginRejoin() {
        rejoinPending = true;
        authorityVerified = false;
        grant = null;
        lastAuthorityPollSequence = -1;
        invalidateInFlightPolls();
    }

    /** Immediately revokes local processing when the host's Themis authority is revoked. */
    public synchronized void revokeThemisAuthority() {
        themisRevoked = true;
        grant = null;
        lastAuthorityPollSequence = -1;
        invalidateInFlightPolls();
    }

    /**
     * Clears a Themis revocation only after a trusted successful local authority refresh. The grant remains absent;
     * another current Kybernetes permission poll must install one.
     *
     * @param verified true only when Themis authority was successfully re-established
     */
    public synchronized void restoreThemisAuthority(boolean verified) {
        if (!verified) {
            return;
        }
        themisRevoked = false;
        grant = null;
    }

    /**
     * Latches local denial after evidence-integrity failure (malformed, mis-bound or identity-inconsistent authority).
     * Clearing is a separate operation and requires a fresh authoritative poll carrying verified recovery evidence.
     * The current Central producer's 16-field state response is rejected by the Agent's exact 14-field parser, so the
     * production HTTP path cannot currently deliver that evidence. Clearing the latch never reuses an earlier grant;
     * the poll fence requires a subsequent grant response.
     */
    public synchronized void reportIntegrityFailure() {
        integrityHold = true;
        grant = null;
        essentialDesignated = false;
        lastAuthorityPollSequence = -1;
        invalidateInFlightPolls();
    }

    /**
     * Reports whether a local integrity latch is currently denying work.
     *
     * @return true while integrity failure remains latched
     */
    public synchronized boolean isIntegrityHeld() {
        return integrityHold;
    }

    /**
     * Clears the integrity latch only after an authoritative recovery check. Any existing grant is discarded and the
     * poll fence is advanced, so work resumes only after a further fresh grant is installed. The current producer /
     * consumer response-shape mismatch prevents the real Central HTTP response from reaching this transition; a
     * recovery poll whose grant is rejected while SYSTEM_HALT is latched also loses its recovery proof in the client.
     *
     * @param verified whether the current authoritative response proves the recovery contract
     */
    public synchronized void clearIntegrityFailure(boolean verified) {
        if (verified) {
            integrityHold = false;
            grant = null;
            lastAuthorityPollSequence = -1;
            invalidateInFlightPolls();
        }
    }

    /** Advances the response fence after a local restriction so a delayed pre-restriction poll cannot restore state. */
    private void invalidateInFlightPolls() {
        if (activePollSequence < Long.MAX_VALUE) {
            activePollSequence++;
        } else {
            authorityVerified = false;
            rejoinPending = true;
            grant = null;
        }
    }

    /**
     * Latches a SYSTEM_HALT directive identified by a strictly newer halt epoch.
     *
     * @param haltEpoch authenticated halt epoch
     * @return true when the halt was newly latched
     */
    public synchronized boolean latchSystemHalt(long haltEpoch) {
        return latchSystemHalt(haltEpoch, Math.max(controlEpoch, 1), stateEpoch);
    }

    /**
     * Latches a protected halt directive while retaining its source authority epochs. The transport must authenticate
     * the Central source before calling this method; the strictly newer epoch check is local to this process and does
     * not validate directive age/sequence or survive restart. Transport replay guarantees are not established here.
     *
     * @param haltEpoch strictly newer halt directive epoch
     * @param sourceControlEpoch control epoch from which the directive was issued
     * @param sourceStateEpoch state snapshot epoch from which it was issued
     * @return true when the directive was newly latched
     */
    public synchronized boolean latchSystemHalt(long haltEpoch, long sourceControlEpoch, long sourceStateEpoch) {
        if (!haltLatch.latch(haltEpoch, sourceControlEpoch, sourceStateEpoch, clock.instant())) {
            return false;
        }
        grant = null;
        return true;
    }

    /**
     * Records a re-published, authenticated confirmation of the halt that is already latched. A matching same-epoch
     * confirmation refreshes the bounded window from local receipt time, so a delayed duplicate can extend essential
     * continuation; directive issuance age/sequence is not checked here. It never admits ordinary work or clears the
     * latch.
     *
     * @param haltEpoch halt epoch carried by the confirming directive
     * @return true when it confirmed the currently latched halt
     */
    public synchronized boolean confirmSystemHalt(long haltEpoch) {
        return haltLatch.confirm(haltEpoch, clock.instant());
    }

    /**
     * Reports the stored essential designation set by the most recently installed grant. It may be stale because
     * {@code applyAuthority}, {@code applyNoTarget} and {@code withdrawGrant} remove grants without resetting it.
     *
     * @return the stored designation flag; not a freshness proof for current target authority
     */
    public synchronized boolean isEssentialDesignated() {
        return essentialDesignated;
    }

    /**
     * Clears only the exact latched halt after verified recovery at a newer control epoch.
     *
     * @param haltEpoch halt epoch being cleared
     * @param clearedControlEpoch authoritative recovered control epoch
     * @param verifiedRecovery whether Central verified the applicable recovery contract
     * @return true when the exact local halt was released
     */
    public synchronized boolean clearLocalSystemHalt(long haltEpoch, long clearedControlEpoch,
                                                      boolean verifiedRecovery) {
        return clearLocalSystemHalt(haltEpoch, clearedControlEpoch, stateEpoch, verifiedRecovery);
    }

    /**
     * Clears only after a fresh poll matches the clear directive and current recovered state. The authoritative
     * poll must already have installed the recovered control tuple; a mesh clear alone cannot restore permission.
     *
     * @param haltEpoch exact halt epoch latched locally
     * @param clearedControlEpoch control epoch from the verified clear
     * @param clearedStateEpoch state epoch from the verified clear
     * @param verifiedRecovery whether the caller validated current recovery authority
     * @return true when the latch was released
     */
    public synchronized boolean clearLocalSystemHalt(long haltEpoch, long clearedControlEpoch,
                                                      long clearedStateEpoch, boolean verifiedRecovery) {
        if (!verifiedRecovery || clearedControlEpoch != controlEpoch || controlState != ControlState.NONE
                || stateEpoch < clearedStateEpoch || !authorityVerified || rejoinPending || transportLost
                || !haltLatch.clear(haltEpoch, clearedControlEpoch, clearedStateEpoch)) {
            return false;
        }
        grant = null;
        return true;
    }

    /**
     * Returns whether this host has an uncleared SYSTEM_HALT directive.
     *
     * @return true while a local halt remains latched
     */
    public synchronized boolean isLocallyHalted() {
        return haltLatch.isLatched();
    }

    /**
     * Evaluates the host's current permission immediately before admitting work.
     *
     * @param workClass operation category to admit
     * @return permit or a non-sensitive denial reason
     * @throws NullPointerException if {@code workClass} is null
     */
    public synchronized ProcessingDecision evaluate(ProcessingWorkClass workClass) {
        Objects.requireNonNull(workClass, "workClass");
        if (controlState == ControlState.SYSTEM_HALT || haltLatch.isLatched()) {
            return evaluateDuringHalt(workClass);
        }
        if (themisRevoked) {
            return deny("THEMIS_REVOKED");
        }
        if (integrityHold) {
            return deny("INTEGRITY_HOLD");
        }
        if (!authorityVerified) {
            return deny("NO_CURRENT_AUTHORITY");
        }
        if (rejoinPending) {
            return deny("REJOIN_NOT_VERIFIED");
        }
        if (grant == null) {
            return deny("NO_PERMISSION_GRANT");
        }
        Instant now = clock.instant();
        if (!grant.isCurrentAt(now, targetRevision, controlEpoch)) {
            return deny("PERMISSION_EXPIRED_OR_STALE");
        }
        if (controlState == ControlState.HOLD_GLOBAL && workClass != ProcessingWorkClass.ESSENTIAL) {
            return deny("GLOBAL_HOLD");
        }
        if (!scopeAllows(grant.scope(), workClass)) {
            return deny("PERMISSION_SCOPE_DENIED");
        }
        try {
            if (!readiness.readyFor(workClass)) {
                return deny("LOCAL_NOT_READY");
            }
            if (!authorizer.permits(workClass)) {
                return deny("THEMIS_DENY");
            }
        } catch (RuntimeException exception) {
            return deny("LOCAL_POLICY_UNAVAILABLE");
        }
        return new ProcessingDecision(true, "PERMITTED");
    }

    /** Admits only bounded ESSENTIAL work during SYSTEM_HALT; see the class documentation. */
    private ProcessingDecision evaluateDuringHalt(ProcessingWorkClass workClass) {
        if (workClass != ProcessingWorkClass.ESSENTIAL) {
            return deny("SYSTEM_HALT");
        }
        if (themisRevoked) {
            return deny("THEMIS_REVOKED");
        }
        if (integrityHold) {
            return deny("INTEGRITY_HOLD");
        }
        Instant now = clock.instant();
        boolean currentEssentialGrant = !haltLatch.isLatched() && authorityVerified && !rejoinPending && grant != null
                && grant.scope() == PermissionScope.ESSENTIAL && grant.isCurrentAt(now, targetRevision, controlEpoch);
        boolean confirmedContinuation = essentialDesignated && haltLatch.confirmedWithin(now, maximumGrantLifetime);
        if (!currentEssentialGrant && !confirmedContinuation) {
            return deny("SYSTEM_HALT");
        }
        try {
            if (!readiness.readyFor(workClass)) {
                return deny("LOCAL_NOT_READY");
            }
            if (!authorizer.permits(workClass)) {
                return deny("THEMIS_DENY");
            }
        } catch (RuntimeException exception) {
            return deny("LOCAL_POLICY_UNAVAILABLE");
        }
        return new ProcessingDecision(true, "ESSENTIAL_DURING_SYSTEM_HALT");
    }

    /** Maps grant scope to work class; policy evaluation remains a separate required gate after this bound. */
    private static boolean scopeAllows(PermissionScope scope, ProcessingWorkClass workClass) {
        return switch (scope) {
            case WITHHELD -> false;
            case INGRESS_ONLY -> workClass == ProcessingWorkClass.INGRESS;
            case ESSENTIAL -> workClass == ProcessingWorkClass.ESSENTIAL;
            case NORMAL -> true;
        };
    }

    /** Produces a safe denial without embedding identity, request data, or exception messages. */
    private static ProcessingDecision deny(String reason) {
        return new ProcessingDecision(false, reason);
    }
}