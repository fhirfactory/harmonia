/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
/** Exercises actual Keycloak password authentication and validates the returned OIDC token via JWKS. */
class KeycloakAuthenticationLiveIT {
    @Test
    void authenticatesAgainstRealKeycloakAndRejectsWrongAudience() throws Exception {
        Network network = Network.newNetwork();
        PostgreSQLContainer keycloakDatabase = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network)
                .withNetworkAliases("keycloak-database")
                .withDatabaseName("keycloak")
                .withUsername("keycloak")
                .withPassword("keycloak-db-password")
                .withStartupTimeout(Duration.ofMinutes(2));
        PostgreSQLContainer themisDatabase = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("themis")
                .withUsername("themis")
                .withPassword("themis-live-password")
                .withStartupTimeout(Duration.ofMinutes(2));
        GenericContainer<?> keycloak = new GenericContainer<>(
                DockerImageName.parse("quay.io/keycloak/keycloak:26.0.0"))
                .withNetwork(network)
                .withNetworkAliases("keycloak")
                .withExposedPorts(8080)
                .withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
                .withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin-password")
                .withEnv("KC_DB", "postgres")
                .withEnv("KC_DB_URL_HOST", "keycloak-database")
                .withEnv("KC_DB_URL_DATABASE", "keycloak")
                .withEnv("KC_DB_USERNAME", "keycloak")
                .withEnv("KC_DB_PASSWORD", "keycloak-db-password")
                .withEnv("KC_HTTP_ENABLED", "true")
                .withEnv("KC_HOSTNAME_STRICT", "false")
                .withEnv("KC_HOSTNAME_STRICT_HTTPS", "false")
                .withCopyFileToContainer(MountableFile.forClasspathResource("keycloak/themis-live-realm.json"),
                        "/opt/keycloak/data/import/themis-live-realm.json")
                .withCommand("start-dev", "--import-realm")
                .waitingFor(Wait.forHttp("/realms/themis-live/.well-known/openid-configuration")
                        .forStatusCode(200).withStartupTimeout(Duration.ofMinutes(2)));
        try {
            keycloakDatabase.start();
            themisDatabase.start();
            keycloak.start();
            String issuer = "http://" + keycloak.getHost() + ":" + keycloak.getMappedPort(8080)
                    + "/realms/themis-live";
            TokenSet tokenSet = authenticate(issuer);
            assertTrue(!tokenSet.accessToken().isBlank());
            URI jwksUri = URI.create(issuer + "/protocol/openid-connect/certs");
            OidcJwtVerifier verifier = new OidcJwtVerifier(issuer, "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                    new CanonicalJsonCodec(), Clock.systemUTC());

            var identity = verifier.verify(tokenSet.idToken());

            assertEquals(issuer, identity.issuer());
            assertTrue(identity.subject().length() > 0);
            assertTrue(identity.identityId().startsWith("oidc:"));

            DataSource dataSource = new DriverManagerDataSource("jdbc:postgresql://" + themisDatabase.getHost()
                    + ":" + themisDatabase.getMappedPort(5432) + "/themis?sslmode=disable",
                    "themis", "themis-live-password");
            CanonicalJsonCodec json = new CanonicalJsonCodec();
            PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
            PolicyValidator policyValidator = new PolicyValidator();
            JdbcPolicyRepositoryStore repositoryStore = new JdbcPolicyRepositoryStore(dataSource);
            JdbcPassportLedger ledger = new JdbcPassportLedger(dataSource);
            repositoryStore.initialize();
            ledger.initialize();
            PolicyRepositoryContent content = passportPolicy();
            repositoryStore.commit(repositoryCodec.encode(content), repositoryCodec.sha256(content),
                    UUID.randomUUID(), "restricted-bootstrap-fixture", 0);
            JdbcIdentityRoleEligibility eligibility = new JdbcIdentityRoleEligibility(dataSource);
            eligibility.initialize();
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO themis_identity_role_assignment "
                                 + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, identity.identityId());
                statement.setString(3, "patient-reader");
                statement.setString(4, "live-test-bootstrap");
                statement.executeUpdate();
                statement.setObject(1, UUID.randomUUID());
                statement.setString(3, "patient-writer");
                statement.executeUpdate();
            }
            KeyPairMaterial signingKeys = KeyPairMaterial.create();
            Ed25519SignatureService signatureService = new Ed25519SignatureService();
            PassportCodec passportCodec = new PassportCodec(json);
            PassportSigner passportSigner = new PassportSigner(signingKeys.privateKey(), "keycloak-live-key",
                    passportCodec, signatureService);
            var trustAnchors = new net.fhirfactory.harmonia.themis.core.signature.TrustAnchors(
                    Map.of("keycloak-live-key", signingKeys.publicKey()));
            PassportVerifier passportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec,
                    signatureService, ledger, Clock.systemUTC());
            PassportService passportService = new PassportService(verifier, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier,
                    occurrence -> true, (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2));

            SignedPassport issued = passportService.issue(tokenSet.idToken(), "patient-reader", Duration.ofMinutes(30));
            assertTrue(passportVerifier.verify(issued).valid());
            assertEquals("patient-reader", issued.passport().selectedRoleId());
            assertTrue(eligibility.isEligible(identity, "patient-writer", repositoryStore.current()
                    .map(stored -> repositoryCodec.decode(stored.canonicalContent())).orElseThrow()));
            SignedPassport writerPassport = passportService.issue(tokenSet.idToken(), "patient-writer",
                    Duration.ofMinutes(30));
            assertEquals("patient-writer", writerPassport.passport().selectedRoleId());
            assertThrows(CentralAccessDeniedException.class,
                    () -> passportService.issue(tokenSet.idToken(), "patient-reader,patient-writer", Duration.ofMinutes(5)));
            assertSelectedRoleDoesNotBorrowOtherEligibleRole(identity, writerPassport, repositoryStore,
                    repositoryCodec, policyValidator);
            SignedPassport renewed = passportService.renew(issued, tokenSet.idToken(), Duration.ofMinutes(30));
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(issued).status());
            assertTrue(passportVerifier.verify(renewed).valid());
            passportService.revoke(renewed, tokenSet.idToken(), "LIVE_TEST_REVOKED");
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(renewed).status());
            assertThrows(CentralAccessDeniedException.class,
                    () -> passportService.issue(tokenSet.idToken(), "missing-role", Duration.ofMinutes(5)));
            PolicyRepositoryContent loadedPolicy = repositoryCodec.decode(
                    repositoryStore.current().orElseThrow().canonicalContent());
            AuthorisationRequest patientAccess = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                    .patientInformationAccess(UUID.randomUUID(), new InformationUnitReference(
                            net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT,
                            UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 7),
                            List.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT),
                            Clock.systemUTC().instant(), "keycloak-live-host");
            var contextRegistry = new InMemoryAuthorisationContextRegistry();
            Topic patientConcept = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
            Topic accessFunction = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.ACCESS_FUNCTION;
            contextRegistry.register(new net.fhirfactory.harmonia.themis.api.context.AuthorisationContext(
                    "patient.access.check", patientConcept, accessFunction));
            var contextFacts = new RegisteredRequestContextFactsProvider(contextRegistry,
                    (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, patientConcept,
                            accessFunction, request.associatedInstant(), request.associatedLocation()));
            InformationUnitReference exactReference = patientAccess.items().getFirst().targetIU();
            RequestValidator requestValidator = new RequestValidator(reference ->
                    new InformationUnitFacts(FactsStatus.VERIFIED, exactReference,
                            List.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT)),
                    contextFacts);
            PolicyAdjudicator policyAdjudicator = new PolicyAdjudicator(policyValidator,
                    new RoleCompositionResolver(policyValidator), requestValidator,
                    new CompleteItemAdjudicator(), Clock.systemUTC());
            var repositoryRevision = repositoryStore.current().orElseThrow().revision();
            assertEquals(DecisionOutcome.PERMIT, policyAdjudicator.adjudicate(loadedPolicy,
                    repositoryRevision, issued.passport().selectedRoleId(), patientAccess).outcome());
            assertEquals(DecisionOutcome.DENY, policyAdjudicator.adjudicate(loadedPolicy,
                    repositoryRevision, "patient-writer", patientAccess).outcome());

            OidcJwtVerifier wrongAudience = new OidcJwtVerifier(issuer, "unrelated-service", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                    new CanonicalJsonCodec(), Clock.systemUTC());
            assertThrows(IdentityVerificationException.class, () -> wrongAudience.verify(tokenSet.idToken()));
        } finally {
            keycloak.stop();
            keycloakDatabase.stop();
            themisDatabase.stop();
            network.close();
        }
    }

    private static TokenSet authenticate(String issuer) throws Exception {
        String form = "grant_type=password"
                + "&client_id=" + encode("themis-test")
                + "&client_secret=" + encode("themis-live-client-secret")
                + "&username=" + encode("themis-live-user")
                + "&password=" + encode("themis-live-password")
                + "&scope=" + encode("openid");
        HttpRequest request = HttpRequest.newBuilder(URI.create(issuer + "/protocol/openid-connect/token"))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<byte[]> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
                .send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Keycloak did not authenticate the live test user; HTTP status "
                    + response.statusCode() + ", safe response body: "
                    + new String(response.body(), StandardCharsets.UTF_8));
        }
        Object parsed = new CanonicalJsonCodec().decode(response.body());
        if (!(parsed instanceof Map<?, ?> body)
                || !(body.get("access_token") instanceof String accessToken)
                || !(body.get("id_token") instanceof String idToken)) {
            throw new IllegalStateException("Keycloak token response did not contain OIDC tokens");
        }
        return new TokenSet(accessToken, idToken);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static PolicyRepositoryContent passportPolicy() {
        Topic patientConcept = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic accessFunction = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.ACCESS_FUNCTION;
        Topic changeFunction = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CHANGE_FUNCTION;
        Topic confidential = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        AuthorisationProfileItem readerItem = roleItem("patient.reader.item", "Patient reader",
                patientConcept, accessFunction, confidential);
        AuthorisationProfileItem writerItem = roleItem("patient.writer.item", "Patient writer",
                patientConcept, changeFunction, confidential);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("patient.reader.policy", new NamedPolicy("patient.reader.policy", "Patient reader"),
                        "patient.writer.policy", new NamedPolicy("patient.writer.policy", "Patient writer")),
                Map.of(readerItem.id(), readerItem, writerItem.id(), writerItem),
                Map.of("patient.reader.profile", new AuthorisationProfile("patient.reader.profile",
                                "Patient reader", List.of(readerItem.id()), List.of()),
                        "patient.writer.profile", new AuthorisationProfile("patient.writer.profile",
                                "Patient writer", List.of(writerItem.id()), List.of())),
                Map.of("patient-reader", new Role("patient-reader", "Patient reader Role",
                                List.of(), List.of("patient.reader.profile")),
                        "patient-writer", new Role("patient-writer", "Patient writer Role",
                                List.of(), List.of("patient.writer.profile"))));
    }

    private static AuthorisationProfileItem roleItem(String id, String name, Topic patientConcept,
                                                      Topic function, Topic confidential) {
        AuthorisationConcern concern = new AuthorisationConcern(
                List.of(TopicMask.fromCanonicalExpression(patientConcept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(function.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(),
                List.of(TopicMask.fromCanonicalExpression(confidential.getCanonicalNameWithVersion(), false)));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(
                List.of(TopicMask.fromCanonicalExpression(patientConcept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(function.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem(id, name, List.of(concern), List.of(privilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    private static void assertSelectedRoleDoesNotBorrowOtherEligibleRole(
            net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity identity,
            SignedPassport writerPassport,
            JdbcPolicyRepositoryStore repositoryStore,
            PolicyRepositoryCodec repositoryCodec,
            PolicyValidator validator) {
        var stored = repositoryStore.current().orElseThrow();
        var content = repositoryCodec.decode(stored.canonicalContent());
        var patientConcept = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        var accessFunction = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.ACCESS_FUNCTION;
        var confidential = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        InformationUnitReference iu = new InformationUnitReference(patientConcept,
                UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 7);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        AuthorisationRequest request = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                .patientInformationAccess(UUID.randomUUID(), iu, List.of(confidential), now, "live-host");
        InMemoryAuthorisationContextRegistry contexts = new InMemoryAuthorisationContextRegistry();
        contexts.register(new AuthorisationContext("patient.access.check", patientConcept, accessFunction));
        var contextFacts = new RegisteredRequestContextFactsProvider(contexts,
                (contextId, item) -> new RequestContextFacts(FactsStatus.VERIFIED, patientConcept, accessFunction,
                        item.associatedInstant(), item.associatedLocation()));
        var requestFacts = new RequestValidator(reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, iu, List.of(confidential)), contextFacts);
        var adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                requestFacts, new CompleteItemAdjudicator(), Clock.systemUTC());

        assertTrue(writerPassport.passport().selectedRoleId().equals("patient-writer"));
        assertEquals(DecisionOutcome.PERMIT,
                adjudicator.adjudicate(content, stored.revision(), "patient-reader", request).outcome());
        assertEquals(DecisionOutcome.DENY,
                adjudicator.adjudicate(content, stored.revision(), writerPassport.passport().selectedRoleId(), request)
                        .outcome());
    }

    private static final class KeyPairMaterial {
        private final java.security.KeyPair pair;

        private KeyPairMaterial(java.security.KeyPair pair) {
            this.pair = pair;
        }

        private static KeyPairMaterial create() throws Exception {
            return new KeyPairMaterial(java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair());
        }

        private java.security.PrivateKey privateKey() {
            return pair.getPrivate();
        }

        private java.security.PublicKey publicKey() {
            return pair.getPublic();
        }
    }

    private record TokenSet(String accessToken, String idToken) {
    }
}