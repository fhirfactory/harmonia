/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;

/** KLEIO-CONTEXT-0001.13, P. Database and HAPI validation with an isolated versioned owner. */
public final class HistoryWitness {
    private static final byte[] B0 = {0, -1, -128, 65};
    private static final Instant REQUIRED = Instant.parse("2090-01-01T00:00:00Z");

    private static HistoricalEvidence.Binding proof(URI target, UUID unit, long revision,
                                                      Instant required, Instant guaranteed) {
        return new HistoricalEvidence.Binding(target, "synthetic-owner", unit, revision,
                "urn".equals(target.getScheme()) ? null : "7", CAPTURED_AT, "original", "attested",
                required, guaranteed, false);
    }

    /** An invalid historical claim must neither acquire credit nor create a partial row. */
    private static void withheld(PostgreSqlAuditEventStore store, AuditParcel source, AuditOperation operation) {
        var result = store.establishBound(source, DETECTOR, operation);
        assertEquals(AuditPersistenceResult.Status.UNCONFIRMED, result.status());
        assertEquals(0, rowCount("kleio.audit_context", source.getIdentifier()));
        assertEquals(0, rowCount("kleio.audit_value", source.getIdentifier()));
    }

    public static void main(String[] args) throws Exception {
        var context = FhirContext.forR5Cached();
        var validator = context.newValidator().registerValidatorModule(new FhirInstanceValidator(
                new ValidationSupportChain(new DefaultProfileValidationSupport(context),
                        new InMemoryTerminologyServerValidationSupport(context),
                        new CommonCodeSystemsTerminologyService(context))));
        var mapper = new AuditEventMapper();
        try {
            start();
            UUID unit = UUID.randomUUID();
            assertThrows(IllegalArgumentException.class, () ->
                    proof(URI.create("https://history.example.org/Binary/1"), unit, 3, REQUIRED, Instant.MAX));
            for (var location : List.of("https://history.example.org/Binary/1/_history/7",
                    "urn:uuid:5b81afe4-8964-41f5-a8aa-28fc4c2a0011")) {
                var target = URI.create(location);
                assertThrows(IllegalArgumentException.class, () ->
                        proof(target, unit, 3, REQUIRED, REQUIRED.minusSeconds(1)));
                var binding = proof(target, unit, 3, REQUIRED, Instant.MAX);
                var owner = new HistoricalEvidence() {
                    int resolutions;
                    Binding current = binding;
                    Binding actual = binding;
                    byte[] resolved = B0;
                    public Optional<Binding> select(AuditParcel source) { return Optional.ofNullable(current); }
                    public Resolution resolve(Binding expected) { resolutions++; return new Resolution(actual, resolved); }
                };
                var store = new PostgreSqlAuditEventStore(dataSource, KLEIO_INSTANCE, mapper,
                        KleioPersistenceStartupConfiguration.loadDefault(), owner);
                var original = parcel(UUID.randomUUID(), B0, Map.of());
                var info = original.getInformation();
                var id = original.getIdentifier();
                var source = AuditParcel.captured(id, CAPTURED_AT, original.getOrigin(), Map.of(),
                        classification(), parcelSecurity(), AuditParcelContent.of(info.getContainerMetadata(),
                                info.getContentMetadata(), Content.reference(target), info.getAuditChecksum()));
                var operation = new AuditOperation(UUID.randomUUID(), "synthetic", "assignment", unit,
                        3L, null, null, null, null);
                owner.current = null;
                withheld(store, source, operation);
                owner.current = owner.actual = proof(target, unit, 3, CAPTURED_AT.plusSeconds(1), Instant.MAX);
                withheld(store, source, operation);
                owner.current = owner.actual = proof(target, unit, 4, REQUIRED, Instant.MAX);
                withheld(store, source, operation);
                owner.current = binding;
                withheld(store, source, operation);
                owner.actual = binding;
                owner.resolved = new byte[]{1};
                withheld(store, source, operation);
                owner.resolved = B0;
                var capacity = new CentralCapacity(net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(),
                        0, 2, () -> true);
                AuditPersistenceResult result;
                try (var ticket = capacity.enter(CentralCapacity.Work.LIVE, 0)) {
                    int before = owner.resolutions;
                    try (var competitor = capacity.enter(CentralCapacity.Work.RECOVERY, 0)) {
                        assertNotNull(competitor);
                        var full = store.establishChecked(source, DETECTOR, operation, null, ticket, () -> {});
                        assertEquals(AuditPersistenceResult.FailureCode.DISPATCH_FULL, full.failureCode().orElseThrow());
                        assertEquals(before, owner.resolutions);
                        assertEquals(0, rowCount("kleio.audit_context", id));
                    }
                    result = store.establishChecked(source, DETECTOR, operation, null, ticket, ticket::check);
                    assertTrue(owner.resolutions >= before + 2);
                }
                assertTrue(result.confirms(source));
                assertEquals(result, store.establishBound(source, DETECTOR, operation));
                assertEquals(0, rowCount("kleio.audit_value", id));
                var event = mapper.parseEvent(store.retrieveNativeAuditEvent(id).orElseThrow());
                assertEquals("Capture", event.getCode().getCodingFirstRep().getCode());
                assertTrue(event.getEntityFirstRep().getDetail().isEmpty());
                var ref = event.getEntityFirstRep().getWhat();
                assertEquals(location, location.startsWith("urn") ? ref.getIdentifier().getValue() : ref.getReference());
                assertTrue(validator.validateWithResult(event).isSuccessful());
                owner.resolved = new byte[]{1};
                assertThrows(AuditStoreException.class, () -> store.retrieve(id));
                assertFalse(store.establishBound(source, DETECTOR, operation).confirms(source));
                assertEquals(1, rowCount("kleio.audit_context", id));
                assertEquals(0, rowCount("kleio.audit_value", id));
                System.out.println("PASS " + target.getScheme() + " retention, mismatch, version, native R5, loss, no copied Value");
            }
        } finally {
            stop();
        }
    }
}
