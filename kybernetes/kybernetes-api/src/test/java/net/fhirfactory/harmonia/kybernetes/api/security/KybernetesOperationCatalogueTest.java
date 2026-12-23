/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies Kybernetes registers operation intent without granting policy or using an IU-less bypass. */
class KybernetesOperationCatalogueTest {
    @Test
    @DisplayName("KYBERNETES-AUTH-0001 registers host-owned contexts and emits exact target-change requests")
    void registersContextsAndCreatesBusinessOperationRequest() {
        TestContextRegistry registry = new TestContextRegistry();
        KybernetesOperationCatalogue catalogue = new KybernetesOperationCatalogue(registry);

        var request = catalogue.request(KybernetesOperation.TARGET_ACTIVATE,
                Instant.parse("2026-12-13T08:00:00Z"));
        AuthorisationContext context = registry.find(request.authorisationContextId()).orElseThrow();

        assertEquals(14, registry.contexts.size());
        assertEquals("kybernetes.target.activate", request.authorisationContextId());
        assertEquals(AuthorisationDictionary.CHANGE_FUNCTION, context.expectedFunction());
        assertEquals(context.expectedConcept(), request.items().get(0).targetIUConcept());
        assertNull(request.items().get(0).targetIU());
        assertFalse(context.informationUnitRequired());
    }

    /** Capture actual registrations for exact catalogue comparison. */
    private static final class TestContextRegistry implements AuthorisationContextRegistry {
        private final Map<String, AuthorisationContext> contexts = new HashMap<>();

        /** Keep the first registration to expose collisions. */
        @Override
        public void register(AuthorisationContext context) {
            contexts.putIfAbsent(context.id(), context);
        }

        /** Look up only explicitly registered contexts. */
        @Override
        public Optional<AuthorisationContext> find(String contextId) {
            return Optional.ofNullable(contexts.get(contextId));
        }
    }
}