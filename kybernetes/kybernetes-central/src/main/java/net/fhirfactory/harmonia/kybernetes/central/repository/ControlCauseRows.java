/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * SQL for {@code kybernetes_control_cause}, used only inside {@link JdbcControlStateStore} transactions that already
 * hold the control-state row lock. Keeping the statements here keeps the store focused on transition rules.
 *
 * <p>Every method runs on the caller's connection and transaction; none commits, rolls back or swallows an
 * exception. A failure therefore aborts the enclosing control transition, so a cause can never be recorded without
 * its epoch change, nor resolved without its verified clear.</p>
 */
final class ControlCauseRows {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private static final String COLUMNS =
            "cause_id, control_epoch, cause_source, reason_code, recorded_by, asserted_at";

    private ControlCauseRows() {
    }

    /**
     * Returns the active cause with the same source and reason, locking it, or {@code null}.
     *
     * @param connection enclosing locked transaction
     * @param source cause authority
     * @param reasonCode bounded reason identity
     * @return matching active cause, if present
     * @throws SQLException if the query fails
     */
    static ControlCause findActive(Connection connection, ControlCause.Source source, String reasonCode)
            throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM kybernetes_control_cause WHERE resolved_epoch IS NULL "
                + "AND cause_source = ? AND reason_code = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setString(1, source.name());
            statement.setString(2, reasonCode);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? read(result) : null;
            }
        }
    }

    /**
     * Inserts a new active cause bound to the epoch that the enclosing transaction is installing.
     *
     * @param connection enclosing locked transaction
     * @param causeId cause identity/idempotency key
     * @param controlEpoch newly installed control epoch
     * @param source source authority
     * @param reasonCode safe cause vocabulary token
     * @param recordedBy attributable actor
     * @param assertedAt trusted assertion time
     * @throws SQLException if persistence fails
     */
    static void insert(Connection connection, UUID causeId, long controlEpoch, ControlCause.Source source,
                       String reasonCode, String recordedBy, Instant assertedAt) throws SQLException {
        String sql = "INSERT INTO kybernetes_control_cause (" + COLUMNS + ", resolved_epoch) "
                + "VALUES (?, ?, ?, ?, ?, ?, NULL)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, causeId);
            statement.setLong(2, controlEpoch);
            statement.setString(3, source.name());
            statement.setString(4, reasonCode);
            statement.setString(5, recordedBy);
            statement.setTimestamp(6, Timestamp.from(assertedAt));
            statement.executeUpdate();
        }
    }

    /** Re-binds an already active cause to a newer epoch and assertion instant; throws if it is no longer active. */
    static void reassert(Connection connection, UUID causeId, long controlEpoch, Instant assertedAt)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_control_cause SET control_epoch = ?, asserted_at = ? "
                        + "WHERE cause_id = ? AND resolved_epoch IS NULL")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, controlEpoch);
            statement.setTimestamp(2, Timestamp.from(assertedAt));
            statement.setObject(3, causeId);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("CONTROL_CAUSE_NOT_ACTIVE", "40001");
            }
        }
    }

    /** Marks every active cause asserted at or before {@code clearedEpoch} as resolved by {@code resolvedEpoch}. */
    static int resolveThrough(Connection connection, long clearedEpoch, long resolvedEpoch) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_control_cause SET resolved_epoch = ? "
                        + "WHERE resolved_epoch IS NULL AND control_epoch <= ?")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, resolvedEpoch);
            statement.setLong(2, clearedEpoch);
            return statement.executeUpdate();
        }
    }

    /** Counts active causes asserted after {@code epoch}; non-zero means a clear at that epoch is stale. */
    static int countActiveAfter(Connection connection, long epoch) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM kybernetes_control_cause WHERE resolved_epoch IS NULL AND control_epoch > ?")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, epoch);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    /** Lists all active causes in epoch order from the caller's current-writer transaction. */
    static List<ControlCause> active(Connection connection) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM kybernetes_control_cause WHERE resolved_epoch IS NULL "
                + "ORDER BY control_epoch, cause_id";
        List<ControlCause> causes = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    causes.add(read(result));
                }
            }
        }
        return List.copyOf(causes);
    }

    /** Maps only attribution and safe reason metadata from the cause row. */
    private static ControlCause read(ResultSet result) throws SQLException {
        return new ControlCause(result.getObject("cause_id", UUID.class), result.getLong("control_epoch"),
                ControlCause.Source.valueOf(result.getString("cause_source")), result.getString("reason_code"),
                result.getString("recorded_by"), result.getTimestamp("asserted_at").toInstant());
    }
}
