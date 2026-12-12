/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteVerificationTrust;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Exercises source-provenance migration, historical disclosure, key rotation, rollback, and restore on PostgreSQL. */
class LogEventProvenanceMigrationIT {
    private static final UUID NODE = UUID.fromString("5f0c1a2e-8b7d-4c3e-9a61-2d4b7e8f9a10");
    private static final UUID UNSIGNED_ID = UUID.fromString("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6");
    private static final UUID LEGACY_ID = UUID.fromString("9e7d6c5b-a4f3-4e2d-b1c0-f9e8d7c6b5a4");
    private static final UUID CURRENT_ID = UUID.fromString("a4b5c6d7-e8f9-4012-8345-6789abcdef01");
    private static final UUID LEGACY_CORRELATION = UUID.fromString("f1e2d3c4-b5a6-4789-8abc-def012345678");
    private static final Instant FROM = Instant.parse("2026-12-10T11:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-10T14:00:00Z");
    private static PostgreSQLContainer database;
    private static DataSource source;
    private static KeyPair retiredKey;
    private static KeyPair currentKey;
    private static LogEvent unsignedEvent;
    private static LogEvent legacyEvent;
    private static LogEvent currentEvent;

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
        applyScript("db/log-event-schema.sql", "/tmp/log-event-schema.sql");
        unsignedEvent = event(UNSIGNED_ID, FROM.plusSeconds(60));
        insertLegacyBaseRow(unsignedEvent, LEGACY_CORRELATION);
        execute("SELECT nextval('logging.log_event_storage_sequence_seq')");
        execute("ALTER TABLE logging.log_event ADD COLUMN source_signature BYTEA");
        legacyEvent = event(LEGACY_ID, FROM.plusSeconds(120));
        LogEventSourceAttestation legacyAttestation = LegacyTestAttestations.signLegacy(
                legacyEvent, LEGACY_CORRELATION, retiredKey);
        insertPreMigrationSignedRow(legacyEvent, LEGACY_CORRELATION, legacyAttestation.signature());
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");
        currentEvent = event(CURRENT_ID, FROM.plusSeconds(180));
        LogEventSourceAttestation currentAttestation = LegacyTestAttestations.signCurrent(currentEvent, currentKey);
        insertCurrentSignedRow(currentEvent, currentAttestation.signature());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationIsRepeatableAndRetrievesOldUnsignedAndRotatedSignedRowsWithDistinctProvenance() {
        List<RetrievedLogEvent> rows = query(source, verifier(retiredKey, Set.of()));

        assertEquals(3, rows.size());
        assertEquals(SourceProvenanceStatus.HISTORICAL_UNVERIFIED, status(rows, UNSIGNED_ID));
        assertEquals(SourceProvenanceStatus.VERIFIED, status(rows, LEGACY_ID));
        assertEquals(SourceProvenanceStatus.VERIFIED, status(rows, CURRENT_ID));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void retrievalRejectsAnEstablishingBoundaryBeforeTheHistoricalEpochEnd() throws Exception {
        execute("UPDATE logging.log_event_provenance_cutover SET boundary_sequence = 0 "
                + "WHERE cutover_kind = 'INITIAL'");

        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void retrievalRejectsDuplicateEstablishingCutoversForOneEpoch() throws Exception {
        execute("INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id) "
                + "VALUES ('INITIAL', (SELECT max(storage_sequence) FROM logging.log_event), "
                + "(SELECT min(epoch_id) FROM logging.log_event_provenance_epoch))");

        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationReapplicationRejectsAnEstablishingBoundaryBeforeTheHistoricalEpochEnd() throws Exception {
        execute("UPDATE logging.log_event_provenance_cutover SET boundary_sequence = 0 "
                + "WHERE cutover_kind = 'INITIAL'");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationReapplicationRejectsDuplicateEstablishingCutoversForOneEpoch() throws Exception {
        execute("INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id) "
                + "VALUES ('INITIAL', (SELECT max(storage_sequence) FROM logging.log_event), "
                + "(SELECT min(epoch_id) FROM logging.log_event_provenance_epoch))");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRepeatIsANoopAndRejectsUncoveredUnsignedRows() throws Exception {
        int epochCount = scalar("SELECT count(*) FROM logging.log_event_provenance_epoch");
        int cutoverCount = scalar("SELECT count(*) FROM logging.log_event_provenance_cutover");
        String ledgerBaseline = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");

        assertEquals(epochCount, scalar("SELECT count(*) FROM logging.log_event_provenance_epoch"));
        assertEquals(cutoverCount, scalar("SELECT count(*) FROM logging.log_event_provenance_cutover"));
        assertEquals(ledgerBaseline, scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')"));

        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        LogEvent uncovered = event(UUID.fromString("e5f6a7b8-c9d0-4123-8456-789abcdef013"), FROM.plusSeconds(240));
        insertUncoveredHistoricalRow(2, uncovered);
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) NOT VALID");
        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void retrievalRejectsReentryEpochContainingRowsAtOrBeforeRollbackBoundary() throws Exception {
        createReentryEpochIncludingPreRollbackUnsignedRow();

        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRejectsReentryEpochContainingRowsAtOrBeforeRollbackBoundary() throws Exception {
        createReentryEpochIncludingPreRollbackUnsignedRow();

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsReentryEpochContainingRowsAtOrBeforeRollbackBoundary() throws Exception {
        createReentryEpochIncludingPreRollbackUnsignedRow();
        String expectedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        RestoreResult result = runRestoreVerification(database.getDatabaseName(), expectedLedger);

        assertNotEquals(0, result.exitCode(), result.stdout() + result.stderr());
        assertFalse(result.stdout().contains("restoration_valid"), result.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void retrievalRejectsReentryWithoutPrecedingRollback() throws Exception {
        int boundary = scalar("SELECT max(storage_sequence) FROM logging.log_event");
        int firstSequence = boundary + 1;
        execute("INSERT INTO logging.log_event_provenance_epoch "
                + "(first_storage_sequence, last_storage_sequence, historical_row_count, historical_sha256) VALUES ("
                + firstSequence + ", " + boundary + ", 0, logging.log_event_historical_digest("
                + firstSequence + ", " + boundary + "))");
        int epochId = scalar("SELECT max(epoch_id) FROM logging.log_event_provenance_epoch");
        execute("INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id) VALUES "
                + "('REENTRY', " + boundary + ", " + epochId + ")");

        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRejectsWeakenedPostCutoverProofConstraint() throws Exception {
        replaceProofConstraintWithWeakenedDefinition();

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsWeakenedPostCutoverProofConstraint() throws Exception {
        replaceProofConstraintWithWeakenedDefinition();
        String expectedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        RestoreResult result = runRestoreVerification(database.getDatabaseName(), expectedLedger);

        assertNotEquals(0, result.exitCode(), result.stdout() + result.stderr());
        assertFalse(result.stdout().contains("restoration_valid"), result.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void weakenedProofConstraintCanAdmitUnsignedNullCorrelationButRetrievalRejectsIt() throws Exception {
        replaceProofConstraintWithWeakenedDefinition();
        UUID unsignedPostCutoverId = UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef04");
        insertUnsignedPostCutoverRow(unsignedPostCutoverId, FROM.plusSeconds(300));

        assertEquals(1, scalar("SELECT count(*) FROM logging.log_event WHERE event_id = '"
                + unsignedPostCutoverId + "'"));
        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void canonicalProofConstraintAcceptsCurrentSignatureAndRejectsUnsignedMalformedAndCorrelatedRows()
            throws Exception {
        LogEvent validEvent = event(UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef05"), FROM.plusSeconds(360));
        LogEventSourceAttestation validAttestation = LegacyTestAttestations.signCurrent(validEvent, currentKey);
        insertCurrentSignedRow(validEvent, validAttestation.signature());

        assertEquals(1, scalar("SELECT count(*) FROM logging.log_event WHERE event_id = '"
                + validEvent.eventId() + "'"));
        assertThrows(SQLException.class, () -> insertUnsignedPostCutoverRow(
                UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef06"), FROM.plusSeconds(420)));
        assertThrows(SQLException.class, () -> execute("INSERT INTO logging.log_event "
                + "(event_id, originating_node_id, occurred_at, severity, component, operation, classification, "
                + "source_signature, source_signature_format, source_provenance, correlation_id) VALUES "
                + "('d4e5f6a7-b8c9-4012-8345-6789abcdef07', '" + NODE + "', '2026-12-10T12:07:00Z', "
                + "'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', decode(repeat('00', 64), 'hex'), "
                + "NULL, 'SIGNED', NULL)"));
        assertThrows(SQLException.class, () -> execute("INSERT INTO logging.log_event "
                + "(event_id, originating_node_id, occurred_at, severity, component, operation, classification, "
                + "source_signature, source_signature_format, source_provenance, correlation_id) VALUES "
                + "('d4e5f6a7-b8c9-4012-8345-6789abcdef08', '" + NODE + "', '2026-12-10T12:08:00Z', "
                + "'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', decode(repeat('00', 64), 'hex'), "
                + "3, 'SIGNED', '" + LEGACY_CORRELATION + "')"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationCannotReenterWithoutAnAuthorisedRollbackRecord() throws Exception {
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        LogEvent unrecorded = event(UUID.fromString("f6a7b8c9-d0e1-4234-8567-89abcdef0124"), FROM.plusSeconds(240));
        insertOldWriterRow(unrecorded, LEGACY_CORRELATION);

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationDoesNotAdoptCandidate006StateWhenItsCutoverLedgerIsMissing() throws Exception {
        execute("DROP TABLE logging.log_event_provenance_cutover");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationUpgradesOldNullableConstraintAndRejectsNullFormatInsert() throws Exception {
        int establishedEpochCount = scalar("SELECT count(*) FROM logging.log_event_provenance_epoch");
        String establishedEpoch = scalarText("SELECT string_agg(epoch_id::text || ':' || historical_row_count::text, ',' "
                + "ORDER BY epoch_id) FROM logging.log_event_provenance_epoch");
        execute("DROP TABLE logging.log_event_provenance_cutover");
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("ALTER TABLE logging.log_event_provenance_epoch DROP CONSTRAINT log_event_provenance_epoch_range");
        execute("ALTER TABLE logging.log_event_provenance_epoch ADD CONSTRAINT log_event_provenance_epoch_range "
                + "CHECK (first_storage_sequence > 0 AND last_storage_sequence >= first_storage_sequence "
                + "AND historical_row_count > 0)");
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format = 3 AND source_provenance = 'SIGNED' AND correlation_id IS NULL) "
                + "NOT VALID");

        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");

        assertEquals(establishedEpochCount, scalar("SELECT count(*) FROM logging.log_event_provenance_epoch"));
        assertEquals(establishedEpoch, scalarText("SELECT string_agg(epoch_id::text || ':' || historical_row_count::text, ',' "
                + "ORDER BY epoch_id) FROM logging.log_event_provenance_epoch"));
        assertEquals("INITIAL", scalarText(
                "SELECT string_agg(cutover_kind, ',' ORDER BY cutover_id) "
                        + "FROM logging.log_event_provenance_cutover"));

        assertThrows(SQLException.class, () -> execute("INSERT INTO logging.log_event "
                + "(event_id, originating_node_id, occurred_at, severity, component, operation, classification, "
                + "source_signature, source_signature_format, source_provenance, correlation_id) VALUES "
                + "('d4e5f6a7-b8c9-4012-8345-6789abcdef03', '" + NODE + "', '2026-12-10T12:04:00Z', "
                + "'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', decode(repeat('00', 64), 'hex'), "
                + "NULL, NULL, NULL)"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRejectsAnUnrecognisedSameNamedLegacyProofConstraint() throws Exception {
        execute("DROP TABLE logging.log_event_provenance_cutover");
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("ALTER TABLE logging.log_event_provenance_epoch DROP CONSTRAINT log_event_provenance_epoch_range");
        execute("ALTER TABLE logging.log_event_provenance_epoch ADD CONSTRAINT log_event_provenance_epoch_range "
                + "CHECK (first_storage_sequence > 0 AND last_storage_sequence >= first_storage_sequence "
                + "AND historical_row_count > 0)");
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (correlation_id IS NULL) NOT VALID");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRejectsADegradedCurrentConstraintWhenItsLedgerIsAbsent() throws Exception {
        execute("DROP TABLE logging.log_event_provenance_cutover");
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (source_signature IS NOT NULL AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance = 'SIGNED') NOT VALID");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void longLivedRetrievalServiceRejectsHistoricalContentTampering() throws SQLException {
        LogEventQueryService service = queryService(source, verifier(retiredKey, Set.of()));
        assertEquals(SourceProvenanceStatus.HISTORICAL_UNVERIFIED, status(query(service), UNSIGNED_ID));

        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("UPDATE logging.log_event SET classification = 'SYSTEM_DIAGNOSTIC' WHERE event_id = '"
                + UNSIGNED_ID + "'");

        assertThrows(LogEventDisclosureException.class, () -> query(service));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void longLivedRetrievalServiceRejectsReplacementOfHistoricalRowIdentity() throws SQLException {
        LogEventQueryService service = queryService(source, verifier(retiredKey, Set.of()));
        assertEquals(SourceProvenanceStatus.HISTORICAL_UNVERIFIED, status(query(service), UNSIGNED_ID));

        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("UPDATE logging.log_event SET event_id = 'd4e5f6a7-b8c9-4012-8345-6789abcdef02' WHERE event_id = '"
                + UNSIGNED_ID + "'");

        assertThrows(LogEventDisclosureException.class, () -> query(service));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void ordinaryKeyRotationVerifiesButCompromiseAndMissingRetiredAuthorityFailClosed() {
        assertEquals(SourceProvenanceStatus.VERIFIED, status(query(source, verifier(retiredKey, Set.of())), LEGACY_ID));
        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey,
                Set.of(SatelliteVerificationTrust.fingerprint(retiredKey.getPublic())))));
        assertThrows(IllegalArgumentException.class, () -> verifier(retiredKey,
                Set.of(SatelliteVerificationTrust.fingerprint(currentKey.getPublic()))));
        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(null, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void postCutoverUnsignedInsertIsRejectedAndBypassedUnsignedRowIsNotHistoricallyEligible() throws Exception {
        LogEvent postCutover = event(UUID.fromString("b5c6d7e8-f9a0-4123-8456-789abcdef012"),
                FROM.plusSeconds(240));
        assertThrows(SQLException.class, () -> insertLegacyBaseRow(postCutover, LEGACY_CORRELATION));

        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        insertOldWriterRow(postCutover, LEGACY_CORRELATION);
        addCanonicalProofConstraint();

        assertThrows(LogEventDisclosureException.class, () -> query(source, verifier(retiredKey, Set.of())));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void rollbackOldWriterAndRerunCreateANewHistoricalEpoch() throws Exception {
        applyScript("db/log-event-migration-001-source-provenance-rollback.sql",
                "/tmp/log-event-migration-001-source-provenance-rollback.sql");
        LogEvent secondHistorical = event(UUID.fromString("c6d7e8f9-a0b1-4234-8567-89abcdef0123"),
                FROM.plusSeconds(240));
        insertOldWriterRow(secondHistorical, LEGACY_CORRELATION);
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");

        assertEquals(2, scalar("SELECT count(*) FROM logging.log_event_provenance_epoch"));
        assertEquals("INITIAL,ROLLBACK,REENTRY", scalarText(
                "SELECT string_agg(cutover_kind, ',' ORDER BY cutover_id) "
                        + "FROM logging.log_event_provenance_cutover"));
        assertEquals(SourceProvenanceStatus.HISTORICAL_UNVERIFIED,
                status(query(source, verifier(retiredKey, Set.of())), secondHistorical.eventId()));
        String expectedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");
        RestoreResult verification = runRestoreVerification(database.getDatabaseName(), expectedLedger);
        assertEquals(0, verification.exitCode(), verification.stdout() + verification.stderr());
        assertTrue(verification.stdout().contains("restoration_valid"), verification.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void pgDumpRestorePreservesHistoricalEligibilityAndTamperedLedgerFailsClosed() throws Exception {
        String expectedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");
        executeContainer("psql", "-U", database.getUsername(), "-d", "postgres", "-c",
                "DROP DATABASE IF EXISTS echo_provenance_restored WITH (FORCE)");
        executeContainer("psql", "-U", database.getUsername(), "-d", "postgres", "-c",
                "CREATE DATABASE echo_provenance_restored");
        executeContainer("pg_dump", "-U", database.getUsername(), "-d", database.getDatabaseName(),
                "-Fc", "-f", "/tmp/echo_provenance.dump");
        executeContainer("pg_restore", "-U", database.getUsername(), "-d", "echo_provenance_restored",
                "--no-owner", "/tmp/echo_provenance.dump");

        PGSimpleDataSource restored = new PGSimpleDataSource();
        restored.setURL(database.getJdbcUrl().replace("/" + database.getDatabaseName(), "/echo_provenance_restored"));
        restored.setUser(database.getUsername());
        restored.setPassword(database.getPassword());
        assertEquals(3, query(restored, verifier(retiredKey, Set.of())).size());
        RestoreResult verification = runRestoreVerification("echo_provenance_restored", expectedLedger);
        assertEquals(0, verification.exitCode(), verification.stderr());
        assertTrue(verification.stdout().strip().startsWith("restoration_valid\nt"), verification.stdout());
        try (Connection connection = restored.getConnection(); var mutation = connection.createStatement()) {
            mutation.execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        }
        try (Connection connection = restored.getConnection();
             PreparedStatement tamper = connection.prepareStatement(
                     "UPDATE logging.log_event SET classification = 'SYSTEM_DIAGNOSTIC' WHERE event_id = ?")) {
            tamper.setObject(1, UNSIGNED_ID);
            assertEquals(1, tamper.executeUpdate());
        }
        try (Connection connection = restored.getConnection(); var mutation = connection.createStatement()) {
            mutation.execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                    + "CHECK (source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                    + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                    + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) NOT VALID");
        }
        assertThrows(LogEventDisclosureException.class, () -> query(restored, verifier(retiredKey, Set.of())));
        assertNotEquals(0, runRestoreVerification("echo_provenance_restored", expectedLedger).exitCode());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsAnEstablishingBoundaryBeforeTheHistoricalEpochEnd() throws Exception {
        execute("UPDATE logging.log_event_provenance_cutover SET boundary_sequence = 0 "
                + "WHERE cutover_kind = 'INITIAL'");
        String mutatedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        RestoreResult result = runRestoreVerification(database.getDatabaseName(), mutatedLedger);

        assertNotEquals(0, result.exitCode(), result.stdout() + result.stderr());
        assertFalse(result.stdout().contains("restoration_valid"), result.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsDuplicateEstablishingCutoversForOneEpoch() throws Exception {
        execute("INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id) "
                + "VALUES ('INITIAL', (SELECT max(storage_sequence) FROM logging.log_event), "
                + "(SELECT min(epoch_id) FROM logging.log_event_provenance_epoch))");
        String mutatedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        RestoreResult result = runRestoreVerification(database.getDatabaseName(), mutatedLedger);

        assertNotEquals(0, result.exitCode(), result.stdout() + result.stderr());
        assertFalse(result.stdout().contains("restoration_valid"), result.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void documentedRestoreCommandRejectsMalformedAndMismatchedBaselinesWithoutSuccessRow() throws Exception {
        RestoreResult malformed = runRestoreVerification(database.getDatabaseName(), "not-a-sha256");
        RestoreResult mismatched = runRestoreVerification(database.getDatabaseName(), "0".repeat(64));

        assertNotEquals(0, malformed.exitCode(), malformed.stdout() + malformed.stderr());
        assertFalse(malformed.stdout().contains("restoration_valid"), malformed.stdout());
        assertNotEquals(0, mismatched.exitCode(), mismatched.stdout() + mismatched.stderr());
        assertFalse(mismatched.stdout().contains("restoration_valid"), mismatched.stdout());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRequiresAnExpectedLedgerBaseline() throws Exception {
        assertNotEquals(0, runRestoreVerification(database.getDatabaseName(), null).exitCode());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsAnEmptyEpochLedger() throws Exception {
        execute("TRUNCATE logging.log_event_provenance_cutover, logging.log_event_provenance_epoch "
                + "RESTART IDENTITY CASCADE");
        String expectedEmptyLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        assertNotEquals(0, runRestoreVerification(database.getDatabaseName(), expectedEmptyLedger).exitCode());
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void restoreVerificationRejectsARemovedEpochAgainstTheRetainedBaseline() throws Exception {
        String expectedLedger = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");
        execute("ALTER TABLE logging.log_event_provenance_cutover "
                + "DROP CONSTRAINT log_event_provenance_cutover_epoch_fk");
        execute("DELETE FROM logging.log_event_provenance_epoch WHERE epoch_id = "
                + scalar("SELECT min(epoch_id) FROM logging.log_event_provenance_epoch"));

        assertNotEquals(0, runRestoreVerification(database.getDatabaseName(), expectedLedger).exitCode());
    }

    private static SatelliteSourceAttestationVerifier verifier(KeyPair historical, Set<String> compromised) {
        return LegacyTestAttestations.verifier(NODE, currentKey,
                historical == null ? List.of() : List.of(historical), compromised);
    }

    /**
     * Creates an enforcing-era signed row, performs a valid rollback/re-entry, then tampers that row into a
     * digest-consistent historical unsigned epoch spanning the rollback boundary, reproducing the reviewed defect.
     */
    private int createReentryEpochIncludingPreRollbackUnsignedRow() throws Exception {
        LogEvent enforcementIntervalRow = event(
                UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef09"), FROM.plusSeconds(240));
        LogEventSourceAttestation enforcementAttestation = LegacyTestAttestations.signCurrent(
                enforcementIntervalRow, currentKey);
        insertCurrentSignedRow(enforcementIntervalRow, enforcementAttestation.signature());
        int enforcementSequence = scalar("SELECT storage_sequence FROM logging.log_event WHERE event_id = '"
                + enforcementIntervalRow.eventId() + "'");
        applyScript("db/log-event-migration-001-source-provenance-rollback.sql",
                "/tmp/log-event-migration-001-source-provenance-rollback.sql");
        int rollbackBoundary = scalar("SELECT boundary_sequence FROM logging.log_event_provenance_cutover "
                + "WHERE cutover_kind = 'ROLLBACK'");
        assertEquals(enforcementSequence, rollbackBoundary);

        LogEvent reentryRow = event(UUID.fromString("d4e5f6a7-b8c9-4012-8345-6789abcdef0a"), FROM.plusSeconds(300));
        insertOldWriterRow(reentryRow, LEGACY_CORRELATION);
        int reentrySequence = scalar("SELECT storage_sequence FROM logging.log_event WHERE event_id = '"
                + reentryRow.eventId() + "'");
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/tmp/log-event-migration-001-source-provenance.sql");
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

    private void replaceProofConstraintWithWeakenedDefinition() throws SQLException {
        execute("ALTER TABLE logging.log_event DROP CONSTRAINT log_event_post_cutover_source_proof");
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof CHECK ("
                + "(source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) "
                + "OR (correlation_id IS NULL AND source_signature IS NULL)) NOT VALID");
    }

    private void addCanonicalProofConstraint() throws SQLException {
        execute("ALTER TABLE logging.log_event ADD CONSTRAINT log_event_post_cutover_source_proof "
                + "CHECK (source_signature IS NOT NULL AND octet_length(source_signature) = 64 "
                + "AND source_signature_format IS NOT DISTINCT FROM 3 "
                + "AND source_provenance IS NOT DISTINCT FROM 'SIGNED' AND correlation_id IS NULL) NOT VALID");
    }

    private void insertUnsignedPostCutoverRow(UUID eventId, Instant occurredAt) throws SQLException {
        execute("INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                + "operation, classification, source_signature, source_signature_format, source_provenance, "
                + "correlation_id) VALUES ('" + eventId + "', '" + NODE + "', '" + occurredAt + "', "
                + "'INFO', 'APPLICATION', 'APPLICATION_EVENT', 'APPLICATION_EVENT', NULL, NULL, "
                + "'HISTORICAL_UNSIGNED', NULL)");
    }

    private static List<RetrievedLogEvent> query(DataSource dataSource,
                                                 SatelliteSourceAttestationVerifier verifier) {
        return query(queryService(dataSource, verifier));
    }

    private static LogEventQueryService queryService(DataSource dataSource,
                                                      SatelliteSourceAttestationVerifier verifier) {
        return new LogEventQueryService(dataSource, 20, Duration.ofHours(3), verifier);
    }

    private static List<RetrievedLogEvent> query(LogEventQueryService service) {
        LogEventQuery query = new LogEventQuery(Set.of(NODE), FROM, TO);
        return service.query(query, new RoleRetrievalScope(Set.of(NODE), FROM, TO));
    }

    private static SourceProvenanceStatus status(List<RetrievedLogEvent> rows, UUID eventId) {
        return rows.stream().filter(row -> row.event().eventId().equals(eventId))
                .map(RetrievedLogEvent::sourceProvenance).findFirst().orElseThrow();
    }

    private static LogEvent event(UUID eventId, Instant occurredAt) {
        return LogEventFactory.restoreTrusted(eventId, NODE, occurredAt, LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private void insertLegacyBaseRow(LogEvent event, UUID correlationId) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, correlation_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            bindBase(insert, event, correlationId);
            insert.executeUpdate();
        }
    }

    private void insertPreMigrationSignedRow(LogEvent event, UUID correlationId, byte[] signature) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, correlation_id, source_signature) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            bindBase(insert, event, correlationId);
            insert.setBytes(9, signature);
            insert.executeUpdate();
        }
    }

    private void insertOldWriterRow(LogEvent event, UUID correlationId) throws SQLException {
        insertLegacyBaseRow(event, correlationId);
    }

    private void insertUncoveredHistoricalRow(long storageSequence, LogEvent event) throws SQLException {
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

    private void insertCurrentSignedRow(LogEvent event, byte[] signature) throws SQLException {
        try (Connection connection = source.getConnection(); PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, source_signature, source_signature_format, source_provenance) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 3, 'SIGNED')")) {
            bindBase(insert, event, null);
            insert.setBytes(8, signature);
            insert.executeUpdate();
        }
    }

    private static void bindBase(PreparedStatement insert, LogEvent event, UUID correlationId) throws SQLException {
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

    private void applyScript(String resource, String path) throws Exception {
        database.copyFileToContainer(MountableFile.forClasspathResource(resource), path);
        executeContainer("psql", "-U", database.getUsername(), "-d", database.getDatabaseName(),
                "-v", "ON_ERROR_STOP=1", "-f", path);
    }

    private void execute(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private int scalar(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement();
             var rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private String scalarText(String sql) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement();
             var rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getString(1);
        }
    }

    private RestoreResult runRestoreVerification(String databaseName, String expectedLedger) throws Exception {
        String path = "/tmp/log-event-restore-verification.sql";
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

    private void executeContainer(String... command) throws Exception {
        var result = database.execInContainer(command);
        if (result.getExitCode() != 0) {
            throw new IllegalStateException("PostgreSQL provenance operation failed: " + result.getStderr());
        }
    }

    private record RestoreResult(int exitCode, String stdout, String stderr) {
    }
}
