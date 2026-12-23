/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.state;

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
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalTargetState;
import net.fhirfactory.harmonia.kybernetes.central.repository.AuthoritativePostgres;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcCurrentStateQueries;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetAuthoritySnapshot;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetRevision;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetDocumentValidationException;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;

/**
 * Reads target, control and registry state from one bounded repeatable-read PostgreSQL snapshot. The connection is
 * opened through {@link AuthoritativePostgres}, whose writer fence checks the connected server's mapped identity and
 * timeline before a state read is trusted.
 */
public final class ControlPlaneSnapshotReader {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;
    private final TargetXmlCodec targetCodec;
    private final Clock clock;
    private final Duration authorityLease;
    private final Duration maximumObservationLifetime;

    /**
     * Binds the active writer, safe target decoder and short authority leases.
     *
     * @param postgres current-writer provider with member/timeline fencing
     * @param targetCodec secure target XML decoder
     * @param clock trusted snapshot-time source
     * @param authorityLease validity assigned only after the transaction commits
     * @param maximumObservationLifetime row evidence upper bound
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if either lease is not positive
     */
    public ControlPlaneSnapshotReader(AuthoritativePostgres postgres, TargetXmlCodec targetCodec,
                                      Clock clock, Duration authorityLease,
                                      Duration maximumObservationLifetime) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
        this.targetCodec = Objects.requireNonNull(targetCodec, "targetCodec");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.authorityLease = positive(authorityLease, "authorityLease");
        this.maximumObservationLifetime = positive(maximumObservationLifetime, "maximumObservationLifetime");
    }

    /**
     * Reads all readiness inputs in one current-writer transaction. A cache entry is not authoritative
     * unless this method returns after a confirmed commit.
     *
     * @return coherent target, control and Current-State values
     * @throws SQLException when the current writer cannot establish a consistent read
     * @throws TargetDocumentValidationException when retained XML cannot be safely decoded
     * @throws SQLException when the transaction or commit fails; no authoritative snapshot is returned
     */
    public ControlPlaneStateSnapshot read() throws SQLException, TargetDocumentValidationException {
        Instant readStartedAt = clock.instant();
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            try (Statement timeout = connection.createStatement()) {
                timeout.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                timeout.execute("SET LOCAL statement_timeout = '3s'");
            }
            TargetRow targetRow = readTargetRow(connection);
            long stateEpoch = readStateEpoch(connection);
            List<net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation> observations =
                    JdbcCurrentStateQueries.readObservations(connection, maximumObservationLifetime);
            Optional<TargetRevision> revision = Optional.ofNullable(targetRow.revision());
            OperationalTargetState target = null;
            if (revision.isPresent()) {
                target = targetCodec.decode(revision.orElseThrow().document());
                if (!target.targetId().equals(revision.orElseThrow().targetId())) {
                    throw new SQLException("TARGET_REVISION_ID_MISMATCH", "55000");
                }
            }
            connection.commit();
            Instant validUntil = readStartedAt.plus(authorityLease);
            TargetAuthoritySnapshot authority = new TargetAuthoritySnapshot(targetRow.revisionNumber(), target,
                    targetRow.controlState(), targetRow.controlEpoch(), readStartedAt, validUntil);
            CurrentStateSnapshot current = new CurrentStateSnapshot(stateEpoch, readStartedAt, validUntil, true,
                    observations);
            return new ControlPlaneStateSnapshot(authority, current, readStartedAt);
        }
    }

    /** Reads singleton target/control rows in the same repeatable-read transaction as registry observations. */
    private static TargetRow readTargetRow(Connection connection) throws SQLException {
        String query = "SELECT et.revision, cs.state, cs.control_epoch, tr.operation_id, tr.target_id, "
                + "tr.xml_document, tr.payload_sha256, tr.submitted_by, tr.created_at, tr.rollback_from_revision "
                + "FROM kybernetes_effective_target et CROSS JOIN kybernetes_control_state cs "
                + "LEFT JOIN kybernetes_target_revision tr ON tr.revision = et.revision "
                + "WHERE et.singleton = TRUE AND cs.singleton = TRUE";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("AUTHORITY_ROWS_MISSING", "55000");
                }
                long revisionNumber = result.getLong("revision");
                Long revision = result.wasNull() ? null : revisionNumber;
                TargetRevision stored = revision == null ? null : targetRevision(result);
                return new TargetRow(revision, ControlState.valueOf(result.getString("state")),
                        result.getLong("control_epoch"), stored);
            }
        }
    }

    /** Verifies stored XML digest before exposing it to the target decoder. */
    private static TargetRevision targetRevision(ResultSet result) throws SQLException {
        byte[] document = result.getBytes("xml_document");
        String digest = result.getString("payload_sha256").trim();
        if (document == null || !sha256(document).equals(digest)) {
            throw new SQLException("TARGET_REVISION_DIGEST_MISMATCH", "55000");
        }
        long rollback = result.getLong("rollback_from_revision");
        Long rollbackRevision = result.wasNull() ? null : rollback;
        Timestamp created = result.getTimestamp("created_at");
        return new TargetRevision(result.getLong("revision"), result.getObject("operation_id", UUID.class),
                result.getString("target_id"), document, digest, result.getString("submitted_by"),
                created.toInstant(), rollbackRevision);
    }

    /** Reads the current-state epoch and treats a missing singleton as a broken authority schema. */
    private static long readStateEpoch(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT state_epoch FROM kybernetes_current_state_epoch WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("CURRENT_STATE_EPOCH_MISSING", "55000");
                }
                return result.getLong(1);
            }
        }
    }

    /** Uses the required SHA-256 digest to detect stored target-byte alteration before parsing. */
    private static String sha256(byte[] input) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    /** Rejects zero or negative authority periods rather than creating instantaneous/undefined leases. */
    private static Duration positive(Duration duration, String name) {
        Objects.requireNonNull(duration, name);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return duration;
    }

    /**
     * Minimal row bundle read under the snapshot transaction.
     *
     * @param revisionNumber effective immutable revision, if any
     * @param controlState durable global control state
     * @param controlEpoch durable control decision epoch
     * @param revision retained immutable revision and XML digest metadata
     */
    private record TargetRow(Long revisionNumber, ControlState controlState, long controlEpoch,
                             TargetRevision revision) {
    }
}