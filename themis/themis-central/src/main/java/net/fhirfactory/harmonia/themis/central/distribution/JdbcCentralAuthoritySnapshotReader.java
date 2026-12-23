/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.AuthorityCurrencySnapshot;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.CentralAuthorityStateSnapshot;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStoreException;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/**
 * PostgreSQL repeatable-read reader that projects repository head and Passport currency from one transaction snapshot.
 * Active/active Central nodes use this boundary to avoid mixing data across commit points; missing repository head
 * returns empty, while incomplete or unavailable database authority raises a store failure rather than a partial view.
 */
public final class JdbcCentralAuthoritySnapshotReader implements CentralAuthoritySnapshotReader {
    private final DataSource dataSource;

    /**
     * Binds the consistent authority reader to Central's configured PostgreSQL data source.
     *
     * @param dataSource connection provider for the authoritative Central database
     * @throws NullPointerException if dataSource is {@code null}
     */
    public JdbcCentralAuthoritySnapshotReader(DataSource dataSource) {
        this.dataSource = java.util.Objects.requireNonNull(dataSource, "dataSource");
    }

    /**
     * Reads repository head and currency rows under repeatable-read isolation and commits the read snapshot only
     * after both components are established.
     *
     * @return complete consistent state, or empty before the repository has been initialized
     * @throws PolicyRepositoryStoreException if a database read or currency bound check fails
     */
    @Override
    public Optional<CentralAuthorityStateSnapshot> current() {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            StoredPolicyRevision repository = currentRepository(connection).orElse(null);
            if (repository == null) {
                connection.commit();
                return Optional.empty();
            }
            AuthorityCurrencySnapshot currency = currency(connection);
            connection.commit();
            return Optional.of(new CentralAuthorityStateSnapshot(repository, currency));
        } catch (SQLException failure) {
            throw new PolicyRepositoryStoreException("Central authority snapshot could not be established", failure);
        }
    }

    private static Optional<StoredPolicyRevision> currentRepository(Connection connection) throws SQLException {
        String query = """
                SELECT r.revision_number, r.content_sha256, r.canonical_content,
                       r.operation_id, r.actor_identity, r.committed_at
                FROM themis_policy_revision r
                JOIN themis_policy_revision_eligibility e
                  ON e.revision_number = r.revision_number AND e.operation_id = r.operation_id
                ORDER BY r.revision_number DESC
                LIMIT 1
                """;
        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                return Optional.empty();
            }
            long number = rows.getLong("revision_number");
            Timestamp committedAt = rows.getTimestamp("committed_at");
            return Optional.of(new StoredPolicyRevision(new RepositoryRevision(number,
                    rows.getString("content_sha256").trim()), rows.getObject("operation_id", UUID.class),
                    rows.getString("actor_identity"), committedAt.toInstant(), rows.getBytes("canonical_content")));
        }
    }

    private static AuthorityCurrencySnapshot currency(Connection connection) throws SQLException {
        long epoch;
        long revocationSequence;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT epoch, revocation_sequence FROM themis_passport_authority_epoch WHERE singleton = TRUE");
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("Passport authority state row is missing");
            }
            epoch = rows.getLong("epoch");
            revocationSequence = rows.getLong("revocation_sequence");
        }
        Set<UUID> revoked = new TreeSet<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT passport_id FROM themis_passport WHERE revoked_at IS NOT NULL ORDER BY passport_id");
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                revoked.add(rows.getObject(1, UUID.class));
                if (revoked.size() > 20_000) {
                    throw new SQLException("Passport revocation set exceeds the configured bound");
                }
            }
        }
        return new AuthorityCurrencySnapshot(epoch, revocationSequence, revoked);
    }
}