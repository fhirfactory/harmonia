/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.sql.SQLException;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;

/**
 * Adapts Themis integrity HOLD requests to the existing PostgreSQL control
 * store and cache-invalidation mesh. Themis cannot assert SYSTEM_HALT; DR-3
 * reserves that trigger for independently qualified PostgreSQL pair loss.
 *
 * <p>Each request is recorded with its Themis reason code as an attributable cause (DR-8.3). A repeated reason
 * re-asserts the same cause and still advances the epoch, so recovery that was being verified concurrently cannot
 * clear it. While a SYSTEM_HALT is in force the cause is recorded and the halt is retained.</p>
 */
public final class KybernetesThemisControlSink implements ControlSignalSink {
    private static final String ACTOR = "themis-control";
    private final String centralId;
    private final JdbcControlStateStore controlStates;
    private final Supplier<Long> stateEpoch;
    private final Supplier<Long> targetRevision;
    private final ControlChangePublisher publisher;
    private final Runnable localInvalidation;
    private final Clock clock;

    /**
     * Binds the existing Themis signal, persisted control state and protected invalidation transport.
     *
     * @param centralId identity used to attribute emitted notices
     * @param controlStates durable restrictive-state and cause store
     * @param stateEpoch current authoritative state epoch supplier
     * @param targetRevision current target revision supplier
     * @param publisher protected peer invalidation publisher
     * @param localInvalidation callback that discards this Central's cache before publication
     * @param clock trusted timestamp source
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if {@code centralId} is malformed
     */
    public KybernetesThemisControlSink(String centralId, JdbcControlStateStore controlStates,
                                       Supplier<Long> stateEpoch, Supplier<Long> targetRevision,
                                       ControlChangePublisher publisher, Runnable localInvalidation, Clock clock) {
        this.centralId = Objects.requireNonNull(centralId, "centralId");
        this.controlStates = Objects.requireNonNull(controlStates, "controlStates");
        this.stateEpoch = Objects.requireNonNull(stateEpoch, "stateEpoch");
        this.targetRevision = Objects.requireNonNull(targetRevision, "targetRevision");
        this.publisher = Objects.requireNonNull(publisher, "publisher");
        this.localInvalidation = Objects.requireNonNull(localInvalidation, "localInvalidation");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!centralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("Central identity is malformed");
        }
    }

    /**
     * Persists only Themis-authorised global holds; SYSTEM_HALT remains PostgreSQL-pair-qualified. Durable persistence
     * occurs before cache invalidation and advisory publication, so notice-delivery failure cannot undo the hold.
     *
     * @param signal existing Themis control signal; only {@code HOLD_GLOBAL} is accepted
     * @param reasonCode attributed safe cause code supplied by Themis
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if the reason is malformed or the signal is not {@code HOLD_GLOBAL}
     * @throws IllegalStateException if persistence is unresolved or the durable hold's notice is not delivered
     */
    @Override
    public void request(ControlSignal signal, String reasonCode) {
        request(UUID.randomUUID(), signal, reasonCode);
    }

    /** Retry a missing acknowledgement under the original durable control operation identity. */
    @Override public void request(UUID operation, ControlSignal signal, String reasonCode) {
        Objects.requireNonNull(operation);
        Objects.requireNonNull(signal, "signal");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("control reason is malformed");
        }
        if (signal != ControlSignal.HOLD_GLOBAL) {
            throw new IllegalArgumentException("SYSTEM_HALT_REQUIRES_POSTGRESQL_PAIR_LOSS");
        }
        record(operation, reasonCode, ACTOR, () -> true);
    }

    /** Return only a durable, exactly correlated result after local invalidation and peer notification. */
    long record(UUID operation, String reasonCode, String actor, java.util.function.BooleanSupplier eligible) {
        ControlStateResult result;
        try {
            // DR-8.3: the Themis reason is recorded as an attributable cause with its own epoch advance, so recovery
            // must later evidence resolution of this specific condition.
            result = controlStates.recordThemisCause(operation, reasonCode, actor, eligible);
        } catch (Exception unavailable) {
            throw new IllegalStateException("THEMIS_CONTROL_SIGNAL_UNRESOLVED");
        }
        if (result.status() != ControlStateResult.Status.APPLIED
                || result.state() != ControlState.HOLD_GLOBAL && result.state() != ControlState.SYSTEM_HALT) {
            throw new IllegalStateException("THEMIS_HOLD_UNRESOLVED_" + result.reasonCode());
        }
        // The hold is now durable in PostgreSQL. Invalidate this Central's cache first so that nothing after this
        // point (notice construction or peer publication) can leave this Central serving pre-hold permission.
        localInvalidation.run();
        try {
            publisher.publish(notice(result.controlEpoch(), reasonCode));
            return result.controlEpoch();
        } catch (Exception undelivered) {
            // Peers converge on the durable hold at their next authoritative read or lease expiry; the caller is
            // told that the hold is persisted but that the advisory notice was not delivered.
            throw new IllegalStateException("THEMIS_HOLD_PERSISTED_NOTICE_UNDELIVERED");
        }
    }

    /** Builds the advisory notice; an absent or non-positive target revision is carried as "no target". */
    private StateChangeNotice notice(long controlEpoch, String reasonCode) {
        Long revision = targetRevision.get();
        Long epoch = stateEpoch.get();
        return new StateChangeNotice(UUID.randomUUID(), centralId, revision == null || revision < 1 ? null : revision,
                epoch == null ? 0 : Math.max(0, epoch), controlEpoch, clock.instant(), reasonCode);
    }

    /** Existing protected cache-notice publication boundary. */
    @FunctionalInterface
    public interface ControlChangePublisher {
        /**
         * Publishes one non-authoritative cache invalidation after the durable hold was recorded.
         *
         * @param notice bounded state-change notice
         * @throws Exception if the protected peer transport cannot deliver the notice
         */
        void publish(StateChangeNotice notice) throws Exception;
    }
}