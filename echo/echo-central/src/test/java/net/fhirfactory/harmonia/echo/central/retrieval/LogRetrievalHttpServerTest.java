/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Exercises operator identity forwarding, Themis permit states, bounded query errors and PHI-safe JSON disclosure. */
class LogRetrievalHttpServerTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final AtomicReference<PassportAuthority> passportAuthority = new AtomicReference<>();
    private final AtomicReference<LogEventQueryRepository> queryRepository = new AtomicReference<>();
    private final AtomicReference<DecisionOutcome> decision = new AtomicReference<>(DecisionOutcome.PERMIT);
    private final AtomicReference<String> issuedIdentityEvidence = new AtomicReference<>();
    private final AtomicReference<String> issuedRole = new AtomicReference<>();
    private final AtomicBoolean unsafeDisclosure = new AtomicBoolean();
    private LogRetrievalHttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.close();
        }
    }

    @Test
    void forwardsOpaqueIdentityEvidenceAndReturnsOnlyTypedAuthorizedRows() throws Exception {
        LogEvent event = event();
        queryRepository.set(query -> List.of(event));
        start(new PermittedLogEventValidator());

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(200, response.statusCode());
        assertEquals("synthetic-oidc-evidence", issuedIdentityEvidence.get());
        assertEquals("role.themis-operator", issuedRole.get());
        assertTrue(response.body().contains(event.eventId().toString()));
        assertTrue(response.body().contains("\"classification\":\"APPLICATION_EVENT\""));
        assertFalse(response.body().contains("synthetic-oidc-evidence"));
        assertFalse(response.body().contains("message"));
    }

    @Test
    void missingBearerAndMalformedQueryFailBeforePassportIssuance() throws Exception {
        queryRepository.set(query -> List.of());
        start(new PermittedLogEventValidator());

        HttpResponse<String> unauthenticated = request(validUri(), false, "role.themis-operator");
        HttpResponse<String> malformed = request("/api/v1/logevents?origin=bad", true, "role.themis-operator");

        assertEquals(401, unauthenticated.statusCode());
        assertEquals(400, malformed.statusCode());
        assertNull(issuedIdentityEvidence.get());
    }

    @Test
    void centralIssueDenialAndLocalThemisDenialAreNotReportedAsStoreFailures() throws Exception {
        queryRepository.set(query -> List.of(event()));
        start(new PermittedLogEventValidator());
        FakePassportAuthority authority = (FakePassportAuthority) passportAuthority.get();
        authority.denied.set(true);

        HttpResponse<String> centralDenied = request(validUri(), true, "role.themis-operator");
        authority.denied.set(false);
        decision.set(DecisionOutcome.DENY);
        HttpResponse<String> localDenied = request(validUri(), true, "role.themis-operator");

        assertEquals(403, centralDenied.statusCode());
        assertEquals(403, localDenied.statusCode());
    }

    @Test
    void unavailableAuthorityAndStoreRemainDistinctFromExplicitDenial() throws Exception {
        queryRepository.set(query -> {
            throw new LogEventQueryException();
        });
        start(new PermittedLogEventValidator());
        FakePassportAuthority authority = (FakePassportAuthority) passportAuthority.get();
        authority.unavailable.set(true);

        HttpResponse<String> authorityUnavailable = request(validUri(), true, "role.themis-operator");
        authority.unavailable.set(false);
        decision.set(DecisionOutcome.INDETERMINATE);
        HttpResponse<String> localAuthorityUnavailable = request(validUri(), true, "role.themis-operator");
        decision.set(DecisionOutcome.PERMIT);
        HttpResponse<String> storeUnavailable = request(validUri(), true, "role.themis-operator");

        assertEquals(503, authorityUnavailable.statusCode());
        assertEquals(503, localAuthorityUnavailable.statusCode());
        assertEquals(503, storeUnavailable.statusCode());
        assertTrue(authorityUnavailable.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
        assertTrue(localAuthorityUnavailable.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
        assertTrue(storeUnavailable.body().contains("LOG_STORE_UNAVAILABLE"));
    }

    @Test
    void broadAndUnsafeResultsNeverReturnPartialRows() throws Exception {
        queryRepository.set(query -> {
            throw new LogEventQueryTooBroadException();
        });
        start(new PermittedLogEventValidator());
        HttpResponse<String> broad = request(validUri(), true, "role.themis-operator");
        LogEvent unsafeEvent = event();
        queryRepository.set(query -> List.of(unsafeEvent));
        unsafeDisclosure.set(true);
        closeAndRestart(candidate -> unsafeDisclosure.get()
                ? PrivacyValidation.rejected() : PrivacyValidation.safeResult());
        HttpResponse<String> unsafe = request(validUri(), true, "role.themis-operator");

        assertEquals(413, broad.statusCode());
        assertEquals(503, unsafe.statusCode());
        assertFalse(unsafe.body().contains(unsafeEvent.eventId().toString()));
    }

    private void start(LogEventValidator validator) throws Exception {
        passportAuthority.set(new FakePassportAuthority());
        ThemisOperationGate gate = new ThemisOperationGate(themisAuthoriser(), operations(),
                Clock.fixed(NOW, ZoneOffset.UTC));
        server = new LogRetrievalHttpServer(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0),
                passportAuthority.get(), gate, query -> queryRepository.get().query(query), validator,
                Duration.ofMinutes(2));
        server.start();
    }

    private void closeAndRestart(LogEventValidator validator) throws Exception {
        server.close();
        server = null;
        start(validator);
    }

    private HttpResponse<String> request(String path, boolean includeBearer, String role) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:"
                        + server.address().getPort() + path))
                .timeout(Duration.ofSeconds(2)).GET()
                .header("X-Harmonia-Requested-Role", role);
        if (includeBearer) {
            request.header("Authorization", "Bearer synthetic-oidc-evidence");
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String validUri() {
        return "/api/v1/logevents?origin=" + NODE_ID + "&from=2026-12-09T20%3A00%3A00Z"
                + "&to=2026-12-09T20%3A10%3A00Z";
    }

    private static LogEvent event() {
        return new LogEventFactory(NODE_ID, Clock.fixed(NOW, ZoneOffset.UTC)).create(LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private LocalAuthoriser themisAuthoriser() {
        return (passport, request) -> {
            DecisionOutcome outcome = decision.get();
            return groupedDecision(request.requestId(), outcome);
        };
    }

    private static GroupedAuthorisationDecision groupedDecision(UUID requestId, DecisionOutcome outcome) {
        RepositoryRevision revision = new RepositoryRevision(4, "a".repeat(64));
        ReasonCode reason = outcome == DecisionOutcome.PERMIT ? ReasonCode.PERMITTED : ReasonCode.NO_COMPLETE_GRANT;
        AuthorisationDecision item = new AuthorisationDecision(outcome, reason, revision,
                "role.themis-operator", NOW);
        return new GroupedAuthorisationDecision(requestId, outcome, reason, List.of(item), revision,
                "role.themis-operator", NOW);
    }

    private static InfrastructureOperationCatalogue operations() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        AuthorisationDictionaryGenerator generator = new AuthorisationDictionaryGenerator(json,
                new PolicyRepositoryCodec(json), new PolicyValidator());
        return new InfrastructureOperationCatalogue(generator);
    }

    private final class FakePassportAuthority implements PassportAuthority {
        private final AtomicBoolean denied = new AtomicBoolean();
        private final AtomicBoolean unavailable = new AtomicBoolean();

        @Override
        public SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime) {
            issuedIdentityEvidence.set(identityEvidence);
            issuedRole.set(selectedRoleId);
            if (denied.get()) {
                throw new CentralManagementFailureException("OPERATION_NOT_PERMITTED");
            }
            if (unavailable.get()) {
                throw new CentralManagementFailureException("AUTHORITY_UNAVAILABLE");
            }
            Passport claims = new Passport(UUID.randomUUID(), "synthetic-operator", selectedRoleId,
                    NOW.minusSeconds(1), NOW.plusSeconds(lifetime.toSeconds()), 1);
            return new SignedPassport(claims, "test-key", new byte[]{1, 2, 3}, new byte[]{4, 5, 6});
        }

        @Override
        public SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SignedPassport changeSelectedRole(SignedPassport current, String identityEvidence,
                                                 String selectedRoleId, Duration lifetime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void revoke(SignedPassport passport, String identityEvidence, String reasonCode) {
            throw new UnsupportedOperationException();
        }
    }
}