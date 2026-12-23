/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.hl7.fhir.r5.model.Coding;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;

/** Rebuild native evidence after a writer exits and independently check the two coding positions. */
class AuditReconstructionTest {
    @BeforeAll
    static void setup() throws Exception {
        start();
    }

    @AfterAll
    static void teardown() {
        stop();
    }

    /** Run the fault in a disposable JVM. Never put connection details on the command line. */
    public static void main(String[] args) throws Exception {
        try (var in = new DataInputStream(System.in)) {
            var pool = new PGSimpleDataSource();
            pool.setURL(in.readUTF());
            pool.setUser(in.readUTF());
            pool.setPassword(in.readUTF());
            pool.setConnectTimeout(5);
            pool.setSocketTimeout(10);
            var id = UUID.fromString(in.readUTF());
            var unreliable = store(PostgreSqlAuditStoreFaultInjection.loseCommitAcknowledgement(pool));
            var result = unreliable.establish(parcel(id, PAYLOAD, Map.of(4, DETECTOR)), DETECTOR);
            assertEquals(AuditPersistenceResult.Status.UNCONFIRMED, result.status());
            assertEquals(AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN,
                    result.failureCode().orElseThrow());
        }
    }

    /** KLEIO-CONTEXT-0001.11. Only a new process can reconcile the previous writer's result. */
    @Test
    @Timeout(60)
    void originalCommitSurvivesWriterExit() throws Exception {
        UUID id = UUID.randomUUID();
        var pool = (PGSimpleDataSource) dataSource;
        Process child = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Djava.io.tmpdir=" + System.getProperty("java.io.tmpdir"), "-cp",
                System.getProperty("surefire.test.class.path", System.getProperty("java.class.path")),
                AuditReconstructionTest.class.getName()).redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try {
            try (var out = new DataOutputStream(child.getOutputStream())) {
                out.writeUTF(pool.getURL());
                out.writeUTF(pool.getUser());
                out.writeUTF(pool.getPassword());
                out.writeUTF(id.toString());
            }
            assertTrue(child.waitFor(35, TimeUnit.SECONDS));
            assertEquals(0, child.exitValue());
        } finally {
            if (child.isAlive()) {
                child.destroyForcibly();
                assertTrue(child.waitFor(5, TimeUnit.SECONDS));
            }
        }
        var reader = store(readerDataSource);
        var original = reader.retrieve(id).orElseThrow();
        var nativeRecord = reader.retrieveNativeAuditEvent(id).orElseThrow();
        var source = parcel(id, PAYLOAD, Map.of());
        var writer = store(dataSource);
        assertThrows(NullPointerException.class, () -> writer.establish(source, null));
        assertEquals(AuditPersistenceResult.FailureCode.CONFLICTING_ASSERTION,
                writer.establish(source, KLEIO_INSTANCE).failureCode().orElseThrow());
        assertEquals(original, writer.establish(source, DETECTOR).persistedParcel().orElseThrow());
        assertEquals(nativeRecord, reader.retrieveNativeAuditEvent(id).orElseThrow());
        var event = new AuditEventMapper().parseEvent(nativeRecord);
        assertEquals(CAPTURED_AT.toString(), event.getOccurredDateTimeType().primitiveValue());
        assertEquals(original.getTimePersisted().orElseThrow().toString(), event.getRecordedElement().primitiveValue());
        assertEquals(source.getOrigin().toCanonicalString(), event.getAgentFirstRep().getWho().getIdentifier().getValue());
        assertEquals(DETECTOR.toCanonicalString(), event.getSource().getObserver().getIdentifier().getValue());
        assertEquals(Map.of(4, DETECTOR, 5, KLEIO_INSTANCE), original.getRouting());
        assertStoredValueIsExactAndUnique(id, PAYLOAD);
    }

    /** KLEIO-CONTEXT-0001.04/.05. Change one coding at a time and leave the stored event untouched. */
    @Test
    @Timeout(60)
    void malformedCaptureAndDetailCannotPassVerification() {
        var context = FhirContext.forR5Cached();
        var validator = context.newValidator().registerValidatorModule(new FhirInstanceValidator(
                new ValidationSupportChain(new DefaultProfileValidationSupport(context),
                        new InMemoryTerminologyServerValidationSupport(context),
                        new CommonCodeSystemsTerminologyService(context))));
        var mapper = new AuditEventMapper();
        var store = store(dataSource);
        for (boolean dual : List.of(false, true)) {
            UUID id = UUID.randomUUID();
            var raw = parcelWithSourceSecurity(id);
            var source = dual ? withSecurity(raw, SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic(),
                    AuditParcel.assuranceCompartmentTopic()))) : raw;
            var committed = store.establish(source, DETECTOR).persistedParcel().orElseThrow();
            var original = store.retrieveNativeAuditEvent(id).orElseThrow();
            var faultyMapper = net.fhirfactory.harmonia.kleio.fhir.MissingDetailType.mapper();
            var reader = new PostgreSqlAuditEventStore(dataSource, KLEIO_INSTANCE, faultyMapper);
            var failure = assertThrows(AuditStoreException.class, () -> reader.retrieveNativeAuditEvent(id));
            assertEquals(AuditStoreException.Code.CORRUPT_RECORD, failure.getCode());
            assertThrows(IllegalArgumentException.class, () -> faultyMapper.verify(original, committed, DETECTOR));
            var event = mapper.parseEvent(original);
            assertEquals(dual ? 2 : 1, event.getMeta().getSecurity().size());
            assertEquals("restricted", event.getEntityFirstRep().getSecurityLabelFirstRep().getCodingFirstRep().getCode());
            assertTrue(validator.validateWithResult(event).isSuccessful());
            for (boolean capture : List.of(false, true)) {
                for (String mutation : List.of("missing", "swapped", "duplicate", "unversioned", "dicom")) {
                    var changed = mapper.parseEvent(original);
                    var concept = capture ? changed.getCode() : changed.getEntityFirstRep().getDetailFirstRep().getType();
                    var coding = concept.getCodingFirstRep();
                    assertEquals("urn:harmonia:calliope:audit-evidence", coding.getSystem());
                    assertEquals("000.001", coding.getVersion());
                    assertEquals(capture ? "Capture" : "CapturedContent", coding.getCode());
                    switch (mutation) {
                        case "missing" -> concept.getCoding().clear();
                        case "swapped" -> coding.setCode(capture ? "CapturedContent" : "Capture");
                        case "duplicate" -> concept.addCoding(coding.copy());
                        case "unversioned" -> coding.setVersion(null);
                        case "dicom" -> concept.setCoding(List.of(new Coding("http://dicom.nema.org/resources/ontology/DCM",
                                "110100", null)));
                        default -> fail();
                    }
                    var damaged = context.newJsonParser().encodeResourceToString(changed);
                    assertThrows(IllegalArgumentException.class, () -> mapper.verify(damaged, committed, DETECTOR));
                }
            }
            assertEquals(original, store.retrieveNativeAuditEvent(id).orElseThrow());
        }
    }
}
