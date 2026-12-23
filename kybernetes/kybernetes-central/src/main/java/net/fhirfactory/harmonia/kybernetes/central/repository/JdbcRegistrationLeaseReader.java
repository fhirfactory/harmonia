/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;

/** Reads an exact live registration lease without renewing it or bypassing the PostgreSQL writer boundary. */
public final class JdbcRegistrationLeaseReader {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;
    private final Clock clock;

    /**
     * Binds the authoritative writer and trusted lease clock.
     *
     * @param postgres current writer access
     * @param clock trusted Central clock
     * @throws NullPointerException if either argument is null
     */
    public JdbcRegistrationLeaseReader(AuthoritativePostgres postgres, Clock clock) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Returns a lease only for the exact current, registered incarnation after acquiring its row lock. It is a read
     * guard for service evidence and never renews registration.
     *
     * @param identity exact participant incarnation
     * @param componentId target-facing component identity
     * @return active lease end, or empty for absent, expired, superseded or mismatched registration
     * @throws NullPointerException if an argument is null
     * @throws SQLException if the authoritative writer cannot be read
     */
    public Optional<Instant> currentLeaseUntil(ComponentIdentity identity, String componentId) throws SQLException {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(componentId, "componentId");
        try (Connection connection = postgres.openWriter()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT incarnation, component_id, lifecycle, lease_until "
                            + "FROM kybernetes_component_registration WHERE solution_name = ? "
                            + "AND component_concept = ? AND instance_id = ? FOR UPDATE")) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                JdbcCurrentStateQueries.setReference(statement, 1, identity.reference());
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        connection.commit();
                        return Optional.empty();
                    }
                    long incarnation = result.getLong("incarnation");
                    String registeredComponentId = result.getString("component_id");
                    String lifecycle = result.getString("lifecycle");
                    Timestamp leaseUntil = result.getTimestamp("lease_until");
                    Instant now = clock.instant();
                    if (incarnation != identity.incarnation() || !componentId.equals(registeredComponentId)
                            || !"REGISTERED".equals(lifecycle) || leaseUntil == null
                            || !leaseUntil.toInstant().isAfter(now)) {
                        connection.commit();
                        return Optional.empty();
                    }
                    connection.commit();
                    return Optional.of(leaseUntil.toInstant());
                }
            }
        }
    }
}