/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import org.junit.jupiter.api.Test;
/** Proves registered context selectors are version-aware and cannot be broadened by request fields. */
class RegisteredRequestContextFactsProviderTest {
    private static final String CONTEXT_ID = "clinical.patient.read";
    private static final Topic CONCEPT = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
    private static final Topic FUNCTION = Topic.fromCanonicalName("Function=READ");

    @Test
    void providerRequiresAnExactRegisteredConceptAndFunction() {
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(CONTEXT_ID, CONCEPT, FUNCTION));
        RegisteredRequestContextFactsProvider provider = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                        CONCEPT, FUNCTION, request.associatedInstant(), request.associatedLocation()));

        RequestContextFacts verified = provider.resolve(CONTEXT_ID, request(CONCEPT, FUNCTION));
        RequestContextFacts wrongFunction = provider.resolve(CONTEXT_ID,
                request(CONCEPT, Topic.fromCanonicalName("Function=WRITE")));
        RequestContextFacts unknown = provider.resolve("unknown.context", request(CONCEPT, FUNCTION));

        assertEquals(FactsStatus.VERIFIED, verified.status());
        assertEquals(FactsStatus.INVALID, wrongFunction.status());
        assertTrue(unknown == null);
    }

    @Test
    void registrationCannotSilentlyReplaceAContextWithAnotherTopicVersion() {
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext(CONTEXT_ID, CONCEPT, FUNCTION));
        Topic newerConcept = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:2=Patient");

        assertThrows(IllegalStateException.class,
                () -> registry.register(new AuthorisationContext(CONTEXT_ID, newerConcept, FUNCTION)));
    }

    private static AuthorisationRequestItem request(Topic concept, Topic function) {
        return new AuthorisationRequestItem(concept, java.util.List.of(),
                new InformationUnitReference(concept,
                        UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e"), 4),
                function, Instant.parse("2026-01-01T00:00:00Z"), "registered-location");
    }
}