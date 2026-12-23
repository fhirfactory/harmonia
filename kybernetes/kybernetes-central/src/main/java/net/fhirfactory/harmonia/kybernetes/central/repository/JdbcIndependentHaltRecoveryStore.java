/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;

/**
 * Owns durable independent-halt recovery and control-operation outcome resolution. It reuses the control store's
 * serializable connection, row locking, operation identity and result mapping; recovery never clears a durable
 * restriction or active cause.
 */
final class JdbcIndependentHaltRecoveryStore {
    private final JdbcControlStateStore controlStates;

    /** Binds the existing control-state transaction and idempotency operations. */
    JdbcIndependentHaltRecoveryStore(JdbcControlStateStore controlStates) {
        this.controlStates = Objects.requireNonNull(controlStates, "controlStates");
    }

    /** Applies a verified recovery epoch CAS and resolves uncertain outcomes by the same durable operation ID. */
    ControlStateResult record(UUID operationId, long expectedEpoch, String actorId, boolean verified) {
        Objects.requireNonNull(operationId, "operationId");
        if (expectedEpoch < 1 || !JdbcControlStateStore.validActor(actorId)) {
            throw new IllegalArgumentException("independent recovery operation metadata is malformed");
        }
        JdbcControlStateStore.Change change = new JdbcControlStateStore.Change(operationId, expectedEpoch, false,
                ControlState.NONE, actorId, "INDEPENDENT_HALT_RECOVERY", false, verified, Set.of(), Set.of(), null,
                null);
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return recordOnce(change);
            } catch (SQLException failure) {
                JdbcControlStateStore.Resolution resolution = resolveLocked(operationId);
                if (resolution.row() != null) {
                    return JdbcControlStateStore.matches(resolution.row(), change)
                            ? JdbcControlStateStore.result(resolution.row())
                            : JdbcControlStateStore.result(ControlStateResult.Status.REJECTED, operationId,
                                    resolution.current(), "OPERATION_ID_REUSED");
                }
                if (resolution.current() == null || attempt == 1
                        || resolution.current().controlEpoch() != expectedEpoch) {
                    return JdbcControlStateStore.unresolved(operationId);
                }
            }
        }
        return JdbcControlStateStore.unresolved(operationId);
    }

    /** Resolves a durable control-operation row, distinguishing absent state from an unavailable writer. */
    ControlStateResult resolve(UUID operationId) {
        Objects.requireNonNull(operationId, "operationId");
        JdbcControlStateStore.Resolution resolution = resolveLocked(operationId);
        if (resolution.current() == null) {
            return JdbcControlStateStore.unresolved(operationId);
        }
        return resolution.row() == null
                ? new ControlStateResult(ControlStateResult.Status.NOT_FOUND, operationId, null, 0,
                        "CONTROL_OPERATION_NOT_FOUND")
                : JdbcControlStateStore.result(resolution.row());
    }

    /** Resolves the current locked row and durable operation row after an uncertain SQL outcome. */
    JdbcControlStateStore.Resolution resolveLocked(UUID operationId) {
        try (Connection connection = controlStates.transaction()) {
            JdbcControlStateStore.ControlStateValue current = JdbcControlStateStore.lockState(connection);
            JdbcControlStateStore.OperationRow row = JdbcControlStateStore.loadOperation(connection, operationId, true);
            connection.commit();
            return new JdbcControlStateStore.Resolution(current, row);
        } catch (SQLException failure) {
            return new JdbcControlStateStore.Resolution(null, null);
        }
    }

    /** Performs the compare-and-set while refusing any durable restriction or active durable cause. */
    private ControlStateResult recordOnce(JdbcControlStateStore.Change change) throws SQLException {
        try (Connection connection = controlStates.transaction()) {
            JdbcControlStateStore.ControlStateValue current = JdbcControlStateStore.lockState(connection);
            JdbcControlStateStore.OperationRow prior = JdbcControlStateStore.loadOperation(connection,
                    change.operationId(), true);
            if (prior != null) {
                connection.commit();
                return JdbcControlStateStore.matches(prior, change) ? JdbcControlStateStore.result(prior)
                        : JdbcControlStateStore.result(ControlStateResult.Status.REJECTED, change.operationId(),
                                current, "OPERATION_ID_REUSED");
            }
            if (current.controlEpoch() != change.expectedEpoch()) {
                controlStates.insertOperation(connection, change, "REJECTED", current,
                        "STALE_CONTROL_EPOCH");
                connection.commit();
                return JdbcControlStateStore.result(ControlStateResult.Status.REJECTED, change.operationId(),
                        current, "STALE_CONTROL_EPOCH");
            }
            String rejection = !change.recoveryVerified() ? "RECOVERY_NOT_VERIFIED"
                    : current.state() != ControlState.NONE ? "DURABLE_RESTRICTION_ACTIVE"
                    : !ControlCauseRows.active(connection).isEmpty() ? "DURABLE_CAUSE_ACTIVE" : null;
            if (rejection != null) {
                controlStates.insertOperation(connection, change, "REJECTED", current, rejection);
                connection.commit();
                return JdbcControlStateStore.result(ControlStateResult.Status.REJECTED, change.operationId(),
                        current, rejection);
            }
            JdbcControlStateStore.ControlStateValue advanced = new JdbcControlStateStore.ControlStateValue(
                    ControlState.NONE, Math.addExact(current.controlEpoch(), 1));
            controlStates.updateState(connection, advanced);
            controlStates.insertOperation(connection, change, "APPLIED", advanced,
                    "INDEPENDENT_HALT_EPOCH_ADVANCED");
            connection.commit();
            return JdbcControlStateStore.result(ControlStateResult.Status.APPLIED, change.operationId(), advanced,
                    "INDEPENDENT_HALT_EPOCH_ADVANCED");
        }
    }
}