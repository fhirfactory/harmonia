/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/**
 * PostgreSQL authoritative revision store with a singleton head, row-locked compare-and-set, operation-ID
 * idempotency and explicit reconciliation for uncertain commits. Revision bytes, digest, actor and operation ID are
 * committed together; database conflicts are distinct from uncertain commit outcomes, and no retry is safe under a
 * different operation ID until the original transaction has been reconciled.
 */
public final class JdbcPolicyRepositoryStore implements PolicyRepositoryStore {
    private static final String CREATE_REVISION = """
            CREATE TABLE IF NOT EXISTS themis_policy_revision (
                revision_number BIGINT PRIMARY KEY CHECK (revision_number > 0),
                content_sha256 CHAR(64) NOT NULL,
                canonical_content BYTEA NOT NULL,
                operation_id UUID NOT NULL UNIQUE,
                actor_identity TEXT NOT NULL,
                committed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """;
    private static final String CREATE_HEAD = """
            CREATE TABLE IF NOT EXISTS themis_policy_head (
                singleton BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (singleton = TRUE),
                revision_number BIGINT NOT NULL,
                content_sha256 CHAR(64)
            )
            """;
    private final DataSource dataSource;

    /**
     * Binds the authoritative store to the Central PostgreSQL data source.
     *
     * @param dataSource connection provider for the shared authoritative database
     * @throws NullPointerException if dataSource is {@code null}
     */
    public JdbcPolicyRepositoryStore(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    /**
     * Creates revision/head tables and inserts the singleton revision-zero head if absent; repeated initialization
     * leaves existing committed revision state unchanged.
     *
     * @throws PolicyRepositoryStoreException if schema or initial-head setup fails
     */
    @Override
    public void initialize() {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_REVISION);
            statement.execute(CREATE_HEAD);
            statement.executeUpdate("INSERT INTO themis_policy_head(singleton, revision_number, content_sha256) "
                    + "VALUES (TRUE, 0, NULL) ON CONFLICT (singleton) DO NOTHING");
        } catch (SQLException failure) {
            throw new PolicyRepositoryStoreException("repository schema initialization failed", failure);
        }
    }

    /**
     * Joins the singleton head to its revision row so callers never observe a head without matching canonical bytes.
     *
     * @return current persisted revision, or empty while only the uninitialized revision-zero head exists
     * @throws PolicyRepositoryStoreException if the authoritative head cannot be read from PostgreSQL
     */
    @Override
    public Optional<StoredPolicyRevision> current() {
        String query = """
                SELECT r.revision_number, r.content_sha256, r.canonical_content,
                       r.operation_id, r.actor_identity, r.committed_at
                FROM themis_policy_head h
                JOIN themis_policy_revision r ON r.revision_number = h.revision_number
                WHERE h.singleton = TRUE
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rows = statement.executeQuery()) {
            return rows.next() ? Optional.of(readRevision(rows)) : Optional.empty();
        } catch (SQLException failure) {
            throw new PolicyRepositoryStoreException("repository head read failed", failure);
        }
    }

    /**
     * Validates bytes/digest, locks the singleton head, checks idempotent operation history, and atomically appends
     * a revision while advancing the head. If the commit call fails, it reconciles by the same UUID before deciding
     * whether the result is known or uncertain.
     *
     * @param canonicalContent exact full repository bytes to persist
     * @param contentSha256 SHA-256 digest that must match those bytes
     * @param operationId stable idempotency key
     * @param actorIdentity verified actor recorded with the revision
     * @param expectedCurrentRevision head sequence required for compare-and-set
     * @return committed revision or the same revision for an exact idempotent retry
     * @throws IllegalArgumentException if identity, digest, bytes or expected revision are invalid
     * @throws ConcurrentRevisionException if the head is known to have changed
     * @throws OperationIdConflictException if the UUID is bound to another actor or digest
     * @throws RepositoryCommitUncertainException if transaction outcome cannot be established safely
     * @throws PolicyRepositoryStoreException if the transaction fails before commit is attempted
     */
    @Override
    public RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                                     String actorIdentity, long expectedCurrentRevision) {
        Objects.requireNonNull(canonicalContent, "canonicalContent");
        Objects.requireNonNull(operationId, "operationId");
        requireText(actorIdentity, "actorIdentity");
        if (expectedCurrentRevision < 0 || !isSha256(contentSha256)
                || !sha256(canonicalContent).equals(contentSha256)) {
            throw new IllegalArgumentException("revision, digest or canonical content is invalid");
        }
        boolean commitAttempted = false;
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            Optional<StoredPolicyRevision> existing = byOperation(connection, operationId);
            if (existing.isPresent()) {
                connection.rollback();
                return sameOperationResult(existing.get(), contentSha256, actorIdentity, operationId);
            }
            long actualRevision = lockCurrentRevision(connection);
            if (actualRevision != expectedCurrentRevision) {
                connection.rollback();
                throw new ConcurrentRevisionException(expectedCurrentRevision, actualRevision);
            }
            long nextRevision = Math.addExact(actualRevision, 1);
            insertRevision(connection, nextRevision, contentSha256, canonicalContent, operationId, actorIdentity);
            int updated = advanceHead(connection, actualRevision, nextRevision, contentSha256);
            if (updated != 1) {
                connection.rollback();
                throw new ConcurrentRevisionException(expectedCurrentRevision, lockCurrentRevision(connection));
            }
            commitAttempted = true;
            connection.commit();
            return new RepositoryRevision(nextRevision, contentSha256);
        } catch (SQLException failure) {
            Optional<StoredPolicyRevision> reconciled = reconcile(operationId, contentSha256, actorIdentity);
            if (reconciled.isPresent()) {
                return sameOperationResult(reconciled.get(), contentSha256, actorIdentity, operationId);
            }
            if (commitAttempted) {
                throw new RepositoryCommitUncertainException(operationId, failure);
            }
            throw new PolicyRepositoryStoreException("repository revision transaction failed", failure);
        }
    }

    /** Row-locks the singleton head so concurrent Central instances serialize candidate revision allocation. */
    private long lockCurrentRevision(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT revision_number FROM themis_policy_head WHERE singleton = TRUE FOR UPDATE");
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("repository head row is missing");
            }
            return rows.getLong(1);
        }
    }

    private static void insertRevision(Connection connection, long number, String digest, byte[] content,
                                       UUID operationId, String actor) throws SQLException {
        String insert = "INSERT INTO themis_policy_revision "
                + "(revision_number, content_sha256, canonical_content, operation_id, actor_identity) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insert)) {
            statement.setLong(1, number);
            statement.setString(2, digest);
            statement.setBytes(3, content);
            statement.setObject(4, operationId);
            statement.setString(5, actor);
            statement.executeUpdate();
        }
    }

    private static int advanceHead(Connection connection, long expected, long next, String digest)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE themis_policy_head SET revision_number = ?, content_sha256 = ? "
                        + "WHERE singleton = TRUE AND revision_number = ?")) {
            statement.setLong(1, next);
            statement.setString(2, digest);
            statement.setLong(3, expected);
            return statement.executeUpdate();
        }
    }

    /** Uses a fresh connection after commit failure to determine whether the operation UUID already committed. */
    private Optional<StoredPolicyRevision> reconcile(UUID operationId, String digest, String actorIdentity) {
        try (Connection connection = dataSource.getConnection()) {
            return byOperation(connection, operationId).map(stored -> {
                if (!stored.revision().contentSha256().equals(digest)
                        || !stored.actorIdentity().equals(actorIdentity)) {
                    throw new OperationIdConflictException(operationId);
                }
                return stored;
            });
        } catch (SQLException failure) {
            throw new RepositoryCommitUncertainException(operationId, failure);
        }
    }

    private static Optional<StoredPolicyRevision> byOperation(Connection connection, UUID operationId)
            throws SQLException {
        String query = "SELECT revision_number, content_sha256, canonical_content, operation_id, "
                + "actor_identity, committed_at FROM themis_policy_revision WHERE operation_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, operationId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readRevision(rows)) : Optional.empty();
            }
        }
    }

    /** Reads one persisted row and trims PostgreSQL CHAR padding before validating the digest value object. */
    private static StoredPolicyRevision readRevision(ResultSet rows) throws SQLException {
        long number = rows.getLong("revision_number");
        String digest = rows.getString("content_sha256").trim();
        UUID operationId = rows.getObject("operation_id", UUID.class);
        Timestamp committedAt = rows.getTimestamp("committed_at");
        return new StoredPolicyRevision(new RepositoryRevision(number, digest), operationId,
                rows.getString("actor_identity"), committedAt.toInstant(), rows.getBytes("canonical_content"));
    }

    private static RepositoryRevision sameOperationResult(StoredPolicyRevision stored, String digest,
                                                          String actorIdentity, UUID operationId) {
        if (!stored.revision().contentSha256().equals(digest) || !stored.actorIdentity().equals(actorIdentity)) {
            throw new OperationIdConflictException(operationId);
        }
        return stored.revision();
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("required JDK SHA-256 implementation is unavailable", impossible);
        }
    }

    private static boolean isSha256(String digest) {
        return digest != null && digest.matches("[0-9a-f]{64}");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}