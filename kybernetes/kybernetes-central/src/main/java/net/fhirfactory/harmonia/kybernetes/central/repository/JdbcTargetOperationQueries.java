/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Reads the durable idempotency record used to resolve interrupted target activation. Statements execute on the
 * caller's connection and do not commit independently.
 */
final class JdbcTargetOperationQueries {
    private static final int QUERY_TIMEOUT_SECONDS = 3;

    private JdbcTargetOperationQueries() {
    }

    /**
     * Reads one operation and optionally waits for a concurrent activation row lock to be released.
     *
     * @param connection caller transaction
     * @param operationId operation idempotency identity
     * @param lock whether to acquire {@code FOR UPDATE}
     * @return durable operation row, or {@code null} if absent
     * @throws SQLException if the read or lock fails
     */
    static OperationRow load(Connection connection, UUID operationId, boolean lock) throws SQLException {
        String sql = "SELECT operation_id, payload_sha256, target_id, expected_revision, rollback_from_revision, "
                + "submitted_by, operation_status, target_revision, control_epoch, reason_code "
                + "FROM kybernetes_target_operation WHERE operation_id = ?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, operationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                long rollback = result.getLong("rollback_from_revision");
                Long rollbackRevision = result.wasNull() ? null : rollback;
                long target = result.getLong("target_revision");
                Long targetRevision = result.wasNull() ? null : target;
                long epoch = result.getLong("control_epoch");
                Long controlEpoch = result.wasNull() ? null : epoch;
                return new OperationRow(result.getObject("operation_id", UUID.class),
                        result.getString("payload_sha256").trim(), result.getString("target_id"),
                        result.getLong("expected_revision"), rollbackRevision,
                        result.getString("submitted_by"), result.getString("operation_status"),
                        targetRevision, controlEpoch, result.getString("reason_code"));
            }
        }
    }

    /**
     * Immutable operation row used only for idempotent result reconciliation.
     *
     * @param operationId durable client operation identity
     * @param digest exact submitted payload SHA-256
     * @param targetId administrator target identity
     * @param expectedRevision compare-and-set source revision
     * @param rollbackFromRevision prior source for a rollback, if any
     * @param submittedBy authenticated administrative identity
     * @param status durable operation status
     * @param revision activated revision, if committed
     * @param controlEpoch resulting control epoch, if committed
     * @param reasonCode safe operation result reason
     */
    record OperationRow(UUID operationId, String digest, String targetId, long expectedRevision,
                        Long rollbackFromRevision, String submittedBy, String status, Long revision,
                        Long controlEpoch, String reasonCode) {
    }
}