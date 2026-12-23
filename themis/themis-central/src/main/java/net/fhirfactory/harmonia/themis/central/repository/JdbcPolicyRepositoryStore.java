/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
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
    private static final String CREATE_ELIGIBILITY = """
            CREATE TABLE IF NOT EXISTS themis_policy_revision_eligibility (
                revision_number BIGINT PRIMARY KEY REFERENCES themis_policy_revision(revision_number),
                operation_id UUID NOT NULL UNIQUE,
                acknowledged_occurrence_id UUID NOT NULL UNIQUE,
                confirmed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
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
     * Creates revision, head and eligibility tables and inserts the singleton revision-zero head if absent; repeated
     * initialization leaves existing committed and eligible revision state unchanged.
     *
     * @throws PolicyRepositoryStoreException if schema or initial-head setup fails
     */
    @Override
    public void initialize() {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_REVISION);
            statement.execute(CREATE_HEAD);
            statement.execute(CREATE_ELIGIBILITY);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS themis_pending_release_evidence (
                        revision_number BIGINT PRIMARY KEY REFERENCES themis_policy_revision(revision_number),
                        occurrence_id UUID UNIQUE NOT NULL,
                        observed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
                    )
                    """);
            statement.executeUpdate("INSERT INTO themis_policy_head(singleton, revision_number, content_sha256) "
                    + "VALUES (TRUE, 0, NULL) ON CONFLICT (singleton) DO NOTHING");
        } catch (SQLException failure) {
            throw new PolicyRepositoryStoreException("repository schema initialization failed", failure);
        }
    }

    /**
     * Selects the latest revision whose exact operation has a durable eligibility row; a pending newer head remains
     * unavailable to operational consumers while the previous eligible revision remains visible.
     *
     * @return latest eligible revision, or empty if no eligible revision exists
     * @throws PolicyRepositoryStoreException if the authoritative head cannot be read from PostgreSQL
     */
    @Override
    public Optional<StoredPolicyRevision> current() {
        String query = """
                SELECT r.revision_number, r.content_sha256, r.canonical_content,
                       r.operation_id, r.actor_identity, r.committed_at
                FROM themis_policy_revision r
                JOIN themis_policy_revision_eligibility e
                  ON e.revision_number = r.revision_number AND e.operation_id = r.operation_id
                ORDER BY r.revision_number DESC
                LIMIT 1
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rows = statement.executeQuery()) {
            return rows.next() ? Optional.of(readRevision(rows)) : Optional.empty();
        } catch (SQLException failure) {
            throw new PolicyRepositoryStoreException("repository head read failed", failure);
        }
    }

    /** Reads the durable head independently of its effective eligibility state for startup reconciliation. */
    @Override
    public Optional<StoredPolicyRevision> latestCommitted() {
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
            throw new PolicyRepositoryStoreException("latest committed revision read failed", failure);
        }
    }

    /**
     * Bind the first observed normal repository completion to the durable revision.
     * The time is the observation of the completed operation, never a guessed
     * database commit instant. Concurrent Centrals lock the same revision and
     * cannot emit different occurrences. No external calls occur under this lock.
     */
    @Override
    public Occurrence releaseOccurrence(UUID operationId, RepositoryRevision revision) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            StoredPolicyRevision row = lockRevision(connection, revision.number());
            if (!row.operationId().equals(operationId) || !row.revision().equals(revision)
                    || revision.number() == 1) {
                connection.rollback();
                throw new EligibilityCorrelationException(operationId, revision);
            }
            Occurrence observation = pending(connection, row);
            if (observation == null) {
                // Do not retrofit a new occurrence onto an already eligible historical revision.
                if (isEligible(connection, revision.number())) {
                    connection.rollback();
                    throw new EligibilityCorrelationException(operationId, revision);
                }
                try (var insert = connection.prepareStatement("INSERT INTO themis_pending_release_evidence "
                        + "(revision_number, occurrence_id) VALUES (?, ?)")) {
                    insert.setLong(1, revision.number());
                    insert.setObject(2, UUID.randomUUID());
                    if (insert.executeUpdate() != 1) {
                        throw new SQLException("Missing release observation");
                    }
                }
                observation = pending(connection, row);
                if (observation == null) {
                    throw new SQLException("Cannot recover release observation");
                }
            }
            connection.commit();
            return observation;
        } catch (SQLException unavailable) {
            throw new PolicyRepositoryStoreException("Release observation unresolved", unavailable);
        }
    }

    /** Read under the revision lock. Retain the original observation after eligibility for exact replay. */
    private static Occurrence pending(Connection connection, StoredPolicyRevision row) throws SQLException {
        try (var read = connection.prepareStatement("SELECT occurrence_id, observed_at "
                + "FROM themis_pending_release_evidence WHERE revision_number = ?")) {
            read.setLong(1, row.revision().number());
            try (var result = read.executeQuery()) {
                return result.next() ? new Occurrence(result.getObject(1, UUID.class),
                        result.getTimestamp(2).toInstant(), row.actorIdentity(),
                        row.operationId() + ":" + row.revision().number(), "POLICY_REPOSITORY_LOAD_COMMITTED") : null;
            }
        }
    }

    /** Serializes competing acknowledgement retries on the committed revision row and persists one eligibility row. */
    @Override
    public EligibilityConfirmationResult confirmEligibility(UUID operationId, RepositoryRevision revision,
                                                              UUID acknowledgedOccurrenceId) {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(acknowledgedOccurrenceId, "acknowledgedOccurrenceId");
        boolean commitAttempted = false;
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            StoredPolicyRevision committed = lockRevision(connection, revision.number());
            if (!committed.operationId().equals(operationId) || !committed.revision().equals(revision)) {
                connection.rollback();
                throw new EligibilityCorrelationException(operationId, revision);
            }
            if (revision.number() > 1 && !isEligible(connection, revision.number() - 1)) {
                connection.rollback();
                throw new RevisionEligibilityPendingException(revision.number() - 1);
            }
            Occurrence reserved = pending(connection, committed);
            if (revision.number() > 1 && (reserved == null || !reserved.occurrenceId().equals(acknowledgedOccurrenceId))) {
                connection.rollback();
                throw new EligibilityCorrelationException(operationId, revision);
            }
            EligibilityConfirmationResult existing = eligibilityFor(connection, revision.number(), operationId,
                    acknowledgedOccurrenceId);
            if (existing != null) {
                connection.commit();
                return existing;
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO themis_policy_revision_eligibility "
                            + "(revision_number, operation_id, acknowledged_occurrence_id) VALUES (?, ?, ?)")) {
                statement.setLong(1, revision.number());
                statement.setObject(2, operationId);
                statement.setObject(3, acknowledgedOccurrenceId);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Missing eligibility transition");
                }
            }
            commitAttempted = true;
            connection.commit();
            return EligibilityConfirmationResult.CONFIRMED;
        } catch (SQLException failure) {
            if (commitAttempted && isEligibilityDurable(operationId, revision, acknowledgedOccurrenceId)) {
                return EligibilityConfirmationResult.ALREADY_CONFIRMED;
            }
            throw new PolicyRepositoryStoreException("revision eligibility transition could not be established",
                    failure);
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
            if (actualRevision > 0 && !isEligible(connection, actualRevision)) {
                connection.rollback();
                throw new RevisionEligibilityPendingException(actualRevision);
            }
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

    private static StoredPolicyRevision lockRevision(Connection connection, long revisionNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT revision_number, content_sha256, "
                + "canonical_content, operation_id, actor_identity, committed_at "
                + "FROM themis_policy_revision WHERE revision_number = ? FOR UPDATE")) {
            statement.setLong(1, revisionNumber);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new EligibilityCorrelationException(null,
                            new RepositoryRevision(revisionNumber, "0".repeat(64)));
                }
                return readRevision(rows);
            }
        }
    }

    private static boolean isEligible(Connection connection, long revisionNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT EXISTS (SELECT 1 "
                + "FROM themis_policy_revision r JOIN themis_policy_revision_eligibility e "
                + "ON e.revision_number = r.revision_number AND e.operation_id = r.operation_id "
                + "WHERE r.revision_number = ?)")) {
            statement.setLong(1, revisionNumber);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() && rows.getBoolean(1);
            }
        }
    }

    private static EligibilityConfirmationResult eligibilityFor(Connection connection, long revisionNumber,
                                                                  UUID operationId, UUID occurrence) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT operation_id, acknowledged_occurrence_id "
                + "FROM themis_policy_revision_eligibility WHERE revision_number = ?")) {
            statement.setLong(1, revisionNumber);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                if (!operationId.equals(rows.getObject("operation_id", UUID.class))
                        || !occurrence.equals(rows.getObject("acknowledged_occurrence_id", UUID.class))) {
                    throw new EligibilityCorrelationException(operationId,
                            new RepositoryRevision(revisionNumber, "0".repeat(64)));
                }
                return EligibilityConfirmationResult.ALREADY_CONFIRMED;
            }
        }
    }

    private boolean isEligibilityDurable(UUID operationId, RepositoryRevision revision, UUID occurrence) {
        try (Connection connection = dataSource.getConnection()) {
            StoredPolicyRevision committed = byOperation(connection, operationId).orElse(null);
            return committed != null && committed.revision().equals(revision)
                    && eligibilityFor(connection, revision.number(), operationId, occurrence) != null;
        } catch (SQLException unavailable) {
            return false;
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