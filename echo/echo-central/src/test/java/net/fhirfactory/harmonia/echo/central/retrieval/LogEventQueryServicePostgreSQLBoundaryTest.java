/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import org.testcontainers.utility.MountableFile;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * C3.1 regression for the Candidate 002 independent review diagnostic D1. It uses an actual PostgreSQL 16.5
 * {@code timestamptz} column, the unmodified production query SQL and both disclosure validators.
 *
 * <p>The review stored a microsecond-aligned row and used a bound 400 nanoseconds later. Under the accepted
 * start-inclusive/end-exclusive contract the lower-bound query must return an authorised empty result and the
 * upper-bound query must return the row. Candidate 002 produced a disclosure exception and an empty result
 * respectively because PgJDBC rounded the sub-microsecond bound to the nearest PostgreSQL microsecond.</p>
 */
class LogEventQueryServicePostgreSQLBoundaryTest {
    private static PostgreSQLContainer database;
    private static PGSimpleDataSource source;
    private static final UUID NODE = UUID.fromString("5f0c1a2e-8b7d-4c3e-9a61-2d4b7e8f9a10");
    private static final UUID EVENT = UUID.fromString("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6");
    private Instant stored;

    @BeforeAll
    static void startDatabase() throws Exception {
        database = new PostgreSQLContainer("postgres:16.5");
        database.start();
        source = new PGSimpleDataSource();
        source.setURL(database.getJdbcUrl());
        source.setUser(database.getUsername());
        source.setPassword(database.getPassword());
        applyScript("db/log-event-schema.sql", "/var/lib/postgresql/log-event-schema.sql");
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
    }

    @AfterAll
    static void stopDatabase() {
        if (database != null) {
            database.stop();
        }
    }

    @BeforeEach
    void insertSoleCommittedRow() throws Exception {
        stored = Instant.now().truncatedTo(ChronoUnit.MICROS).minusSeconds(15);
        LogEvent event = LogEventFactory.restoreTrusted(EVENT, NODE, stored, LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
        try (Connection connection = source.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("TRUNCATE logging.log_event");
            }
            try (PreparedStatement insert = connection.prepareStatement("""
                    INSERT INTO logging.log_event
                        (event_id, originating_node_id, occurred_at, severity, component, operation,
                         classification, source_signature, source_signature_format, source_provenance)
                    VALUES (?, ?, ?, 'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', ?, 3, 'SIGNED')
                    """)) {
                insert.setObject(1, EVENT);
                insert.setObject(2, NODE);
                insert.setObject(3, OffsetDateTime.ofInstant(stored, ZoneOffset.UTC));
                insert.setBytes(4, TestSatelliteAttestations.sign(event).signature());
                insert.executeUpdate();
            }
        }
    }

    @Test
    void alignedControlReturnsTheSoleCommittedRow() {
        var events = query(stored.minusSeconds(1), stored.plusSeconds(1));

        assertEquals(1, events.size());
        assertEquals(EVENT, events.getFirst().event().eventId());
        assertEquals(SourceProvenanceStatus.VERIFIED, events.getFirst().sourceProvenance());
    }

    /** D1 lower edge: expected authorised empty selection; Candidate 002 raised a disclosure exception. */
    @Test
    void lowerBoundFourHundredNanosecondsAfterRowReturnsAuthorisedEmptySelection() {
        Instant bound = stored.plusNanos(400);

        var events = assertDoesNotThrow(() -> query(bound, stored.plusSeconds(1)));

        assertTrue(events.isEmpty());
    }

    /** D1 upper edge: expected the authorised row; Candidate 002 silently omitted it. */
    @Test
    void upperBoundFourHundredNanosecondsAfterRowReturnsTheAuthorisedRow() {
        Instant bound = stored.plusNanos(400);

        var events = query(stored.minusSeconds(1), bound);

        assertEquals(1, events.size());
        assertEquals(EVENT, events.getFirst().event().eventId());
    }

    /** Rounding-up branch: 600 ns rounds to the next microsecond in PgJDBC; the contract result is unchanged. */
    @Test
    void sixHundredNanosecondBoundsPreserveHalfOpenInclusionAndExclusion() {
        Instant bound = stored.plusNanos(600);

        assertTrue(assertDoesNotThrow(() -> query(bound, stored.plusSeconds(1))).isEmpty());
        assertEquals(1, query(stored.minusSeconds(1), bound).size());
    }

    /** Exact aligned edges: the lower bound includes the row and an equal upper bound excludes it. */
    @Test
    void exactAlignedBoundsAreStartInclusiveAndEndExclusive() {
        assertEquals(1, query(stored, stored.plusSeconds(1)).size());
        assertTrue(query(stored.minusSeconds(1), stored).isEmpty());
        assertTrue(assertDoesNotThrow(() -> query(stored.plusNanos(1_000), stored.plusSeconds(1))).isEmpty());
        assertEquals(1, query(stored.minusSeconds(1), stored.plusNanos(1)).size());
    }

    @Test
    void contaminatedPersistedIdentifierIsRejectedWithoutEchoingTheMarker() throws Exception {
        UUID unsafeEventId = UUID.fromString("4d524e30-3034-4200-8000-000000000000");
        try (Connection connection = source.getConnection();
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE logging.log_event SET event_id = ? WHERE event_id = ?")) {
            update.setObject(1, unsafeEventId);
            update.setObject(2, EVENT);
            assertEquals(1, update.executeUpdate());
        }

        LogEventDisclosureException failure = assertThrows(LogEventDisclosureException.class,
                () -> query(stored.minusSeconds(1), stored.plusSeconds(1)));

        assertFalse(failure.getMessage().contains(unsafeEventId.toString()));
    }

    @Test
    void persistedRowWithoutVerifiableSourceBindingIsNotDisclosed() {
        try (Connection connection = source.getConnection();
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE logging.log_event SET source_signature = ? WHERE event_id = ?")) {
            update.setBytes(1, new byte[64]);
            update.setObject(2, EVENT);
            assertEquals(1, update.executeUpdate());
        } catch (Exception failure) {
            throw new AssertionError("could not create the legacy-row fixture", failure);
        }
        assertThrows(LogEventDisclosureException.class,
                () -> query(stored.minusSeconds(1), stored.plusSeconds(1)));
    }

    @Test
    void persistedForeignOriginIncludedInScopeStillRequiresItsOwnSourceBinding() throws Exception {
        UUID foreignOrigin = UUID.fromString("a0d215f7-c346-4d38-9d4c-5801e7a2c6b3");
        try (Connection connection = source.getConnection();
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE logging.log_event SET originating_node_id = ? WHERE event_id = ?")) {
            update.setObject(1, foreignOrigin);
            update.setObject(2, EVENT);
            assertEquals(1, update.executeUpdate());
        }

        assertThrows(LogEventDisclosureException.class,
                () -> query(Set.of(NODE, foreignOrigin), stored.minusSeconds(1), stored.plusSeconds(1)));
    }

    private static List<RetrievedLogEvent> query(Instant from, Instant to) {
        return query(Set.of(NODE), from, to);
    }

    private static List<RetrievedLogEvent> query(Set<UUID> nodes, Instant from, Instant to) {
        LogEventQueryService service = new LogEventQueryService(source, 10, Duration.ofHours(1),
                TestSatelliteAttestations.verifier(NODE));
        return service.query(new LogEventQuery(nodes, from, to), new RoleRetrievalScope(nodes, from, to));
    }

    private static void applyScript(String resource, String containerPath) throws Exception {
        database.copyFileToContainer(MountableFile.forClasspathResource(resource), containerPath);
        var result = database.execInContainer("psql", "-U", database.getUsername(), "-d", database.getDatabaseName(),
                "-v", "ON_ERROR_STOP=1", "-f", containerPath);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException("Logging schema migration failed: " + result.getStderr());
        }
    }
}
