/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite.authority;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.datatypes.HeartbeatVerificationResult;
import net.fhirfactory.harmonia.themis.core.heartbeat.valuesets.HeartbeatVerificationStatus;
import net.fhirfactory.harmonia.themis.core.passport.PassportCurrency;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotVerificationException;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotVerifier;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/**
 * Atomically tracks registration, a fully verified repository snapshot, and current Central currency for all local
 * decisions. Signed heartbeats must be trusted, monotonic and match the active snapshot; changed revision, rollback,
 * stale currency or failed trust blocks use until a complete matching snapshot and heartbeat are re-established.
 * Immutable state replacement through compare-and-set keeps readers from observing a partially activated pair.
 */
public final class SatelliteAuthorityState implements PassportCurrency {
    private final Set<String> trustedCentralNodeIds;
    private final Duration disconnectedOperationBound;
    private final Clock clock;
    private final AtomicReference<StateSnapshot> state = new AtomicReference<>(StateSnapshot.initial());

    /**
     * Configures trusted Central node identities, maximum disconnected operation time and a trusted clock.
     *
     * @param trustedCentralNodeIds non-empty allowlist of Central node identifiers
     * @param disconnectedOperationBound positive maximum age for using the last verified heartbeat
     * @param clock trusted timestamp source used to enforce the disconnected bound
     * @throws NullPointerException if a required configuration value is {@code null}
     * @throws IllegalArgumentException if the node set is empty/malformed or the bound is not positive
     */
    public SatelliteAuthorityState(Set<String> trustedCentralNodeIds,
                                   Duration disconnectedOperationBound,
                                   Clock clock) {
        this.trustedCentralNodeIds = Set.copyOf(Objects.requireNonNull(trustedCentralNodeIds, "trustedCentralNodeIds"));
        if (this.trustedCentralNodeIds.isEmpty()) {
            throw new IllegalArgumentException("at least one Central node must be configured as trusted");
        }
        if (this.trustedCentralNodeIds.stream().anyMatch(nodeId -> nodeId == null
                || !nodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))) {
            throw new IllegalArgumentException("trusted Central node identifiers have an invalid format");
        }
        this.disconnectedOperationBound = Objects.requireNonNull(disconnectedOperationBound,
                "disconnectedOperationBound");
        if (disconnectedOperationBound.isZero() || disconnectedOperationBound.isNegative()) {
            throw new IllegalArgumentException("disconnectedOperationBound must be positive");
        }
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Marks the remote Central registration as accepted while discarding prior active content and heartbeat state.
     * This transition alone never enables decisions; a verified matching heartbeat and full snapshot are still needed.
     */
    public void markRegistered() {
        state.updateAndGet(current -> current.withRegistration(true));
    }

    /**
     * Verifies the heartbeat signature/freshness and configured Central identity, then atomically applies only
     * monotonic revision, Passport epoch and revocation state. Any trust or rollback failure blocks local use.
     *
     * @param signed signed heartbeat received from Central
     * @param verifier configured verifier for heartbeat trust and freshness
     * @return true when verified heartbeat state was accepted into the local state snapshot
     */
    public boolean applyHeartbeat(SignedCentralHeartbeat signed, CentralHeartbeatVerifier verifier) {
        HeartbeatVerificationResult result = verifier.verify(signed);
        if (result.status() != HeartbeatVerificationStatus.VALID) {
            block();
            return false;
        }
        CentralAuthorityHeartbeat heartbeat = result.verifiedHeartbeat().orElseThrow();
        if (!trustedCentralNodeIds.contains(heartbeat.centralNodeId())) {
            block();
            return false;
        }
        while (true) {
            StateSnapshot current = state.get();
            if (!current.registered()) {
                return false;
            }
            if (current.heartbeat() != null && !monotonic(current.heartbeat(), heartbeat)) {
                state.set(current.withState(AuthorityState.BLOCKED));
                return false;
            }
            AuthorityState nextState = matchesSnapshot(current.revision(), heartbeat.repositoryRevision())
                    ? AuthorityState.OPERATIONAL : AuthorityState.BLOCKED;
            StateSnapshot next = current.withHeartbeat(heartbeat, nextState);
            if (state.compareAndSet(current, next)) {
                return true;
            }
        }
    }

    /**
     * Verifies the complete snapshot before a compare-and-set activation, rejecting rollback, same-number digest
     * substitution and mismatch with the latest heartbeat. It becomes operational only if a fresh matching heartbeat
     * is already present; otherwise the verified content remains blocked pending currency confirmation.
     *
     * @param snapshot full signed repository snapshot candidate
     * @param verifier trust, signature and whole-policy verification boundary
     * @return true when the verified snapshot was accepted as current local content
     */
    public boolean activateSnapshot(SignedSnapshot snapshot, SnapshotVerifier verifier) {
        PolicyRepositoryContent content;
        try {
            content = verifier.verify(snapshot);
        } catch (SnapshotVerificationException | RuntimeException invalid) {
            block();
            return false;
        }
        while (true) {
            StateSnapshot current = state.get();
            if (!current.registered()) {
                return false;
            }
            if (current.revision() != null) {
                if (snapshot.revision().number() < current.revision().number()) {
                    block();
                    return false;
                }
                if (snapshot.revision().number() == current.revision().number()
                        && !snapshot.revision().contentSha256().equals(current.revision().contentSha256())) {
                    block();
                    return false;
                }
            }
            if (current.heartbeat() != null
                    && !matchesSnapshot(snapshot.revision(), current.heartbeat().repositoryRevision())) {
                state.set(current.withState(AuthorityState.BLOCKED));
                return false;
            }
            AuthorityState nextState = current.heartbeat() != null && heartbeatFresh(current.heartbeat())
                    && matchesSnapshot(snapshot.revision(), current.heartbeat().repositoryRevision())
                    ? AuthorityState.OPERATIONAL : AuthorityState.BLOCKED;
            StateSnapshot next = current.withSnapshot(content, snapshot.revision(), nextState);
            if (state.compareAndSet(current, next)) {
                return true;
            }
        }
    }

    /**
     * Returns the current state and atomically blocks OPERATIONAL use if the last heartbeat exceeds the disconnected bound.
     *
     * @return registered, blocked or operational state after freshness enforcement
     */
    public AuthorityState state() {
        StateSnapshot current = state.get();
        if (current.state() == AuthorityState.OPERATIONAL
                && (current.heartbeat() == null || !heartbeatFresh(current.heartbeat()))) {
            block();
            return AuthorityState.BLOCKED;
        }
        return state.get().state();
    }

    /**
     * Returns active policy content only while the whole authority snapshot remains operational and fresh.
     *
     * @return current complete content or {@code null} when local authority is withheld
     */
    public PolicyRepositoryContent activeContent() {
        return state() == AuthorityState.OPERATIONAL ? state.get().content() : null;
    }

    /**
     * Returns the revision paired with active content only while local authority is operational.
     *
     * @return active revision or {@code null} when authority is withheld
     */
    public RepositoryRevision activeRevision() {
        return state() == AuthorityState.OPERATIONAL ? state.get().revision() : null;
    }

    /**
     * Captures policy and revision as one immutable pair for a decision, enforcing registration and heartbeat age.
     *
     * @return a consistent active authority pair, or empty when any prerequisite is unavailable
     */
    public Optional<LocalPolicyAuthority> activeAuthority() {
        StateSnapshot current = state.get();
        if (current.state() != AuthorityState.OPERATIONAL || current.content() == null
                || current.revision() == null || current.heartbeat() == null
                || !heartbeatFresh(current.heartbeat())) {
            state.set(current.withState(current.registered() ? AuthorityState.BLOCKED : AuthorityState.UNREGISTERED));
            return Optional.empty();
        }
        return Optional.of(new LocalPolicyAuthority(current.content(), current.revision()));
    }

    /**
     * Returns the latest verified sequence even while blocked so polling does not treat an unverified claim as current.
     *
     * @return last verified revision number, or zero before any snapshot was activated
     */
    public long lastKnownRevisionNumber() {
        RepositoryRevision revision = state.get().revision();
        return revision == null ? 0 : revision.number();
    }

    /**
     * Returns the last activated revision and digest for conditional polling, even while decision use is blocked.
     *
     * @return last verified snapshot revision or {@code null} before initial activation
     */
    public RepositoryRevision lastKnownRevision() {
        return state.get().revision();
    }

    /**
     * Checks local revocation set and Passport epoch only when Central currency remains fresh and operational.
     *
     * @param passport verified Passport claims to compare with local heartbeat state
     * @return current, revoked, stale or unavailable status; only current permits evaluation to continue
     */
    @Override
    public PassportCurrencyStatus check(Passport passport) {
        if (passport == null) {
            return PassportCurrencyStatus.UNAVAILABLE;
        }
        StateSnapshot current = state.get();
        if (current.state() != AuthorityState.OPERATIONAL || current.heartbeat() == null
                || !heartbeatFresh(current.heartbeat())) {
            return PassportCurrencyStatus.UNAVAILABLE;
        }
        if (current.revokedPassportIds().contains(passport.passportId())) {
            return PassportCurrencyStatus.REVOKED;
        }
        if (passport.authorityEpoch() != current.passportAuthorityEpoch()) {
            return PassportCurrencyStatus.STALE;
        }
        return PassportCurrencyStatus.CURRENT;
    }

    /** Explicitly blocks active decisions after a transport, integrity or authority failure. */
    public void block() {
        state.updateAndGet(current -> current.withState(current.registered()
                ? AuthorityState.BLOCKED : AuthorityState.UNREGISTERED));
    }

    private boolean heartbeatFresh(CentralAuthorityHeartbeat heartbeat) {
        Instant expiresAt;
        try {
            expiresAt = heartbeat.issuedAt().plus(disconnectedOperationBound);
        } catch (RuntimeException overflow) {
            return false;
        }
        try {
            return clock.instant().isBefore(expiresAt);
        } catch (RuntimeException unavailableClock) {
            return false;
        }
    }

    private static boolean monotonic(CentralAuthorityHeartbeat previous, CentralAuthorityHeartbeat next) {
        if (next.repositoryRevision().number() < previous.repositoryRevision().number()
                || next.passportAuthorityEpoch() < previous.passportAuthorityEpoch()
                || next.revocationSequence() < previous.revocationSequence()) {
            return false;
        }
        if (next.repositoryRevision().number() == previous.repositoryRevision().number()
                && !next.repositoryRevision().contentSha256().equals(previous.repositoryRevision().contentSha256())) {
            return false;
        }
        return next.revocationSequence() != previous.revocationSequence()
                || next.revokedPassportIds().equals(previous.revokedPassportIds());
    }

    private static boolean matchesSnapshot(RepositoryRevision snapshot, RepositoryRevision heartbeat) {
        return snapshot != null && snapshot.number() == heartbeat.number()
                && snapshot.contentSha256().equals(heartbeat.contentSha256());
    }

    private record StateSnapshot(
            AuthorityState state,
            boolean registered,
            PolicyRepositoryContent content,
            RepositoryRevision revision,
            CentralAuthorityHeartbeat heartbeat,
            long passportAuthorityEpoch,
            long revocationSequence,
            Set<UUID> revokedPassportIds) {
        private static StateSnapshot initial() {
            return new StateSnapshot(AuthorityState.UNREGISTERED, false, null, null,
                    null, 0, 0, Set.of());
        }

        private StateSnapshot withRegistration(boolean isRegistered) {
            return isRegistered
                    ? new StateSnapshot(AuthorityState.BLOCKED, true, null, null, null, 0, 0, Set.of())
                    : initial();
        }

        private StateSnapshot withState(AuthorityState newState) {
            return new StateSnapshot(newState, registered, content, revision, heartbeat,
                    passportAuthorityEpoch, revocationSequence, revokedPassportIds);
        }

        private StateSnapshot withHeartbeat(CentralAuthorityHeartbeat newHeartbeat, AuthorityState newState) {
            return new StateSnapshot(newState, registered, content, revision, newHeartbeat,
                    newHeartbeat.passportAuthorityEpoch(), newHeartbeat.revocationSequence(),
                    newHeartbeat.revokedPassportIds());
        }

        private StateSnapshot withSnapshot(PolicyRepositoryContent newContent,
                                           RepositoryRevision newRevision,
                                           AuthorityState newState) {
            return new StateSnapshot(newState, registered, newContent, newRevision, heartbeat,
                    passportAuthorityEpoch, revocationSequence, revokedPassportIds);
        }
    }
}