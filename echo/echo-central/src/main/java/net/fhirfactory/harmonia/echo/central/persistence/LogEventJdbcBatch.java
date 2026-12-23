/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventTimePrecision;

/**
 * Executes one bounded insert batch using only the writer's INSERT privilege. The schema deliberately keys rows by
 * storage sequence, so a replay after an uncertain commit is retained as a separate duplicate-tolerant row rather than
 * reconciled by a read that the least-privilege writer is not permitted to perform.
 */
final class LogEventJdbcBatch {
    private static final String INSERT_SQL = "INSERT INTO logging.log_event (event_id, originating_node_id, "
            + "occurred_at, severity, component, operation, classification, source_signature, "
            + "source_signature_format, source_provenance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private LogEventJdbcBatch() {
    }

    /**
     * Writes every event row inside the caller's transaction.
     *
     * @throws SQLException if the driver reports anything other than exactly one row (or no-info) per statement
     */
    static void write(Connection connection, List<PendingWrite> batch) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            for (PendingWrite write : batch) {
                bind(statement, write);
                statement.addBatch();
            }
            int[] results = statement.executeBatch();
            if (results.length != batch.size()) {
                throw new SQLException("batch result count did not match submitted event count");
            }
            for (int result : results) {
                if (result != 1 && result != Statement.SUCCESS_NO_INFO) {
                    throw new SQLException("batch statement reported failure");
                }
            }
        }
    }

    private static void bind(PreparedStatement statement, PendingWrite write) throws SQLException {
        LogEvent event = write.event;
        statement.setObject(1, event.eventId());
        statement.setObject(2, event.originatingNodeId());
        try {
            statement.setObject(3, LogEventTimePrecision.toUtcOffsetDateTime(event.occurredAt()));
        } catch (IllegalArgumentException invalidPrecision) {
            throw new SQLException("LogEvent time is not representable at PostgreSQL precision");
        }
        statement.setString(4, event.severity().name());
        statement.setString(5, event.component().name());
        statement.setString(6, event.operation().name());
        statement.setString(7, event.classification().name());
        statement.setBytes(8, write.sourceAttestation.signature());
        statement.setInt(9, 3);
        statement.setString(10, "SIGNED");
    }
}
