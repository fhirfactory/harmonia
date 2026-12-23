/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies maintained vocabulary and host-context integration cases for governed infrastructure operations. */
class VocabularyPlanTest {
    /** A host-registered infrastructure context establishes IU-less operation facts without caller authority. */
    @Test
    @DisplayName("THEMIS-VOCAB-0002 Scoped infrastructure vocabulary supports registered IU-less requests")
    void registeredInfrastructureContextCanValidateAnIULessRequest() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyValidator policies = new PolicyValidator();
        PolicyRepositoryCodec policyCodec = new PolicyRepositoryCodec(json);
        AuthorisationDictionaryGenerator generator = new AuthorisationDictionaryGenerator(json,
                policyCodec, policies);
        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(generator);
        assertTrue(catalogue.definitions().keySet().containsAll(Set.of("centralReadiness",
                "repositoryPolicyLoad", "repositorySnapshotRead", "passportIssue", "passportRenew",
                "passportRevoke", "passportSelectedRoleChange", "roleEligibilityGrant", "roleEligibilityRevoke",
                "satelliteRegister", "satelliteHeartbeat",
                "satellitePoll", "satelliteSnapshotRetrieve", "echoSyncAdmission", "echoAsyncAdmission",
                "echoAcknowledgement", "echoRetrieval")));
        PolicyRepositoryContent content = generator.loadDefaultPolicyRepository();
        assertTrue(content.roles().keySet().containsAll(Set.of(
                "role.themis-administrator", "role.themis-satellite-agent", "role.themis-operator")));

        Instant at = Instant.parse("2026-12-07T00:00:00Z");
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        catalogue.registerContexts(registry);
        RegisteredRequestContextFactsProvider contexts = new RegisteredRequestContextFactsProvider(registry,
                (registeredId, request) -> {
                    var definition = catalogue.findByContextId(registeredId).orElseThrow();
                    return new RequestContextFacts(FactsStatus.VERIFIED, definition.concept(), definition.function(),
                            at, "central-a", false);
                });
        RequestValidator validator = new RequestValidator(reference -> fail("IU-less context must not query an IU"),
                contexts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(policies, new RoleCompositionResolver(policies), validator,
                new CompleteItemAdjudicator(), Clock.fixed(at, ZoneOffset.UTC));
        RepositoryRevision revision = new RepositoryRevision(1, policyCodec.sha256(content));
        Set<String> infrastructureRoles = Set.of("role.themis-administrator", "role.themis-satellite-agent",
                "role.themis-operator");
        Map<String, Set<String>> authorisedRoles = Map.ofEntries(
                Map.entry("centralReadiness", Set.of("role.themis-operator")),
                Map.entry("passportIssue", Set.of("role.themis-administrator")),
                Map.entry("passportRenew", Set.of("role.themis-administrator")),
                Map.entry("passportRevoke", Set.of("role.themis-administrator")),
                Map.entry("passportSelectedRoleChange", Set.of("role.themis-administrator")),
                Map.entry("roleEligibilityGrant", Set.of("role.themis-administrator")),
                Map.entry("roleEligibilityRevoke", Set.of("role.themis-administrator")),
                Map.entry("repositoryPolicyLoad", Set.of("role.themis-administrator")),
                Map.entry("repositorySnapshotRead", Set.of("role.themis-administrator",
                        "role.themis-satellite-agent")),
                Map.entry("satelliteHeartbeat", Set.of("role.themis-satellite-agent")),
                Map.entry("satellitePoll", Set.of("role.themis-satellite-agent")),
                Map.entry("satelliteRegister", Set.of("role.themis-satellite-agent")),
                Map.entry("satelliteSnapshotRetrieve", Set.of("role.themis-administrator",
                        "role.themis-satellite-agent")),
                Map.entry("echoSyncAdmission", Set.of("role.themis-satellite-agent")),
                Map.entry("echoAsyncAdmission", Set.of("role.themis-satellite-agent")),
                Map.entry("echoAcknowledgement", Set.of("role.themis-satellite-agent")),
                Map.entry("echoRetrieval", Set.of("role.themis-operator")));

        for (Map.Entry<String, Set<String>> operation : authorisedRoles.entrySet()) {
            var request = catalogue.request(operation.getKey(), UUID.randomUUID(), at, "central-a");
            assertTrue(validator.validate(request).valid(), "registered context must validate " + operation.getKey());
            for (String role : infrastructureRoles) {
                DecisionOutcome expected = operation.getValue().contains(role)
                        ? DecisionOutcome.PERMIT : DecisionOutcome.DENY;
                assertEquals(expected, adjudicator.adjudicate(content, revision, role, request).outcome(),
                        "operation must follow its candidate Role composition: " + operation.getKey());
            }
        }
    }
}