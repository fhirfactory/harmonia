/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetDocumentValidationException;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;

/**
 * PostgreSQL authority for immutable target revisions and their effective selection. An operation is durably reserved
 * before activation; a lost commit response is resolved by locking that operation row before any retry or publication.
 * A rollback copies retained prior XML into a new revision and advances activation/control epochs; it never rewrites
 * historical target bytes.
 */
public final class JdbcTargetRevisionStore {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;
    private final TargetXmlCodec targetCodec;
    private final Clock clock;
    private final Duration authorityLease;

    /**
     * Creates a target store with a short explicit authority-read lease.
     *
     * @param postgres current-writer PostgreSQL boundary
     * @param targetCodec schema and semantic validator for stored XML
     * @param clock trusted Central clock
     * @param authorityLease freshness limit for a successful target/control read
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if the authority lease is not positive
     */
    public JdbcTargetRevisionStore(AuthoritativePostgres postgres, TargetXmlCodec targetCodec,
                                   Clock clock, Duration authorityLease) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
        this.targetCodec = Objects.requireNonNull(targetCodec, "targetCodec");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.authorityLease = Objects.requireNonNull(authorityLease, "authorityLease");
        if (authorityLease.isZero() || authorityLease.isNegative()) {
            throw new IllegalArgumentException("authorityLease must be positive");
        }
    }

    /**
     * Installs the Kybernetes-owned schema and initial fail-closed control rows.
     * The current CentralEngine invokes this on startup, so the active runtime identity needs the resulting DDL
     * privileges unless schema creation is separately moved to an authorised deployment path.
     *
     * @throws SQLException if DDL cannot be executed on the current writer
     * @throws IllegalStateException if the bundled schema is missing
     */
    public void initializeSchema() throws SQLException {
        new JdbcTargetSchemaInstaller(postgres).install();
    }

    /**
     * Validates, durably reserves and atomically activates one administrator-supplied target.
     *
     * @param operationId client-stable idempotency identity
     * @param expectedRevision currently effective revision, or zero when no target is active
     * @param submittedBy safe authenticated administrative identity
     * @param document exact XML submitted for acceptance
     * @return confirmed activation, rejection or an explicitly unresolved outcome
     * @throws TargetDocumentValidationException if the XML is malformed or incomplete
     * @throws IllegalArgumentException for invalid operation metadata
     */
    public TargetActivationResult activate(UUID operationId, long expectedRevision,
                                           String submittedBy, byte[] document)
            throws TargetDocumentValidationException {
        OperationalTargetState target = targetCodec.decode(document);
        return activateValidated(operationId, expectedRevision, submittedBy, document,
                target.targetId(), null);
    }

    /**
     * Creates a new revision from an earlier accepted document; no prior permission is reused.
     *
     * @param operationId client-stable idempotency identity
     * @param expectedRevision currently effective revision
     * @param previousRevision accepted content to copy into the new revision
     * @param submittedBy safe authenticated administrative identity
     * @return confirmed activation, rejection or an explicitly unresolved outcome
     * @throws SQLException if the authoritative rollback source cannot be read
     * @throws TargetDocumentValidationException if retained source bytes no longer validate
     * @throws IllegalArgumentException for missing or invalid revision metadata
     */
    public TargetActivationResult rollback(UUID operationId, long expectedRevision,
                                           long previousRevision, String submittedBy)
            throws SQLException, TargetDocumentValidationException {
        TargetRevision previous = revision(previousRevision)
                .orElseThrow(() -> new IllegalArgumentException("rollback source revision is not present"));
        OperationalTargetState target = targetCodec.decode(previous.document());
        return activateValidated(operationId, expectedRevision, submittedBy, previous.document(),
                target.targetId(), previousRevision);
    }

    /**
     * Reads the current effective target and control state under one repeatable-read snapshot.
     *
     * @return coherent current target/control authority with an expiring read lease
     * @throws SQLException if the authoritative endpoint or query is unavailable
     * @throws TargetDocumentValidationException if durable target bytes are invalid
     */
    public TargetAuthoritySnapshot readAuthority() throws SQLException, TargetDocumentValidationException {
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            setLocalTimeout(connection);
            Long effectiveRevision;
            ControlState control;
            long epoch;
            String query = "SELECT et.revision, cs.state, cs.control_epoch "
                    + "FROM kybernetes_effective_target et CROSS JOIN kybernetes_control_state cs "
                    + "WHERE et.singleton = TRUE AND cs.singleton = TRUE";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("AUTHORITY_ROWS_MISSING", "55000");
                    }
                    long revision = result.getLong(1);
                    effectiveRevision = result.wasNull() ? null : revision;
                    control = ControlState.valueOf(result.getString(2));
                    epoch = result.getLong(3);
                }
            }
            OperationalTargetState target = null;
            if (effectiveRevision != null) {
                TargetRevision stored = loadRevision(connection, effectiveRevision)
                        .orElseThrow(() -> new SQLException("EFFECTIVE_TARGET_MISSING", "55000"));
                target = targetCodec.decode(stored.document());
                if (!target.targetId().equals(stored.targetId())) {
                    throw new SQLException("TARGET_REVISION_ID_MISMATCH", "55000");
                }
            }
            connection.commit();
            Instant readAt = clock.instant();
            return new TargetAuthoritySnapshot(effectiveRevision, target, control, epoch,
                    readAt, readAt.plus(authorityLease));
        }
    }

    /**
     * Reads one immutable revision through the current writer endpoint.
     *
     * @param revision positive revision to retrieve
     * @return retained revision if present; empty for non-positive or absent values
     * @throws SQLException if the writer cannot be queried
     */
    public Optional<TargetRevision> revision(long revision) throws SQLException {
        if (revision < 1) {
            return Optional.empty();
        }
        try (Connection connection = postgres.openWriter()) {
            return loadRevision(connection, revision);
        }
    }

    /**
     * Resolves a durable operation without guessing from a client-side timeout.
     * The row lock waits for an in-flight activation transaction to finish.
     *
     * @param operationId durable operation identity
     * @return durable result, NOT_FOUND, or UNRESOLVED
     * @throws NullPointerException if {@code operationId} is null
     */
    public TargetActivationResult resolve(UUID operationId) {
        Objects.requireNonNull(operationId, "operationId");
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            setLocalTimeout(connection);
            JdbcTargetOperationQueries.OperationRow row = JdbcTargetOperationQueries.load(connection, operationId, true);
            connection.commit();
            if (row == null) {
                return result(TargetActivationResult.Status.NOT_FOUND, operationId, null, 0, "OPERATION_NOT_FOUND");
            }
            return resultFor(row);
        } catch (SQLException failure) {
            return unresolved(operationId, "AUTHORITY_READ_UNRESOLVED");
        }
    }

    /** Hashes immutable input, reserves the idempotency identity, and bounds retries after uncertain commits. */
    private TargetActivationResult activateValidated(UUID operationId, long expectedRevision,
                                                     String submittedBy, byte[] document,
                                                     String targetId, Long rollbackFromRevision) {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(document, "document");
        Objects.requireNonNull(submittedBy, "submittedBy");
        if (expectedRevision < 0 || !submittedBy.matches("[A-Za-z0-9][A-Za-z0-9._:@-]{0,127}")) {
            throw new IllegalArgumentException("target operation metadata is malformed");
        }
        byte[] retainedDocument = document.clone();
        String digest = sha256(retainedDocument);
        OperationInput input = new OperationInput(operationId, digest, targetId, expectedRevision,
                rollbackFromRevision, submittedBy, retainedDocument);
        JdbcTargetOperationQueries.OperationRow reservation = reserve(input);
        if (reservation == null) {
            return unresolved(operationId, "OPERATION_RESERVATION_UNRESOLVED");
        }
        if (!matches(reservation, input)) {
            return result(TargetActivationResult.Status.REJECTED, operationId, null,
                    valueOrZero(reservation.controlEpoch()), "OPERATION_ID_REUSED");
        }
        if (!"PENDING".equals(reservation.status())) {
            return resultFor(reservation);
        }

        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return activateReserved(input);
            } catch (SQLException failure) {
                JdbcTargetOperationQueries.OperationRow resolved = lockOperation(operationId);
                if (resolved == null) {
                    return unresolved(operationId, "OPERATION_OUTCOME_UNRESOLVED");
                }
                if (!matches(resolved, input)) {
                    return result(TargetActivationResult.Status.REJECTED, operationId, null,
                            valueOrZero(resolved.controlEpoch()), "OPERATION_ID_REUSED");
                }
                if (!"PENDING".equals(resolved.status())) {
                    return resultFor(resolved);
                }
                if (attempt == 1) {
                    return unresolved(operationId, "ACTIVATION_RETRY_UNRESOLVED");
                }
            }
        }
        return unresolved(operationId, "ACTIVATION_UNRESOLVED");
    }

    /** Reserves operation identity before activation; an uncertain reservation is reconciled from its row. */
    private JdbcTargetOperationQueries.OperationRow reserve(OperationInput input) {
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            setLocalTimeout(connection);
            String insert = "INSERT INTO kybernetes_target_operation "
                    + "(operation_id, payload_sha256, target_id, expected_revision, rollback_from_revision, "
                    + "submitted_by, operation_status, reason_code, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING', 'PENDING', ?) ON CONFLICT (operation_id) DO NOTHING";
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.setObject(1, input.operationId());
                statement.setString(2, input.digest());
                statement.setString(3, input.targetId());
                statement.setLong(4, input.expectedRevision());
                if (input.rollbackFromRevision() == null) {
                    statement.setNull(5, java.sql.Types.BIGINT);
                } else {
                    statement.setLong(5, input.rollbackFromRevision());
                }
                statement.setString(6, input.submittedBy());
                statement.setTimestamp(7, Timestamp.from(clock.instant()));
                statement.executeUpdate();
            }
            JdbcTargetOperationQueries.OperationRow row = JdbcTargetOperationQueries.load(
                    connection, input.operationId(), true);
            connection.commit();
            return row;
        } catch (SQLException failure) {
            return lockOperation(input.operationId());
        }
    }

    /** Atomically creates the immutable revision, changes effective target and advances control epoch. */
    private TargetActivationResult activateReserved(OperationInput input) throws SQLException {
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            setLocalTimeout(connection);
            JdbcTargetOperationQueries.OperationRow operation = JdbcTargetOperationQueries.load(
                    connection, input.operationId(), true);
            if (operation == null || !matches(operation, input)) {
                connection.rollback();
                return result(TargetActivationResult.Status.REJECTED, input.operationId(), null,
                        0, "OPERATION_RESERVATION_INVALID");
            }
            if (!"PENDING".equals(operation.status())) {
                connection.commit();
                return resultFor(operation);
            }

            long currentRevision = effectiveRevision(connection, true);
            long controlEpoch = controlEpoch(connection, true);
            if (currentRevision != input.expectedRevision()) {
                rejectOperation(connection, input.operationId(), "STALE_EXPECTED_REVISION", controlEpoch);
                connection.commit();
                return result(TargetActivationResult.Status.REJECTED, input.operationId(), null,
                        controlEpoch, "STALE_EXPECTED_REVISION");
            }
            long nextRevision = Math.addExact(currentRevision, 1);
            long nextControlEpoch = Math.addExact(controlEpoch, 1);
            insertRevision(connection, input, nextRevision);
            updateEffective(connection, nextRevision);
            updateControlEpoch(connection, nextControlEpoch);
            completeOperation(connection, input.operationId(), nextRevision, nextControlEpoch);
            connection.commit();
            return result(TargetActivationResult.Status.ACTIVATED, input.operationId(),
                    nextRevision, nextControlEpoch, "ACTIVATED");
        }
    }

    /** Reads/locks a durable operation after uncertain work; absence or query failure remains unresolved. */
    private JdbcTargetOperationQueries.OperationRow lockOperation(UUID operationId) {
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            setLocalTimeout(connection);
            JdbcTargetOperationQueries.OperationRow row = JdbcTargetOperationQueries.load(connection, operationId, true);
            connection.commit();
            return row;
        } catch (SQLException unresolved) {
            return null;
        }
    }

    private void insertRevision(Connection connection, OperationInput input, long revision)
            throws SQLException {
        String sql = "INSERT INTO kybernetes_target_revision "
                + "(revision, operation_id, target_id, xml_document, payload_sha256, submitted_by, created_at, rollback_from_revision) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            statement.setObject(2, input.operationId());
            statement.setString(3, input.targetId());
            statement.setBytes(4, input.document());
            statement.setString(5, input.digest());
            statement.setString(6, input.submittedBy());
            statement.setTimestamp(7, Timestamp.from(clock.instant()));
            if (input.rollbackFromRevision() == null) {
                statement.setNull(8, java.sql.Types.BIGINT);
            } else {
                statement.setLong(8, input.rollbackFromRevision());
            }
            statement.executeUpdate();
        }
    }

    private static void updateEffective(Connection connection, long revision) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_effective_target SET revision = ?, changed_at = CURRENT_TIMESTAMP WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("EFFECTIVE_TARGET_ROW_MISSING", "55000");
            }
        }
    }

    private static void updateControlEpoch(Connection connection, long epoch) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_control_state SET control_epoch = ?, changed_at = CURRENT_TIMESTAMP WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, epoch);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
            }
        }
    }

    private void rejectOperation(Connection connection, UUID operationId, String reason, long epoch)
            throws SQLException {
        String sql = "UPDATE kybernetes_target_operation SET operation_status = 'REJECTED', "
                + "control_epoch = ?, reason_code = ?, completed_at = ? WHERE operation_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, epoch);
            statement.setString(2, reason);
            statement.setTimestamp(3, Timestamp.from(clock.instant()));
            statement.setObject(4, operationId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("OPERATION_ROW_MISSING", "55000");
            }
        }
    }

    private void completeOperation(Connection connection, UUID operationId, long revision, long epoch)
            throws SQLException {
        String sql = "UPDATE kybernetes_target_operation SET operation_status = 'ACTIVATED', "
                + "target_revision = ?, control_epoch = ?, reason_code = 'ACTIVATED', completed_at = ? "
                + "WHERE operation_id = ? AND operation_status = 'PENDING'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            statement.setLong(2, epoch);
            statement.setTimestamp(3, Timestamp.from(clock.instant()));
            statement.setObject(4, operationId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("OPERATION_TRANSITION_REJECTED", "40001");
            }
        }
    }

    private Optional<TargetRevision> loadRevision(Connection connection, long revision) throws SQLException {
        String sql = "SELECT revision, operation_id, target_id, xml_document, payload_sha256, submitted_by, "
                + "created_at, rollback_from_revision FROM kybernetes_target_revision WHERE revision = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(targetRevision(result)) : Optional.empty();
            }
        }
    }

    private static long effectiveRevision(Connection connection, boolean lock) throws SQLException {
        String sql = "SELECT revision FROM kybernetes_effective_target WHERE singleton = TRUE" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("EFFECTIVE_TARGET_ROW_MISSING", "55000");
                }
                long revision = result.getLong(1);
                return result.wasNull() ? 0 : revision;
            }
        }
    }

    private static long controlEpoch(Connection connection, boolean lock) throws SQLException {
        String sql = "SELECT control_epoch FROM kybernetes_control_state WHERE singleton = TRUE" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
                }
                return result.getLong(1);
            }
        }
    }


    /** Verifies stored bytes against their digest before returning any retained revision. */
    private static TargetRevision targetRevision(ResultSet result) throws SQLException {
        long rollback = result.getLong("rollback_from_revision");
        Long rollbackRevision = result.wasNull() ? null : rollback;
        byte[] document = result.getBytes("xml_document");
        String digest = result.getString("payload_sha256").trim();
        if (!sha256(document).equals(digest)) {
            throw new SQLException("TARGET_REVISION_DIGEST_MISMATCH", "55000");
        }
        return new TargetRevision(result.getLong("revision"), result.getObject("operation_id", UUID.class),
                result.getString("target_id"), document, digest, result.getString("submitted_by"),
                result.getTimestamp("created_at").toInstant(), rollbackRevision);
    }

    /** Requires exact immutable request correspondence before reusing an idempotency result. */
    private static boolean matches(JdbcTargetOperationQueries.OperationRow row, OperationInput input) {
        return row.operationId().equals(input.operationId()) && row.digest().equals(input.digest())
                && row.targetId().equals(input.targetId()) && row.expectedRevision() == input.expectedRevision()
                && Objects.equals(row.rollbackFromRevision(), input.rollbackFromRevision())
                && row.submittedBy().equals(input.submittedBy());
    }

    private static TargetActivationResult resultFor(JdbcTargetOperationQueries.OperationRow row) {
        if ("ACTIVATED".equals(row.status())) {
            return result(TargetActivationResult.Status.ACTIVATED, row.operationId(), row.revision(),
                    valueOrZero(row.controlEpoch()), row.reasonCode());
        }
        if ("REJECTED".equals(row.status())) {
            return result(TargetActivationResult.Status.REJECTED, row.operationId(), null,
                    valueOrZero(row.controlEpoch()), row.reasonCode());
        }
        return unresolved(row.operationId(), "OPERATION_PENDING_RECONCILIATION");
    }

    private static TargetActivationResult result(TargetActivationResult.Status status, UUID operationId,
                                                 Long revision, long epoch, String reason) {
        return new TargetActivationResult(status, operationId, revision, epoch, reason);
    }

    private static TargetActivationResult unresolved(UUID operationId, String reason) {
        return result(TargetActivationResult.Status.UNRESOLVED, operationId, null, 0, reason);
    }

    private static long valueOrZero(Long value) {
        return value == null ? 0 : value;
    }


    /** Applies a transaction-local three-second statement bound to target operations. */
    private static void setLocalTimeout(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.execute("SET LOCAL statement_timeout = '3s'");
        }
    }

    private static String sha256(byte[] input) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    /**
     * Immutable activation intent with a defensive copy of submitted bytes.
     *
     * @param operationId idempotency identity
     * @param digest hash of the exact accepted XML payload
     * @param targetId validated target document identity
     * @param expectedRevision compare-and-set predecessor
     * @param rollbackFromRevision prior revision copied by rollback, if any
     * @param submittedBy authenticated administrative identity
     * @param document exact submitted XML bytes
     */
    private record OperationInput(UUID operationId, String digest, String targetId, long expectedRevision,
                                  Long rollbackFromRevision, String submittedBy, byte[] document) {
    }

}