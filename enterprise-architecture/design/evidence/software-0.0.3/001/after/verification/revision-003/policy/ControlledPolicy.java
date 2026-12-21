/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.adjudication;

import static net.fhirfactory.harmonia.themis.core.adjudication.ThemisPolicyCoreTest.*;
import static org.junit.jupiter.api.Assertions.*;

import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.Test;

/** Isolates interaction scope by holding every other trusted selector constant across the two FORWARDs. */
public final class ControlledPolicy {
    private final CanonicalJsonCodec json = new CanonicalJsonCodec();
    private final PolicyRepositoryCodec codec = new PolicyRepositoryCodec(json);
    private final PolicyValidator validator = new PolicyValidator();
    private final InfrastructureOperationCatalogue operations = new InfrastructureOperationCatalogue(
            new AuthorisationDictionaryGenerator(json, codec, validator));

    /** Exercise one independently assigned grant against the actual enforcing method. */
    public void check(String granted, String invocation) {
        var context = operations.definitions().get(granted).contextId();
        if (!permits(invocation, invocation, List.of(context))) {
            throw new SecurityException("No matching grant");
        }
    }

    /** Build a valid policy with universal envelopes to exercise only the new restriction. */
    private boolean permits(String claimed, String actual, List<String> contexts) {
        var base = validItem("grant", List.of(concern(List.of(TopicMask.all()))), TopicMask.all());
        var grant = new AuthorisationProfileItem(base.id(), base.name(), base.securityConcerns(),
                base.grantedPrivileges(), base.strategy(), contexts);
        var policy = content(grant, Map.of("profile", new AuthorisationProfile("profile", "Profile",
                List.of("grant"), List.of())), new Role("role", "Role", List.of(), List.of("profile")));
        var encoded = codec.encode(policy);
        var decoded = codec.decode(encoded);
        assertEquals(contexts, decoded.profileItems().get("grant").interactionContexts());
        assertArrayEquals(encoded, codec.encode(decoded));
        var registry = new InMemoryAuthorisationContextRegistry();
        operations.registerContexts(registry);
        var invocation = operations.definitions().get(actual);
        Instant instant = Instant.parse("2026-12-20T01:00:00Z");
        var facts = new RegisteredRequestContextFactsProvider(registry, (ignored, item) ->
                new RequestContextFacts(FactsStatus.VERIFIED, invocation.concept(), invocation.function(),
                        instant, "host", false, invocation.contextId()));
        var adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                new RequestValidator(reference -> null, facts), new CompleteItemAdjudicator(),
                Clock.fixed(instant, ZoneOffset.UTC));
        var request = operations.request(claimed, UUID.randomUUID(), instant, "host");
        return adjudicator.adjudicate(decoded, new RepositoryRevision(1, codec.sha256(decoded)), "role", request).permits();
    }
}
