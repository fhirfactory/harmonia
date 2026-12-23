/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static net.fhirfactory.harmonia.echo.central.retrieval.LogRetrievalThemisPostgreSQLLiveSupport.*;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.themis.api.authorisation.ScopedLocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Live Echo Retrieval proof with an active signed Themis Satellite authority and PostgreSQL reader. */
class LogRetrievalThemisPostgreSQLLiveIT {
    private static final String NODE_ID = "123e4567-e89b-42d3-a456-426614174099";
    private static final String SECOND_NODE_ID = "123e4567-e89b-42d3-a456-426614174100";

    @Test
    @Timeout(value = 300, unit = java.util.concurrent.TimeUnit.SECONDS)
    void retrievesOnlyRowsWithinTheActiveThemisRoleScope() throws Exception {
        Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        MutableClock clock = new MutableClock(now);
        UUID nodeId = UUID.fromString(NODE_ID);
        UUID secondNodeId = UUID.fromString(SECOND_NODE_ID);
        Instant scopeStart = now.minus(Duration.ofHours(1));
        Instant scopeEnd = now.plusSeconds(1);
        SeededLogEvent primaryEvent = new SeededLogEvent(UUID.randomUUID(), nodeId,
                now.minus(Duration.ofMinutes(20)), LogClassification.APPLICATION_EVENT.name());
        SeededLogEvent secondEvent = new SeededLogEvent(UUID.randomUUID(), secondNodeId,
                now.minus(Duration.ofMinutes(40)), LogClassification.APPLICATION_EVENT.name());
        SeededLogEvent startEvent = new SeededLogEvent(UUID.randomUUID(), nodeId,
                scopeStart, LogClassification.APPLICATION_EVENT.name());
        SeededLogEvent endEvent = new SeededLogEvent(UUID.randomUUID(), nodeId,
                scopeEnd, LogClassification.APPLICATION_EVENT.name());
        try (KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
             PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("echo")
                .withUsername("echo_admin")
                .withPassword(DB_PASSWORD)) {
            database.start();
            DataSource administrative = dataSource(database.getJdbcUrl(), "echo_admin", DB_PASSWORD);
            createLoggingSchema(database, administrative, List.of(primaryEvent, secondEvent, startEvent, endEvent));
            AtomicBoolean readerUnavailable = new AtomicBoolean();
            AtomicBoolean forceDisclosureFailure = new AtomicBoolean();
            AtomicInteger readerConnections = new AtomicInteger();
            DataSource reader = guardedReader(dataSource(database.getJdbcUrl(), "echo_log_reader",
                    "echo-read-only-password"), readerUnavailable, readerConnections);

            AuthorisationMaterial authority = authorisationMaterial(administrative, keycloak, clock,
                    Set.of(nodeId, secondNodeId));
            SignedPassport operatorPassport = authority.passportService().issue(
                    keycloak.userEvidence, ROLE_ID, Duration.ofMinutes(5));
            ScopedLocalAuthoriser localAuthoriser = authority.localAuthoriser();
            InfrastructureOperationCatalogue operations = authority.operations();
            var retrievalRequest = operations.request(AuthorisationDictionary.ECHO_RETRIEVAL_OPERATION,
                    UUID.randomUUID(), now, "Harmonia.Echo");
            var localDecision = localAuthoriser.authoriseWithRetrievalScope(operatorPassport, retrievalRequest);
            assertEquals(DecisionOutcome.PERMIT, localDecision.decision().outcome(),
                    "reason=" + localDecision.decision().reason() + ", revision="
                            + localDecision.decision().repositoryRevision() + ", state="
                            + authority.authorityState().state());
            assertTrue(localDecision.retrievalScope().isPresent());
            ThemisOperationGate gate = new ThemisOperationGate(localAuthoriser, operations, clock);
            PermittedLogEventValidator permittedValidator = new PermittedLogEventValidator(clock);
            LogEventQueryService queryService = new LogEventQueryService(reader, 100, Duration.ofDays(7),
                    new LogEventCandidateDisclosureValidator(clock), event -> forceDisclosureFailure.get()
                            ? PrivacyValidation.rejected() : permittedValidator.validate(event),
                    TestSatelliteAttestations.verifier(nodeId, secondNodeId));
            RetainedPassportAuthority apiPassportAuthority = new RetainedPassportAuthority(authority.passportService());
            try (LogRetrievalHttpServer server = new LogRetrievalHttpServer(
                    new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), apiPassportAuthority,
                    gate, Duration.ofMinutes(5), queryService, clock)) {
                server.start();
                String base = "http://127.0.0.1:" + server.address().getPort() + "/api/v1/logevents";
                HttpResponse<String> permitted = request(base, "", ROLE_ID, keycloak.userEvidence);
                assertEquals(200, permitted.statusCode(), permitted.body());
                assertTrue(permitted.body().contains(primaryEvent.eventId().toString()));
                assertTrue(permitted.body().contains(secondEvent.eventId().toString()));
                assertTrue(permitted.body().contains(startEvent.eventId().toString()));
                assertFalse(permitted.body().contains(endEvent.eventId().toString()),
                        "the Role scope end is exclusive");
                assertTrue(permitted.body().contains("\"sourceProvenance\":\"VERIFIED\""));
                assertFalse(permitted.body().contains("correlationId"));

                HttpResponse<String> anotherIdentity = request(base, "", ROLE_ID, keycloak.administratorEvidence);
                assertEquals(200, anotherIdentity.statusCode(), anotherIdentity.body());
                assertEquals(permitted.body(), anotherIdentity.body(), "identities with one Role share its scope");

                HttpResponse<String> originOnly = request(base, "?origin=" + nodeId, ROLE_ID, keycloak.userEvidence);
                assertEquals(200, originOnly.statusCode(), originOnly.body());
                assertTrue(originOnly.body().contains(primaryEvent.eventId().toString()));
                assertFalse(originOnly.body().contains(secondEvent.eventId().toString()));

                HttpResponse<String> timeOnly = request(base,
                        "?from=" + now.minus(Duration.ofMinutes(45)) + "&to="
                                + now.minus(Duration.ofMinutes(35)), ROLE_ID, keycloak.userEvidence);
                assertEquals(200, timeOnly.statusCode(), timeOnly.body());
                assertTrue(timeOnly.body().contains(secondEvent.eventId().toString()));
                assertFalse(timeOnly.body().contains(primaryEvent.eventId().toString()));

                HttpResponse<String> combined = request(base, "?origin=" + nodeId + "&from="
                        + now.minus(Duration.ofMinutes(25)) + "&to=" + now.minus(Duration.ofMinutes(15)),
                        ROLE_ID, keycloak.userEvidence);
                assertEquals(200, combined.statusCode(), combined.body());
                assertTrue(combined.body().contains(primaryEvent.eventId().toString()));
                assertFalse(combined.body().contains(secondEvent.eventId().toString()));

                HttpResponse<String> partialOverlap = request(base, "?from=" + scopeStart.minus(Duration.ofMinutes(30))
                        + "&to=" + scopeEnd.plus(Duration.ofMinutes(30)), ROLE_ID, keycloak.userEvidence);
                assertEquals(200, partialOverlap.statusCode(), partialOverlap.body());
                assertTrue(partialOverlap.body().contains(startEvent.eventId().toString()));
                assertFalse(partialOverlap.body().contains(endEvent.eventId().toString()));

                UUID foreignNode = UUID.fromString("223e4567-e89b-42d3-a456-426614174099");
                int readsBeforeEmpty = readerConnections.get();
                HttpResponse<String> outsideOrigin = request(base, "?origin=" + foreignNode,
                        ROLE_ID, keycloak.userEvidence);
                assertEquals(200, outsideOrigin.statusCode(), outsideOrigin.body());
                assertEquals("{\"events\":[]}", outsideOrigin.body());
                assertEquals(readsBeforeEmpty, readerConnections.get(), "disjoint origin avoids a store read");

                HttpResponse<String> outsideTime = request(base,
                        "?from=" + now.plus(Duration.ofDays(2)) + "&to=" + now.plus(Duration.ofDays(3)),
                        ROLE_ID, keycloak.userEvidence);
                assertEquals(200, outsideTime.statusCode(), outsideTime.body());
                assertEquals("{\"events\":[]}", outsideTime.body());
                assertEquals(readsBeforeEmpty, readerConnections.get(), "disjoint time avoids a store read");

                int readsBeforeDenied = readerConnections.get();
                HttpResponse<String> deniedRole = request(base, "", ROLE_ID, keycloak.bootstrapEvidence);
                assertEquals(403, deniedRole.statusCode(), deniedRole.body());
                assertEquals(readsBeforeDenied, readerConnections.get(), "unassigned identity cannot query rows");

                HttpResponse<String> missingScope = request(base, "", UNSCOPED_ROLE_ID,
                        keycloak.bootstrapEvidence);
                assertEquals(403, missingScope.statusCode(), missingScope.body());
                assertEquals(readsBeforeDenied, readerConnections.get(), "a profile grant cannot supply Role scope");

                SeededLogEvent contaminated = new SeededLogEvent(UUID.randomUUID(), nodeId,
                        now.minus(Duration.ofMinutes(10)), "SYNTHETIC_MRN_MARKER");
                insertEvent(administrative, contaminated);
                HttpResponse<String> contaminatedResponse = request(base,
                        "?from=" + contaminated.occurredAt().minusSeconds(1) + "&to="
                                + contaminated.occurredAt().plusSeconds(1), ROLE_ID, keycloak.userEvidence);
                assertEquals(500, contaminatedResponse.statusCode());
                assertTrue(contaminatedResponse.body().contains("SAFE_RESPONSE_VALIDATION_FAILED"));
                assertFalse(contaminatedResponse.body().contains("SYNTHETIC_MRN_MARKER"));
                deleteEvent(administrative, contaminated.eventId());

                forceDisclosureFailure.set(true);
                HttpResponse<String> forcedDisclosureFailure = request(base,
                        "?from=" + primaryEvent.occurredAt().minusSeconds(1) + "&to="
                                + primaryEvent.occurredAt().plusSeconds(1), ROLE_ID, keycloak.userEvidence);
                assertEquals(500, forcedDisclosureFailure.statusCode());
                assertTrue(forcedDisclosureFailure.body().contains("SAFE_RESPONSE_VALIDATION_FAILED"));
                assertFalse(forcedDisclosureFailure.body().contains(primaryEvent.eventId().toString()));
                forceDisclosureFailure.set(false);

                clock.advance(Duration.ofMinutes(2));
                int readsBeforeStaleAuthority = readerConnections.get();
                HttpResponse<String> staleAuthority = request(base, "?origin=" + nodeId, ROLE_ID,
                        keycloak.authenticate("themis-live-user", "themis-live-password"));
                assertEquals(503, staleAuthority.statusCode());
                assertTrue(staleAuthority.body().contains("THEMIS_AUTHORITY_UNAVAILABLE"));
                assertEquals(readsBeforeStaleAuthority, readerConnections.get(),
                        "stale local authority blocks before the reader is called");

                assertTrue(authority.refreshHeartbeat(clock.instant()));
                assertEquals(net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState.OPERATIONAL,
                        authority.authorityState().state());
                String refreshedIdentityEvidence = keycloak.authenticate(
                        "themis-live-user", "themis-live-password");
                SignedPassport refreshedPassport = authority.passportService().issue(
                        refreshedIdentityEvidence, ROLE_ID, Duration.ofMinutes(5));
                var refreshedDecision = authority.localAuthoriser().authoriseWithRetrievalScope(refreshedPassport,
                        authority.operations().request(AuthorisationDictionary.ECHO_RETRIEVAL_OPERATION,
                                UUID.randomUUID(), clock.instant(), "Harmonia.Echo"));
                assertEquals(DecisionOutcome.PERMIT, refreshedDecision.decision().outcome(),
                        refreshedDecision.decision().reason().name());
                readerUnavailable.set(true);
                HttpResponse<String> unavailableStore = request(base, "?origin=" + nodeId, ROLE_ID,
                        refreshedIdentityEvidence);
                assertEquals(503, unavailableStore.statusCode());
                assertTrue(unavailableStore.body().contains("STORE_UNAVAILABLE"), unavailableStore.body());
                readerUnavailable.set(false);
                HttpResponse<String> recovered = request(base, "?origin=" + nodeId, ROLE_ID,
                        keycloak.authenticate("themis-live-user", "themis-live-password"));
                assertEquals(200, recovered.statusCode(), recovered.body());
                assertTrue(recovered.body().contains(primaryEvent.eventId().toString()));

                int readsBeforeExpiredPassport = readerConnections.get();
                SignedPassport expiringPassport = authority.passportService().issue(
                        keycloak.userEvidence, ROLE_ID, Duration.ofMinutes(1));
                apiPassportAuthority.retain(expiringPassport);
                clock.advance(Duration.ofMinutes(2));
                HttpResponse<String> expiredPassport = request(base, "?origin=" + nodeId, ROLE_ID,
                        keycloak.userEvidence);
                assertEquals(403, expiredPassport.statusCode());
                assertTrue(expiredPassport.body().contains("OPERATOR_PASSPORT_EXPIRED"));
                assertEquals(readsBeforeExpiredPassport, readerConnections.get(),
                        "expired Passport must be rejected before a store read");
                apiPassportAuthority.clear();
                assertTrue(authority.refreshHeartbeat(clock.instant()), "restore current local authority after expiry probe");

                SignedPassport revokedPassport = authority.passportService().issue(
                        keycloak.userEvidence, ROLE_ID, Duration.ofMinutes(5));
                authority.passportService().revoke(revokedPassport, keycloak.userEvidence, "TEST_REVOCATION");
                assertTrue(authority.refreshHeartbeat(clock.instant()), "publish committed revocation currency");
                apiPassportAuthority.retain(revokedPassport);
                int readsBeforeRevokedPassport = readerConnections.get();
                HttpResponse<String> revokedResponse = request(base, "?origin=" + nodeId, ROLE_ID,
                        keycloak.userEvidence);
                assertEquals(403, revokedResponse.statusCode());
                assertTrue(revokedResponse.body().contains("OPERATOR_NOT_AUTHORISED"));
                assertEquals(readsBeforeRevokedPassport, readerConnections.get(),
                        "revoked Passport must be rejected before a store read");
                apiPassportAuthority.clear();
            }
        }
    }

    /** Keep the observed Passport for controlled replay through the retrieval boundary. */
    private static final class RetainedPassportAuthority implements PassportAuthority {
        private final PassportAuthority delegate;
        private final AtomicReference<SignedPassport> retained = new AtomicReference<>();

        private RetainedPassportAuthority(PassportAuthority delegate) {
            this.delegate = java.util.Objects.requireNonNull(delegate, "delegate");
        }

        void retain(SignedPassport passport) {
            retained.set(java.util.Objects.requireNonNull(passport, "passport"));
        }

        void clear() {
            retained.set(null);
        }

        /** Replay a retained test Passport when requested, otherwise obtain a fresh one. */
        @Override
        public SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime) {
            SignedPassport fixed = retained.get();
            return fixed == null ? delegate.issue(identityEvidence, selectedRoleId, lifetime) : fixed;
        }

        /** Keep renewal on the real provider even when issuance is pinned for replay. */
        @Override
        public SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime) {
            return delegate.renew(current, identityEvidence, lifetime);
        }

        /** Require the provider to process a Role change independently of retained credentials. */
        @Override
        public SignedPassport changeSelectedRole(SignedPassport current, String identityEvidence,
                                                 String selectedRoleId, Duration lifetime) {
            return delegate.changeSelectedRole(current, identityEvidence, selectedRoleId, lifetime);
        }

        /** Forward revocation so the retained credential remains subject to current currency. */
        @Override
        public void revoke(SignedPassport passport, String identityEvidence, String reasonCode) {
            delegate.revoke(passport, identityEvidence, reasonCode);
        }
    }

    private static void createLoggingSchema(PostgreSQLContainer database, DataSource dataSource,
                                            List<SeededLogEvent> events) throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            try (var input = LogRetrievalThemisPostgreSQLLiveIT.class
                    .getResourceAsStream("/db/log-event-schema.sql")) {
                if (input == null) {
                    throw new IllegalStateException("Logging schema resource is missing");
                }
                for (String sql : new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)
                        .split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
        }
        database.copyFileToContainer(MountableFile.forClasspathResource(
                "db/log-event-migration-001-source-provenance.sql"),
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        var result = database.execInContainer("psql", "-U", database.getUsername(), "-d", database.getDatabaseName(),
                "-v", "ON_ERROR_STOP=1", "-f", "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        if (result.getExitCode() != 0) {
            throw new IllegalStateException("Logging provenance migration failed: " + result.getStderr());
        }
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute("CREATE ROLE echo_log_reader LOGIN PASSWORD 'echo-read-only-password'");
            statement.execute("GRANT USAGE ON SCHEMA logging TO echo_log_reader");
            statement.execute("GRANT SELECT ON logging.log_event, logging.log_event_provenance_epoch, "
                    + "logging.log_event_provenance_cutover "
                    + "TO echo_log_reader");
            statement.execute("GRANT EXECUTE ON FUNCTION logging.log_event_historical_digest(BIGINT, BIGINT) "
                    + "TO echo_log_reader");
        }
        for (SeededLogEvent event : events) {
            insertEvent(dataSource, event);
        }
    }

    private static void insertEvent(DataSource dataSource, SeededLogEvent event) throws Exception {
        try (var connection = dataSource.getConnection(); var insert = connection.prepareStatement(
                "INSERT INTO logging.log_event (event_id, originating_node_id, occurred_at, severity, component, "
                        + "operation, classification, source_signature, source_signature_format, source_provenance) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 3, 'SIGNED')")) {
            byte[] signature = sourceSignature(event);
            insert.setObject(1, event.eventId());
            insert.setObject(2, event.originatingNodeId());
            insert.setObject(3, java.time.OffsetDateTime.ofInstant(event.occurredAt(), java.time.ZoneOffset.UTC));
            insert.setString(4, LogSeverity.INFO.name());
            insert.setString(5, LogComponent.APPLICATION.name());
            insert.setString(6, LogOperation.APPLICATION_EVENT.name());
            insert.setString(7, event.classification());
            insert.setBytes(8, signature);
            insert.executeUpdate();
        }
    }

    private static byte[] sourceSignature(SeededLogEvent event) {
        try {
            var sourceEvent = LogEventFactory.restoreTrusted(event.eventId(), event.originatingNodeId(),
                    event.occurredAt(), LogSeverity.INFO, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                    LogClassification.valueOf(event.classification()));
            return TestSatelliteAttestations.sign(sourceEvent).signature();
        } catch (RuntimeException unsafeCandidate) {
            return new byte[64];
        }
    }

    private static void deleteEvent(DataSource dataSource, UUID eventId) throws Exception {
        try (var connection = dataSource.getConnection(); var delete = connection.prepareStatement(
                "DELETE FROM logging.log_event WHERE event_id = ?")) {
            delete.setObject(1, eventId);
            assertEquals(1, delete.executeUpdate());
        }
    }

    private static DataSource dataSource(String jdbcUrl, String user, String password) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(jdbcUrl);
        dataSource.setUser(user);
        dataSource.setPassword(password);
        return dataSource;
    }

    private static HttpResponse<String> request(String base, String filters, String roleId,
                                                String identityEvidence) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + filters))
                .header("Authorization", "Bearer " + identityEvidence)
                .header("X-Harmonia-Requested-Role", roleId)
                .GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

}
