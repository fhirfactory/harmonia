/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.Test;

/** Verifies Echo asks Themis for governed IU-less operations and fails closed on every non-permit result. */
class ThemisOperationAuthoriserTest {
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");

    @Test
    void permittedOperationUsesTheGovernedRequestWithoutAnInformationUnit() {
        AtomicReference<AuthorisationRequest> observed = new AtomicReference<>();
        LocalAuthoriser local = (passport, request) -> {
            observed.set(request);
            RepositoryRevision revision = new RepositoryRevision(4, "a".repeat(64));
            AuthorisationDecision item = new AuthorisationDecision(DecisionOutcome.PERMIT, ReasonCode.PERMITTED,
                    revision, "role.themis-satellite-agent", NOW);
            return new GroupedAuthorisationDecision(request.requestId(), DecisionOutcome.PERMIT,
                    ReasonCode.PERMITTED, List.of(item), revision, "role.themis-satellite-agent", NOW);
        };

        authoriser(local).requirePermit("echoSyncAdmission");

        var request = observed.get();
        assertEquals("echo.logging.sync-admission", request.authorisationContextId());
        assertEquals(1, request.items().size());
        assertNull(request.items().getFirst().targetIU());
        assertEquals(List.of(), request.items().getFirst().dataSecurityRequirements());
    }

    @Test
    void deniedIndeterminateAndUnavailableOperationsNeverProceed() {
        LocalAuthoriser denied = (passport, request) -> new GroupedAuthorisationDecision(request.requestId(),
                DecisionOutcome.DENY, ReasonCode.NO_COMPLETE_GRANT, List.of(), null, null, NOW);
        LocalAuthoriser unavailable = (passport, request) -> {
            throw new IllegalStateException("synthetic policy adapter failure");
        };

        assertThrows(EchoOperationDeniedException.class,
                () -> authoriser(denied).requirePermit("echoRetrieval"));
        assertThrows(EchoOperationDeniedException.class,
                () -> authoriser(unavailable).requirePermit("echoRetrieval"));
        assertThrows(EchoOperationDeniedException.class,
                () -> authoriser(denied).requirePermit("unlistedOperation"));
    }

    private static ThemisOperationAuthoriser authoriser(LocalAuthoriser local) {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyValidator validator = new PolicyValidator();
        AuthorisationDictionaryGenerator generator = new AuthorisationDictionaryGenerator(json,
                new PolicyRepositoryCodec(json), validator);
        return new ThemisOperationAuthoriser(local, passport(), new InfrastructureOperationCatalogue(generator),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static SignedPassport passport() {
        Passport claims = new Passport(UUID.randomUUID(), "synthetic-service", "role.themis-satellite-agent",
                NOW.minusSeconds(1), NOW.plusSeconds(60), 1);
        return new SignedPassport(claims, "test-key", new byte[]{1, 2, 3}, new byte[]{4, 5, 6});
    }
}