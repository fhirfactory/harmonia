/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.central.provenance.LegacyTestAttestations;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteVerificationTrust;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;

/** Exercises source-provenance migration, historical disclosure, key rotation, rollback, and restore on PostgreSQL. */
class LogEventProvenanceMigrationIT extends LogEventMigrationFixture {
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationReapplicationRejectsDuplicateEstablishingCutoversForOneEpoch() throws Exception {
        execute("INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id) "
                + "VALUES ('INITIAL', (SELECT max(storage_sequence) FROM logging.log_event), "
                + "(SELECT min(epoch_id) FROM logging.log_event_provenance_epoch))");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationRepeatIsANoopAndRejectsUncoveredUnsignedRows() throws Exception {
        int epochCount = scalar("SELECT count(*) FROM logging.log_event_provenance_epoch");
        int cutoverCount = scalar("SELECT count(*) FROM logging.log_event_provenance_cutover");
        String ledgerBaseline = scalarText("SELECT encode(logging.log_event_provenance_ledger_digest(), 'hex')");

        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");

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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
    }

    @Test
    @Timeout(value = 120, unit = java.util.concurrent.TimeUnit.SECONDS)
    void migrationDoesNotAdoptCandidate006StateWhenItsCutoverLedgerIsMissing() throws Exception {
        execute("DROP TABLE logging.log_event_provenance_cutover");

        assertThrows(IllegalStateException.class, () -> applyScript(
                "db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");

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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql"));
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
                "/var/lib/postgresql/log-event-migration-001-source-provenance-rollback.sql");
        LogEvent secondHistorical = event(UUID.fromString("c6d7e8f9-a0b1-4234-8567-89abcdef0123"),
                FROM.plusSeconds(240));
        insertOldWriterRow(secondHistorical, LEGACY_CORRELATION);
        applyScript("db/log-event-migration-001-source-provenance.sql",
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");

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
                "-Fc", "-f", "/var/lib/postgresql/echo_provenance.dump");
        executeContainer("pg_restore", "-U", database.getUsername(), "-d", "echo_provenance_restored",
                "--no-owner", "/var/lib/postgresql/echo_provenance.dump");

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
}
