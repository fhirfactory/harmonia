/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.ScopedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.authorisation.ScopedLocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Exercises operator identity forwarding, Passport binding and Role-scoped filter enforcement. */
class LogRetrievalHttpServerTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final AtomicReference<PassportAuthority> passportAuthority = new AtomicReference<>();
    private final AtomicReference<DecisionOutcome> decision = new AtomicReference<>(DecisionOutcome.PERMIT);
    private final AtomicReference<String> issuedIdentityEvidence = new AtomicReference<>();
    private final AtomicReference<String> issuedRole = new AtomicReference<>();
    private final AtomicReference<String> roleReturnedByAuthority = new AtomicReference<>();
    private final AtomicBoolean expiredPassport = new AtomicBoolean();
    private final AtomicBoolean scopeUnavailable = new AtomicBoolean();
    private final AtomicBoolean roleHasNoScope = new AtomicBoolean();
    private final AtomicInteger themisEvaluations = new AtomicInteger();
    private final AtomicInteger queryExecutions = new AtomicInteger();
    private final AtomicReference<RuntimeException> queryFailure = new AtomicReference<>();
    private LogRetrievalHttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.close();
        }
    }

    @Test
    void forwardsOpaqueIdentityAndRoleAndRetrievesOnlyAuthorizedEvents() throws Exception {
        start();

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"eventId\""));
        assertEquals("synthetic-oidc-evidence", issuedIdentityEvidence.get());
        assertEquals("role.themis-operator", issuedRole.get());
        assertFalse(response.body().contains("synthetic-oidc-evidence"));
        assertEquals(1, themisEvaluations.get());
    }

    @Test
    void missingBearerAndMalformedQueryFailBeforePassportIssuance() throws Exception {
        start();

        HttpResponse<String> unauthenticated = request(validUri(), false, "role.themis-operator");
        HttpResponse<String> malformed = request("/api/v1/logevents?origin=bad", true, "role.themis-operator");
        HttpResponse<String> unknownParameter = request(validUri() + "&identity=forged", true,
                "role.themis-operator");
        HttpResponse<String> forwarded = requestWithHeader(validUri(), "X-Forwarded-User", "forged-operator");

        assertEquals(401, unauthenticated.statusCode());
        assertEquals(400, malformed.statusCode());
        assertEquals(400, unknownParameter.statusCode());
        assertEquals(400, forwarded.statusCode());
        assertNull(issuedIdentityEvidence.get());
    }


    @Test
    void passportRoleMustMatchTheRequestedOperatorRole() throws Exception {
        roleReturnedByAuthority.set("role.different-operator");
        start();

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(403, response.statusCode());
        assertEquals(0, themisEvaluations.get());
    }

    @Test
    void expiredPassportIsRejectedBeforeLocalAuthorisation() throws Exception {
        expiredPassport.set(true);
        start();

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("OPERATOR_PASSPORT_EXPIRED"));
        assertEquals(0, themisEvaluations.get());
    }

    @Test
    void disclosureValidatorRejectsImplausibleEventTime() {
        Instant future = NOW.plus(Duration.ofDays(2));
        LogEvent event = new LogEventFactory(NODE_ID, Clock.fixed(future, ZoneOffset.UTC)).create(LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertFalse(new PermittedLogEventValidator(Clock.fixed(NOW, ZoneOffset.UTC)).validate(event).safe());
    }

    @Test
    void centralIssueDenialAndLocalThemisDenialAreNotReportedAsStoreFailures() throws Exception {
        start();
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
    void unavailableAuthorityAndMissingScopeRemainDistinctFromExplicitDenial() throws Exception {
        start();
        FakePassportAuthority authority = (FakePassportAuthority) passportAuthority.get();
        authority.unavailable.set(true);

        HttpResponse<String> authorityUnavailable = request(validUri(), true, "role.themis-operator");
        authority.unavailable.set(false);
        decision.set(DecisionOutcome.INDETERMINATE);
        HttpResponse<String> localAuthorityUnavailable = request(validUri(), true, "role.themis-operator");
        decision.set(DecisionOutcome.PERMIT);
        scopeUnavailable.set(true);
        HttpResponse<String> scopeUnavailableResponse = request(validUri(), true, "role.themis-operator");

        assertEquals(503, authorityUnavailable.statusCode());
        assertEquals(503, localAuthorityUnavailable.statusCode());
        assertEquals(503, scopeUnavailableResponse.statusCode());
        assertTrue(authorityUnavailable.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
        assertTrue(localAuthorityUnavailable.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
        assertTrue(scopeUnavailableResponse.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
    }

    @Test
    void outOfScopeOriginReturnsEmptyWithoutQueryingTheStore() throws Exception {
        start();

        String outOfScope = "/api/v1/logevents?origin=123e4567-e89b-42d3-a456-426614174099"
                + "&from=2026-12-09T20%3A00%3A00Z&to=2026-12-09T20%3A10%3A00Z";
        HttpResponse<String> response = request(outOfScope, true, "role.themis-operator");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"events\":[]"));
        assertEquals(0, queryExecutions.get());
        assertEquals(1, themisEvaluations.get());
    }

    @Test
    void emptyOptionalOriginFilterIsEquivalentToOmittingOrigin() throws Exception {
        start();

        HttpResponse<String> response = request("/api/v1/logevents?origin=", true, "role.themis-operator");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"events\":["));
        assertEquals(1, themisEvaluations.get());
        assertEquals(1, queryExecutions.get());
    }

    @Test
    void authorizedOverwideQueryUsesTheDedicatedBreadthResponse() throws Exception {
        queryFailure.set(new LogEventQueryTooBroadException());
        start();

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(422, response.statusCode());
        assertEquals("{\"error\":\"QUERY_TOO_BROAD\"}", response.body());
        assertEquals(1, themisEvaluations.get());
        assertEquals(1, queryExecutions.get());
    }

    @Test
    void internalArgumentAndStateFailuresAreNotReportedAsClientErrorsOrEchoed() throws Exception {
        queryFailure.set(new IllegalArgumentException("SYNTHETIC_INTERNAL_MARKER"));
        start();

        HttpResponse<String> argumentFailure = request(validUri(), true, "role.themis-operator");
        queryFailure.set(new IllegalStateException("SYNTHETIC_INTERNAL_MARKER"));
        HttpResponse<String> stateFailure = request(validUri(), true, "role.themis-operator");

        String safeResponse = "{\"error\":\"RETRIEVAL_INTERNAL_FAILURE\"}";
        assertEquals(500, argumentFailure.statusCode());
        assertEquals(safeResponse, argumentFailure.body());
        assertEquals(500, stateFailure.statusCode());
        assertEquals(safeResponse, stateFailure.body());
        assertFalse(argumentFailure.body().contains("SYNTHETIC_INTERNAL_MARKER"));
        assertFalse(stateFailure.body().contains("SYNTHETIC_INTERNAL_MARKER"));
    }

    @Test
    void authorizedRoleWithoutScopeIsDeniedBeforeStoreQuery() throws Exception {
        roleHasNoScope.set(true);
        start();

        HttpResponse<String> response = request(validUri(), true, "role.themis-operator");

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("OPERATOR_NOT_AUTHORISED"));
        assertEquals(0, queryExecutions.get());
    }

    private void start() throws Exception {
        passportAuthority.set(new FakePassportAuthority());
        ThemisOperationGate gate = new ThemisOperationGate(themisAuthoriser(), operations(),
                Clock.fixed(NOW, ZoneOffset.UTC));
        server = new LogRetrievalHttpServer(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0),
                passportAuthority.get(), gate, Duration.ofMinutes(2), (query, scope) -> {
                    queryExecutions.incrementAndGet();
                    RuntimeException failure = queryFailure.get();
                    if (failure != null) {
                        throw failure;
                    }
                    return List.of(new RetrievedLogEvent(
                            new LogEventFactory(NODE_ID, Clock.fixed(NOW, ZoneOffset.UTC)).create(
                                    LogSeverity.INFO, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                                    LogClassification.APPLICATION_EVENT), SourceProvenanceStatus.VERIFIED));
                }, Clock.fixed(NOW, ZoneOffset.UTC));
        server.start();
    }

    private HttpResponse<String> request(String path, boolean includeBearer, String role) throws Exception {
        HttpRequest.Builder request = requestBuilder(path, includeBearer, role);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> requestWithHeader(String path, String header, String value) throws Exception {
        HttpRequest request = requestBuilder(path, true, "role.themis-operator").header(header, value).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder requestBuilder(String path, boolean includeBearer, String role) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:"
                        + server.address().getPort() + path))
                .timeout(Duration.ofSeconds(2)).GET()
                .header("X-Harmonia-Requested-Role", role);
        if (includeBearer) {
            request.header("Authorization", "Bearer synthetic-oidc-evidence");
        }
        return request;
    }

    private static String validUri() {
        return "/api/v1/logevents?origin=" + NODE_ID + "&from=2026-12-09T20%3A00%3A00Z"
                + "&to=2026-12-09T20%3A10%3A00Z";
    }


    private LocalAuthoriser themisAuthoriser() {
        return new ScopedLocalAuthoriser() {
            @Override
            public GroupedAuthorisationDecision authorise(SignedPassport passport,
                                                          net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest request) {
                themisEvaluations.incrementAndGet();
                return groupedDecision(request.requestId(), decision.get());
            }

            @Override
            public ScopedAuthorisationDecision authoriseWithRetrievalScope(SignedPassport passport,
                    net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest request) {
                themisEvaluations.incrementAndGet();
                var grouped = groupedDecision(request.requestId(), decision.get());
                if (roleHasNoScope.get()) {
                    grouped = groupedDecision(request.requestId(), DecisionOutcome.DENY,
                            ReasonCode.NO_ROLE_RETRIEVAL_SCOPE);
                }
                RoleRetrievalScope scope = new RoleRetrievalScope(java.util.Set.of(NODE_ID), NOW.minus(Duration.ofHours(1)),
                        NOW.plus(Duration.ofHours(1)));
                return new ScopedAuthorisationDecision(grouped,
                        grouped.permits() && !scopeUnavailable.get() ? Optional.of(scope) : Optional.empty());
            }
        };
    }

    private static GroupedAuthorisationDecision groupedDecision(UUID requestId, DecisionOutcome outcome) {
        ReasonCode reason = outcome == DecisionOutcome.PERMIT ? ReasonCode.PERMITTED : ReasonCode.NO_COMPLETE_GRANT;
        return groupedDecision(requestId, outcome, reason);
    }

    private static GroupedAuthorisationDecision groupedDecision(UUID requestId, DecisionOutcome outcome,
                                                                 ReasonCode reason) {
        RepositoryRevision revision = new RepositoryRevision(4, "a".repeat(64));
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
            String issuedRoleId = roleReturnedByAuthority.get();
            Instant issuedAt = expiredPassport.get() ? NOW.minusSeconds(2) : NOW.minusSeconds(1);
            Instant expiresAt = expiredPassport.get() ? NOW.minusSeconds(1) : NOW.plusSeconds(lifetime.toSeconds());
            Passport claims = new Passport(UUID.randomUUID(), "synthetic-operator",
                    issuedRoleId == null ? selectedRoleId : issuedRoleId,
                    issuedAt, expiresAt, 1);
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