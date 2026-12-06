/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.passport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.AuthorityCurrencySnapshot;
/** PostgreSQL Passport ledger with epoch invalidation and transactionally replaced credentials. */
public final class JdbcPassportLedger implements PassportLedger {
    private static final String CREATE_EPOCH = """
            CREATE TABLE IF NOT EXISTS themis_passport_authority_epoch (
                singleton BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (singleton = TRUE),
                epoch BIGINT NOT NULL CHECK (epoch >= 0),
                revocation_sequence BIGINT NOT NULL DEFAULT 0 CHECK (revocation_sequence >= 0)
            )
            """;
    private static final String CREATE_PASSPORT = """
            CREATE TABLE IF NOT EXISTS themis_passport (
                passport_id UUID PRIMARY KEY,
                identity_id TEXT NOT NULL,
                selected_role_id TEXT NOT NULL,
                issued_at TIMESTAMPTZ NOT NULL,
                expires_at TIMESTAMPTZ NOT NULL,
                authority_epoch BIGINT NOT NULL CHECK (authority_epoch >= 0),
                revoked_at TIMESTAMPTZ,
                revocation_reason TEXT
            )
            """;
    private final DataSource dataSource;

    public JdbcPassportLedger(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    @Override
    public void initialize() {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_EPOCH);
            statement.execute("ALTER TABLE themis_passport_authority_epoch ADD COLUMN IF NOT EXISTS "
                    + "revocation_sequence BIGINT NOT NULL DEFAULT 0 CHECK (revocation_sequence >= 0)");
            statement.execute(CREATE_PASSPORT);
            statement.executeUpdate("INSERT INTO themis_passport_authority_epoch(singleton, epoch) "
                    + "VALUES (TRUE, 0) ON CONFLICT (singleton) DO NOTHING");
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport ledger initialization failed", failure);
        }
    }

    @Override
    public long currentAuthorityEpoch() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT epoch FROM themis_passport_authority_epoch WHERE singleton = TRUE");
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new PassportLedgerException("Passport authority epoch is missing");
            }
            return rows.getLong(1);
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport authority epoch is unavailable", failure);
        }
    }

    @Override
    public AuthorityCurrencySnapshot currentCurrencySnapshot() {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            long epoch;
            long sequence;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT epoch, revocation_sequence FROM themis_passport_authority_epoch WHERE singleton = TRUE");
                 ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Passport authority state row is missing");
                }
                epoch = rows.getLong("epoch");
                sequence = rows.getLong("revocation_sequence");
            }
            java.util.Set<java.util.UUID> revoked = new java.util.TreeSet<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT passport_id FROM themis_passport WHERE revoked_at IS NOT NULL ORDER BY passport_id");
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    revoked.add(rows.getObject(1, java.util.UUID.class));
                    if (revoked.size() > 20_000) {
                        throw new SQLException("revocation set exceeds the configured heartbeat bound");
                    }
                }
            }
            connection.commit();
            return new AuthorityCurrencySnapshot(epoch, sequence, revoked);
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport currency snapshot is unavailable", failure);
        }
    }

    @Override
    public void register(Passport passport) {
        Objects.requireNonNull(passport, "passport");
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            long epoch = lockEpoch(connection);
            if (passport.authorityEpoch() != epoch) {
                connection.rollback();
                throw new PassportLedgerException("Passport authority epoch changed before issuance");
            }
            if (exists(connection, passport.passportId())) {
                connection.rollback();
                if (sameClaims(connection, passport)) {
                    return;
                }
                throw new PassportLedgerException("Passport identifier is already bound to different claims");
            }
            insert(connection, passport);
            connection.commit();
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport issuance could not be durably recorded", failure);
        }
    }

    @Override
    public void replace(Passport current, Passport replacement) {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(replacement, "replacement");
        if (current.passportId().equals(replacement.passportId())
                || !current.identityId().equals(replacement.identityId())) {
            throw new IllegalArgumentException("replacement must have a new ID and the same identity");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            long epoch = lockEpoch(connection);
            if (replacement.authorityEpoch() != epoch || !samePassport(connection, current, false)) {
                connection.rollback();
                throw new PassportLedgerException("Passport changed or authority epoch advanced during renewal");
            }
            insert(connection, replacement);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE themis_passport SET revoked_at = CURRENT_TIMESTAMP, revocation_reason = 'RENEWED' "
                            + "WHERE passport_id = ? AND revoked_at IS NULL")) {
                statement.setObject(1, current.passportId());
                if (statement.executeUpdate() != 1) {
                    connection.rollback();
                    throw new PassportLedgerException("previous Passport is no longer current");
                }
            }
            incrementRevocationSequence(connection);
            connection.commit();
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport renewal could not be committed", failure);
        }
    }

    @Override
    public void revoke(Passport passport, String reasonCode) {
        Objects.requireNonNull(passport, "passport");
        if (reasonCode == null || !reasonCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("reasonCode has an invalid format");
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            PassportRow current = readPassportForUpdate(connection, passport.passportId());
            if (current == null || !current.identityId().equals(passport.identityId())) {
                connection.rollback();
                throw new PassportLedgerException("Passport is not present for the asserted identity");
            }
            if (current.revokedAt() == null) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE themis_passport SET revoked_at = CURRENT_TIMESTAMP, revocation_reason = ? "
                                + "WHERE passport_id = ? AND revoked_at IS NULL")) {
                    statement.setString(1, reasonCode);
                    statement.setObject(2, passport.passportId());
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        throw new PassportLedgerException("Passport revocation state changed concurrently");
                    }
                }
                incrementRevocationSequence(connection);
            }
            connection.commit();
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport revocation could not be durably recorded", failure);
        }
    }

    @Override
    public PassportCurrencyStatus check(Passport passport) {
        if (passport == null) {
            return PassportCurrencyStatus.STALE;
        }
        try (Connection connection = dataSource.getConnection()) {
            long epoch = readEpoch(connection);
            PassportRow row = readPassport(connection, passport.passportId());
            if (row == null || !row.matches(passport)) {
                return PassportCurrencyStatus.STALE;
            }
            if (row.revokedAt() != null) {
                return PassportCurrencyStatus.REVOKED;
            }
            return passport.authorityEpoch() == epoch ? PassportCurrencyStatus.CURRENT : PassportCurrencyStatus.STALE;
        } catch (SQLException | RuntimeException unavailable) {
            return PassportCurrencyStatus.UNAVAILABLE;
        }
    }

    /** Advances the identity/Role authority epoch after a governed eligibility change. */
    public long advanceAuthorityEpoch() {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            long current = lockEpoch(connection);
            long next = Math.addExact(current, 1);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE themis_passport_authority_epoch SET epoch = ? WHERE singleton = TRUE AND epoch = ?")) {
                statement.setLong(1, next);
                statement.setLong(2, current);
                if (statement.executeUpdate() != 1) {
                    connection.rollback();
                    throw new PassportLedgerException("Passport authority epoch changed concurrently");
                }
            }
            connection.commit();
            return next;
        } catch (SQLException failure) {
            throw new PassportLedgerException("Passport authority epoch could not be advanced", failure);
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

    private static long readEpoch(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT epoch FROM themis_passport_authority_epoch WHERE singleton = TRUE");
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("Passport authority epoch row is missing");
            }
            return rows.getLong(1);
        }
    }

    private static void incrementRevocationSequence(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE themis_passport_authority_epoch SET revocation_sequence = revocation_sequence + 1 "
                        + "WHERE singleton = TRUE")) {
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Passport authority state row is missing");
            }
        }
    }

    private static boolean exists(Connection connection, java.util.UUID passportId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM themis_passport WHERE passport_id = ?")) {
            statement.setObject(1, passportId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static boolean sameClaims(Connection connection, Passport passport) throws SQLException {
        PassportRow row = readPassport(connection, passport.passportId());
        return row != null && row.matches(passport);
    }

    private static boolean samePassport(Connection connection, Passport passport, boolean requireUnrevoked)
            throws SQLException {
        PassportRow row = readPassport(connection, passport.passportId());
        return row != null && row.matches(passport) && (!requireUnrevoked || row.revokedAt() == null);
    }

    private static void insert(Connection connection, Passport passport) throws SQLException {
        String sql = "INSERT INTO themis_passport (passport_id, identity_id, selected_role_id, issued_at, "
                + "expires_at, authority_epoch) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, passport.passportId());
            statement.setString(2, passport.identityId());
            statement.setString(3, passport.selectedRoleId());
            statement.setTimestamp(4, Timestamp.from(passport.issuedAt()));
            statement.setTimestamp(5, Timestamp.from(passport.expiresAt()));
            statement.setLong(6, passport.authorityEpoch());
            statement.executeUpdate();
        }
    }

    private static PassportRow readPassport(Connection connection, java.util.UUID passportId) throws SQLException {
        String sql = "SELECT identity_id, selected_role_id, issued_at, expires_at, authority_epoch, revoked_at "
                + "FROM themis_passport WHERE passport_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, passportId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                Timestamp revokedAt = rows.getTimestamp("revoked_at");
                return new PassportRow(rows.getString("identity_id"), rows.getString("selected_role_id"),
                        rows.getTimestamp("issued_at").toInstant(), rows.getTimestamp("expires_at").toInstant(),
                        rows.getLong("authority_epoch"), revokedAt == null ? null : revokedAt.toInstant());
            }
        }
    }

    private static PassportRow readPassportForUpdate(Connection connection, java.util.UUID passportId)
            throws SQLException {
        String sql = "SELECT identity_id, selected_role_id, issued_at, expires_at, authority_epoch, revoked_at "
                + "FROM themis_passport WHERE passport_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, passportId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                Timestamp revokedAt = rows.getTimestamp("revoked_at");
                return new PassportRow(rows.getString("identity_id"), rows.getString("selected_role_id"),
                        rows.getTimestamp("issued_at").toInstant(), rows.getTimestamp("expires_at").toInstant(),
                        rows.getLong("authority_epoch"), revokedAt == null ? null : revokedAt.toInstant());
            }
        }
    }

    private record PassportRow(String identityId, String selectedRoleId, java.time.Instant issuedAt,
                               java.time.Instant expiresAt, long authorityEpoch, java.time.Instant revokedAt) {
        private boolean matches(Passport passport) {
            return identityId.equals(passport.identityId()) && selectedRoleId.equals(passport.selectedRoleId())
                    && sameDatabaseInstant(issuedAt, passport.issuedAt())
                    && sameDatabaseInstant(expiresAt, passport.expiresAt())
                    && authorityEpoch == passport.authorityEpoch();
        }

        private static boolean sameDatabaseInstant(java.time.Instant stored, java.time.Instant claim) {
            return stored.truncatedTo(ChronoUnit.MICROS).equals(claim.truncatedTo(ChronoUnit.MICROS));
        }
    }
}