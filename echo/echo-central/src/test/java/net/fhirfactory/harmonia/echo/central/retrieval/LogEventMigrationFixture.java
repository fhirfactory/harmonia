/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.provenance.LegacyTestAttestations;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Isolated PostgreSQL lifecycle, SQL mutations and independent provenance verification for the migration suite. */
abstract class LogEventMigrationFixture {
    static final UUID NODE = UUID.fromString("5f0c1a2e-8b7d-4c3e-9a61-2d4b7e8f9a10");
    static final UUID UNSIGNED_ID = UUID.fromString("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6");
    static final UUID LEGACY_ID = UUID.fromString("9e7d6c5b-a4f3-4e2d-b1c0-f9e8d7c6b5a4");
    static final UUID CURRENT_ID = UUID.fromString("a4b5c6d7-e8f9-4012-8345-6789abcdef01");
    static final UUID LEGACY_CORRELATION = UUID.fromString("f1e2d3c4-b5a6-4789-8abc-def012345678");
    static final Instant FROM = Instant.parse("2026-12-10T11:00:00Z");
    static final Instant TO = Instant.parse("2026-12-10T14:00:00Z");
    static PostgreSQLContainer database;
    static DataSource source;
    static KeyPair retiredKey;
    static KeyPair currentKey;
    static LogEvent unsignedEvent;
    static LogEvent legacyEvent;
    static LogEvent currentEvent;

    @BeforeAll
    static void startDatabase() throws Exception {
        database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("echo_provenance")
                .withUsername("echo_admin")
                .withPassword("echo_test_password");
        database.start();
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(database.getJdbcUrl());
        dataSource.setUser(database.getUsername());
        dataSource.setPassword(database.getPassword());
        source = dataSource;
        retiredKey = LegacyTestAttestations.keyPair(NODE);
        currentKey = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    @AfterAll
    static void stopDatabase() {
        if (database != null) {
            database.stop();
        }
    }

    @BeforeEach
    void prepareMigratedCandidate() throws Exception {
        execute("DROP SCHEMA IF EXISTS logging CASCADE");
        applyScript("db/log-event-schema.sql", "/var/lib/postgresql/log-event-schema.sql");
        unsignedEvent = event(UNSIGNED_ID, FROM.plusSeconds(60));
        insertLegacyBaseRow(unsignedEvent, LEGACY_CORRELATION);
        execute("SELECT nextval('logging.log_event_storage_sequence_seq')");
        execute("ALTER TABLE logging.log_event ADD COLUMN source_signature BYTEA");
        legacyEvent = event(LEGACY_ID, FROM.plusSeconds(120));
        LogEventSourceAttestation legacyAttestation = LegacyTestAttestations.signLegacy(
                legacyEvent, LEGACY_CORRELATION, retiredKey);
        insertPreMigrationSignedRow(legacyEvent, LEGACY_CORRELATION, legacyAttestation.signature());
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        currentEvent = event(CURRENT_ID, FROM.plusSeconds(180));
        LogEventSourceAttestation currentAttestation = LegacyTestAttestations.signCurrent(currentEvent, currentKey);
        insertCurrentSignedRow(currentEvent, currentAttestation.signature());
    }

    static SatelliteSourceAttestationVerifier verifier(KeyPair historical, Set<String> compromised) {
        return LegacyTestAttestations.verifier(NODE, currentKey,
                historical == null ? List.of() : List.of(historical), compromised);
    }

    /**
     * Creates an enforcing-era signed row, performs a valid rollback/re-entry, then tampers that row into a
     * digest-consistent historical unsigned epoch spanning the rollback boundary, reproducing the reviewed defect.
     */
    int createReentryEpochIncludingPreRollbackUnsignedRow() throws Exception {
        LogEvent enforcementIntervalRow = event(
                UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef09"), FROM.plusSeconds(240));
        LogEventSourceAttestation enforcementAttestation = LegacyTestAttestations.signCurrent(
                enforcementIntervalRow, currentKey);
        insertCurrentSignedRow(enforcementIntervalRow, enforcementAttestation.signature());
        int enforcementSequence = scalar("SELECT storage_sequence FROM logging.log_event WHERE event_id = '"
                + enforcementIntervalRow.eventId() + "'");
        applyScript("db/log-event-migration-001-source-provenance-rollback.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance-rollback.sql");
        int rollbackBoundary = scalar("SELECT boundary_sequence FROM logging.log_event_provenance_cutover "
                + "WHERE cutover_kind = 'ROLLBACK'");
        assertEquals(enforcementSequence, rollbackBoundary);

        LogEvent reentryRow = event(UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef0a"), FROM.plusSeconds(300));
        insertOldWriterRow(reentryRow, LEGACY_CORRELATION);
        int reentrySequence = scalar("SELECT storage_sequence FROM logging.log_event WHERE event_id = '"
                + reentryRow.eventId() + "'");
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("UPDATE logging.log_event SET source_signature = NULL, source_signature_format = NULL, "
                + "source_provenance = 'HISTORICAL_UNSIGNED' WHERE event_id = '"
                + enforcementIntervalRow.eventId() + "'");
        addCanonicalProofConstraint();
        execute("UPDATE logging.log_event_provenance_epoch SET first_storage_sequence = " + enforcementSequence
                + ", last_storage_sequence = " + reentrySequence
                + ", historical_row_count = (SELECT count(*) FROM logging.log_event WHERE storage_sequence BETWEEN "
                + enforcementSequence + " AND " + reentrySequence
                + " AND source_provenance = 'HISTORICAL_UNSIGNED' AND source_signature IS NULL "
                + "AND source_signature_format IS NULL), historical_sha256 = logging.log_event_historical_digest("
                + enforcementSequence + ", " + reentrySequence + ") WHERE epoch_id = (SELECT epoch_id "
                + "FROM logging.log_event_provenance_cutover WHERE cutover_kind = 'REENTRY')");
        return rollbackBoundary;
    }

    void replaceProofConstraintWithWeakenedDefinition() throws SQLException {
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof CHECK ("
                + "(source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) "
                + "OR (correlation_id IS NULL AND source_signature IS NULL)) NOT VALID");
    }

    void addCanonicalProofConstraint() throws SQLException {
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) NOT VALID");
    }

    void insertUnsignedPostCutoverRow(UUID eventId, Instant occurredAt) throws SQLException {
        execute("INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                + "operation, classification, source_signature, source_signature_format, source_provenance, "
                + "correlation_id) VALUES ('" + eventId + "', '" + NODE + "', '" + occurredAt + "', "
                + "'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', NULL, NULL, "
                + "'HISTORICAL_UNSIGNED', NULL)");
    }

    static List<RetrievedLogEvent> query(DataSource dataSource,
                                                 SatelliteSourceAttestationVerifier verifier) {
        return query(queryService(dataSource, verifier));
    }

    static LogEventQueryService queryService(DataSource dataSource,
                                                      SatelliteSourceAttestationVerifier verifier) {
        return new LogEventQueryService(dataSource, 20, Duration.ofHours(3), verifier);
    }

    static List<RetrievedLogEvent> query(LogEventQueryService service) {
        LogEventQuery query = new LogEventQuery(Set.of(NODE), FROM, TO);
        return service.query(query, new RoleRetrievalScope(Set.of(NODE), FROM, TO));
    }

    static SourceProvenanceStatus status(List<RetrievedLogEvent> rows, UUID eventId) {
        return rows.stream().filter(row -> row.event().eventId().equals(eventId))
                .map(RetrievedLogEvent::sourceProvenance).findFirst().orElseThrow();
    }

    static LogEvent event(UUID eventId, Instant occurredAt) {
        return LogEventFactory.restoreTrusted(eventId, NODE, occurredAt, LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    void insertLegacyBaseRow(LogEvent event, UUID correlationId) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, correlation_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            bindBase(insert, event, correlationId);
            insert.executeUpdate();
        }
    }

    void insertPreMigrationSignedRow(LogEvent event, UUID correlationId, byte[] signature) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, correlation_id, source_signature) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            bindBase(insert, event, correlationId);
            insert.setBytes(9, signature);
            insert.executeUpdate();
        }
    }

    void insertOldWriterRow(LogEvent event, UUID correlationId) throws SQLException {
        insertLegacyBaseRow(event, correlationId);
    }

    void insertUncoveredHistoricalRow(long storageSequence, LogEvent event) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (storage_sequence, event_id, originating_node_id, occurred_at, "
                        + "severity, component, operation, classification, source_signature, "
                        + "source_signature_format, source_provenance, correlation_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NULL, NULL, 'HISTORICAL_UNSIGNED', NULL)")) {
            insert.setLong(1, storageSequence);
            insert.setObject(2, event.eventId());
            insert.setObject(3, event.originatingNodeId());
            insert.setObject(4, OffsetDateTime.ofInstant(event.occurredAt(), ZoneOffset.UTC));
            insert.setString(5, event.severity().name());
            insert.setString(6, event.component().name());
            insert.setString(7, event.operation().name());
            insert.setString(8, event.classification().name());
            insert.executeUpdate();
        }
    }

    void insertCurrentSignedRow(LogEvent event, byte[] signature) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, source_signature, source_signature_format, source_provenance) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 3, 'SIGNED')")) {
            bindBase(insert, event, null);
            insert.setBytes(8, signature);
            insert.executeUpdate();
        }
    }

    static void bindBase(PreparedStatement insert, LogEvent event, UUID correlationId) throws SQLException {
        insert.setObject(1, event.eventId());
        insert.setObject(2, event.originatingNodeId());
        insert.setObject(3, OffsetDateTime.ofInstant(event.occurredAt(), ZoneOffset.UTC));
        insert.setString(4, event.severity().name());
        insert.setString(5, event.component().name());
        insert.setString(6, event.operation().name());
        insert.setString(7, event.classification().name());
        if (correlationId != null) {
            insert.setObject(8, correlationId);
        }
    }

    void applyScript(String resource, String path) throws Exception {
        database.copyFileToContainer(MountableFile.forClasspathResource(resource), path);
        executeContainer("psql", "-U", database.getUsername(), "-d", database.getDatabaseName(),
                "-v", "ON_ERROR_STOP=1", "-f", path);
    }

    void execute(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    int scalar(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement();
             var rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getInt(1);
        }
    }

    String scalarText(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement();
             var rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getString(1);
        }
    }

    RestoreResult runRestoreVerification(String databaseName, String expectedLedger) throws Exception {
        String path = "/var/lib/postgresql/log-event-restore-verification.sql";
        database.copyFileToContainer(MountableFile.forClasspathResource("db/log-event-restore-verification.sql"), path);
        List<String> command = new java.util.ArrayList<>(List.of("psql", "-U", database.getUsername(), "-d",
                databaseName, "-A", "-q"));
        if (expectedLedger != null) {
            command.add("-v");
            command.add("expected_ledger_sha256=" + expectedLedger);
        }
        command.add("-f");
        command.add(path);
        var result = database.execInContainer(command.toArray(String[]::new));
        return new RestoreResult(result.getExitCode(), result.getStdout(), result.getStderr());
    }

    void executeContainer(String... command) throws Exception {
        var result = database.execInContainer(command);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException("PostgreSQL provenance operation failed: " + result.getStderr());
        }
    }

    /** Capture the restore exit status and both streams for independent migration assertions. */
    record RestoreResult(int exitCode, String stdout, String stderr) {
    }
}
