/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.event.LogEventTimePrecision;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;

/**
 * Read-only Echo persistence boundary for committed LogEvents. It accepts only an already intersected effective query
 * and its Themis Role scope, revalidates both bounds before SQL, then independently checks every returned row against
 * the effective query, Role scope and two disclosure validators before constructing a public LogEvent. SQL is
 * parameterized and read-only; configured time/result ceilings produce a dedicated too-broad outcome rather than a
 * partial response. This service is not an authorisation source and must only be invoked after the API obtains a
 * permitted, scope-bearing Themis decision.
 */
public final class LogEventQueryService implements LogEventQueryRepository {
    private static final String SELECT_COLUMNS = "SELECT storage_sequence, event_id, originating_node_id, occurred_at, "
            + "severity, component, operation, classification, correlation_id, source_signature, "
            + "source_signature_format, source_provenance FROM logging.log_event";
    private final DataSource readOnlyDataSource;
    private final int maximumResults;
    private final Duration maximumTimeRange;
    private final LogEventCandidateDisclosureValidator candidateValidator;
    private final LogEventValidator disclosureValidator;
    private final HistoricalProvenanceEpochs historicalEpochs = new HistoricalProvenanceEpochs();
    private final PersistedProvenanceClassifier provenanceClassifier;

    /** Configures an independently credentialed read source, bounded selection and trusted source provenance. */
    public LogEventQueryService(DataSource readOnlyDataSource, int maximumResults, Duration maximumTimeRange,
                                SatelliteSourceAttestationVerifier sourceVerifier) {
        this(readOnlyDataSource, maximumResults, maximumTimeRange, new LogEventCandidateDisclosureValidator(),
                new PermittedLogEventValidator(), sourceVerifier);
    }

    /**
     * Configures independent raw-row and typed-disclosure validators for the persistence-to-API disclosure boundary.
     *
     * @throws NullPointerException if a required dependency or bound is absent
     * @throws IllegalArgumentException if the result count or time range exceeds the supported operating limits
     */
    public LogEventQueryService(DataSource readOnlyDataSource, int maximumResults, Duration maximumTimeRange,
                                LogEventCandidateDisclosureValidator candidateValidator,
                                LogEventValidator disclosureValidator,
                                SatelliteSourceAttestationVerifier sourceVerifier) {
        this.readOnlyDataSource = Objects.requireNonNull(readOnlyDataSource, "readOnlyDataSource");
        this.maximumTimeRange = Objects.requireNonNull(maximumTimeRange, "maximumTimeRange");
        this.candidateValidator = Objects.requireNonNull(candidateValidator, "candidateValidator");
        this.disclosureValidator = Objects.requireNonNull(disclosureValidator, "disclosureValidator");
        this.provenanceClassifier = new PersistedProvenanceClassifier(
                Objects.requireNonNull(sourceVerifier, "sourceVerifier"));
        if (maximumResults < 1 || maximumResults > 10_000 || maximumTimeRange.isZero()
                || maximumTimeRange.isNegative() || maximumTimeRange.compareTo(Duration.ofDays(366)) > 0) {
            throw new IllegalArgumentException("Logging retrieval bounds are outside the supported range");
        }
        this.maximumResults = maximumResults;
    }

    /**
     * Executes a bounded indexed half-open query in one read-only repeatable-read snapshot and rejects over-limit
     * results instead of returning partial data. Historical epochs used by unsigned rows are revalidated in that
     * same snapshot before disclosure. The method rechecks that query is contained by scope because repository callers
     * are not trusted to preserve the earlier intersection. Returned rows undergo independent scope, raw-candidate and
     * typed-event validation before any result is returned.
     *
     * @param query effective node/time bounds formed from request filters and Role scope
     * @param scope verified root-Role scope that authorises the maximum data selection
     * @return immutable safe events; an empty list means no records matched the authorised effective query
     * @throws LogEventQueryTooBroadException when the effective time interval or matching result count exceeds limits
     * @throws LogEventDisclosureException when query or stored data violates the authorised disclosure boundary
     * @throws LogEventQueryException when the read-only persistence operation cannot complete
     */
    @Override
    public List<RetrievedLogEvent> query(LogEventQuery query, RoleRetrievalScope scope) {
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(scope, "scope");
        requireQueryWithinScope(query, scope);
        validateRange(query);
        String sql = SELECT_COLUMNS + " WHERE originating_node_id = ANY (?) AND occurred_at >= ? AND occurred_at < ?"
                + " ORDER BY occurred_at DESC, event_id ASC LIMIT ?";
        try (Connection connection = readOnlyDataSource.getConnection()) {
            connection.setReadOnly(true);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            connection.setAutoCommit(false);
            boolean transactionRolledBack = false;
            try {
                List<HistoricalProvenanceEpochs.Epoch> epochs = historicalEpochs.load(connection);
                Set<Long> requiredEpochIds = new HashSet<>();
                List<RetrievedLogEvent> events;
                java.sql.Array originArray = connection.createArrayOf("uuid", query.originatingNodeIds().toArray());
                try {
                    try (PreparedStatement statement = connection.prepareStatement(sql)) {
                        statement.setArray(1, originArray);
                        statement.setObject(2, OffsetDateTime.ofInstant(
                                LogEventTimePrecision.ceilingToMicroseconds(query.fromInclusive()), ZoneOffset.UTC));
                        statement.setObject(3, OffsetDateTime.ofInstant(
                                LogEventTimePrecision.ceilingToMicroseconds(query.toExclusive()), ZoneOffset.UTC));
                        statement.setInt(4, maximumResults + 1);
                        events = readRows(statement, query, scope, epochs, requiredEpochIds);
                    }
                } finally {
                    originArray.free();
                }
                if (events.size() > maximumResults) {
                    throw new LogEventQueryTooBroadException();
                }
                historicalEpochs.verifyRequired(connection, epochs, requiredEpochIds);
                connection.rollback();
                transactionRolledBack = true;
                return List.copyOf(events);
            } finally {
                if (!transactionRolledBack) {
                    connection.rollback();
                }
            }
        } catch (LogEventDisclosureException unsafe) {
            throw unsafe;
        } catch (LogEventQueryTooBroadException broad) {
            throw broad;
        } catch (SQLException | RuntimeException unavailable) {
            throw new LogEventQueryException();
        }
    }

    /** Keeps internal query-shape invariants distinct from valid-but-too-broad operator requests. */
    private void validateRange(LogEventQuery query) {
        Duration requested = Duration.between(query.fromInclusive(), query.toExclusive());
        if (requested.isNegative() || requested.isZero()) {
            throw new IllegalStateException("effective query interval is not positive");
        }
        if (requested.compareTo(maximumTimeRange) > 0) {
            throw new LogEventQueryTooBroadException();
        }
    }

    /** Rejects a query whose node set or half-open interval would widen the verified Role boundary. */
    private static void requireQueryWithinScope(LogEventQuery query, RoleRetrievalScope scope) {
        if (!scope.originatingNodeIds().containsAll(query.originatingNodeIds())
                || query.fromInclusive().isBefore(scope.fromInclusive())
                || query.toExclusive().isAfter(scope.toExclusive())) {
            throw new LogEventDisclosureException();
        }
    }

    /**
     * Reads and validates each raw row before restoring it as a LogEvent; unsafe persisted data aborts the whole
     * response instead of being skipped or partially disclosed.
     */
    private List<RetrievedLogEvent> readRows(PreparedStatement statement, LogEventQuery query,
                                             RoleRetrievalScope scope,
                                             List<HistoricalProvenanceEpochs.Epoch> epochs,
                                             Set<Long> requiredEpochIds) throws SQLException {
        List<RetrievedLogEvent> events = new ArrayList<>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                long storageSequence = rows.getLong(1);
                UUID eventId = rows.getObject(2, UUID.class);
                UUID originatingNodeId = rows.getObject(3, UUID.class);
                OffsetDateTime timestamp = rows.getObject(4, OffsetDateTime.class);
                String severity = rows.getString(5);
                String component = rows.getString(6);
                String operation = rows.getString(7);
                String classification = rows.getString(8);
                UUID legacyCorrelationId = rows.getObject(9, UUID.class);
                byte[] sourceSignature = rows.getBytes(10);
                int rawSignatureFormat = rows.getInt(11);
                Integer signatureFormat = rows.wasNull() ? null : rawSignatureFormat;
                String sourceProvenance = rows.getString(12);
                Instant occurredAt = timestamp == null ? null : timestamp.toInstant();
                if (!query.originatingNodeIds().contains(originatingNodeId)
                        || occurredAt == null || occurredAt.isBefore(query.fromInclusive())
                        || !occurredAt.isBefore(query.toExclusive())
                        || !scope.contains(originatingNodeId, occurredAt)) {
                    throw new LogEventDisclosureException();
                }
                candidateValidator.requireSafe(new LogEventCandidateDisclosureValidator.Candidate(eventId,
                        originatingNodeId, occurredAt, severity, component, operation, classification));
                LogEvent event = LogEventFactory.restoreTrusted(eventId, originatingNodeId, occurredAt,
                        LogSeverity.valueOf(severity), LogComponent.valueOf(component),
                        LogOperation.valueOf(operation), LogClassification.valueOf(classification));
                if (!disclosureValidator.validate(event).safe()) {
                    throw new LogEventDisclosureException();
                }
                SourceProvenanceStatus provenance = provenanceClassifier.classify(storageSequence, event,
                        legacyCorrelationId, sourceSignature, signatureFormat, sourceProvenance, epochs);
                if (provenance == SourceProvenanceStatus.HISTORICAL_UNVERIFIED) {
                    HistoricalProvenanceEpochs.Epoch epoch = HistoricalProvenanceEpochs.find(storageSequence, epochs);
                    if (epoch == null) {
                        throw new LogEventDisclosureException();
                    }
                    requiredEpochIds.add(epoch.epochId());
                }
                events.add(new RetrievedLogEvent(event, provenance));
            }
        }
        return events;
    }
}
