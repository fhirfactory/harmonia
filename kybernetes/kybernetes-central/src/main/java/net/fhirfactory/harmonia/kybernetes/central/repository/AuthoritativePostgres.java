/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.util.Objects;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresMemberIdentityResolver;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresTimelineFence;
import net.fhirfactory.harmonia.kybernetes.central.halt.WriterFenceDecision;

/**
 * Selects only a writable PostgreSQL endpoint for authoritative operations.
 * The configured DataSource must already route to the HA-selected writer. Role
 * inspection alone cannot fence a network-isolated former primary; when a
 * {@link PostgresTimelineFence} is configured, a writer whose timeline is below
 * the highest independently probed timeline, or which shares its writable
 * timeline with another member, is refused before any authoritative write.
 */
public final class AuthoritativePostgres {
    /** Short timeout for verifying the selected endpoint before exposing its connection. */
    private static final int VALIDATION_TIMEOUT_SECONDS = 2;
    /** HA-selected writer DataSource supplied by deployment composition. */
    private final DataSource dataSource;
    /** Optional observer-backed role/timeline safety fence used by the active Central profile. */
    private final PostgresTimelineFence timelineFence;
    /** Exact mapping from the connected server address to a configured HA member. */
    private final PostgresMemberIdentityResolver memberIdentityResolver;

    /**
     * Binds a DataSource that is configured for the current HA writer endpoint for controlled legacy use. Without a
     * timeline fence, this constructor checks only PostgreSQL recovery state and is not the active Central profile.
     *
     * @param dataSource HA-selected writer DataSource
     * @throws NullPointerException if {@code dataSource} is null
     */
    public AuthoritativePostgres(DataSource dataSource) {
        this(dataSource, null, null);
    }

    /**
     * Binds a writer endpoint to fresh member identity and timeline fencing evidence.
     *
     * @param dataSource HA-selected writer DataSource
     * @param timelineFence live observer-backed monotonic timeline guard
     * @param memberIdentityResolver exact server address-to-configured-member resolver
     * @throws NullPointerException if {@code dataSource} is null
     * @throws IllegalArgumentException if the fence and resolver are not both configured or both absent
     */
    public AuthoritativePostgres(DataSource dataSource, PostgresTimelineFence timelineFence,
                                 PostgresMemberIdentityResolver memberIdentityResolver) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        this.timelineFence = timelineFence;
        this.memberIdentityResolver = memberIdentityResolver;
        if ((timelineFence == null) != (memberIdentityResolver == null)) {
            throw new IllegalArgumentException("writer timeline fence and member resolver must be configured together");
        }
    }

    /**
     * Opens a connection only after confirming that its endpoint is not in recovery.
     *
     * @return connection to the selected current PostgreSQL writer
     * @throws SQLException if connection or role validation fails; callers must fail closed
     *         The connection is closed before propagating a failed role/member/timeline check.
     */
    public Connection openWriter() throws SQLException {
        Connection connection = dataSource.getConnection();
        String query = timelineFence == null ? "SELECT pg_is_in_recovery()"
                : "SELECT pg_is_in_recovery(), timeline_id, inet_server_addr()::text FROM pg_control_checkpoint()";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setQueryTimeout(VALIDATION_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLNonTransientConnectionException("WRITER_ROLE_UNRESOLVED", "08006");
                }
                if (result.getBoolean(1)) {
                    throw new SQLNonTransientConnectionException("ENDPOINT_IN_RECOVERY", "08006");
                }
                if (timelineFence != null) {
                    long timeline = result.getLong(2);
                    String serverAddress = result.getString(3);
                    String memberId = memberIdentityResolver.memberIdFor(serverAddress);
                    WriterFenceDecision decision = timelineFence.authorizeWriter(memberId, timeline);
                    if (!decision.permitted()) {
                        throw new SQLNonTransientConnectionException(decision.reasonCode(), "08006");
                    }
                }
            }
            return connection;
        } catch (SQLException failure) {
            try {
                connection.close();
            } catch (SQLException closeFailure) {
                failure.addSuppressed(closeFailure);
            }
            throw failure;
        }
    }
}