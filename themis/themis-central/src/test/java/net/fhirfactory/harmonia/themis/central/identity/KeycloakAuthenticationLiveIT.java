/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.FhirR4ResourceType;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;
/** Exercises actual Keycloak password authentication and validates the returned OIDC token via JWKS. */
class KeycloakAuthenticationLiveIT {
    @Test
    @DisplayName("THEMIS-PASS-0002.01-.07, THEMIS-PASS-0003.01-.06, THEMIS-PASS-0004.01-.07, "
            + "THEMIS-PASS-0007.01-.04, THEMIS-VOCAB-0001.01/.02, "
            + "THEMIS-PASS-0005.01/.02, THEMIS-PASS-0006.01/.02")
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
            TokenSet tokenSet = authenticate(issuer, "themis-live-user", "themis-live-password");
            TokenSet administratorTokens = authenticate(issuer, "themis-live-admin", "themis-live-admin-password");
            assertTrue(!tokenSet.accessToken().isBlank());
            URI jwksUri = URI.create(issuer + "/protocol/openid-connect/certs");
            OidcJwtVerifier verifier = new OidcJwtVerifier(issuer, "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                    new CanonicalJsonCodec(), Clock.systemUTC());

            var identity = verifier.verify(tokenSet.idToken());
            var administratorIdentity = verifier.verify(administratorTokens.idToken());

            assertTrue(hasProviderRoleClaim(tokenSet.accessToken(), "role.themis-operator"),
                    "test realm access-token payload: " + jwtPayload(tokenSet.accessToken()));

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
            PolicyRepositoryContent content = KeycloakLiveTestSupport.withPatientWriterRole(
                    new AuthorisationDictionaryGenerator(json,
                    repositoryCodec, policyValidator).loadDefaultPolicyRepository());
            UUID repositoryOperationId = UUID.randomUUID();
            var initialRevision = repositoryStore.commit(repositoryCodec.encode(content), repositoryCodec.sha256(content),
                    repositoryOperationId, "restricted-bootstrap-fixture", 0);
            repositoryStore.confirmEligibility(repositoryOperationId, initialRevision, UUID.randomUUID());
            JdbcIdentityRoleEligibility eligibility = new JdbcIdentityRoleEligibility(dataSource);
            eligibility.initialize();
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO themis_identity_role_assignment "
                                 + "(assignment_id, identity_id, role_id, granted_by) VALUES (?, ?, ?, ?)")) {
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, identity.identityId());
                statement.setString(3, "role.patient-reader");
                statement.setString(4, "live-test-bootstrap");
                statement.executeUpdate();
                statement.setObject(1, UUID.randomUUID());
                statement.setString(3, "role.patient-writer");
                statement.executeUpdate();
                statement.setObject(1, UUID.randomUUID());
                statement.setString(2, administratorIdentity.identityId());
                statement.setString(3, "role.themis-administrator");
                statement.setString(4, "live-test-bootstrap");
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
            InfrastructureOperationCatalogue operations = new InfrastructureOperationCatalogue(
                    new AuthorisationDictionaryGenerator(json, repositoryCodec, policyValidator));
            CentralOperationPolicy operationPolicy = new CentralOperationPolicy(operations, policyValidator,
                    Clock.systemUTC(), "keycloak-live-central", Set.of("keycloak-live-satellite"));
            PassportService passportService = new PassportService(verifier, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier,
                    occurrence -> true, (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2));
            IdentityRoleAssignmentService roleAssignments = new IdentityRoleAssignmentService(eligibility,
                    repositoryStore, repositoryCodec, policyValidator, passportVerifier,
                    new PolicyBasedRepositoryOperationAuthorizer(operationPolicy.adjudicator(), operationPolicy),
                    occurrence -> true, (signal, reason) -> { }, Clock.systemUTC());

            long passportsBeforeRejectedIssues = passportCount(dataSource);
            assertThrows(CentralAccessDeniedException.class, () -> passportService.issue(tokenSet.idToken(), "",
                    Duration.ofMinutes(5)));
            assertEquals(passportsBeforeRejectedIssues, passportCount(dataSource));
            assertRejectedWithoutLedgerMutation(passportService, tokenSet.idToken(),
                    "role.patient-reader,role.patient-writer", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, tokenSet.idToken(), "role.missing", dataSource,
                    passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, administratorTokens.idToken(),
                    "role.patient-reader", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, tokenSet.idToken(), "role.themis-operator",
                    dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, tokenSet.idToken(), "profile.patient-reader",
                    dataSource, passportsBeforeRejectedIssues);
            OidcJwtVerifier wrongIssuer = new OidcJwtVerifier(issuer + "/wrong", "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(), json, Clock.systemUTC());
            OidcJwtVerifier wrongAudience = new OidcJwtVerifier(issuer, "unrelated-service", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(), json, Clock.systemUTC());
            OidcJwtVerifier expiredEvidence = new OidcJwtVerifier(issuer, "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(), json,
                    Clock.fixed(Instant.now().plus(Duration.ofDays(1)), ZoneOffset.UTC));
            OidcJwtVerifier unavailableJwks = new OidcJwtVerifier(issuer, "themis-api",
                    URI.create("http://127.0.0.1:1/jwks"), HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(1)).build(), json, Clock.systemUTC());
            assertRejectedWithoutLedgerMutation(new PassportService(wrongIssuer, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier, occurrence -> true,
                    (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2)), tokenSet.idToken(),
                    "role.patient-reader", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(new PassportService(wrongAudience, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier, occurrence -> true,
                    (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2)), tokenSet.idToken(),
                    "role.patient-reader", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, tamperSignature(tokenSet.idToken()),
                    "role.patient-reader", dataSource,
                    passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(new PassportService(expiredEvidence, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier, occurrence -> true,
                    (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2)), tokenSet.idToken(),
                    "role.patient-reader", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, "not-a-compact-jwt", "role.patient-reader", dataSource,
                    passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(new PassportService(unavailableJwks, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier, occurrence -> true,
                    (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2)), tokenSet.idToken(),
                    "role.patient-reader", dataSource, passportsBeforeRejectedIssues);
            assertRejectedWithoutLedgerMutation(passportService, unsignedClaims(tokenSet.idToken()),
                    "role.patient-reader", dataSource,
                    passportsBeforeRejectedIssues);

            SignedPassport issued = passportService.issue(tokenSet.idToken(), "role.patient-reader", Duration.ofMinutes(30));
            assertTrue(passportVerifier.verify(issued).valid());
            assertEquals("role.patient-reader", issued.passport().selectedRoleId());
            assertTrue(eligibility.isEligible(identity, "role.patient-writer", repositoryStore.current()
                    .map(stored -> repositoryCodec.decode(stored.canonicalContent())).orElseThrow()));
            SignedPassport writerPassport = passportService.issue(tokenSet.idToken(), "role.patient-writer",
                    Duration.ofMinutes(30));
            assertEquals("role.patient-writer", writerPassport.passport().selectedRoleId());
            assertThrows(CentralAccessDeniedException.class,
                    () -> passportService.issue(tokenSet.idToken(), "role.patient-reader,role.patient-writer",
                            Duration.ofMinutes(5)));
            KeycloakLiveTestSupport.assertSelectedRoleDoesNotBorrowOtherEligibleRole(writerPassport, repositoryStore,
                    repositoryCodec, policyValidator);
            SignedPassport renewed = passportService.renew(issued, tokenSet.idToken(), Duration.ofMinutes(30));
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(issued).status());
            assertTrue(passportVerifier.verify(renewed).valid());
            passportService.revoke(renewed, tokenSet.idToken(), "LIVE_TEST_REVOKED");
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(renewed).status());

            SignedPassport firstSelection = passportService.issue(tokenSet.idToken(), "role.patient-reader",
                    Duration.ofMinutes(30));
            SignedPassport changedSelection = passportService.changeSelectedRole(firstSelection, tokenSet.idToken(),
                    "role.patient-writer", Duration.ofMinutes(30));
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(firstSelection).status());
            assertTrue(passportVerifier.verify(changedSelection).valid());
            assertEquals("role.patient-writer", changedSelection.passport().selectedRoleId());
            SignedPassport switchedBack = passportService.changeSelectedRole(changedSelection, tokenSet.idToken(),
                    "role.patient-reader", Duration.ofMinutes(30));
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(firstSelection).status());
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(changedSelection).status());
            assertTrue(passportVerifier.verify(switchedBack).valid());
            assertThrows(CentralAccessDeniedException.class, () -> passportService.renew(firstSelection,
                    tokenSet.idToken(), Duration.ofMinutes(30)));
            String policyDigest = repositoryCodec.sha256(content);
            SignedPassport administratorPassport = passportService.issue(administratorTokens.idToken(),
                    "role.themis-administrator", Duration.ofMinutes(30));
            roleAssignments.withdraw(administratorPassport, identity.identityId(), "role.patient-reader",
                    "PASS_0005_ELIGIBILITY_RESTORATION");
            assertThrows(CentralAccessDeniedException.class, () -> passportService.issue(tokenSet.idToken(),
                    "role.patient-reader", Duration.ofMinutes(5)));
            administratorPassport = passportService.issue(administratorTokens.idToken(),
                    "role.themis-administrator", Duration.ofMinutes(30));
            roleAssignments.grant(administratorPassport, identity.identityId(), "role.patient-reader");
            assertEquals(net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus.REVOKED,
                    passportVerifier.verify(firstSelection).status());
            assertThrows(CentralAccessDeniedException.class, () -> passportService.renew(firstSelection,
                    tokenSet.idToken(), Duration.ofMinutes(30)));
            assertEquals(policyDigest, repositoryCodec.sha256(repositoryCodec.decode(
                    repositoryStore.current().orElseThrow().canonicalContent())));
            assertTrue(passportVerifier.verify(passportService.issue(tokenSet.idToken(), "role.patient-reader",
                    Duration.ofMinutes(30))).valid());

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
            Topic fhirPatientSchema = InformationVocabulary.fhirR4ResourceSchema(FhirR4ResourceType.Patient);
            InformationUnitReference fhirPatientReference = new InformationUnitReference(fhirPatientSchema,
                    UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 7);
            contextRegistry.register(new net.fhirfactory.harmonia.themis.api.context.AuthorisationContext(
                    "patient.access.check", patientConcept, accessFunction));
            contextRegistry.register(new net.fhirfactory.harmonia.themis.api.context.AuthorisationContext(
                    "fhir.schema.patient", fhirPatientSchema, accessFunction));
            var contextFacts = new RegisteredRequestContextFactsProvider(contextRegistry,
                    (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED,
                            contextId.equals("fhir.schema.patient") ? fhirPatientSchema : patientConcept,
                            accessFunction, request.associatedInstant(), request.associatedLocation()));
            InformationUnitReference exactReference = patientAccess.items().getFirst().targetIU();
            RequestValidator requestValidator = new RequestValidator(reference -> {
                if (reference.equals(exactReference)) {
                    return new InformationUnitFacts(FactsStatus.VERIFIED, exactReference,
                            List.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                                    .CONFIDENTIAL_REQUIREMENT));
                }
                if (reference.equals(fhirPatientReference)) {
                    return new InformationUnitFacts(FactsStatus.VERIFIED, fhirPatientReference,
                            List.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                                    .CONFIDENTIAL_REQUIREMENT));
                }
                return new InformationUnitFacts(FactsStatus.INVALID, null, List.of());
            }, contextFacts);
            PolicyAdjudicator policyAdjudicator = new PolicyAdjudicator(policyValidator,
                    new RoleCompositionResolver(policyValidator), requestValidator,
                    new CompleteItemAdjudicator(), Clock.systemUTC());
            var repositoryRevision = repositoryStore.current().orElseThrow().revision();
            assertEquals(DecisionOutcome.PERMIT, policyAdjudicator.adjudicate(loadedPolicy,
                    repositoryRevision, issued.passport().selectedRoleId(), patientAccess).outcome());
            assertEquals(DecisionOutcome.DENY, policyAdjudicator.adjudicate(loadedPolicy,
                    repositoryRevision, "role.patient-writer", patientAccess).outcome());
            AuthorisationRequest fhirOnlyRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "fhir.schema.patient", List.of(new AuthorisationRequestItem(fhirPatientSchema,
                    List.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                            .CONFIDENTIAL_REQUIREMENT), fhirPatientReference, accessFunction,
                    patientAccess.items().getFirst().associatedInstant(),
                    patientAccess.items().getFirst().associatedLocation())));
            assertTrue(requestValidator.validate(fhirOnlyRequest).valid());
            assertEquals(DecisionOutcome.DENY, policyAdjudicator.adjudicate(loadedPolicy, repositoryRevision,
                    issued.passport().selectedRoleId(), fhirOnlyRequest).outcome());

            TokenSet renewedUserTokens = authenticate(issuer, "themis-live-user", "themis-live-password");
            TokenSet renewedAdministratorTokens = authenticate(issuer, "themis-live-admin",
                    "themis-live-admin-password");
            KeycloakLiveTestSupport.exerciseRenewalVectors(verifier, eligibility, repositoryStore, repositoryCodec,
                    policyValidator, ledger, passportSigner, passportVerifier, passportCodec, trustAnchors,
                    signatureService, roleAssignments, dataSource, renewedUserTokens.idToken(),
                    renewedAdministratorTokens.idToken(), identity.identityId());
            SignedPassport providerOutageCandidate = KeycloakLiveTestSupport.exerciseLifecycleConcurrencyVectors(
                    passportService, roleAssignments,
                    passportVerifier, ledger, dataSource, renewedUserTokens.idToken(),
                    renewedAdministratorTokens.idToken(), identity.identityId());
            keycloak.stop();
            OidcJwtVerifier providerDownVerifier = new OidcJwtVerifier(issuer, "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build(), json, Clock.systemUTC());
            PassportService providerDownService = new PassportService(providerDownVerifier, eligibility,
                    repositoryStore, repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier,
                    occurrence -> true, (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2));
            KeycloakLiveTestSupport.assertRejectedRenewalWithoutLedgerMutation(providerDownService,
                    providerOutageCandidate, renewedUserTokens.idToken(), dataSource);

            themisDatabase.stop();
            PassportService revocationSourceUnavailable = new PassportService(verifier, eligibility, repositoryStore,
                    repositoryCodec, policyValidator, ledger, passportSigner, passportVerifier, occurrence -> true,
                    (signal, reason) -> { }, Clock.systemUTC(), Duration.ofHours(2));
            assertThrows(CentralAccessDeniedException.class, () -> revocationSourceUnavailable.renew(
                    providerOutageCandidate, renewedUserTokens.idToken(), Duration.ofMinutes(10)));

        } finally {
            keycloak.stop();
            keycloakDatabase.stop();
            themisDatabase.stop();
            network.close();
        }
    }

    private static TokenSet authenticate(String issuer, String username, String password) throws Exception {
        String form = "grant_type=password"
                + "&client_id=" + encode("themis-test")
                + "&client_secret=" + encode("themis-live-client-secret")
                + "&username=" + encode(username)
                + "&password=" + encode(password)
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

    private static void assertRejectedWithoutLedgerMutation(PassportService service, String evidence,
                                                            String roleId, DataSource dataSource, long expectedCount)
            throws Exception {
        assertThrows(CentralAccessDeniedException.class,
                () -> service.issue(evidence, roleId, Duration.ofMinutes(5)));
        assertEquals(expectedCount, passportCount(dataSource));
    }

    private static boolean hasProviderRoleClaim(String compactJwt, String roleId) {
        String[] parts = compactJwt.split("\\.", -1);
        if (parts.length != 3) {
            return false;
        }
        String payload = jwtPayload(compactJwt);
        return payload.contains("\"themisRole\":\"" + roleId + "\"");
    }

    private static String jwtPayload(String compactJwt) {
        String[] parts = compactJwt.split("\\.", -1);
        if (parts.length != 3) {
            return "malformed";
        }
        return new String(java.util.Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
    }

    private static long passportCount(DataSource dataSource) throws Exception {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT count(*) FROM themis_passport");
             var rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new IllegalStateException("Passport ledger count query returned no result");
            }
            return rows.getLong(1);
        }
    }

    private static String tamperSignature(String compactJwt) {
        String[] parts = compactJwt.split("\\.", -1);
        if (parts.length != 3 || parts[2].isEmpty()) {
            throw new IllegalArgumentException("live Keycloak token is not a signed compact JWT");
        }
        char replacement = parts[2].charAt(0) == 'A' ? 'B' : 'A';
        parts[2] = replacement + parts[2].substring(1);
        return String.join(".", parts);
    }

    private static String unsignedClaims(String compactJwt) {
        String[] parts = compactJwt.split("\\.", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("live Keycloak token is not a compact JWT");
        }
        return parts[0] + "." + parts[1] + ".";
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