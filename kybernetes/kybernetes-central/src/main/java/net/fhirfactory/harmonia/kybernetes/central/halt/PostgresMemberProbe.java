/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import javax.sql.DataSource;

/**
 * Probes one configured PostgreSQL HA member independently for role, timeline and functional read/write. The direct
 * DataSource avoids routing both probes through the current writer. Query statements have two-second bounds after a
 * connection is acquired, but that bound does not cover {@link DataSource#getConnection()}; acquisition latency depends
 * on the supplied DataSource. Only a JDBC connection-class (08) acquisition failure is qualified as unreachable;
 * authentication, configuration and unknown acquisition failures remain non-authoritative. Primary write capability
 * is checked using a rollback-only transaction, and no patient or workload content is read.
 */
public final class PostgresMemberProbe {
    private static final int QUERY_TIMEOUT_SECONDS = 2;
    private final String deploymentScope;
    private final String memberId;
    private final String observerId;
    private final DataSource memberDataSource;
    private final Duration evidenceLifetime;
    private final Clock clock;

    /**
     * Binds one direct member endpoint and its bounded evidence interval.
     *
     * @param deploymentScope configured deployment scope
     * @param memberId exact HA member identity
     * @param observerId CentralEngine performing this direct observation
     * @param memberDataSource direct DataSource for that member, not the HA writer selector; it must bound connection
     *                         acquisition because the SQL query timeout does not
     * @param evidenceLifetime maximum validity interval for the sample
     * @param clock trusted timestamp source
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if an identifier or evidence lifetime is invalid
     */
    public PostgresMemberProbe(String deploymentScope, String memberId, String observerId,
                               DataSource memberDataSource, Duration evidenceLifetime, Clock clock) {
        this.deploymentScope = Objects.requireNonNull(deploymentScope, "deploymentScope");
        this.memberId = Objects.requireNonNull(memberId, "memberId");
        this.observerId = Objects.requireNonNull(observerId, "observerId");
        this.memberDataSource = Objects.requireNonNull(memberDataSource, "memberDataSource");
        this.evidenceLifetime = Objects.requireNonNull(evidenceLifetime, "evidenceLifetime");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !memberId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !observerId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || evidenceLifetime.isZero() || evidenceLifetime.isNegative()) {
            throw new IllegalArgumentException("PostgreSQL probe configuration is invalid");
        }
    }

    /**
     * Performs one direct connection, role/timeline query and rollback-only database write probe. Query execution is
     * bounded after connection acquisition; acquisition itself follows the supplied DataSource's timeout behavior.
     * SQL failures become conservative evidence values rather than escaping or being logged with database details.
     *
     * @return one probe sample; only a connection-class acquisition failure can contribute to pair-loss assessment
     */
    public DatabaseMemberEvidence probe() {
        boolean reachable = false;
        boolean readFunctional = false;
        boolean writeFunctional = false;
        boolean inRecovery = false;
        long timeline = 0;
        DatabaseMemberRole role = DatabaseMemberRole.UNKNOWN;
        boolean fenced = false;
        boolean authoritative = true;
        try (Connection connection = memberDataSource.getConnection()) {
            reachable = true;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT pg_is_in_recovery(), timeline_id FROM pg_control_checkpoint()")) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("POSTGRES_PROBE_RESULT_MISSING", "08006");
                    }
                    inRecovery = result.getBoolean(1);
                    timeline = result.getLong(2);
                    role = inRecovery ? DatabaseMemberRole.STANDBY : DatabaseMemberRole.PRIMARY;
                    readFunctional = timeline > 0;
                }
            }
            if (readFunctional && !inRecovery) {
                writeFunctional = rollbackOnlyWriterCapabilityProbe(connection);
            }
        } catch (SQLException unavailable) {
            if (!readFunctional) {
                role = DatabaseMemberRole.UNKNOWN;
                timeline = 0;
                authoritative = isConnectionFailure(unavailable);
            }
        }
        Instant observedAt = clock.instant();
        return new DatabaseMemberEvidence(deploymentScope, memberId, observerId, reachable, readFunctional,
                writeFunctional, role, timeline, fenced, observedAt, observedAt.plus(evidenceLifetime), authoritative);
    }

    /** Classifies only JDBC SQLState class 08 as established connection failure; unknown causes fail closed. */
    private static boolean isConnectionFailure(SQLException failure) {
        String sqlState = failure.getSQLState();
        return sqlState != null && sqlState.startsWith("08");
    }

    /** Executes a small primary-only write transaction and rolls it back to test capability without retaining a row. */
    private boolean rollbackOnlyWriterCapabilityProbe(Connection connection) {
        boolean originalAutoCommit;
        try {
            originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.execute("CREATE TABLE IF NOT EXISTS kybernetes_writer_probe ("
                        + "probe_id UUID PRIMARY KEY, observer_id VARCHAR(128) NOT NULL, probed_at TIMESTAMPTZ NOT NULL)");
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO kybernetes_writer_probe (probe_id, observer_id, probed_at) VALUES (?, ?, ?)")) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, observerId);
                statement.setTimestamp(3, Timestamp.from(clock.instant()));
                if (statement.executeUpdate() != 1) {
                    connection.rollback();
                    connection.setAutoCommit(originalAutoCommit);
                    return false;
                }
            }
            connection.rollback();
            connection.setAutoCommit(originalAutoCommit);
            return true;
        } catch (SQLException unavailable) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                return false;
            }
            return false;
        }
    }
}