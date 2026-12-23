/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ValidationResult;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.Status;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;


/** Independent catalogue, concurrent writer and governed access checks against disposable PostgreSQL. */
class AuditStoreBoundaryTest {
    @BeforeAll
    static void setup() throws Exception {
        start();
    }

    @AfterAll
    static void teardown() {
        stop();
    }

    /** Reject an unvalidated FK and a partial lookalike index, rolling back each deliberate change. */
    @Test
    @Timeout(30)
    void incompatibleCatalogueIsRejectedWithoutReplacingEvidence() throws Exception {
        try (var stream = getClass().getResourceAsStream("/db/kleio-audit-schema.sql")) {
            String schema = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            for (String alteration : List.of(
                    "ALTER TABLE kleio.audit_context_route DROP CONSTRAINT audit_context_route_event_id_fkey,"
                            + " ADD CONSTRAINT audit_context_route_event_id_fkey FOREIGN KEY(event_id)"
                            + " REFERENCES kleio.audit_context(event_id) NOT VALID",
                    "DROP INDEX kleio.audit_context_classification_idx;"
                            + " CREATE INDEX audit_context_classification_idx ON kleio.audit_context(classification_topic)"
                            + " WHERE classification_topic IS NOT NULL")) {
                try (var connection = administratorDataSource.getConnection(); var sql = connection.createStatement()) {
                    connection.setAutoCommit(false);
                    sql.setQueryTimeout(5);
                    sql.execute(alteration);
                    SQLException failure = assertThrows(SQLException.class, () -> sql.execute(schema));
                    assertEquals("P0001", failure.getSQLState());
                    connection.rollback();
                }
            }
        }
    }

    /** A live reader, writer and history recorder have disjoint privileges in this fixture. */
    @Test
    @Timeout(30)
    void independentAccessRequiredAndNoRecursiveEvent() throws Exception {
        var id = UUID.randomUUID();
        var actor = UUID.randomUUID();
        var source = parcel(id, PAYLOAD, Map.of());
        var writer = store(dataSource);
        var committed = writer.establish(source, DETECTOR).persistedParcel().orElseThrow();
        var allowed = new java.util.concurrent.atomic.AtomicBoolean(true);
        AuditHistory.Authority scope = (target, use) -> allowed.get() && id.equals(target)
                && use == AuditHistory.Use.NATIVE_READ ? Optional.of(actor) : Optional.empty();
        var reader = store(readerDataSource);
        var history = new AuditHistory(reader, ledgerDataSource, scope);
        assertTrue(history.discloseSummary(id).isEmpty());
        assertTrue(history.read(UUID.randomUUID()).isEmpty());
        assertTrue(new AuditHistory(reader, dataSource, scope).read(id).isEmpty());
        assertEquals(writer.retrieveNativeAuditEvent(id).orElseThrow(), history.read(id).orElseThrow());
        allowed.set(false);
        assertTrue(history.read(id).isEmpty());
        var disclosure = new AuditHistory(reader, ledgerDataSource,
                (target, use) -> use == AuditHistory.Use.SUMMARY_DISCLOSURE ? Optional.of(actor) : Optional.empty());
        assertTrue(disclosure.read(id).isEmpty());
        assertEquals(new AuditHistory.Summary(id, committed.getTimePersisted().orElseThrow()),
                disclosure.discloseSummary(id).orElseThrow());
        try (var connection = administratorDataSource.getConnection();
             var statement = connection.prepareStatement(
                     "SELECT count(DISTINCT access_kind) FROM kleio.audit_access WHERE event_id=? AND reader_id=?")) {
            statement.setObject(1, id);
            statement.setObject(2, actor);
            try (var rows = statement.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(2, rows.getInt(1));
            }
        }
        assertEquals(1, rowCount("kleio.audit_context", id));
        assertMutationRejected(ledgerDataSource, "DELETE FROM kleio.audit_access", "42501");
        assertMutationRejected(readerDataSource, "DELETE FROM kleio.audit_context", "42501");
    }

    /** Concurrent submissions may need reconciliation. Both must recover the same durable record. */
    @Test
    @Timeout(30)
    void concurrentWritersReconcileOneOccurrence() throws Exception {
        var id = UUID.randomUUID();
        var source = parcel(id, PAYLOAD, Map.of());
        var start = new java.util.concurrent.CyclicBarrier(2);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<AuditPersistenceResult> task = () -> {
                var writer = store(dataSource);
                start.await(5, java.util.concurrent.TimeUnit.SECONDS);
                return writer.establish(source, DETECTOR);
            };
            var first = pool.submit(task);
            var second = pool.submit(task);
            var results = List.of(first.get(), second.get());
            var replay = store(dataSource).establish(source, DETECTOR);
            assertEquals(Status.COMMITTED, replay.status());
            assertTrue(results.contains(replay));
            assertTrue(results.stream().allMatch(r -> r.equals(replay) || r.status() == Status.UNCONFIRMED));
            assertStoredValueIsExactAndUnique(id, PAYLOAD);
        }
    }

    /** KLEIO-CONTEXT-0001.04/.05 verify the database reconstruction with independent R5 resources. */
    @Test
    @Timeout(60)
    void binaryChoiceAndRequiredCodingSurviveStorage() throws Exception {
        var store = store(dataSource);
        var id = UUID.randomUUID();
        byte[] bytes = {0, -1, -128, 65};
        var committed = store.establish(parcel(id, bytes, Map.of()), DETECTOR).persistedParcel().orElseThrow();
        assertStoredValueIsExactAndUnique(id, bytes);
        assertEquals("sha-256:3507b01e644277ad3cd10dadd6e33cb801151e62e3cb899a67409ef701d6079c",
                committed.getInformation().getAuditChecksum());
        var mapper = new AuditEventMapper();
        var json = store.retrieveNativeAuditEvent(id).orElseThrow();
        mapper.verify(json, committed, DETECTOR);
        var event = mapper.parseEvent(json);
        var detail = event.getEntityFirstRep().getDetailFirstRep();
        assertTrue(detail.hasType());
        assertTrue(detail.getValue() instanceof org.hl7.fhir.r5.model.Base64BinaryType);
        assertEquals("AP+AQQ==", detail.getValue().primitiveValue());
        var context = FhirContext.forR5Cached();
        var support = new ValidationSupportChain(new DefaultProfileValidationSupport(context),
                new InMemoryTerminologyServerValidationSupport(context), new CommonCodeSystemsTerminologyService(context));
        FhirValidator validator = context.newValidator();
        validator.registerValidatorModule(new FhirInstanceValidator(support));
        ValidationResult result = validator.validateWithResult(event);
        assertTrue(result.isSuccessful());
        detail.setType(null);
        var damaged = context.newJsonParser().encodeResourceToString(event);
        assertThrows(IllegalArgumentException.class, () -> mapper.verify(damaged, committed, DETECTOR));
        assertEquals(json, store.retrieveNativeAuditEvent(id).orElseThrow());
    }
}
