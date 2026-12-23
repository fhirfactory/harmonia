/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fail-closed unit checks for the DR-7 host composition pieces that Kybernetes itself contributes. */
class HostThemisCompositionTest {
    private static final Instant NOW = Instant.parse("2026-12-14T00:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final KybernetesOperationCatalogue CATALOGUE =
            new KybernetesOperationCatalogue(new InMemoryAuthorisationContextRegistry());

    @Test
    @DisplayName("Host request facts verify only fresh requests at the Kybernetes host location")
    void hostFactsVerifyFreshHostRequestsOnly() {
        KybernetesHostRequestFacts facts = new KybernetesHostRequestFacts(CLOCK, Duration.ofSeconds(30));
        AuthorisationRequestItem fresh = CATALOGUE.request(KybernetesOperation.AGENT_HEARTBEAT, NOW).items().getFirst();
        assertEquals(FactsStatus.VERIFIED, facts.resolve("kybernetes.agent.heartbeat", fresh).status());

        AuthorisationRequestItem stale = CATALOGUE.request(KybernetesOperation.AGENT_HEARTBEAT,
                NOW.minusSeconds(31)).items().getFirst();
        assertEquals(FactsStatus.INVALID, facts.resolve("kybernetes.agent.heartbeat", stale).status(),
                "a replayed or long-delayed request object is not trusted");
        AuthorisationRequestItem future = CATALOGUE.request(KybernetesOperation.AGENT_HEARTBEAT,
                NOW.plusSeconds(31)).items().getFirst();
        assertEquals(FactsStatus.INVALID, facts.resolve("kybernetes.agent.heartbeat", future).status());

        AuthorisationRequestItem elsewhere = new AuthorisationRequestItem(fresh.targetIUConcept(), List.of(), null,
                fresh.requestedFunction(), NOW, "Caller.Asserted.Location");
        assertEquals(FactsStatus.INVALID, facts.resolve("kybernetes.agent.heartbeat", elsewhere).status(),
                "a caller-asserted location is never accepted");
        assertEquals(FactsStatus.INVALID, facts.resolve(null, fresh).status());
        assertEquals(FactsStatus.INVALID, facts.resolve("kybernetes.agent.heartbeat", null).status());
        assertThrows(IllegalArgumentException.class, () -> new KybernetesHostRequestFacts(CLOCK, Duration.ZERO));
    }

    @Test
    @DisplayName("Each separately grantable privilege class has its own information concept")
    void privilegeClassesUseDistinctConcepts() {
        Topic agent = CATALOGUE.concept(KybernetesOperation.AGENT_HEARTBEAT);
        Topic control = CATALOGUE.concept(KybernetesOperation.GLOBAL_HOLD);
        Topic target = CATALOGUE.concept(KybernetesOperation.TARGET_ACTIVATE);
        Topic state = CATALOGUE.concept(KybernetesOperation.METRICS_READ);
        assertEquals(4, Set.of(agent.getCanonicalNameWithVersion(), control.getCanonicalNameWithVersion(),
                target.getCanonicalNameWithVersion(), state.getCanonicalNameWithVersion()).size());
        for (KybernetesOperation operation : Set.of(KybernetesOperation.AGENT_REGISTER,
                KybernetesOperation.AGENT_DEREGISTER, KybernetesOperation.AGENT_OBSERVATION,
                KybernetesOperation.AGENT_STATE_READ)) {
            assertEquals(agent.getCanonicalNameWithVersion(), CATALOGUE.concept(operation)
                    .getCanonicalNameWithVersion());
        }
        assertEquals(control.getCanonicalNameWithVersion(),
                CATALOGUE.concept(KybernetesOperation.GLOBAL_RECOVERY).getCanonicalNameWithVersion());
    }

    @Test
    @DisplayName("Provisioned identity binding denies unknown identities, instances and absent input")
    void identityBindingIsExactAndDenyByDefault() {
        SoftwareComponentInstanceReference bound = instance("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a01");
        SoftwareComponentInstanceReference other = instance("5d7a1a0e-4c55-4a51-9c7e-6c1f0f7b9a02");
        ProvisionedAgentIdentityBinding binding = new ProvisionedAgentIdentityBinding(
                Map.of("issuer|agent-1", Set.of(bound)));
        assertTrue(binding.test(passport("issuer|agent-1"), bound));
        assertFalse(binding.test(passport("issuer|agent-1"), other));
        assertFalse(binding.test(passport("issuer|agent-2"), bound));
        assertFalse(binding.test(null, bound));
        assertFalse(binding.test(passport("issuer|agent-1"), null));
        assertThrows(IllegalArgumentException.class,
                () -> new ProvisionedAgentIdentityBinding(Map.of("issuer|agent-1", Set.of())));
    }

    @Test
    @DisplayName("Satellite settings reject unsafe configuration and never render the credential")
    void settingsValidateAndRedact() {
        HostSatelliteSettings settings = new HostSatelliteSettings("kyb-host-1", "secret-token-value",
                Set.of("central-a"), Duration.ofSeconds(10), Duration.ofSeconds(10), Duration.ofSeconds(5),
                Duration.ofMillis(500), Duration.ofSeconds(30));
        assertFalse(settings.toString().contains("secret-token-value"));
        assertThrows(IllegalArgumentException.class, () -> new HostSatelliteSettings("kyb-host-1", " ",
                Set.of("central-a"), Duration.ofSeconds(10), Duration.ofSeconds(10), Duration.ofSeconds(5),
                Duration.ofMillis(500), Duration.ofSeconds(30)));
        assertThrows(IllegalArgumentException.class, () -> new HostSatelliteSettings("kyb-host-1", "token",
                Set.of(), Duration.ofSeconds(10), Duration.ofSeconds(10), Duration.ofSeconds(5),
                Duration.ofMillis(500), Duration.ofSeconds(30)));
        assertThrows(IllegalArgumentException.class, () -> new HostSatelliteSettings("kyb-host-1", "token",
                Set.of("central-a"), Duration.ZERO, Duration.ofSeconds(10), Duration.ofSeconds(5),
                Duration.ofMillis(500), Duration.ofSeconds(30)));
    }

    private static SoftwareComponentInstanceReference instance(String id) {
        return new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=ergon"), UUID.fromString(id));
    }

    /** Verify the host synchronously binds one real invocation and clears the binding on failure. */
    @Test void onlyTheActiveReportingItemAcquiresVerifiedInvocationFacts() {
        var operation = KybernetesOperation.THEMIS_INTEGRITY_REPORT;
        var facts = new KybernetesHostRequestFacts(CLOCK, Duration.ofSeconds(1));
        var other = CATALOGUE.request(operation, NOW);
        var seen = new java.util.concurrent.atomic.AtomicReference<AuthorisationRequestItem>();
        var pep = new net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer((pass, request) -> {
            var item = request.items().get(0);
            seen.set(item);
            var context = request.authorisationContextId();
            assertEquals(context, facts.resolve(context, item).invocationContext());
            assertEquals(FactsStatus.INVALID, facts.resolve(context, other.items().get(0)).status());
            throw new IllegalStateException("unavailable");
        }, CATALOGUE, CLOCK);
        assertFalse(pep.permits(passport("issuer|themis"), operation));
        org.junit.jupiter.api.Assertions.assertNotNull(seen.get());
        assertEquals(FactsStatus.INVALID, facts.resolve(other.authorisationContextId(), seen.get()).status());
    }

    private static SignedPassport passport(String identityId) {
        Passport claims = new Passport(UUID.randomUUID(), identityId, "role.kybernetes-agent", NOW,
                NOW.plusSeconds(600), 1);
        return new SignedPassport(claims, "key", new byte[] {1}, new byte[] {1});
    }
}
