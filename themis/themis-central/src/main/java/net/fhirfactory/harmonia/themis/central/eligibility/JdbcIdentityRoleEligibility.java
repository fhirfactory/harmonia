/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.eligibility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.passport.PassportLedgerException;
/**
 * PostgreSQL-backed durable Central identity-to-Role eligibility ledger. Assignment history is retained rather than
 * physically deleted, active grants are unique per identity/Role pair, and every effective change locks and advances
 * the shared Passport authority epoch in the same transaction so previously issued Passports become stale.
 */
public final class JdbcIdentityRoleEligibility implements IdentityRoleEligibility {
    private static final String CREATE_ASSIGNMENTS = """
            CREATE TABLE IF NOT EXISTS themis_identity_role_assignment (
                assignment_id UUID PRIMARY KEY,
                identity_id TEXT NOT NULL,
                role_id TEXT NOT NULL,
                granted_by TEXT NOT NULL,
                granted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                revoked_by TEXT,
                revoked_at TIMESTAMPTZ,
                revocation_reason TEXT
            )
            """;
    private final DataSource dataSource;

    /**
     * Binds the eligibility ledger to Central's configured PostgreSQL data source.
     *
     * @param dataSource transactional database connection provider
     * @throws NullPointerException if dataSource is {@code null}
     */
    public JdbcIdentityRoleEligibility(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    /**
     * Creates the append-preserving assignment table and partial unique index for active grants. Initialization is
     * safe to repeat and does not create identity eligibility implicitly.
     *
     * @throws PassportLedgerException if schema creation cannot be completed
     */
    public void initialize() {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_ASSIGNMENTS);
            statement.execute("CREATE UNIQUE INDEX IF NOT EXISTS themis_active_identity_role "
                    + "ON themis_identity_role_assignment(identity_id, role_id) WHERE revoked_at IS NULL");
        } catch (SQLException failure) {
            throw new PassportLedgerException("Role eligibility schema initialization failed", failure);
        }
    }

    /**
     * Returns false for unknown identities/Roles and database failures; only an active durable assignment to a
     * Role present in current content can establish eligibility.
     *
     * @param identity verified provider-independent identity
     * @param roleId selected Role requested for issuance
     * @param currentContent complete current repository content
     * @return true only when the Role exists and its active assignment is found
     */
    @Override
    public boolean isEligible(VerifiedIdentity identity, String roleId, PolicyRepositoryContent currentContent) {
        if (identity == null || roleId == null || currentContent == null
                || !currentContent.roles().containsKey(roleId)) {
            return false;
        }
        String identityId = identity.identityId();
        if (!isIdentityKey(identityId) || !isRoleId(roleId)) {
            return false;
        }
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM themis_identity_role_assignment "
                             + "WHERE identity_id = ? AND role_id = ? AND revoked_at IS NULL")) {
            statement.setString(1, identityId);
            statement.setString(2, roleId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException unavailable) {
            return false;
        }
    }

    /** Adds initial deployment-owned eligibility before a manager Passport is issued. */
    long grantBootstrapRole(String identityId, String roleId) {
        return grantBootstrapRole(identityId, roleId, "deployment-bootstrap");
    }

    /**
     * Adds initial eligibility for the restricted Bootstrap provisioning boundary and records the verified actor.
     *
     * @param identityId provider-qualified stable identity key receiving the grant
     * @param roleId stable selected Role identifier
     * @param bootstrapActor bounded identity of the Bootstrap actor
     * @return current or newly advanced authority epoch after the transaction
     * @throws IllegalArgumentException if identity, Role or actor identifiers are malformed
     * @throws PassportLedgerException if the transactional assignment update fails
     */
    public long grantBootstrapRole(String identityId, String roleId, String bootstrapActor) {
        return grant(identityId, roleId, bootstrapActor);
    }

    /** Adds an authorised assignment and invalidates Passports through the shared authority epoch. */
    long grantAuthorized(String identityId, String roleId, String grantedBy) {
        return grant(identityId, roleId, grantedBy);
    }

    /** Withdraws an authorised assignment and invalidates existing Passports atomically. */
    long withdrawAuthorized(String identityId, String roleId, String revokedBy, String reasonCode) {
        requireIdentityKey(identityId);
        requireRoleId(roleId);
        requireActor(revokedBy);
        if (reasonCode == null || !reasonCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("reasonCode has an invalid format");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            long epoch = lockEpoch(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE themis_identity_role_assignment SET revoked_by = ?, revoked_at = CURRENT_TIMESTAMP, "
                            + "revocation_reason = ? WHERE identity_id = ? AND role_id = ? AND revoked_at IS NULL")) {
                statement.setString(1, revokedBy);
                statement.setString(2, reasonCode);
                statement.setString(3, identityId);
                statement.setString(4, roleId);
                if (statement.executeUpdate() == 0) {
                    connection.rollback();
                    return epoch;
                }
            }
            return advanceEpoch(connection, epoch);
        } catch (SQLException failure) {
            throw new PassportLedgerException("Role eligibility withdrawal could not be committed", failure);
        }
    }

    private long grant(String identityId, String roleId, String grantedBy) {
        requireIdentityKey(identityId);
        requireRoleId(roleId);
        requireActor(grantedBy);
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            long epoch = lockEpoch(connection);
            if (isAssigned(connection, identityId, roleId)) {
                connection.rollback();
                return epoch;
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO themis_identity_role_assignment "
                            + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, identityId);
                statement.setString(3, roleId);
                statement.setString(4, grantedBy);
                statement.executeUpdate();
            }
            return advanceEpoch(connection, epoch);
        } catch (SQLException failure) {
            throw new PassportLedgerException("Role eligibility grant could not be committed", failure);
        }
    }

    private static boolean isAssigned(Connection connection, String identityId, String roleId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM themis_identity_role_assignment "
                        + "WHERE identity_id = ? AND role_id = ? AND revoked_at IS NULL FOR UPDATE")) {
            statement.setString(1, identityId);
            statement.setString(2, roleId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static long lockEpoch(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT epoch FROM themis_passport_authority_epoch WHERE singleton = TRUE FOR UPDATE");
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("Passport authority epoch row is missing");
            }
            return rows.getLong(1);
        }
    }

    private static long advanceEpoch(Connection connection, long current) throws SQLException {
        long next = Math.addExact(current, 1);
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE themis_passport_authority_epoch SET epoch = ? WHERE singleton = TRUE AND epoch = ?")) {
            statement.setLong(1, next);
            statement.setLong(2, current);
            if (statement.executeUpdate() != 1) {
                connection.rollback();
                throw new SQLException("Passport authority epoch changed concurrently");
            }
        }
        connection.commit();
        return next;
    }

    private static void requireIdentityKey(String value) {
        if (!isIdentityKey(value)) {
            throw new IllegalArgumentException("identity key must be a provider-qualified SHA-256 identifier");
        }
    }

    private static boolean isIdentityKey(String value) {
        return value != null && value.matches("oidc:[0-9a-f]{64}");
    }

    private static void requireRoleId(String value) {
        if (!isRoleId(value)) {
            throw new IllegalArgumentException("roleId has an invalid format");
        }
    }

    private static boolean isRoleId(String value) {
        return value != null && value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    }

    private static void requireActor(String value) {
        if (value == null || value.isBlank() || value.length() > 256) {
            throw new IllegalArgumentException("assignment actor must be explicit and bounded");
        }
    }
}