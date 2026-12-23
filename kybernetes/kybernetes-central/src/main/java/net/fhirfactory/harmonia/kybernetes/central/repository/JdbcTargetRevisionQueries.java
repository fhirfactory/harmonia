/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/**
 * Caller-transaction JDBC mapping for immutable target revisions and their singleton authority rows. It never commits,
 * retries, or resolves an operation; those decisions remain in {@link JdbcTargetRevisionStore}.
 */
final class JdbcTargetRevisionQueries {
    private static final int QUERY_TIMEOUT_SECONDS = 3;

    private JdbcTargetRevisionQueries() {
    }

    /** Applies a transaction-local statement bound before any target-authority query. */
    static void setLocalTimeout(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.execute("SET LOCAL statement_timeout = '3s'");
        }
    }

    /** Loads and verifies one immutable revision before exposing its XML bytes to a caller. */
    static Optional<TargetRevision> loadRevision(Connection connection, long revision) throws SQLException {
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

    /** Reads the selected revision, taking the singleton row lock when activation is about to compare and set it. */
    static long effectiveRevision(Connection connection, boolean lock) throws SQLException {
        String sql = "SELECT revision FROM kybernetes_effective_target WHERE singleton = TRUE"
                + (lock ? " FOR UPDATE" : "");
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

    /** Reads the control epoch, optionally locking the row to serialize target activation. */
    static long controlEpoch(Connection connection, boolean lock) throws SQLException {
        String sql = "SELECT control_epoch FROM kybernetes_control_state WHERE singleton = TRUE"
                + (lock ? " FOR UPDATE" : "");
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

    /** Persists the exact accepted XML and its immutable metadata in the activation transaction. */
    static void insertRevision(Connection connection, long revision, UUID operationId, String targetId,
                               byte[] document, String digest, String submittedBy, Instant createdAt,
                               Long rollbackFromRevision) throws SQLException {
        String sql = "INSERT INTO kybernetes_target_revision "
                + "(revision, operation_id, target_id, xml_document, payload_sha256, submitted_by, created_at, rollback_from_revision) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            statement.setObject(2, operationId);
            statement.setString(3, targetId);
            statement.setBytes(4, document);
            statement.setString(5, digest);
            statement.setString(6, submittedBy);
            statement.setTimestamp(7, Timestamp.from(createdAt));
            if (rollbackFromRevision == null) {
                statement.setNull(8, java.sql.Types.BIGINT);
            } else {
                statement.setLong(8, rollbackFromRevision);
            }
            statement.executeUpdate();
        }
    }

    /** Updates the selected immutable revision inside the same transaction that advances the control epoch. */
    static void updateEffective(Connection connection, long revision) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_effective_target SET revision = ?, changed_at = CURRENT_TIMESTAMP "
                        + "WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("EFFECTIVE_TARGET_ROW_MISSING", "55000");
            }
        }
    }

    /** Advances the permission-decision epoch under the caller's activation transaction. */
    static void updateControlEpoch(Connection connection, long epoch) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_control_state SET control_epoch = ?, changed_at = CURRENT_TIMESTAMP "
                        + "WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, epoch);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
            }
        }
    }

    /** Stores a definitive rejection before the activation transaction commits. */
    static void rejectOperation(Connection connection, UUID operationId, String reason, long epoch,
                                Instant completedAt) throws SQLException {
        String sql = "UPDATE kybernetes_target_operation SET operation_status = 'REJECTED', "
                + "control_epoch = ?, reason_code = ?, completed_at = ? WHERE operation_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, epoch);
            statement.setString(2, reason);
            statement.setTimestamp(3, Timestamp.from(completedAt));
            statement.setObject(4, operationId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("OPERATION_ROW_MISSING", "55000");
            }
        }
    }

    /** Completes the reserved operation only if its state is still pending. */
    static void completeOperation(Connection connection, UUID operationId, long revision, long epoch,
                                  Instant completedAt) throws SQLException {
        String sql = "UPDATE kybernetes_target_operation SET operation_status = 'ACTIVATED', "
                + "target_revision = ?, control_epoch = ?, reason_code = 'ACTIVATED', completed_at = ? "
                + "WHERE operation_id = ? AND operation_status = 'PENDING'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, revision);
            statement.setLong(2, epoch);
            statement.setTimestamp(3, Timestamp.from(completedAt));
            statement.setObject(4, operationId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("OPERATION_TRANSITION_REJECTED", "40001");
            }
        }
    }

    /** Maps a retained row only after verifying its content digest. */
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

    /** Computes the stable digest used to bind an operation ID to its exact submitted bytes. */
    static String sha256(byte[] input) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }
}