/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;

/** Read-only, parameterized access to committed LogEvents with bounded interval and result semantics. */
public final class LogEventQueryService implements LogEventQueryRepository {
    private static final String SELECT_COLUMNS = "SELECT event_id, originating_node_id, occurred_at, severity, "
            + "component, operation, classification, correlation_id FROM logging.log_event";
    private final DataSource readOnlyDataSource;
    private final int maximumResults;
    private final Duration maximumTimeRange;

    /** Configures an independently credentialed read-only source and hard limits for query scope. */
    public LogEventQueryService(DataSource readOnlyDataSource, int maximumResults, Duration maximumTimeRange) {
        this.readOnlyDataSource = Objects.requireNonNull(readOnlyDataSource, "readOnlyDataSource");
        this.maximumTimeRange = Objects.requireNonNull(maximumTimeRange, "maximumTimeRange");
        if (maximumResults < 1 || maximumResults > 10_000 || maximumTimeRange.isZero()
                || maximumTimeRange.isNegative() || maximumTimeRange.compareTo(Duration.ofDays(366)) > 0) {
            throw new IllegalArgumentException("Logging retrieval bounds are outside the supported range");
        }
        this.maximumResults = maximumResults;
    }

    /** Executes an indexed half-open query and rejects over-limit results instead of returning partial data. */
    @Override
    public List<LogEvent> query(LogEventQuery query) {
        Objects.requireNonNull(query, "query");
        validateRange(query);
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append(" WHERE 1=1");
        if (query.originatingNodeId() != null) {
            sql.append(" AND originating_node_id = ?");
        }
        if (query.fromInclusive() != null) {
            sql.append(" AND occurred_at >= ? AND occurred_at < ?");
        }
        sql.append(" ORDER BY occurred_at ASC, storage_sequence ASC LIMIT ?");
        try (Connection connection = readOnlyDataSource.getConnection()) {
            connection.setReadOnly(true);
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                int parameter = 1;
                if (query.originatingNodeId() != null) {
                    statement.setObject(parameter++, query.originatingNodeId());
                }
                if (query.fromInclusive() != null) {
                    statement.setTimestamp(parameter++, Timestamp.from(query.fromInclusive()));
                    statement.setTimestamp(parameter++, Timestamp.from(query.toExclusive()));
                }
                statement.setInt(parameter, maximumResults + 1);
                List<LogEvent> events = readRows(statement);
                if (events.size() > maximumResults) {
                    throw new LogEventQueryTooBroadException();
                }
                return List.copyOf(events);
            }
        } catch (LogEventQueryTooBroadException broad) {
            throw broad;
        } catch (SQLException | RuntimeException unavailable) {
            throw new LogEventQueryException();
        }
    }

    private void validateRange(LogEventQuery query) {
        if (query.fromInclusive() != null) {
            Duration requested = Duration.between(query.fromInclusive(), query.toExclusive());
            if (requested.isNegative() || requested.isZero() || requested.compareTo(maximumTimeRange) > 0) {
                throw new IllegalArgumentException("query interval exceeds the configured time bound");
            }
        }
    }

    private static List<LogEvent> readRows(PreparedStatement statement) throws SQLException {
        List<LogEvent> events = new ArrayList<>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                events.add(LogEventFactory.restoreTrusted(rows.getObject(1, UUID.class), rows.getObject(2, UUID.class),
                        rows.getTimestamp(3).toInstant(), LogSeverity.valueOf(rows.getString(4)),
                        LogComponent.valueOf(rows.getString(5)), LogOperation.valueOf(rows.getString(6)),
                        LogClassification.valueOf(rows.getString(7)), rows.getObject(8, UUID.class)));
            }
        }
        return events;
    }
}