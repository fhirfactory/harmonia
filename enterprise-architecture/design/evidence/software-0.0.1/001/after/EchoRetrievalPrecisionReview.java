/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventDisclosureException;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventQuery;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventQueryService;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Independent diagnostic using the unmodified candidate query service and a disposable PostgreSQL instance. */
class EchoRetrievalPrecisionReview {
    public static void main(String[] args) throws Exception {
        var stored = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS).minusSeconds(15);
        var bound = stored.plusNanos(400);
        var node = UUID.randomUUID();
        var event = UUID.randomUUID();
        var nodes = Set.of(node);
        var from = stored.minusSeconds(1);
        var to = stored.plusSeconds(1);
        try (var database = new PostgreSQLContainer("postgres:16.5")) {
            database.start();
            var source = new PGSimpleDataSource();
            source.setURL(database.getJdbcUrl());
            source.setUser(database.getUsername());
            source.setPassword(database.getPassword());
            try (var connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute("CREATE SCHEMA logging");
                statement.execute("""
                    CREATE TABLE logging.log_event (
                      event_id uuid, originating_node_id uuid, occurred_at timestamptz,
                      severity text, component text, operation text, classification text, correlation_id uuid)
                    """);
                try (var insert = connection.prepareStatement("""
                        INSERT INTO logging.log_event
                        VALUES (?, ?, ?, 'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', ?)
                        """)) {
                    insert.setObject(1, event);
                    insert.setObject(2, node);
                    insert.setTimestamp(3, Timestamp.from(stored));
                    insert.setObject(4, UUID.randomUUID());
                    insert.executeUpdate();
                }
            }
            var service = new LogEventQueryService(source, 10, Duration.ofHours(1));
            var control = service.query(new LogEventQuery(nodes, from, to), new RoleRetrievalScope(nodes, from, to));
            if (control.size() != 1 || !control.getFirst().eventId().equals(event)) {
                throw new IllegalStateException("Positive control did not find the sole committed row");
            }
            System.out.println("CONTROL PASS: microsecond-aligned interval returned its sole committed row");
            try {
                service.query(new LogEventQuery(nodes, bound, to), new RoleRetrievalScope(nodes, bound, to));
                throw new IllegalStateException("Expected the rounded lower SQL bound to trigger disclosure rejection");
            } catch (LogEventDisclosureException expected) {
                System.out.println("LOWER EDGE FAIL REPRODUCED: expected empty selection, observed disclosure rejection");
            }
            var upper = service.query(new LogEventQuery(nodes, from, bound), new RoleRetrievalScope(nodes, from, bound));
            if (!upper.isEmpty()) {
                throw new IllegalStateException("Expected the rounded upper SQL bound to omit the authorised row");
            }
            System.out.println("UPPER EDGE FAIL REPRODUCED: expected one authorised row, observed empty selection");
        }
    }
}
