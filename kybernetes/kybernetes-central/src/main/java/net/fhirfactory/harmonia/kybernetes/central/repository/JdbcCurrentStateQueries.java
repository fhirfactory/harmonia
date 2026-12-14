/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * JDBC mapping for the qualified current-state registry and its observation rows. Every method uses the caller's
 * transaction; none independently establishes authority or commits state.
 */
public final class JdbcCurrentStateQueries {
    private static final int QUERY_TIMEOUT_SECONDS = 3;

    private JdbcCurrentStateQueries() {
    }

    /**
     * Reads one stored observation and its registry-owned component identifier under a row lock.
     *
     * @param connection caller transaction
     * @param reference canonical instance identity
     * @param componentId registry-owned target identity
     * @return stored observation or {@code null} when no current row exists
     * @throws SQLException if persistence or row mapping fails
     */
    public static ComponentObservation loadObservation(Connection connection,
                                                       SoftwareComponentInstanceReference reference,
                                                       String componentId) throws SQLException {
        String sql = "SELECT incarnation, capabilities, availability, evidence_quality, observed_at, valid_until "
                + "FROM kybernetes_component_observation WHERE solution_name = ? AND component_concept = ? "
                + "AND instance_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            setReference(statement, 1, reference);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Array array = result.getArray("capabilities");
                Set<String> capabilities;
                try {
                    capabilities = Set.of((String[]) array.getArray());
                } finally {
                    array.free();
                }
                return new ComponentObservation(new ComponentIdentity(reference, result.getLong("incarnation")),
                        componentId, capabilities, Availability.valueOf(result.getString("availability")),
                        EvidenceQuality.valueOf(result.getString("evidence_quality")),
                        result.getTimestamp("observed_at").toInstant(),
                        result.getTimestamp("valid_until").toInstant());
            }
        }
    }

    /**
     * Inserts or atomically replaces an observation for the registered incarnation.
     *
     * @param connection caller transaction
     * @param observation bounded current component evidence
     * @throws SQLException if persistence fails
     */
    public static void saveObservation(Connection connection, ComponentObservation observation) throws SQLException {
        String sql = "INSERT INTO kybernetes_component_observation "
                + "(solution_name, component_concept, instance_id, incarnation, capabilities, availability, "
                + "evidence_quality, observed_at, valid_until) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (solution_name, component_concept, instance_id) DO UPDATE SET "
                + "incarnation = EXCLUDED.incarnation, capabilities = EXCLUDED.capabilities, "
                + "availability = EXCLUDED.availability, evidence_quality = EXCLUDED.evidence_quality, "
                + "observed_at = EXCLUDED.observed_at, valid_until = EXCLUDED.valid_until";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            setReference(statement, 1, observation.identity().reference());
            statement.setLong(4, observation.identity().incarnation());
            Array capabilities = connection.createArrayOf("text", observation.capabilities().toArray(String[]::new));
            try {
                statement.setArray(5, capabilities);
                statement.setString(6, observation.availability().name());
                statement.setString(7, observation.quality().name());
                statement.setTimestamp(8, Timestamp.from(observation.observedAt()));
                statement.setTimestamp(9, Timestamp.from(observation.validUntil()));
                statement.executeUpdate();
            } finally {
                capabilities.free();
            }
        }
    }

    /**
     * Removes active evidence before a component incarnation is advanced or deregistered.
     *
     * @param connection caller transaction
     * @param reference canonical component-instance key
     * @throws SQLException if persistence fails
     */
    public static void deleteObservation(Connection connection, SoftwareComponentInstanceReference reference)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM kybernetes_component_observation WHERE solution_name = ? "
                        + "AND component_concept = ? AND instance_id = ?")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            setReference(statement, 1, reference);
            statement.executeUpdate();
        }
    }

    /**
     * Reads registered and deregistered identities in the caller's coherent database snapshot. Expired or missing
     * observations become UNKNOWN/UNVERIFIED; deregistration becomes a bounded UNAVAILABLE observation so the target
     * can distinguish known removal from missing source data.
     *
     * @param connection caller's coherent transaction
     * @param maximumObservationLifetime bound used for synthesized lifecycle evidence
     * @return immutable observations for registered identity rows
     * @throws SQLException if the query or row mapping fails
     */
    public static List<ComponentObservation> readObservations(Connection connection,
                                                               Duration maximumObservationLifetime)
            throws SQLException {
        String sql = "SELECT r.solution_name, r.component_concept, r.instance_id, r.incarnation, r.component_id, "
                + "r.lifecycle, r.heartbeat_at, r.lease_until, r.terminated_at, o.capabilities, o.availability, "
                + "o.evidence_quality, o.observed_at, o.valid_until FROM kybernetes_component_registration r "
                + "LEFT JOIN kybernetes_component_observation o ON o.solution_name = r.solution_name "
                + "AND o.component_concept = r.component_concept AND o.instance_id = r.instance_id "
                + "AND o.incarnation = r.incarnation ORDER BY r.solution_name, r.component_concept, r.instance_id";
        List<ComponentObservation> observations = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    observations.add(readObservation(result, maximumObservationLifetime));
                }
            }
        }
        return List.copyOf(observations);
    }

    /**
     * Binds one exact canonical Calliope instance-reference tuple to SQL parameters.
     *
     * @param statement prepared statement
     * @param start index of first identity parameter
     * @param reference canonical Calliope reference
     * @throws SQLException if a bind operation fails
     */
    public static void setReference(PreparedStatement statement, int start,
                                    SoftwareComponentInstanceReference reference) throws SQLException {
        statement.setString(start, reference.solutionName());
        statement.setString(start + 1, reference.concept().getCanonicalNameWithVersion());
        statement.setObject(start + 2, reference.id());
    }

    /**
     * Reconstitutes the complete canonical Calliope identity without using its unsafe diagnostic rendering.
     *
     * @param result current row
     * @return canonical instance reference
     * @throws SQLException if the row is invalid or cannot be read
     */
    public static SoftwareComponentInstanceReference reference(ResultSet result) throws SQLException {
        return new SoftwareComponentInstanceReference(result.getString("solution_name"),
                Topic.fromCanonicalNameWithVersion(result.getString("component_concept")),
                result.getObject("instance_id", UUID.class));
    }

    /** Applies lifecycle, observation, and registration-lease bounds while reconstructing one registry row. */
    private static ComponentObservation readObservation(ResultSet result, Duration maximumObservationLifetime)
            throws SQLException {
        SoftwareComponentInstanceReference reference = reference(result);
        ComponentIdentity identity = new ComponentIdentity(reference, result.getLong("incarnation"));
        String componentId = result.getString("component_id");
        String lifecycle = result.getString("lifecycle");
        if (lifecycle.equals("DEREGISTERED")) {
            Timestamp terminated = result.getTimestamp("terminated_at");
            Instant endedAt = terminated == null ? result.getTimestamp("heartbeat_at").toInstant()
                    : terminated.toInstant();
            return new ComponentObservation(identity, componentId, Set.of(), Availability.UNAVAILABLE,
                    EvidenceQuality.VERIFIED, endedAt, endedAt.plus(maximumObservationLifetime));
        }

        Timestamp observed = result.getTimestamp("observed_at");
        Timestamp expiry = result.getTimestamp("valid_until");
        Timestamp lease = result.getTimestamp("lease_until");
        if (observed == null || expiry == null) {
            Instant heartbeat = result.getTimestamp("heartbeat_at").toInstant();
            return new ComponentObservation(identity, componentId, Set.of(), Availability.UNKNOWN,
                    EvidenceQuality.UNVERIFIED, heartbeat, lease.toInstant());
        }
        Array capabilityArray = result.getArray("capabilities");
        Set<String> capabilities;
        try {
            capabilities = Set.of((String[]) capabilityArray.getArray());
        } finally {
            capabilityArray.free();
        }
        Instant observedAt = observed.toInstant();
        Instant validUntil = expiry.toInstant().isBefore(lease.toInstant()) ? expiry.toInstant() : lease.toInstant();
        if (!validUntil.isAfter(observedAt)) {
            Instant heartbeat = result.getTimestamp("heartbeat_at").toInstant();
            return new ComponentObservation(identity, componentId, Set.of(), Availability.UNKNOWN,
                    EvidenceQuality.UNVERIFIED, heartbeat, lease.toInstant());
        }
        return new ComponentObservation(identity, componentId, capabilities,
                Availability.valueOf(result.getString("availability")),
                EvidenceQuality.valueOf(result.getString("evidence_quality")), observedAt, validUntil);
    }
}