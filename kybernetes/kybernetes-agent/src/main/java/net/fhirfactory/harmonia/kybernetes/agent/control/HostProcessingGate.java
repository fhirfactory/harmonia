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
 * <p>Authoritative no-target, no-grant and superseding authority decisions clear the retained essential designation.
 * Transport loss and authenticated halt signals preserve it only for the bounded continuation window. While a halt
 * is active, a newly installed grant must be ESSENTIAL-scoped; NORMAL and INGRESS grants cannot cross the latch.</p>
 *
 * <p>Halt directives are authenticated by the transport and checked here for monotonically newer issue time within
 * the local continuation bound. The latch is process-local and is not reconstructed across restart; durable recovery
 * and Central grant fencing remain Kybernetes Central responsibilities.</p>
 */
public final class HostProcessingGate {
    private final Clock clock;
    private final Duration maximumGrantLifetime;
    private final LocalProcessingReadiness readiness;
    private final ProcessingAuthorizer authorizer;
    private final HostAuthorityState authorityState;
    private boolean themisRevoked;
    private boolean integrityHold;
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
        Objects.requireNonNull(self, "self");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumGrantLifetime = Objects.requireNonNull(maximumGrantLifetime, "maximumGrantLifetime");
        this.readiness = Objects.requireNonNull(readiness, "readiness");
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        this.authorityState = new HostAuthorityState(self, clock, maximumGrantLifetime);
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
        return authorityState.beginAuthorityPoll();
    }

    /**
     * Returns whether a response still belongs to the newest in-flight poll.
     *
     * @param pollSequence sequence captured when the request began
     * @return true only while no later poll or local revocation has superseded that sequence
     */
    public synchronized boolean isLatestAuthorityPoll(long pollSequence) {
        return authorityState.isLatestAuthorityPoll(pollSequence);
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
        return authorityState.applyAuthority(activeTargetRevision, activeControlEpoch, authorityState.stateEpoch(),
                state, verified, authorityState.currentSequence(), haltLatch);
    }

    /**
     * Applies a verified snapshot only when its authority tuple and local poll are current. A failed verification
     * withdraws the existing grant; stale or superseded responses cannot restore it. A changed tuple also removes the
     * prior essential designation until a grant for the new authority is installed.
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
        return authorityState.applyAuthority(activeTargetRevision, activeControlEpoch, activeStateEpoch, state,
                verified, pollSequence, haltLatch);
    }

    /**
     * Applies a fresh authoritative no-target result and clears any prior grant. A no-target response is an explicit
     * current state, not permission to retain a grant or essential designation from a formerly active target.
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
        return authorityState.applyNoTarget(activeControlEpoch, activeStateEpoch, state, verified, pollSequence,
                haltLatch);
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
        authorityState.rebind(replacement);
    }

    /**
     * Applies a trusted, monotonically newer control signal from the authenticated control mesh.
     * Any old grant is invalidated before the signal becomes visible to host checks.
     *
     * @param state new system control state
     * @param epoch strictly newer control epoch
     * @param issuedAt source issue time of the authenticated control directive
     * @return true when the signal was applied
     * @throws NullPointerException if an argument is null
     */
    public synchronized boolean applyControlSignal(ControlState state, long epoch, Instant issuedAt) {
        return authorityState.applyControlSignal(state, epoch, issuedAt, haltLatch);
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
        return authorityState.installGrant(candidate, authorityState.stateEpoch(), authorityState.currentSequence(),
                haltLatch);
    }

    /**
     * Accepts a grant only from the latest verified authority poll and beyond any withdrawal fence. During HOLD_GLOBAL
     * or a durable/database-independent SYSTEM_HALT, only an ESSENTIAL-scoped grant is accepted; installing one
     * updates the retained designation but does not clear a halt.
     *
     * @param candidate candidate grant for this incarnation
     * @param candidateStateEpoch snapshot epoch associated with the candidate
     * @param pollSequence poll sequence that produced the candidate
     * @return true if installed; false for stale, expired, wrong-identity, superseded or unverified authority
     * @throws NullPointerException if {@code candidate} is null
     */
    public synchronized boolean installGrant(PermissionGrant candidate, long candidateStateEpoch,
                                             long pollSequence) {
        return authorityState.installGrant(candidate, candidateStateEpoch, pollSequence, haltLatch);
    }

    /** Returns the bounded non-sensitive reason for the latest rejected grant candidate. */
    public synchronized String lastGrantRejectionReason() {
        return authorityState.lastGrantRejectionReason();
    }

    /** Returns the current bounded grant scope for local operational diagnostics. */
    public synchronized String currentGrantScope() {
        return authorityState.grantScope();
    }

    /**
     * Immediately removes a grant and its essential designation after a fresh authoritative negative decision, and
     * fences older responses.
     *
     * @param pollSequence sequence of the authoritative poll that produced the negative decision
     * @return true when the current poll withdrew permission
     */
    public synchronized boolean withdrawGrant(long pollSequence) {
        return authorityState.withdrawGrant(pollSequence);
    }

    /** Withdraws permission using the authoritative read time associated with the accepted response. */
    public synchronized boolean withdrawGrant(long pollSequence, Instant observedAt) {
        return authorityState.withdrawGrant(pollSequence, observedAt);
    }

    /**
     * Marks a lost control connection without extending the existing grant.
     * The host may continue only until the original heartbeat deadline.
     * Local admission deliberately remains bounded by that grant; new grants still require a fresh successful poll.
     */
    public synchronized void markTransportLost() {
        authorityState.markTransportLost();
    }

    /**
     * Requires a fresh authoritative read before accepting a new permission after transport returns; an old
     * in-flight poll and its grant are invalidated immediately.
     */
    public synchronized void beginRejoin() {
        authorityState.beginRejoin();
    }

    /** Immediately revokes local processing when the host's Themis authority is revoked. */
    public synchronized void revokeThemisAuthority() {
        themisRevoked = true;
        authorityState.invalidateForThemisRevocation();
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
        authorityState.discardGrant();
    }

    /**
     * Latches local denial after evidence-integrity failure (malformed, mis-bound or identity-inconsistent authority).
     * Clearing is a separate operation and requires a fresh authoritative poll carrying verified recovery evidence.
     * Clearing the latch never reuses an earlier grant; the poll fence requires a subsequent grant response.
     */
    public synchronized void reportIntegrityFailure() {
        integrityHold = true;
        authorityState.reportIntegrityFailure();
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
     * poll fence is advanced, so work resumes only after a further fresh grant is installed.
     *
     * @param verified whether the current authoritative response proves the recovery contract
     */
    public synchronized void clearIntegrityFailure(boolean verified) {
        if (verified) {
            integrityHold = false;
            authorityState.clearIntegrityFailure();
        }
    }

    /**
     * Latches a protected halt directive only when its halt epoch is newer and its issue time is current within the
     * host's continuation bound. The transport must authenticate the Central source before calling this method.
     *
     * @param haltEpoch strictly newer halt directive epoch
     * @param sourceControlEpoch control epoch from which the directive was issued
     * @param sourceStateEpoch state snapshot epoch from which it was issued
     * @param issuedAt source issue time of the directive
     * @return true when the directive was newly latched
     */
    public synchronized boolean latchSystemHalt(long haltEpoch, long sourceControlEpoch, long sourceStateEpoch,
                                               Instant issuedAt) {
        if (!haltLatch.latch(haltEpoch, sourceControlEpoch, sourceStateEpoch, issuedAt, clock.instant(),
                maximumGrantLifetime)) {
            return false;
        }
        authorityState.discardGrant();
        return true;
    }

    /**
     * Records an authenticated confirmation only when it names the current halt, has a strictly newer issue time than
     * the previous accepted directive, and remains within the continuation bound. Delayed duplicates cannot extend
     * essential continuation. Confirmation never admits ordinary work or clears the latch.
     *
     * @param haltEpoch halt epoch carried by the confirming directive
     * @param issuedAt source issue time of the confirming directive
     * @return true when it confirmed the currently latched halt
     */
    public synchronized boolean confirmSystemHalt(long haltEpoch, Instant issuedAt) {
        return haltLatch.confirm(haltEpoch, issuedAt, clock.instant(), maximumGrantLifetime);
    }

    /**
     * Reports the retained designation from a current grant or the last valid designation preserved for bounded
     * halt continuation. Authoritative no-target, no-grant, tuple-change, rebind, and integrity-failure transitions
     * clear it; transport loss and halt signals do not.
     *
     * @return whether the gate currently retains an essential designation
     */
    public synchronized boolean isEssentialDesignated() {
        return authorityState.isEssentialDesignated();
    }

    /** Returns the exact control decision epoch last applied from authoritative host state. */
    public synchronized long currentControlEpoch() {
        return authorityState.controlEpoch();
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
        return clearLocalSystemHalt(haltEpoch, clearedControlEpoch, authorityState.stateEpoch(), verifiedRecovery);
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
        if (!verifiedRecovery || !authorityState.hasCurrentAuthority(clearedControlEpoch, clearedStateEpoch)
                || !haltLatch.clear(haltEpoch, clearedControlEpoch, clearedStateEpoch)) {
            return false;
        }
        authorityState.discardGrant();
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
        return HostProcessingDecisionEvaluator.evaluate(workClass, authorityState.controlState(),
                authorityState.grant(), authorityState.isAuthorityVerified(), authorityState.isRejoinPending(),
                themisRevoked, integrityHold, authorityState.isEssentialDesignated(), authorityState.targetRevision(),
                authorityState.controlEpoch(), clock, maximumGrantLifetime, readiness, authorizer, haltLatch);
    }
}