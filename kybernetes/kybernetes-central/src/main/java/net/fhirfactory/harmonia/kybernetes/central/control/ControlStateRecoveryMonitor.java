/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;

/**
 * The single path through which a restrictive control state ({@code HOLD_GLOBAL} or a durable {@code SYSTEM_HALT})
 * returns to {@code NONE}.
 *
 * <p><b>Automatic recovery is evidence-dependent.</b> The CentralEngine calls {@link #check} after each fresh
 * authoritative refresh. A state is cleared only when the injected {@link ControlRecoveryVerifier} establishes the
 * complete cause-specific recovery contract. Repository-authority Themis causes can use Themis's current readiness
 * facts; audit-capture causes remain unresolved because the existing Themis/Kleio contracts provide no evidence that
 * capture has recovered. A fresh Themis heartbeat alone is never sufficient.</p>
 *
 * <p><b>Operator reassessment.</b> {@link #reassess} lets a Themis-authorised operator ask for verification now, for
 * example after repairing a dependency. It runs exactly the same verifier against a fresh snapshot; it cannot clear a
 * state that automatic recovery would not clear, and it never substitutes the caller's assertion for evidence.</p>
 *
 * <p><b>Epoch binding.</b> A clear is always submitted at the control epoch of the snapshot that was verified. If a
 * later restriction raised the epoch in the meantime, the store rejects the clear as stale, so verification of an
 * earlier state can never clear a later restriction. An operator whose expected epoch differs from the verified epoch
 * is told the epoch is stale and nothing changes.</p>
 *
 * <p><b>Failure behaviour.</b> A verifier exception or unmet condition leaves the restriction in place. Store failures
 * are reported as UNRESOLVED by {@link JdbcControlStateStore}; callers must not infer a cleared state from them.</p>
 */
public final class ControlStateRecoveryMonitor {
    private static final String AUTOMATIC_ACTOR = "kybernetes.automatic-recovery";
    private final JdbcControlStateStore store;
    private final ControlRecoveryVerifier verifier;
    private final Clock clock;

    /**
     * Binds the authoritative control store and fail-closed service recovery verifier.
     *
     * @param store durable control-state store
     * @param verifier complete current-evidence recovery predicate
     * @param clock trusted evaluation clock
     * @throws NullPointerException if a dependency is null
     */
    public ControlStateRecoveryMonitor(JdbcControlStateStore store,
                                       ControlRecoveryVerifier verifier, Clock clock) {
        this.store = Objects.requireNonNull(store, "store");
        this.verifier = Objects.requireNonNull(verifier, "verifier");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Performs one bounded automatic recovery attempt from a fresh coherent source snapshot.
     *
     * @param source fresh current-writer snapshot
     * @return the store result when a clear was submitted; {@code null} when nothing is restricted or the recovery
     *         contract is not yet verified
     * @throws NullPointerException if {@code source} is null
     */
    public ControlStateResult check(ControlPlaneStateSnapshot source) {
        Objects.requireNonNull(source, "source");
        if (!restricted(source)) {
            return null;
        }
        var current = prepare(source);
        if (!current.getAsBoolean()) {
            return null;
        }
        long epoch = source.authority().controlEpoch();
        String recoveryIdentity = "Kybernetes.Recovery:" + epoch + ":" + source.currentState().stateEpoch();
        UUID operationId = UUID.nameUUIDFromBytes(recoveryIdentity.getBytes(StandardCharsets.UTF_8));
        return store.clearAfterVerifiedRecovery(operationId, epoch, AUTOMATIC_ACTOR, current);
    }

    /**
     * Operator-initiated reassessment: verifies the same recovery contract now and clears only if it is satisfied.
     *
     * @param operationId caller idempotency key
     * @param expectedEpoch control epoch the operator believes is current
     * @param actorId attributable operator actor identity
     * @param source fresh current-writer snapshot read for this request
     * @return APPLIED when cleared (or already clear), REJECTED with a reason when not verified or stale, or the
     *         store's UNRESOLVED outcome
     * @throws NullPointerException if operation identity, actor, or source snapshot is null
     */
    public ControlStateResult reassess(UUID operationId, long expectedEpoch, String actorId,
                                       ControlPlaneStateSnapshot source) {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(actorId, "actorId");
        Objects.requireNonNull(source, "source");
        ControlState state = source.authority().controlState();
        long epoch = source.authority().controlEpoch();
        if (expectedEpoch != epoch) {
            return new ControlStateResult(ControlStateResult.Status.REJECTED, operationId, state, epoch,
                    "STALE_CONTROL_EPOCH");
        }
        if (!restricted(source)) {
            return new ControlStateResult(ControlStateResult.Status.APPLIED, operationId, state, epoch,
                    "NO_STATE_CHANGE");
        }
        var current = prepare(source);
        if (!current.getAsBoolean()) {
            return new ControlStateResult(ControlStateResult.Status.REJECTED, operationId, state, epoch,
                    "RECOVERY_NOT_VERIFIED");
        }
        return store.clearAfterVerifiedRecovery(operationId, epoch, actorId, current);
    }

    private boolean restricted(ControlPlaneStateSnapshot source) {
        return source.authority().controlState() != ControlState.NONE
                && source.currentState().isCurrentAt(clock.instant());
    }

    /** Bind the same evidence to admission and the last local check before commit. */
    private java.util.function.BooleanSupplier prepare(ControlPlaneStateSnapshot source) {
        try {
            var evidence = verifier.prepare(source);
            return () -> {
                try {
                    return evidence.getAsBoolean() && restricted(source)
                            && source.authority().validUntil().isAfter(clock.instant());
                } catch (RuntimeException unavailable) {
                    return false;
                }
            };
        } catch (RuntimeException unavailable) {
            return () -> false;
        }
    }
}
