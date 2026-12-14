/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.CurrentStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.repository.RegistrationResult.Status;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Owns live component presence, bounded heartbeats, qualified observations and authoritative Current-State reads.
 * Incarnations are assigned by Central and historical registration operations cannot resurrect expired identities.
 * Each mutation uses a bounded writer transaction; the state epoch advances for every state change, while the control
 * epoch advances only when a permission decision may have changed.
 */
public final class JdbcCurrentStateStore {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;
    private final Clock clock;
    private final Duration heartbeatLease;
    private final Duration maximumObservationLifetime;
    private final Duration maximumClockSkew;
    private final Duration authorityLease;

    /**
     * Binds the registry and its accepted freshness windows.
     *
     * @param postgres current writer access with role/timeline fencing
     * @param clock trusted Central time
     * @param heartbeatLease participant registration lease
     * @param maximumObservationLifetime maximum accepted source observation age
     * @param maximumClockSkew maximum future skew accepted from a participant
     * @param authorityLease freshness limit on Current-State reads
     * @throws NullPointerException if a dependency or duration is null
     * @throws IllegalArgumentException if any duration is not positive
     */
    public JdbcCurrentStateStore(AuthoritativePostgres postgres, Clock clock, Duration heartbeatLease,
                                 Duration maximumObservationLifetime, Duration maximumClockSkew,
                                 Duration authorityLease) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.heartbeatLease = positive(heartbeatLease, "heartbeatLease");
        this.maximumObservationLifetime = positive(maximumObservationLifetime, "maximumObservationLifetime");
        this.maximumClockSkew = positive(maximumClockSkew, "maximumClockSkew");
        this.authorityLease = positive(authorityLease, "authorityLease");
    }

    /**
     * Registers or identity-preservingly reconfirms one Calliope component instance.
     *
     * @param operationId idempotency identity for this registration attempt
     * @param reference complete versioned Calliope instance reference
     * @param componentId safe target-facing component identifier
     * @return assigned current incarnation or a qualified failure result
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if {@code componentId} is malformed
     */
    public RegistrationResult register(UUID operationId, SoftwareComponentInstanceReference reference,
                                       String componentId) {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(reference, "reference");
        requireComponentId(componentId);
        try {
            return registerTransaction(operationId, reference, componentId);
        } catch (SQLException failure) {
            return resolveRegistration(operationId, reference, componentId, "REGISTERED", "RECONFIRMED");
        }
    }

    /**
     * Renews a live exact incarnation. An expired or superseded process must register again. A successful heartbeat
     * advances the Current-State epoch but does not advance the control epoch because the lease update alone does not
     * change the grant decision.
     *
     * @param identity exact registered process incarnation
     * @return ACCEPTED, REJECTED, or UNRESOLVED; SQL uncertainty never reports a successful renewal
     * @throws NullPointerException if {@code identity} is null
     */
    public StateUpdateResult heartbeat(ComponentIdentity identity) {
        Objects.requireNonNull(identity, "identity");
        try (Connection connection = transaction()) {
            RegistrationRow row = loadRegistration(connection, identity.reference(), true);
            Instant now = clock.instant();
            if (row == null || !row.identity().equals(identity) || !row.lifecycle().equals("REGISTERED")
                    || !row.leaseUntil().isAfter(now)) {
                connection.commit();
                return updateResult(StateUpdateResult.Status.REJECTED, "REGISTRATION_NOT_CURRENT");
            }
            String sql = "UPDATE kybernetes_component_registration SET heartbeat_at = ?, lease_until = ? "
                    + "WHERE solution_name = ? AND component_concept = ? AND instance_id = ? AND incarnation = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.setTimestamp(1, Timestamp.from(now));
                statement.setTimestamp(2, Timestamp.from(now.plus(heartbeatLease)));
                JdbcCurrentStateQueries.setReference(statement, 3, identity.reference());
                statement.setLong(6, identity.incarnation());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("REGISTRATION_UPDATE_LOST", "40001");
                }
            }
            incrementStateEpoch(connection, false);
            connection.commit();
            return updateResult(StateUpdateResult.Status.ACCEPTED, "HEARTBEAT_RENEWED");
        } catch (SQLException failure) {
            return updateResult(StateUpdateResult.Status.UNRESOLVED, "HEARTBEAT_OUTCOME_UNRESOLVED");
        }
    }


    /**
     * Persists a strictly newer observation from the currently registered incarnation.
     *
     * @param identity authenticated Agent identity
     * @param observation bounded component observation
     * @return accepted, stale/rejected, or unresolved persistence result
     * @throws NullPointerException if either argument is null
     */
    public StateUpdateResult observe(ComponentIdentity identity, ComponentObservation observation) {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(observation, "observation");
        if (!identity.equals(observation.identity())) {
            return updateResult(StateUpdateResult.Status.REJECTED, "OBSERVATION_IDENTITY_MISMATCH");
        }
        try (Connection connection = transaction()) {
            RegistrationRow registration = loadRegistration(connection, identity.reference(), true);
            Instant now = clock.instant();
            if (observation.observedAt().isAfter(now.plus(maximumClockSkew))
                    || observation.observedAt().isBefore(now.minus(maximumObservationLifetime))
                    || observation.validUntil().isAfter(now.plus(maximumObservationLifetime))) {
                connection.commit();
                return updateResult(StateUpdateResult.Status.REJECTED, "OBSERVATION_TIME_INVALID");
            }
            if (registration == null || !registration.identity().equals(identity)
                    || !registration.lifecycle().equals("REGISTERED")
                    || !registration.leaseUntil().isAfter(now)
                    || observation.validUntil().isAfter(registration.leaseUntil())) {
                connection.commit();
                return updateResult(StateUpdateResult.Status.REJECTED, "REGISTRATION_NOT_CURRENT");
            }
            if (!registration.componentId().equals(observation.componentId())) {
                connection.commit();
                return updateResult(StateUpdateResult.Status.REJECTED, "COMPONENT_ID_MISMATCH");
            }
            ComponentObservation previous = JdbcCurrentStateQueries.loadObservation(
                    connection, identity.reference(), registration.componentId());
            if (previous != null) {
                int order = observation.observedAt().compareTo(previous.observedAt());
                if (order < 0) {
                    connection.commit();
                    return updateResult(StateUpdateResult.Status.REJECTED, "STALE_OBSERVATION");
                }
                if (order == 0) {
                    connection.commit();
                    return updateResult(previous.equals(observation)
                            ? StateUpdateResult.Status.ACCEPTED : StateUpdateResult.Status.REJECTED,
                            previous.equals(observation) ? "OBSERVATION_ALREADY_APPLIED" : "OBSERVATION_TIMESTAMP_CONFLICT");
                }
            }
            JdbcCurrentStateQueries.saveObservation(connection, observation);
            incrementStateEpoch(connection, true);
            connection.commit();
            return updateResult(StateUpdateResult.Status.ACCEPTED, "OBSERVATION_STORED");
        } catch (SQLException failure) {
            return updateResult(StateUpdateResult.Status.UNRESOLVED, "OBSERVATION_OUTCOME_UNRESOLVED");
        }
    }

    /**
     * Marks the current registration ended, removes its active observation and records the idempotent lifecycle event.
     * The registration row remains as history; re-registration creates a higher incarnation.
     *
     * @param operationId client-stable idempotency key
     * @param identity exact current incarnation
     * @param componentId target-facing identity already bound to the registration
     * @return accepted, rejected, or unresolved durable outcome
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if {@code componentId} is malformed
     */
    public RegistrationResult deregister(UUID operationId, ComponentIdentity identity, String componentId) {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(identity, "identity");
        requireComponentId(componentId);
        Instant now = clock.instant();
        try (Connection connection = transaction()) {
            RegistrationEvent prior = loadHistory(connection, operationId, true);
            if (prior != null) {
                RegistrationResult result = resolveExistingEvent(connection, prior, identity.reference(),
                        componentId, identity.incarnation(), "DEREGISTERED");
                connection.commit();
                return result;
            }
            RegistrationRow row = loadRegistration(connection, identity.reference(), true);
            if (row == null || !row.identity().equals(identity) || !row.componentId().equals(componentId)) {
                connection.commit();
                return registrationResult(Status.REJECTED, null, "REGISTRATION_NOT_CURRENT");
            }
            String update = "UPDATE kybernetes_component_registration SET lifecycle = 'DEREGISTERED', "
                    + "heartbeat_at = ?, lease_until = ?, terminated_at = ? WHERE solution_name = ? "
                    + "AND component_concept = ? AND instance_id = ? AND incarnation = ?";
            try (PreparedStatement statement = connection.prepareStatement(update)) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.setTimestamp(1, Timestamp.from(now));
                statement.setTimestamp(2, Timestamp.from(now));
                statement.setTimestamp(3, Timestamp.from(now));
                JdbcCurrentStateQueries.setReference(statement, 4, identity.reference());
                statement.setLong(7, identity.incarnation());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("REGISTRATION_UPDATE_LOST", "40001");
                }
            }
            JdbcCurrentStateQueries.deleteObservation(connection, identity.reference());
            saveHistory(connection, operationId, identity.reference(), identity.incarnation(),
                    componentId, "DEREGISTERED", now);
            incrementStateEpoch(connection, true);
            connection.commit();
            return registrationResult(Status.ACCEPTED, identity, "DEREGISTERED");
        } catch (SQLException failure) {
            return resolveRegistration(operationId, identity.reference(), componentId, "DEREGISTERED");
        }
    }

    /**
     * Reads a coherent, scoped Current-State projection from one successful writer transaction.
     *
     * @return snapshot with a short explicit PostgreSQL authority lease
     * @throws SQLException when a current authoritative database read cannot be established
     *         The repeatable-read transaction supplies one epoch and registry view; cache presence is not a fallback.
     */
    public CurrentStateSnapshot readCurrentState() throws SQLException {
        Instant readStartedAt = clock.instant();
        try (Connection connection = transaction(Connection.TRANSACTION_REPEATABLE_READ)) {
            long epoch;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT state_epoch FROM kybernetes_current_state_epoch WHERE singleton = TRUE")) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("CURRENT_STATE_EPOCH_MISSING", "55000");
                    }
                    epoch = result.getLong(1);
                }
            }
            List<ComponentObservation> observations = JdbcCurrentStateQueries.readObservations(
                    connection, maximumObservationLifetime);
            connection.commit();
            return new CurrentStateSnapshot(epoch, readStartedAt, readStartedAt.plus(authorityLease), true,
                    observations);
        }
    }

    /** Serializes idempotency and incarnation changes with row locks in one durable transaction. */
    private RegistrationResult registerTransaction(UUID operationId, SoftwareComponentInstanceReference reference,
                                                   String componentId) throws SQLException {
        try (Connection connection = transaction(Connection.TRANSACTION_SERIALIZABLE)) {
            RegistrationEvent prior = loadHistory(connection, operationId, true);
            if (prior != null) {
                RegistrationResult result = resolveExistingEvent(connection, prior, reference,
                        componentId, prior.incarnation(), "REGISTERED", "RECONFIRMED");
                connection.commit();
                return result;
            }
            RegistrationRow current = loadRegistration(connection, reference, true);
            Instant now = clock.instant();
            long incarnation;
            String event;
            if (current == null) {
                incarnation = 1;
                insertRegistration(connection, reference, incarnation, componentId, now);
                event = "REGISTERED";
            } else {
                if (!current.componentId().equals(componentId)) {
                    connection.commit();
                    return registrationResult(Status.REJECTED, null, "COMPONENT_ID_MISMATCH");
                }
                if (current.lifecycle().equals("REGISTERED") && current.leaseUntil().isAfter(now)) {
                    incarnation = current.identity().incarnation();
                    updateHeartbeat(connection, current.identity(), now, heartbeatLease);
                    event = "RECONFIRMED";
                } else {
                    incarnation = Math.addExact(current.identity().incarnation(), 1);
                    JdbcCurrentStateQueries.deleteObservation(connection, reference);
                    updateRegistration(connection, reference, incarnation, componentId, now);
                    event = "REGISTERED";
                }
            }
            ComponentIdentity identity = new ComponentIdentity(reference, incarnation);
            saveHistory(connection, operationId, reference, incarnation, componentId, event, now);
            incrementStateEpoch(connection, !event.equals("RECONFIRMED"));
            connection.commit();
            return registrationResult(Status.ACCEPTED, identity, event);
        }
    }

    /** Resolves a lost registration/deregistration response only from the durable history row and current incarnation. */
    private RegistrationResult resolveRegistration(UUID operationId, SoftwareComponentInstanceReference reference,
                                                   String componentId, String... allowedEvents) {
        try (Connection connection = transaction()) {
            RegistrationEvent event = loadHistory(connection, operationId, true);
            if (event == null) {
                connection.commit();
                return registrationResult(Status.UNRESOLVED, null, "REGISTRATION_OUTCOME_UNRESOLVED");
            }
            RegistrationResult result = resolveExistingEvent(connection, event, reference, componentId,
                    event.incarnation(), allowedEvents);
            connection.commit();
            return result;
        } catch (SQLException failure) {
            return registrationResult(Status.UNRESOLVED, null, "REGISTRATION_AUTHORITY_UNAVAILABLE");
        }
    }

    /** Prevents an old operation ID from restoring an incarnation that has since expired or been superseded. */
    private RegistrationResult resolveExistingEvent(Connection connection, RegistrationEvent event,
                                                    SoftwareComponentInstanceReference reference,
                                                    String componentId, long incarnation, String... allowedEvents)
            throws SQLException {
        if (!event.reference().equals(reference) || !event.componentId().equals(componentId)
                || event.incarnation() != incarnation || !List.of(allowedEvents).contains(event.eventType())) {
            return registrationResult(Status.REJECTED, null, "OPERATION_ID_REUSED");
        }
        RegistrationRow current = loadRegistration(connection, reference, false);
        if (current == null || current.identity().incarnation() != event.incarnation()) {
            return registrationResult(Status.REJECTED, null, "REGISTRATION_SUPERSEDED_OR_EXPIRED");
        }
        if (event.eventType().equals("DEREGISTERED")) {
            return current.lifecycle().equals("DEREGISTERED")
                    ? registrationResult(Status.ACCEPTED, current.identity(), "DEREGISTERED")
                    : registrationResult(Status.REJECTED, null, "REGISTRATION_SUPERSEDED_OR_EXPIRED");
        }
        if (!current.lifecycle().equals("REGISTERED") || !current.leaseUntil().isAfter(clock.instant())) {
            return registrationResult(Status.REJECTED, null, "REGISTRATION_SUPERSEDED_OR_EXPIRED");
        }
        return registrationResult(Status.ACCEPTED, current.identity(), "REGISTRATION_CONFIRMED");
    }

    private void insertRegistration(Connection connection, SoftwareComponentInstanceReference reference,
                                    long incarnation, String componentId, Instant now) throws SQLException {
        String sql = "INSERT INTO kybernetes_component_registration "
                + "(solution_name, component_concept, instance_id, incarnation, component_id, lifecycle, "
                + "registered_at, heartbeat_at, lease_until) VALUES (?, ?, ?, ?, ?, 'REGISTERED', ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            JdbcCurrentStateQueries.setReference(statement, 1, reference);
            statement.setLong(4, incarnation);
            statement.setString(5, componentId);
            statement.setTimestamp(6, Timestamp.from(now));
            statement.setTimestamp(7, Timestamp.from(now));
            statement.setTimestamp(8, Timestamp.from(now.plus(heartbeatLease)));
            statement.executeUpdate();
        }
    }

    private void updateRegistration(Connection connection, SoftwareComponentInstanceReference reference,
                                    long incarnation, String componentId, Instant now) throws SQLException {
        String sql = "UPDATE kybernetes_component_registration SET incarnation = ?, component_id = ?, "
                + "lifecycle = 'REGISTERED', registered_at = ?, heartbeat_at = ?, lease_until = ?, terminated_at = NULL "
                + "WHERE solution_name = ? AND component_concept = ? AND instance_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setLong(1, incarnation);
            statement.setString(2, componentId);
            statement.setTimestamp(3, Timestamp.from(now));
            statement.setTimestamp(4, Timestamp.from(now));
            statement.setTimestamp(5, Timestamp.from(now.plus(heartbeatLease)));
            JdbcCurrentStateQueries.setReference(statement, 6, reference);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("REGISTRATION_UPDATE_LOST", "40001");
            }
        }
    }

    private void updateHeartbeat(Connection connection, ComponentIdentity identity, Instant now,
                                 Duration lease) throws SQLException {
        String sql = "UPDATE kybernetes_component_registration SET heartbeat_at = ?, lease_until = ? "
                + "WHERE solution_name = ? AND component_concept = ? AND instance_id = ? AND incarnation = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setTimestamp(1, Timestamp.from(now));
            statement.setTimestamp(2, Timestamp.from(now.plus(lease)));
            JdbcCurrentStateQueries.setReference(statement, 3, identity.reference());
            statement.setLong(6, identity.incarnation());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("REGISTRATION_UPDATE_LOST", "40001");
            }
        }
    }

    private static RegistrationRow loadRegistration(Connection connection,
                                                    SoftwareComponentInstanceReference reference,
                                                    boolean lock) throws SQLException {
        String sql = "SELECT incarnation, component_id, lifecycle, registered_at, heartbeat_at, lease_until, terminated_at "
                + "FROM kybernetes_component_registration WHERE solution_name = ? AND component_concept = ? "
                + "AND instance_id = ?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            JdbcCurrentStateQueries.setReference(statement, 1, reference);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Timestamp terminated = result.getTimestamp("terminated_at");
                return new RegistrationRow(new ComponentIdentity(reference, result.getLong("incarnation")),
                        result.getString("component_id"), result.getString("lifecycle"),
                        result.getTimestamp("registered_at").toInstant(),
                        result.getTimestamp("heartbeat_at").toInstant(),
                        result.getTimestamp("lease_until").toInstant(),
                        terminated == null ? null : terminated.toInstant());
            }
        }
    }

    private static void saveHistory(Connection connection, UUID operationId,
                                    SoftwareComponentInstanceReference reference, long incarnation,
                                    String componentId, String event, Instant now) throws SQLException {
        String sql = "INSERT INTO kybernetes_registration_history "
                + "(operation_id, solution_name, component_concept, instance_id, incarnation, component_id, event_type, occurred_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, operationId);
            JdbcCurrentStateQueries.setReference(statement, 2, reference);
            statement.setLong(5, incarnation);
            statement.setString(6, componentId);
            statement.setString(7, event);
            statement.setTimestamp(8, Timestamp.from(now));
            statement.executeUpdate();
        }
    }

    private static RegistrationEvent loadHistory(Connection connection, UUID operationId, boolean lock)
            throws SQLException {
        String sql = "SELECT solution_name, component_concept, instance_id, incarnation, component_id, event_type "
                + "FROM kybernetes_registration_history WHERE operation_id = ?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setObject(1, operationId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new RegistrationEvent(operationId, JdbcCurrentStateQueries.reference(result), result.getLong("incarnation"),
                        result.getString("component_id"), result.getString("event_type"));
            }
        }
    }

    /** Opens the fenced current writer with the requested isolation and a three-second local statement timeout. */
    private Connection transaction(int isolation) throws SQLException {
        Connection connection = postgres.openWriter();
        try {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(isolation);
            try (Statement statement = connection.createStatement()) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                statement.execute("SET LOCAL statement_timeout = '3s'");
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

    private Connection transaction() throws SQLException {
        return transaction(Connection.TRANSACTION_READ_COMMITTED);
    }

    /** Advances source state and, only when permissions may change, its independent control decision epoch. */
    private static void incrementStateEpoch(Connection connection, boolean permissionDecisionChanged) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE kybernetes_current_state_epoch SET state_epoch = state_epoch + 1 WHERE singleton = TRUE")) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("CURRENT_STATE_EPOCH_MISSING", "55000");
            }
        }
        if (permissionDecisionChanged) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE kybernetes_control_state SET control_epoch = control_epoch + 1, "
                            + "changed_at = CURRENT_TIMESTAMP WHERE singleton = TRUE")) {
                statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("CONTROL_STATE_ROW_MISSING", "55000");
                }
            }
        }
    }

    private static RegistrationResult registrationResult(Status status, ComponentIdentity identity,
                                                         String reason) {
        return new RegistrationResult(status, identity, reason);
    }

    private static StateUpdateResult updateResult(StateUpdateResult.Status status, String reason) {
        return new StateUpdateResult(status, reason);
    }

    /** Applies the bounded target-facing identifier grammar before taking database locks. */
    private static void requireComponentId(String componentId) {
        Objects.requireNonNull(componentId, "componentId");
        if (!componentId.matches("[a-z][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("componentId is malformed");
        }
    }

    /** Rejects zero/negative configuration that would disable a required freshness limit. */
    private static Duration positive(Duration duration, String name) {
        Objects.requireNonNull(duration, name);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return duration;
    }

    /**
     * Current mutable registration row, read while locked for lifecycle changes.
     *
     * @param identity assigned Calliope process incarnation
     * @param componentId target-facing component identifier
     * @param lifecycle REGISTERED or DEREGISTERED
     * @param registeredAt original registration time
     * @param heartbeatAt last accepted heartbeat time
     * @param leaseUntil current participant lease end
     * @param terminatedAt deregistration time, if ended
     */
    private record RegistrationRow(ComponentIdentity identity, String componentId, String lifecycle,
                                   Instant registeredAt, Instant heartbeatAt, Instant leaseUntil,
                                   Instant terminatedAt) {
    }

    /**
     * Durable idempotency history row; used to resolve retries without reviving stale identities.
     *
     * @param operationId client-stable operation identity
     * @param reference canonical component instance
     * @param incarnation Central-assigned process lifetime
     * @param componentId target-facing component identifier
     * @param eventType REGISTERED, RECONFIRMED or DEREGISTERED
     */
    private record RegistrationEvent(UUID operationId, SoftwareComponentInstanceReference reference,
                                     long incarnation, String componentId, String eventType) {
    }
}