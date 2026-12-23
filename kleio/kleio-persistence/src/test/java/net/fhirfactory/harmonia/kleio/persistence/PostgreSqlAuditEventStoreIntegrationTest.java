/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreFaultInjection.failAfterValueInsert;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreFaultInjection.loseCommitAcknowledgement;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreFaultInjection.rejectValueReads;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.FailureCode;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.Status;
import net.fhirfactory.harmonia.kleio.core.AuditContextMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditContextQuery;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.hl7.fhir.r5.model.AuditEvent;
import org.hl7.fhir.r5.model.Base64BinaryType;

/**
 * Real PostgreSQL scenarios for Context/Value atomicity, metadata selection, immutability and replay recovery.
 *
 * <p>These focused database tests complement the Calliope model and R5 mapper unit tests; they deliberately do not
 * run the full Kleio Test Plan or deployment programme.</p>
 */
class PostgreSqlAuditEventStoreIntegrationTest {
    /** Stable replay identity distinguishes first establishment from retry and conflict scenarios. */
    private static final UUID REPLAY_ID = UUID.fromString("7ef8c530-4582-412b-af90-feb7dca95982");
    /** Separate identity keeps commit-acknowledgement loss isolated from ordinary replay. */
    private static final UUID UNCERTAIN_ID = UUID.fromString("7a846a36-00df-40e1-b0db-cd43062b0809");
    /** Identity reserved for mutation and delayed-child insertion denial checks. */
    private static final UUID IMMUTABLE_ID = UUID.fromString("96669b8a-4896-4089-a69a-55d8a8bdf3c4");
    /** Identity used to assert that unsupported unverified references create no relational row. */
    private static final UUID UNVERIFIED_ID = UUID.fromString("6cbb5975-6887-44b3-8730-a426c9c1a616");
    /** First equal-payload assertion used by the controlled Value-binding substitution fixture. */
    private static final UUID BINDING_FIRST_ID = UUID.fromString("68c443c0-aac0-42c6-8935-df93a48290cd");
    /** Second equal-payload assertion used by the controlled Value-binding substitution fixture. */
    private static final UUID BINDING_SECOND_ID = UUID.fromString("970435d7-59eb-4310-b77b-0b592a6a4d5a");
    /** A positive startup limit must reject the entire payload before a database transaction begins. */
    private static final UUID LIMITED_ID = UUID.fromString("28f38965-a65e-4efb-826f-11f1228dbced");
    /** Existing record used to ensure a subsequently lowered size limit cannot break exact replay. */
    private static final UUID LIMITED_REPLAY_ID = UUID.fromString("e4247555-b706-422e-897a-c5ace1684524");
    /** Starts the real PostgreSQL fixture and validates that its DDL can be applied twice without drift. */
    @BeforeAll
    static void startDatabase() throws Exception {
        PostgreSqlAuditStoreTestDatabase.start();
    }

    /** Stops the isolated PostgreSQL instance after the test scenarios complete. */
    @AfterAll
    static void stopDatabase() {
        PostgreSqlAuditStoreTestDatabase.stop();
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("Focused KLEIO-CONTEXT-0001.04/.07/.08/.14/.15 persistence, replay and conflict")
    void establishesAndReconcilesByStableIdentity() throws SQLException {
        PostgreSqlAuditEventStore store = store(dataSource);
        SoftwareComponentInstanceReference origin = component("capture-origin", 1);
        SoftwareComponentInstanceReference repeatedHop = component("relay", 4);
        AuditParcel initial = parcel(REPLAY_ID, PAYLOAD,
                Map.of(10, origin, 2, origin, 7, repeatedHop));

        AuditPersistenceResult created = store.establish(initial, DETECTOR);
        AuditParcel committed = created.persistedParcel().orElseThrow();

        assertEquals(Status.COMMITTED, created.status());
        assertTrue(committed.getTimePersisted().isPresent());
        assertEquals(KLEIO_INSTANCE, new TreeMap<>(committed.getRouting()).lastEntry().getValue());
        assertEquals(List.of(2, 7, 10, 11), List.copyOf(committed.getRouting().keySet()));
        assertEquals(committed, store.retrieve(REPLAY_ID).orElseThrow());
        assertTrue(store.retrieve(UUID.randomUUID()).isEmpty());
        assertEquals(Optional.of(REPLAY_ID), store.retrieveNativeAuditEvent(REPLAY_ID)
                .map(json -> new AuditEventMapper().parseEvent(json).getIdElement().getIdPart())
                .map(UUID::fromString));
        AuditEvent reconstructed = new AuditEventMapper().parseEvent(
                store.retrieveNativeAuditEvent(REPLAY_ID).orElseThrow());
        assertArrayEquals(PAYLOAD, ((Base64BinaryType) reconstructed.getEntityFirstRep()
                .getDetailFirstRep().getValue()).getValue());
        assertEquals(CAPTURED_AT.toString(), reconstructed.getOccurredDateTimeType().primitiveValue());
        assertEquals(committed.getTimePersisted().orElseThrow().toString(),
                reconstructed.getRecordedElement().primitiveValue());
        assertStoredValueIsExactAndUnique(REPLAY_ID, PAYLOAD);

        AuditPersistenceResult markingConflict = store.establish(withSecurity(initial,
                SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic(),
                        AuditParcel.assuranceCompartmentTopic()))), DETECTOR);
        assertEquals(FailureCode.CONFLICTING_ASSERTION, markingConflict.failureCode().orElseThrow());
        AuditPersistenceResult topicVersionConflict = store.establish(withOrigin(initial,
                componentWithVersion("capture-origin", 1, "000.002")), DETECTOR);
        assertEquals(FailureCode.CONFLICTING_ASSERTION, topicVersionConflict.failureCode().orElseThrow());
        AuditPersistenceResult containerConflict = store.establish(withContainer(initial,
                ContainerMetadata.of(Topic.builder().addEntry("Domain", "Test")
                        .addEntry("Container", "Changed").build(),
                        initial.getInformation().getContainerMetadata().getContainerSchema(),
                        initial.getInformation().getContainerMetadata().getContainerMediaType())), DETECTOR);
        assertEquals(FailureCode.CONFLICTING_ASSERTION, containerConflict.failureCode().orElseThrow());
        assertEquals(1, rowCount("kleio.audit_context", REPLAY_ID));
        assertStoredValueIsExactAndUnique(REPLAY_ID, PAYLOAD);

        AuditContextQuery metadataQuery = new AuditContextQuery(Optional.of(CAPTURED_AT),
                Optional.of(CAPTURED_AT.plusNanos(1)), Optional.of(origin),
                Optional.of(classification()), Optional.of(repeatedHop),
                Optional.of(AuditParcel.auditCompartmentTopic()), 10);
        List<AuditContextMetadata> metadata = store(rejectValueReads(dataSource)).selectMetadata(metadataQuery);
        assertEquals(1, metadata.size());
        assertEquals(REPLAY_ID, metadata.getFirst().identifier());
        assertEquals(CAPTURED_AT, metadata.getFirst().timeCaptured());
        assertEquals(List.of(2, 7, 10, 11), List.copyOf(metadata.getFirst().routing().keySet()));
        assertEquals(metadata.getFirst().routing().get(2), metadata.getFirst().routing().get(10));

        AuditParcel replay = parcel(REPLAY_ID, PAYLOAD, Map.of(11, component("relay", 4)));
        AuditPersistenceResult replayed = store.establish(replay, DETECTOR);
        assertEquals(Status.COMMITTED, replayed.status());
        assertEquals(committed, replayed.persistedParcel().orElseThrow());
        assertEquals(committed.getTimePersisted(), replayed.persistedParcel().orElseThrow().getTimePersisted());
        assertStoredValueIsExactAndUnique(REPLAY_ID, PAYLOAD);

        byte[] conflictingPayload = {(byte) 0x41, (byte) 0xC3, (byte) 0xA9, (byte) 0x0A, 1, (byte) 0xFF};
        AuditPersistenceResult conflict = store.establish(parcel(REPLAY_ID, conflictingPayload, Map.of()), DETECTOR);
        assertEquals(Status.DEFINITIVE_FAILURE, conflict.status());
        assertEquals(FailureCode.CONFLICTING_ASSERTION, conflict.failureCode().orElseThrow());
        assertEquals(committed, store.retrieve(REPLAY_ID).orElseThrow());
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("KLEIO-CONTEXT-0001.11 preserves commit ambiguity for exact retry")
    void uncertainCommitIsNotReportedAsSuccessOrFailure() {
        AuditParcel source = parcel(UNCERTAIN_ID, PAYLOAD, Map.of());
        PostgreSqlAuditEventStore uncertainStore = store(loseCommitAcknowledgement(dataSource));

        AuditPersistenceResult firstAttempt = uncertainStore.establish(source, DETECTOR);

        assertEquals(Status.UNCONFIRMED, firstAttempt.status());
        assertEquals(FailureCode.COMMIT_OUTCOME_UNCERTAIN, firstAttempt.failureCode().orElseThrow());
        assertTrue(store(dataSource).retrieve(UNCERTAIN_ID).isPresent());
        AuditPersistenceResult reconciled = store(dataSource).establish(source, DETECTOR);
        assertEquals(Status.COMMITTED, reconciled.status());
        assertEquals(source.getIdentifier(), reconciled.persistedParcel().orElseThrow().getIdentifier());
        assertEquals(reconciled.persistedParcel(), store(dataSource).retrieve(UNCERTAIN_ID));
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("KLEIO-CONTEXT-0001.13 withholds confirmation for an unverified historical reference")
    void referenceContentIsNotPersistedAsVerifiedEvidence() {
        Topic contentTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Content", "Raw").build();
        Topic containerTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Container", "Raw").build();
        ContentMetadata contentMetadata = ContentMetadata.of(contentTopic, contentTopic,
                "application/octet-stream", ContentDetail.empty());
        ContainerMetadata container = ContainerMetadata.of(containerTopic, containerTopic,
                "application/octet-stream");
        AuditParcelContent information = AuditParcelContent.of(container, contentMetadata,
                Content.reference(URI.create("urn:source:historical-content")), "sha-256:" + "a".repeat(64));
        Topic classification = Topic.builder().addEntry("Domain", "Test")
                .addEntry("Classification", "Capture", "1").build();
        AuditParcel source = AuditParcel.captured(UNVERIFIED_ID, CAPTURED_AT,
                component("capture-origin", 1), Map.of(), classification, parcelSecurity(), information);

        AuditPersistenceResult outcome = store(dataSource).establish(source, DETECTOR);

        assertEquals(Status.UNCONFIRMED, outcome.status());
        assertEquals(FailureCode.SOURCE_EVIDENCE_UNVERIFIED, outcome.failureCode().orElseThrow());
        assertTrue(store(dataSource).retrieve(UNVERIFIED_ID).isEmpty());
        assertEquals(0, rowCount("kleio.audit_context", UNVERIFIED_ID));
        assertEquals(0, rowCount("kleio.audit_value", UNVERIFIED_ID));
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("Startup inline-byte limit returns an explicit failure and writes neither Context nor Value")
    void configuredInlineLimitRejectsWholeEvidenceBeforePersistence() {
        PostgreSqlAuditEventStore limitedStore = storeWithInlineLimit(5);

        AuditPersistenceResult outcome = limitedStore.establish(parcel(LIMITED_ID, PAYLOAD, Map.of()), DETECTOR);

        assertEquals(Status.DEFINITIVE_FAILURE, outcome.status());
        assertEquals(FailureCode.CONTENT_SIZE_LIMIT_EXCEEDED, outcome.failureCode().orElseThrow());
        assertEquals(0, rowCount("kleio.audit_context", LIMITED_ID));
        assertEquals(0, rowCount("kleio.audit_value", LIMITED_ID));
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("A lowered limit still reconciles an exact previously committed retry")
    void configuredInlineLimitDoesNotRejectAnExistingExactReplay() throws SQLException {
        PostgreSqlAuditEventStore unrestrictedStore = store(dataSource);
        AuditParcel source = parcel(LIMITED_REPLAY_ID, PAYLOAD, Map.of());
        AuditParcel original = unrestrictedStore.establish(source, DETECTOR).persistedParcel().orElseThrow();
        PostgreSqlAuditEventStore limitedStore = storeWithInlineLimit(5);

        AuditPersistenceResult retry = limitedStore.establish(source, DETECTOR);

        assertEquals(Status.COMMITTED, retry.status());
        assertEquals(original, retry.persistedParcel().orElseThrow());
        assertEquals(1, rowCount("kleio.audit_context", LIMITED_REPLAY_ID));
        assertStoredValueIsExactAndUnique(LIMITED_REPLAY_ID, PAYLOAD);
    }

    /** Creates the store with a validated positive operational limit for admission and replay tests. */
    private static PostgreSqlAuditEventStore storeWithInlineLimit(long limit) {
        String configurationXml = "<kleio-persistence-startup version=\"1\"><maximumInlineContentBytes>"
                + limit + "</maximumInlineContentBytes></kleio-persistence-startup>";
        KleioPersistenceStartupConfiguration configuration = KleioPersistenceStartupConfiguration.fromXml(
                new java.io.ByteArrayInputStream(configurationXml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        return new PostgreSqlAuditEventStore(dataSource, KLEIO_INSTANCE, new AuditEventMapper(), configuration);
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("Focused KLEIO-CONTEXT-0001.10 rolls back Context when Value insertion is interrupted")
    void valueInsertionFailureLeavesNoContextOrValue() {
        UUID identifier = UUID.randomUUID();
        PostgreSqlAuditEventStore interruptedStore = store(failAfterValueInsert(dataSource));

        AuditPersistenceResult outcome = interruptedStore.establish(parcel(identifier, PAYLOAD, Map.of()), DETECTOR);

        assertEquals(Status.DEFINITIVE_FAILURE, outcome.status());
        assertEquals(FailureCode.STORAGE_FAILURE, outcome.failureCode().orElseThrow());
        assertEquals(0, rowCount("kleio.audit_context", identifier));
        assertEquals(0, rowCount("kleio.audit_value", identifier));
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("Focused KLEIO-CONTEXT-0001.09 rejects a substituted equal-payload Value binding")
    void substitutedValueBindingFailsClosed() throws SQLException {
        PostgreSqlAuditEventStore store = store(dataSource);
        assertEquals(Status.COMMITTED, store.establish(parcel(BINDING_FIRST_ID, PAYLOAD, Map.of()), DETECTOR).status());
        assertEquals(Status.COMMITTED, store.establish(parcel(BINDING_SECOND_ID, PAYLOAD, Map.of()), DETECTOR).status());
        UUID firstValue = valueIdentifier(BINDING_FIRST_ID);
        UUID secondValue = valueIdentifier(BINDING_SECOND_ID);
        UUID temporaryValue = UUID.randomUUID();
        boolean corruptionCommitted = false;

        try {
            try (Connection connection = administratorDataSource.getConnection(); var statement = connection.createStatement()) {
                connection.setAutoCommit(false);
                statement.execute("ALTER TABLE kleio.audit_context DISABLE TRIGGER USER");
                statement.execute("ALTER TABLE kleio.audit_value DROP CONSTRAINT audit_value_context_fk");
                statement.execute("ALTER TABLE kleio.audit_context DROP CONSTRAINT audit_context_value_fk");
                updateContextValue(statement, BINDING_FIRST_ID, temporaryValue);
                updateContextValue(statement, BINDING_SECOND_ID, firstValue);
                updateContextValue(statement, BINDING_FIRST_ID, secondValue);
                connection.commit();
                corruptionCommitted = true;
            }

            AuditStoreException corruption = assertThrows(AuditStoreException.class,
                    () -> store.retrieve(BINDING_FIRST_ID));
            assertEquals(AuditStoreException.Code.CORRUPT_RECORD, corruption.getCode());
            assertThrows(AuditStoreException.class, () -> store.retrieveNativeAuditEvent(BINDING_FIRST_ID));
            assertEquals(FailureCode.CORRUPT_RECORD, store.establish(
                    parcel(BINDING_FIRST_ID, PAYLOAD, Map.of()), DETECTOR).failureCode().orElseThrow());
        } finally {
            if (corruptionCommitted) {
                try (Connection connection = administratorDataSource.getConnection();
                     var statement = connection.createStatement()) {
                    connection.setAutoCommit(false);
                    statement.execute("ALTER TABLE kleio.audit_context DISABLE TRIGGER USER");
                    updateContextValue(statement, BINDING_FIRST_ID, temporaryValue);
                    updateContextValue(statement, BINDING_SECOND_ID, secondValue);
                    updateContextValue(statement, BINDING_FIRST_ID, firstValue);
                    statement.execute("ALTER TABLE kleio.audit_value ADD CONSTRAINT audit_value_context_fk "
                            + "FOREIGN KEY (event_id, value_id) REFERENCES kleio.audit_context (event_id, value_id) "
                            + "DEFERRABLE INITIALLY DEFERRED");
                    statement.execute("ALTER TABLE kleio.audit_context ADD CONSTRAINT audit_context_value_fk "
                            + "FOREIGN KEY (value_id, event_id) REFERENCES kleio.audit_value (value_id, event_id) "
                            + "DEFERRABLE INITIALLY DEFERRED");
                    statement.execute("ALTER TABLE kleio.audit_context ENABLE TRIGGER USER");
                    connection.commit();
                }
            }
        }
        assertEquals(Optional.of(BINDING_FIRST_ID), store.retrieve(BINDING_FIRST_ID).map(AuditParcel::getIdentifier));
    }

    @Test
    @Timeout(value = 3, unit = java.util.concurrent.TimeUnit.MINUTES)
    @DisplayName("KLEIO-CONTEXT-0001.12 prevents changes and delayed child insertion for every constituent")
    void committedRowsCannotBeUpdatedDeletedOrTruncated() throws SQLException {
        PostgreSqlAuditEventStore store = store(dataSource);
        assertEquals(Status.COMMITTED, store.establish(parcelWithSourceSecurity(IMMUTABLE_ID), DETECTOR).status());
        String id = IMMUTABLE_ID.toString();
        var originalNative = store.retrieveNativeAuditEvent(IMMUTABLE_ID).orElseThrow();
        Map<String, String> updates = Map.of(
                "kleio.audit_context", "UPDATE kleio.audit_context SET classification_topic = NULL WHERE event_id = '" + id + "'",
                "kleio.audit_value", "UPDATE kleio.audit_value SET content_bytes = decode('00', 'hex') WHERE event_id = '" + id + "'",
                "kleio.audit_context_route", "UPDATE kleio.audit_context_route SET component_solution = 'changed' WHERE event_id = '" + id + "'",
                "kleio.audit_context_security", "UPDATE kleio.audit_context_security SET requirement_topic = 'changed' WHERE event_id = '" + id + "'",
                "kleio.audit_context_source_label", "UPDATE kleio.audit_context_source_label SET coding_json = '{}' WHERE event_id = '" + id + "'");
        SoftwareComponentInstanceReference lateRoute = component("late-child", 9);
        String childTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Security", "LateChild")
                .build().getCanonicalNameWithVersion();
        Map<String, String> childInserts = Map.of(
                "kleio.audit_context_route", "INSERT INTO kleio.audit_context_route "
                        + "(event_id, sequence_number, component_solution, component_topic, component_instance) "
                        + "VALUES ('" + id + "', 99, '" + lateRoute.solutionName() + "', '"
                        + lateRoute.concept().getCanonicalNameWithVersion() + "', '" + lateRoute.id() + "')",
                "kleio.audit_context_security", "INSERT INTO kleio.audit_context_security "
                        + "(event_id, requirement_number, requirement_topic) VALUES ('" + id + "', 99, '"
                        + childTopic + "')",
                "kleio.audit_context_source_label", "INSERT INTO kleio.audit_context_source_label "
                        + "(event_id, label_number, coding_json) VALUES ('" + id + "', 99, '{}')");
        for (Map.Entry<String, String> table : updates.entrySet()) {
            assertMutationRejected(administratorDataSource, table.getValue(), "55000");
            assertMutationRejected(administratorDataSource,
                    "DELETE FROM " + table.getKey() + " WHERE event_id = '" + id + "'", "55000");
            // PostgreSQL itself rejects truncating either side of the Context/Value relationship before triggers run.
            String truncateState = Set.of("kleio.audit_context", "kleio.audit_value").contains(table.getKey())
                    ? "0A000" : "55000";
            assertMutationRejected(administratorDataSource, "TRUNCATE TABLE " + table.getKey(), truncateState);
            assertMutationRejected(dataSource, table.getValue(), "42501");
            assertMutationRejected(dataSource,
                    "DELETE FROM " + table.getKey() + " WHERE event_id = '" + id + "'", "42501");
            assertMutationRejected(dataSource, "TRUNCATE TABLE " + table.getKey(), "42501");
        }
        for (String childInsert : childInserts.values()) {
            assertMutationRejected(administratorDataSource, childInsert, "55000");
            assertMutationRejected(dataSource, childInsert, "55000");
        }
        assertEquals(originalNative, store.retrieveNativeAuditEvent(IMMUTABLE_ID).orElseThrow());
        assertEquals(Optional.of(IMMUTABLE_ID), store.retrieve(IMMUTABLE_ID).map(AuditParcel::getIdentifier));
        assertEquals(1, store.retrieve(IMMUTABLE_ID).orElseThrow().getRouting().size());
    }


    /** A missing native choice must never be credited even on a second submission. */
    @Test
    void emptyBinaryIsLegalInCalliopeButCannotBecomeAnIncompleteNativeEvent() {
        var store = store(dataSource);
        var source = parcel(UUID.randomUUID(), new byte[0], Map.of());
        assertEquals(Status.UNCONFIRMED, store.establish(source, DETECTOR).status());
        assertEquals(Status.UNCONFIRMED, store.establish(source, DETECTOR).status());
        assertTrue(store.retrieve(source.getIdentifier()).isEmpty());
        assertTrue(store.retrieveNativeAuditEvent(source.getIdentifier()).isEmpty());
    }

    /** PostgreSQL BEFORE INSERT triggers can silently suppress a child without throwing. */
    @Test
    void suppressedRouteRollsBackWholeAssertion() throws SQLException {
        var store = store(dataSource);
        UUID id = UUID.randomUUID();
        try (var connection = administratorDataSource.getConnection(); var sql = connection.createStatement()) {
            sql.execute("CREATE FUNCTION kleio.skip_route() RETURNS trigger LANGUAGE plpgsql AS "
                    + "$$ BEGIN RETURN NULL; END; $$");
            try {
                sql.execute("CREATE TRIGGER skip_route BEFORE INSERT ON kleio.audit_context_route "
                        + "FOR EACH ROW WHEN (NEW.event_id = '" + id + "') EXECUTE FUNCTION kleio.skip_route()");
                assertEquals(FailureCode.STORAGE_FAILURE, store.establish(parcel(id, PAYLOAD, Map.of()), DETECTOR)
                        .failureCode().orElseThrow());
                assertTrue(store.retrieve(id).isEmpty());
            } finally {
                sql.execute("DROP FUNCTION kleio.skip_route() CASCADE");
            }
        }
    }

    /** KLEIO-CONTEXT-0001.13 exercises both native identifier forms and later loss. */
    @Test
    void historicalEvidenceIsResolvedAgainAndNeverCloned() throws SQLException {
        for (boolean inline : List.of(true, false)) {
            for (String target : List.of("https://history.example.org/Binary/1/_history/7",
                    "urn:uuid:5b81afe4-8964-41f5-a8aa-28fc4c2a0011")) {
                var binding = new HistoricalEvidence.Binding(URI.create(target), "synthetic-owner", UUID.randomUUID(),
                        3L, target.startsWith("urn") ? null : "7", CAPTURED_AT, "source-revision-3", "proof-3",
                        java.time.Instant.parse("2090-01-01T00:00:00Z"), java.time.Instant.MAX, inline);
                var history = new HistoricalEvidence() {
                    byte[] resolved = PAYLOAD;
                    /** Return the independently chosen historical binding for this test iteration. */
                    public Optional<Binding> select(AuditParcel source) { return Optional.of(binding); }
                    /** Return the current test bytes so substitution can be detected against the original checksum. */
                    public Resolution resolve(Binding expected) { return new Resolution(binding, resolved); }
                };
                var store = new PostgreSqlAuditEventStore(dataSource, KLEIO_INSTANCE, new AuditEventMapper(),
                        KleioPersistenceStartupConfiguration.loadDefault(), history);
                var original = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
                var info = original.getInformation();
                UUID id = original.getIdentifier();
                var source = inline ? original : AuditParcel.captured(id, CAPTURED_AT, original.getOrigin(), Map.of(),
                        classification(), parcelSecurity(), AuditParcelContent.of(info.getContainerMetadata(),
                                info.getContentMetadata(), Content.reference(binding.target()), info.getAuditChecksum()));
                var first = store.establish(source, DETECTOR);
                assertEquals(Status.COMMITTED, first.status(), () -> first.failureCode().toString());
                assertEquals(first, store.establish(source, DETECTOR));
                assertEquals(0, rowCount("kleio.audit_value", id));
                var nativeEvent = new AuditEventMapper().parseEvent(store.retrieveNativeAuditEvent(id).orElseThrow());
                var entity = nativeEvent.getEntityFirstRep();
                assertTrue(entity.getDetail().isEmpty());
                assertEquals(target, target.startsWith("urn") ? entity.getWhat().getIdentifier().getValue()
                        : entity.getWhat().getReference());
                history.resolved = new byte[]{1};
                assertThrows(AuditStoreException.class, () -> store.retrieve(id));
                assertEquals(Status.UNCONFIRMED, store.establish(source, DETECTOR).status());
                assertEquals(1, rowCount("kleio.audit_context", id));
            }
        }
    }
}
