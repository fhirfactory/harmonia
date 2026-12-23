/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;

/**
 * PostgreSQL-authoritative control state with idempotent hold and recovery transitions.
 *
 * <p><b>Cause attribution (HCRL software-0.0.2 DR-8.3).</b> Every hold request records, or re-asserts, an attributable
 * {@link ControlCause} and advances the control epoch in the same serializable transaction. A hold requested while a
 * hold or SYSTEM_HALT is already in force therefore still changes the epoch: any recovery that was verified against
 * the earlier epoch is rejected as {@code STALE_CONTROL_EPOCH} when it tries to clear. A SYSTEM_HALT state is never
 * downgraded by a hold request; the cause is recorded and the state remains SYSTEM_HALT. A verified clear resolves
 * exactly the causes asserted at or before the cleared epoch, in the same transaction.</p>
 *
 * <p><b>Failure behaviour.</b> SQL failures are retried once after resolving the durable idempotency record; an
 * outcome that still cannot be established is reported as {@code UNRESOLVED} and must not be read as success.</p>
 */
public final class JdbcControlStateStore {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;
    private final Clock clock;
    private final JdbcIndependentHaltRecoveryStore independentHaltRecovery;
    /**
     * Binds the active PostgreSQL writer and trusted clock.
     *
     * @param postgres current writer access with role and timeline fencing
     * @param clock trusted timestamp source for state transitions
     * @throws NullPointerException if a dependency is null
     */
    public JdbcControlStateStore(AuthoritativePostgres postgres, Clock clock) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
        this.clock = Objects.requireNonNull(clock, "clock");
        independentHaltRecovery = new JdbcIndependentHaltRecoveryStore(this);
    }
    /** Reason code recorded for an operator-requested global hold. */
    public static final String OPERATOR_HOLD_REASON = "OPERATOR_GLOBAL_HOLD";
    /**
     * Applies an operator global hold that the Themis PEP has already authorised; callers cannot manufacture the PEP
     * decision here. The hold is recorded as an {@link ControlCause.Source#OPERATOR} cause.
     *
     * @param operationId durable idempotency key
     * @param expectedEpoch exact current epoch from the operator's read
     * @param actorId attributable operator identity
     * @param themisAuthorised result from the actual Themis PEP, not a caller-controlled request field
     * @return applied, rejected, or unresolved durable transition
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the actor or epoch is invalid
     */
    public ControlStateResult holdGlobal(UUID operationId, long expectedEpoch, String actorId,
                                         boolean themisAuthorised) {
        return change(new Change(operationId, expectedEpoch, false, ControlState.HOLD_GLOBAL,
                actorId, "THEMIS_AUTHORISATION", themisAuthorised, false, Set.of(), Set.of(),
                ControlCause.Source.OPERATOR, OPERATOR_HOLD_REASON));
    }
    /**
     * Records a Themis-requested HOLD_GLOBAL with its Themis reason code. No expected epoch is required because a
     * hold only ever restricts further; the request is applied at whatever epoch is current under the row lock.
     *
     * @param operationId idempotency key; also the cause identity when the cause is new
     * @param reasonCode bounded Themis reason code identifying the failed condition
     * @param actorId attributable recording component identity
     * @return APPLIED with the resulting state and epoch, or REJECTED/UNRESOLVED
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the actor or reason metadata is malformed
     */
    public ControlStateResult recordThemisCause(UUID operationId, String reasonCode, String actorId) {
        return recordThemisCause(operationId, reasonCode, actorId, () -> true);
    }
    /** Recheck remote evidence after contention, before the cause becomes durable. */
    public ControlStateResult recordThemisCause(UUID operationId, String reasonCode, String actorId,
                                               java.util.function.BooleanSupplier currentEvidence) {
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("control reason is malformed");
        }
        return change(new Change(operationId, 0, true, ControlState.HOLD_GLOBAL, actorId, "THEMIS_CAUSE", true,
                false, Set.of(), Set.of(), ControlCause.Source.THEMIS, reasonCode), Objects.requireNonNull(currentEvidence));
    }
    /**
     * Reads every unresolved cause from the current writer.
     *
     * @return active causes ordered by assertion epoch
     * @throws SQLException when the writer cannot be read; callers must treat this as unverified
     */
    public java.util.List<ControlCause> activeCauses() throws SQLException {
        try (Connection connection = transaction()) {
            java.util.List<ControlCause> causes = ControlCauseRows.active(connection);
            connection.commit();
            return causes;
        }
    }
    /**
     * Clears a restrictive state only after the caller's configured recovery verifier has succeeded. The expected
     * epoch and current lock prevent a successful older recovery check from clearing a later restriction.
     *
     * @param operationId durable idempotency key
     * @param expectedEpoch exact epoch verified by recovery evidence
     * @param actorId attributable recovery actor
     * @param recoveryVerified caller's result from the complete recovery contract
     * @return durable applied/rejected/unresolved result
     * @throws NullPointerException if a required argument is null
     */
    public ControlStateResult clearAfterVerifiedRecovery(UUID operationId, long expectedEpoch,
                                                         String actorId, java.util.function.BooleanSupplier recoveryVerified) {
        return change(new Change(operationId, expectedEpoch, false, ControlState.NONE,
                actorId, "VERIFIED_RECOVERY", false, true, Set.of(), Set.of(), null, null), Objects.requireNonNull(recoveryVerified));
    }
    /**
     * Reads the current control state and epoch from the selected PostgreSQL writer.
     *
     * @return current durable state and monotonic control epoch
     * @throws SQLException if the writer or singleton row is unavailable
     */
    public ControlStateValue current() throws SQLException {
        try (Connection connection = postgres.openWriter(); PreparedStatement statement = connection.prepareStatement(
                "SELECT state, control_epoch FROM kybernetes_control_state WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
                }
                return new ControlStateValue(ControlState.valueOf(result.getString(1)), result.getLong(2));
            }
        }
    }
    /**
     * Advances the durable control epoch for an independently verified database-pair halt recovery without clearing
     * any durable restriction. The writer lock and expected epoch form the compare-and-set; an active durable hold,
     * SYSTEM_HALT, or unresolved durable cause is rejected. Reusing the same operation identity returns its recorded
     * outcome.
     *
     * @param operationId durable idempotency identity for this independent recovery attempt
     * @param expectedEpoch exact current durable control epoch
     * @param actorId attributable CentralEngine identity
     * @param verified whether the complete non-database recovery evidence was verified
     * @return applied epoch advance, explicit rejection, or unresolved writer outcome
     * @throws NullPointerException if {@code operationId} is null
     * @throws IllegalArgumentException if the expected epoch or actor identity is malformed
     */
    public ControlStateResult recordIndependentHaltRecovery(UUID operationId, long expectedEpoch,
                                                            String actorId, boolean verified) {
        return independentHaltRecovery.record(operationId, expectedEpoch, actorId, verified);
    }
    /**
     * Resolves a previously submitted operation by its durable idempotency identity.
     *
     * @param operationId idempotency key to resolve
     * @return recorded outcome, NOT_FOUND, or UNRESOLVED when PostgreSQL cannot answer
     * @throws NullPointerException if {@code operationId} is null
     */
    public ControlStateResult resolve(UUID operationId) {
        return independentHaltRecovery.resolve(operationId);
    }
    /** Retries at most once after checking durable idempotency, never inferring outcome from a lost connection. */
    private ControlStateResult change(Change change) {
        return change(change, () -> true);
    }
    /** Never reuse the result of a previous attempt after a serialization failure. */
    private ControlStateResult change(Change change, java.util.function.BooleanSupplier currentEvidence) {
        Objects.requireNonNull(change.operationId(), "operationId");
        if ((!change.anyEpoch() && change.expectedEpoch() < 1) || !validActor(change.actorId())) {
            throw new IllegalArgumentException("control operation metadata is malformed");
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return changeOnce(change, currentEvidence);
            } catch (SQLException failure) {
                Resolution resolution = resolveLocked(change.operationId());
                if (resolution.row() != null) {
                    if (!matches(resolution.row(), change)) {
                        return result(ControlStateResult.Status.REJECTED, change.operationId(),
                                resolution.current(), "OPERATION_ID_REUSED");
                    }
                    return result(resolution.row());
                }
                if (resolution.current() == null || attempt == 1
                        || !change.anyEpoch() && resolution.current().controlEpoch() != change.expectedEpoch()) {
                    return unresolved(change.operationId());
                }
            }
        }
        return unresolved(change.operationId());
    }
    /** Applies a serializable compare-and-set transition and commits state, cause and idempotency row together. */
    private ControlStateResult changeOnce(Change requested, java.util.function.BooleanSupplier currentEvidence) throws SQLException {
        try (Connection connection = transaction()) {
            ControlStateValue current = lockState(connection);
            Change change = requested.anyEpoch() ? requested.atEpoch(current.controlEpoch()) : requested;
            OperationRow prior = loadOperation(connection, change.operationId(), true);
            if (prior != null) {
                connection.commit();
                return matches(prior, change) ? result(prior)
                        : result(ControlStateResult.Status.REJECTED, change.operationId(), current,
                        "OPERATION_ID_REUSED");
            }
            if (current.controlEpoch() != change.expectedEpoch()) {
                insertOperation(connection, change, "REJECTED", current, "STALE_CONTROL_EPOCH");
                connection.commit();
                return result(ControlStateResult.Status.REJECTED, change.operationId(), current,
                        "STALE_CONTROL_EPOCH");
            }
            String rejection = rejection(current.state(), change);
            if (rejection != null) {
                insertOperation(connection, change, "REJECTED", current, rejection);
                connection.commit();
                return result(ControlStateResult.Status.REJECTED, change.operationId(), current, rejection);
            }
            if (change.requestedState() == ControlState.HOLD_GLOBAL) {
                return applyCause(connection, change, current, currentEvidence);
            }
            if (current.state() == change.requestedState()) {
                insertOperation(connection, change, "APPLIED", current, "NO_STATE_CHANGE");
                connection.commit();
                return result(ControlStateResult.Status.APPLIED, change.operationId(), current, "NO_STATE_CHANGE");
            }
            long nextEpoch = Math.addExact(current.controlEpoch(), 1);
            ControlStateValue next = new ControlStateValue(change.requestedState(), nextEpoch);
            if (ControlCauseRows.countActiveAfter(connection, current.controlEpoch()) != 0) {
                // Defensive: causes always advance the epoch, so this indicates a corrupted record; never clear it.
                throw new SQLException("CONTROL_CAUSE_NEWER_THAN_CLEAR", "40001");
            }
            updateState(connection, next);
            ControlCauseRows.resolveThrough(connection, current.controlEpoch(), nextEpoch);
            insertOperation(connection, change, "APPLIED", next, "CONTROL_STATE_CHANGED");
            // A lock wait or slow write may have consumed the remaining evidence lifetime.
            if (!currentEvidence.getAsBoolean()) {
                connection.rollback();
                return result(ControlStateResult.Status.REJECTED, change.operationId(), current,
                        "RECOVERY_NOT_VERIFIED");
            }
            connection.commit();
            return result(ControlStateResult.Status.APPLIED, change.operationId(), next, "CONTROL_STATE_CHANGED");
        }
    }
    /** Evaluates authorization and recovery preconditions while the control row is locked. */
    private String rejection(ControlState current, Change change) {
        if (change.requestedState() == ControlState.HOLD_GLOBAL && !change.authorityVerified()) {
            return "THEMIS_AUTHORIZATION_REQUIRED";
        }
        if (change.requestedState() == ControlState.NONE && current != ControlState.NONE
                && !change.recoveryVerified()) {
            return "RECOVERY_NOT_VERIFIED";
        }
        return null;
    }
    /**
     * Records a new cause or re-asserts an active one, advancing the epoch. HOLD_GLOBAL is installed unless the state
     * is SYSTEM_HALT, which is retained. Runs inside the caller's locked transaction and commits it.
     */
    private ControlStateResult applyCause(Connection connection, Change change, ControlStateValue current,
                                          java.util.function.BooleanSupplier currentEvidence)
            throws SQLException {
        java.time.Instant now = clock.instant();
        ControlCause active = ControlCauseRows.findActive(connection, change.causeSource(), change.causeReason());
        long nextEpoch = Math.addExact(current.controlEpoch(), 1);
        ControlState nextState = current.state() == ControlState.SYSTEM_HALT
                ? ControlState.SYSTEM_HALT : ControlState.HOLD_GLOBAL;
        ControlStateValue next = new ControlStateValue(nextState, nextEpoch);
        updateState(connection, next);
        String reason;
        if (active == null) {
            ControlCauseRows.insert(connection, change.operationId(), nextEpoch, change.causeSource(),
                    change.causeReason(), change.actorId(), now);
            reason = current.state() == ControlState.NONE ? "CONTROL_STATE_CHANGED" : "CONTROL_CAUSE_RECORDED";
        } else {
            ControlCauseRows.reassert(connection, active.causeId(), nextEpoch, now);
            reason = "CONTROL_CAUSE_REASSERTED";
        }
        insertOperation(connection, change, "APPLIED", next, reason);
        if (!currentEvidence.getAsBoolean()) {
            connection.rollback();
            return result(ControlStateResult.Status.REJECTED, change.operationId(), current, "STALE_THEMIS_EVIDENCE");
        }
        connection.commit();
        return result(ControlStateResult.Status.APPLIED, change.operationId(), next, reason);
    }
    /** Resolves uncertain durable operation outcomes through the dedicated halt-recovery repository collaborator. */
    Resolution resolveLocked(UUID operationId) {
        return independentHaltRecovery.resolveLocked(operationId);
    }
    /** Locks the singleton control row to serialize all durable epoch transitions. */
    static ControlStateValue lockState(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT state, control_epoch FROM kybernetes_control_state WHERE singleton = TRUE FOR UPDATE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
                }
                return new ControlStateValue(ControlState.valueOf(result.getString(1)), result.getLong(2));
            }
        }
    }

    static OperationRow loadOperation(Connection connection, UUID operationId, boolean lock)
            throws SQLException {
        String sql = "SELECT expected_epoch, requested_state, resulting_state, submitted_by, evidence_type, "
                + "corroborating_agent_ids, "
                + "operation_status, control_epoch, reason_code, themis_reason FROM kybernetes_control_operation WHERE operation_id = ?"
                + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, operationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                java.sql.Array array = result.getArray("corroborating_agent_ids");
                Set<String> reporters;
                try {
                    reporters = Set.of((String[]) array.getArray());
                } finally {
                    array.free();
                }
                return new OperationRow(operationId, result.getLong("expected_epoch"),
                        ControlState.valueOf(result.getString("requested_state")),
                        ControlState.valueOf(result.getString("resulting_state")),
                        result.getString("submitted_by"), result.getString("evidence_type"),
                        reporters,
                        result.getString("operation_status"), result.getLong("control_epoch"),
                        result.getString("reason_code"), result.getString("themis_reason"));
            }
        }
    }

    void updateState(Connection connection, ControlStateValue state) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_control_state SET state = ?, control_epoch = ?, changed_at = ? WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setString(1, state.state().name());
            statement.setLong(2, state.controlEpoch());
            statement.setTimestamp(3, Timestamp.from(clock.instant()));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
            }
        }
    }

    void insertOperation(Connection connection, Change change, String status,
                                 ControlStateValue resultingState, String reason) throws SQLException {
        String sql = "INSERT INTO kybernetes_control_operation "
                + "(operation_id, expected_epoch, requested_state, resulting_state, submitted_by, evidence_type, "
                + "corroborating_agent_ids, "
                + "operation_status, control_epoch, reason_code, completed_at, themis_reason) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, change.operationId());
            statement.setLong(2, change.expectedEpoch());
            statement.setString(3, change.requestedState().name());
            statement.setString(4, resultingState.state().name());
            statement.setString(5, change.actorId());
            statement.setString(6, change.evidenceType());
            java.sql.Array reporters = connection.createArrayOf("text",
                    change.corroboratingAgentIds().stream().sorted().toArray(String[]::new));
            try {
                statement.setArray(7, reporters);
                statement.setString(8, status);
                statement.setLong(9, resultingState.controlEpoch());
                statement.setString(10, reason);
                statement.setTimestamp(11, Timestamp.from(clock.instant()));
                statement.setString(12, change.causeSource() == ControlCause.Source.THEMIS ? change.causeReason() : null);
                statement.executeUpdate();
            } finally {
                reporters.free();
            }
        }
    }
    /** Creates a serializable transaction with a bounded statement timeout on the fenced current writer. */
    Connection transaction() throws SQLException {
        Connection connection = postgres.openWriter();
        try {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            try (Statement statement = connection.createStatement()) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.execute("SET LOCAL statement_timeout = '3s'");
            }
            return connection;
        } catch (SQLException failure) {
            try {
                connection.close();
            } catch (SQLException closeFailure) {
                failure.addSuppressed(closeFailure);
            }
            throw failure;
        }
    }

    static boolean matches(OperationRow row, Change change) {
        return row.operationId().equals(change.operationId())
                && (change.anyEpoch() || row.expectedEpoch() == change.expectedEpoch())
                && row.requestedState() == change.requestedState() && row.submittedBy().equals(change.actorId())
                && row.evidenceType().equals(change.evidenceType())
                && (change.causeSource() != ControlCause.Source.THEMIS || change.causeReason().equals(row.themisReason()))
                && row.corroboratingAgentIds().equals(change.corroboratingAgentIds());
    }

    static ControlStateResult result(OperationRow row) {
        return result("APPLIED".equals(row.status()) ? ControlStateResult.Status.APPLIED
                        : ControlStateResult.Status.REJECTED,
                row.operationId(), new ControlStateValue(row.resultingState(), row.controlEpoch()), row.reasonCode());
    }

    static ControlStateResult result(ControlStateResult.Status status, UUID operationId,
                                             ControlStateValue current, String reason) {
        return new ControlStateResult(status, operationId, current.state(), current.controlEpoch(), reason);
    }

    static ControlStateResult unresolved(UUID operationId) {
        return new ControlStateResult(ControlStateResult.Status.UNRESOLVED, operationId,
                null, 0, "CONTROL_OUTCOME_UNRESOLVED");
    }

    static boolean validActor(String actorId) {
        return actorId != null && actorId.matches("[A-Za-z0-9][A-Za-z0-9._:@-]{0,127}");
    }
    /**
     * Immutable requested transition and its trusted evidence bindings, reused across bounded idempotent retries.
     *
     * @param operationId durable idempotency key
     * @param expectedEpoch compare-and-set epoch, unless {@code anyEpoch} is true
     * @param anyEpoch whether a restrictive request binds to the locked current epoch
     * @param requestedState requested global restriction
     * @param actorId attributable submitting authority
     * @param evidenceType safe evidence category
     * @param authorityVerified whether the caller supplied current authority evidence
     * @param recoveryVerified whether the complete recovery contract passed
     * @param observedCentralIds configured Central observers contributing evidence
     * @param corroboratingAgentIds Agents whose evidence contributes to the transition
     * @param causeSource source class of any attributed cause
     * @param causeReason bounded reason code for the cause
     */
    record Change(UUID operationId, long expectedEpoch, boolean anyEpoch, ControlState requestedState,
                          String actorId, String evidenceType, boolean authorityVerified, boolean recoveryVerified,
                          Set<String> observedCentralIds, Set<String> corroboratingAgentIds,
                          ControlCause.Source causeSource, String causeReason) {
        /** Binds an any-epoch restrictive request to the epoch read under the row lock. */
        Change atEpoch(long epoch) {
            return new Change(operationId, epoch, true, requestedState, actorId, evidenceType, authorityVerified,
                    recoveryVerified, observedCentralIds, corroboratingAgentIds, causeSource, causeReason);
        }
    }
    /**
     * Current durable state and monotonic control epoch read under the caller's transaction semantics.
     *
     * @param state current control restriction
     * @param controlEpoch positive monotonic authority epoch
     */
    public record ControlStateValue(ControlState state, long controlEpoch) { }
    /**
     * Durable idempotency row loaded under transaction locking before an operation can be retried or resolved.
     *
     * @param operationId durable operation identity
     * @param expectedEpoch submitted expected epoch
     * @param requestedState requested transition
     * @param resultingState recorded result state
     * @param submittedBy attributable actor
     * @param evidenceType safe evidence category
     * @param corroboratingAgentIds stored corroborating Agent identities
     * @param status stored operation outcome
     * @param controlEpoch resulting durable epoch
     * @param reasonCode bounded safe result reason
     * @param themisReason exact request reason, absent on legacy rows which cannot prove a Themis replay
     */
    record OperationRow(UUID operationId, long expectedEpoch, ControlState requestedState,
                                ControlState resultingState, String submittedBy, String evidenceType,
                                Set<String> corroboratingAgentIds, String status, long controlEpoch,
                                String reasonCode, String themisReason) {
    }
    /**
     * Paired durable current state and operation row used to classify uncertain outcomes without guessing.
     *
     * @param current current locked control state
     * @param row idempotency record, if present
     */
    record Resolution(ControlStateValue current, OperationRow row) { }
}