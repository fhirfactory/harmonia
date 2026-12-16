/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import static net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.*;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.KeyGenerator;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.DataSourceFixture;
import net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.Condition;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityProvisioner;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.distribution.JdbcCentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.distribution.PolicyBasedSatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.distribution.SatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.central.repository.RepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionVerifier;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.identity.OidcJwtVerifier;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import net.fhirfactory.harmonia.themis.satellite.distribution.JGroupsSatelliteControlChannel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
/** Live two-Central JGroups registration, signed snapshot, local PDP and Passport revocation flow. */
class ThemisCentralSatelliteLiveIT {
    private static final UUID LOGGING_ORIGIN = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
    private static final Instant SCOPE_START = Instant.parse("2020-01-01T00:00:00Z");
    private static final Instant SCOPE_END = Instant.parse("2035-01-01T00:00:00Z");

    @Test
    @DisplayName("THEMIS-CENT-0001, THEMIS-SATL-0001.01/.02/.03, THEMIS-SATL-0002.01-.05, "
            + "THEMIS-SATL-0003.01/.02/.03/.04, THEMIS-SATL-0008.01, THEMIS-RECOV-0001.02, "
            + "THEMIS-PASS-0005.01/.02, THEMIS-PASS-0006.01/.02, "
            + "THEMIS-VOCAB-0002 and THEMIS-VOCAB-0004.05/.06/.07")
    void twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation(@TempDir Path directory)
            throws Exception {
        KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
        PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName("themis")
                .withUsername("themis")
                .withPassword(DB_PASSWORD);
        JGroupsCentralNode centralA = null;
        JGroupsCentralNode centralB = null;
        SatelliteAgent satellite = null;
        JGroupsCentralManagementClient managementClient = null;
        try {
            database.start();
            Set<Integer> reservedPorts = new java.util.HashSet<>(keycloak.mappedHostPorts());
            reservedPorts.add(database.getMappedPort(5432));
            int centralPortA = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int centralPortB = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int satellitePort = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int managementPort = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int incompatibleTrustPort = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int untrustedMemberPort = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            int wrongNodePort = ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts);
            List<String> initialHosts = List.of("127.0.0.1[" + centralPortA + "]", "127.0.0.1[" + centralPortB + "]");
            List<String> allowedMembers = List.of("127.0.0.1/" + centralPortA,
                    "127.0.0.1/" + centralPortB, "127.0.0.1/" + satellitePort,
                    "127.0.0.1/" + managementPort, "127.0.0.1/" + incompatibleTrustPort,
                    "127.0.0.1/" + wrongNodePort);
            Path keyStore = ThemisCentralSatelliteSupport.createJGroupsKeyStore(
                    directory.resolve("central-satellite.jceks"));
            String storePassword = "themis-jgroups-test-password";
            JGroupsTransportConfiguration centralConfigA = new JGroupsTransportConfiguration("127.0.0.1",
                    centralPortA, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
            JGroupsTransportConfiguration centralConfigB = new JGroupsTransportConfiguration("127.0.0.1",
                    centralPortB, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
            JGroupsTransportConfiguration satelliteConfig = new JGroupsTransportConfiguration("127.0.0.1",
                    satellitePort, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
            JGroupsTransportConfiguration managementConfig = new JGroupsTransportConfiguration("127.0.0.1",
                    managementPort, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
            Path incompatibleKeyStore = createJGroupsKeyStore(directory.resolve("incompatible-transport.jceks"));
            JGroupsTransportConfiguration incompatibleTrustConfig = new JGroupsTransportConfiguration("127.0.0.1",
                    incompatibleTrustPort, initialHosts, allowedMembers, incompatibleKeyStore.toString(),
                    "JCEKS", storePassword, "themis-test");
            JGroupsTransportConfiguration wrongNodeConfig = new JGroupsTransportConfiguration("127.0.0.1",
                    wrongNodePort, initialHosts, allowedMembers, keyStore.toString(), "JCEKS", storePassword, "themis-test");
            JGroupsTransportConfiguration untrustedMemberConfig = new JGroupsTransportConfiguration("127.0.0.1",
                    untrustedMemberPort, initialHosts, allowedMembers, keyStore.toString(),
                    "JCEKS", storePassword, "themis-test");
            DataSourceFixture fixture = createCentralFixture(database, directory, keycloak.verifier,
                    keycloak.bootstrapEvidence, keycloak.userEvidence, keycloak.administratorEvidence,
                    keycloak.userEvidence);
            CentralOperationalGate blockedGate = new CentralOperationalGate(fixture.bootstrapAuthority,
                    () -> false, true);
            assertFalse(blockedGate.completeStartup());
            assertTrue(blockedGate.statusReport().localHold());
            CentralOperationalGate auditWithheldGate = new CentralOperationalGate(fixture.bootstrapAuthority,
                    () -> true, false);
            assertFalse(auditWithheldGate.completeStartup());
            assertFalse(Boolean.TRUE.equals(
                    auditWithheldGate.statusReport().readinessFacts().get("mandatoryAuditCaptureAvailable")));
            ThemisCentralSatelliteIntegritySupport.CentralGates repositoryGates =
                    ThemisCentralSatelliteIntegritySupport.operationalGates(fixture);
            AtomicInteger globalHoldRequests = repositoryGates.globalHoldRequests();
            CentralOperationalGate gateA = repositoryGates.first();
            CentralOperationalGate gateB = repositoryGates.second();
            assertTrue(gateA.completeStartup());
            assertTrue(gateB.completeStartup());
            IdentityEvidenceVerifier identityVerifier = keycloak.verifier;
            VerifiedIdentity patientIdentity = keycloak.user;
            VerifiedIdentity administratorIdentity = keycloak.administrator;
            VerifiedIdentity satelliteIdentity = keycloak.user;
            CentralHeartbeatSigner heartbeatSigner = new CentralHeartbeatSigner(fixture.keys.getPrivate(),
                    "central-live-key", fixture.heartbeatCodec, fixture.signatures);
            AtomicInteger deniedControlOperations = new AtomicInteger();
            SatelliteControlAuthorizer controlAuthorizer = satelliteControlAuthorizer(fixture,
                    deniedControlOperations, satelliteIdentity);

            AtomicBoolean withholdNextReleaseAcknowledgement = new AtomicBoolean();
            AtomicBoolean auditUnavailable = new AtomicBoolean();
            AtomicReference<Occurrence> withheldReleaseOccurrence = new AtomicReference<>();
            AtomicReference<Occurrence> acceptedReleaseOccurrence = new AtomicReference<>();
            MandatoryAuditCapture releaseAudit = occurrence -> {
                if (auditUnavailable.get()) {
                    return false;
                }
                if (occurrence.outcomeCode().equals("POLICY_REPOSITORY_LOAD_COMMITTED")) {
                    if (withholdNextReleaseAcknowledgement.compareAndSet(true, false)) {
                        withheldReleaseOccurrence.set(occurrence);
                        return false;
                    }
                    acceptedReleaseOccurrence.set(occurrence);
                }
                return true;
            };
            ThemisCentralManagementTestSupport.Management managementServices =
                    ThemisCentralManagementTestSupport.create(fixture, identityVerifier, gateA, gateB, releaseAudit);
            CentralManagementMessageCodec managementCodec = managementServices.codec();
            CentralManagementEndpoint managementEndpointA = managementServices.first();
            CentralManagementEndpoint managementEndpointB = managementServices.second();
            JGroupsTransportConfiguration[] centralConfigs = {centralConfigA, centralConfigB};
            centralA = centralNode("central-a", fixture, centralConfigs[0], identityVerifier,
                    controlAuthorizer, fixture.snapshotSigner, heartbeatSigner, gateA, managementEndpointA);
            centralB = centralNode("central-b", fixture, centralConfigs[1], identityVerifier,
                    controlAuthorizer, fixture.snapshotSigner, heartbeatSigner, gateB, managementEndpointB);
            centralA.start();
            centralB.start();

            ThemisCentralSatelliteSupport.assertJGroupsMemberCannotActivate("satellite-unauthorized",
                    keycloak.userEvidence, "themis-live-cluster", untrustedMemberConfig, fixture);
            ThemisCentralSatelliteSupport.assertJGroupsMemberCannotActivate("satellite-wrong-node",
                    keycloak.userEvidence, "themis-live-cluster", wrongNodeConfig, fixture);
            deniedControlOperations.set(0);

            managementClient = new JGroupsCentralManagementClient(MANAGEMENT_ID, "central-a",
                    "themis-live-cluster", managementConfig, managementCodec, Duration.ofSeconds(15));
            managementClient.start();
            SignedPassport signedPatientPassport = managementClient.issue(keycloak.userEvidence,
                    "role.patient-reader", Duration.ofMinutes(30));
            SignedPassport signedAdministratorPassport = managementClient.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(30));
            SignedPassport signedOperatorPassport = managementClient.issue(keycloak.userEvidence,
                    "role.themis-operator", Duration.ofMinutes(30));
            assertEquals("OPERATIONAL", managementClient.readiness(signedOperatorPassport).status().name());
            assertEquals(1, managementClient.currentSnapshot(signedAdministratorPassport).revision().number());

            net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource splitPermission =
                    net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.of(
                            () -> false, () -> true);
            CentralOperationalGate essentialOnlyGate = new CentralOperationalGate(fixture.bootstrapAuthority,
                    splitPermission, true,
                    () -> net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth.AVAILABLE,
                    (signal, reason) -> { });
            assertTrue(essentialOnlyGate.completeStartup());
            ThemisCentralManagementTestSupport.Management essentialManagement =
                    ThemisCentralManagementTestSupport.create(fixture, keycloak.verifier,
                            essentialOnlyGate, essentialOnlyGate);
            var essentialSnapshot = dispatch(essentialManagement.first(), essentialManagement.codec(),
                    new net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.ReadSnapshot(
                            "central-a", UUID.randomUUID(), signedAdministratorPassport));
            assertTrue(essentialSnapshot instanceof net.fhirfactory.harmonia.themis.core.management
                    .CentralManagementMessage.SnapshotResult);
            var withheldIssue = dispatch(essentialManagement.first(), essentialManagement.codec(),
                    new net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.IssuePassport(
                            "central-a", UUID.randomUUID(), keycloak.userEvidence, "role.patient-reader", 300));
            assertTrue(withheldIssue instanceof net.fhirfactory.harmonia.themis.core.management
                    .CentralManagementMessage.Failure);
            assertEquals("OPERATION_NOT_PERMITTED",
                    ((net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.Failure)
                            withheldIssue).safeReasonCode());
            SignedPassport renewalTarget = managementClient.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(5));
            var renewed = dispatch(essentialManagement.first(), essentialManagement.codec(),
                    new net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.RenewPassport(
                            "central-a", UUID.randomUUID(), renewalTarget, keycloak.administratorEvidence, 300));
            assertTrue(renewed instanceof net.fhirfactory.harmonia.themis.core.management
                    .CentralManagementMessage.PassportResult);
            SignedPassport revocationTarget = managementClient.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(5));
            var revoked = dispatch(essentialManagement.first(), essentialManagement.codec(),
                    new net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.RevokePassport(
                            "central-a", UUID.randomUUID(), revocationTarget, keycloak.administratorEvidence,
                            "TEST_REVOCATION"));
            assertTrue(revoked instanceof net.fhirfactory.harmonia.themis.core.management
                    .CentralManagementMessage.CommandResult commandResult && commandResult.completed());
            var deploymentAssertion = new net.fhirfactory.harmonia.themis.core.signature
                    .DeploymentIdentityAssertionSigner(fixture.keys.getPrivate(), "deployment-test",
                    new CanonicalJsonCodec(), new Ed25519SignatureService()).sign(
                    new net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertion("central-a",
                            "oidc:" + "a".repeat(64), Instant.now(), UUID.randomUUID()));
            var essentialReadiness = dispatch(essentialManagement.first(), essentialManagement.codec(),
                    new net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.Readiness(
                            "central-a", UUID.randomUUID(), deploymentAssertion));
            assertTrue(essentialReadiness instanceof net.fhirfactory.harmonia.themis.core.management
                    .CentralManagementMessage.StatusResult);
            assertEquals("INDETERMINATE",
                    ((net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.StatusResult)
                            essentialReadiness).status().status().name());

            assertTrue(gateA.permitsEssentialOperation(), "Central A must retain essential publication permission");
            assertTrue(gateB.permitsEssentialOperation(), "Central B must retain essential publication permission");
            Set<String> trustedCentralIds = Set.of("central-a", "central-b");
            SatelliteAuthorityState authorityState = new SatelliteAuthorityState(trustedCentralIds,
                    Duration.ofSeconds(10), Clock.systemUTC());
            CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(
                    () -> fixture.trustAnchors, fixture.heartbeatCodec, fixture.signatures,
                    Clock.systemUTC(), Duration.ofSeconds(10), Duration.ofSeconds(5));
            CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                    () -> fixture.trustAnchors, fixture.repositoryCodec, fixture.validator, fixture.signatures);
            SatelliteControlMessageCodec wireCodec = new SatelliteControlMessageCodec(
                    new CanonicalJsonCodec(), fixture.heartbeatCodec);
            ThemisCentralSatelliteIntegritySupport.TracingSatelliteControlChannel channel =
                    new ThemisCentralSatelliteIntegritySupport.TracingSatelliteControlChannel(
                            new JGroupsSatelliteControlChannel(SATELLITE_ID,
                                    "themis-live-cluster", satelliteConfig, wireCodec));
            SatelliteLocalAuthoriser localAuthoriser = fixture.localAuthoriser(authorityState);
            satellite = new SatelliteAgent(SATELLITE_ID, keycloak.userEvidence, channel,
                    authorityState, heartbeatVerifier, snapshotVerifier, localAuthoriser, Duration.ofMillis(250));
            satellite.start();
            SatelliteAgent activeSatellite = satellite;
            await(() -> activeSatellite.state() == net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState.OPERATIONAL,
                    Duration.ofSeconds(30), "Satellite registration and snapshot activation");

            PassportVerifier activePassportVerifier = new PassportVerifier(() -> fixture.trustAnchors,
                    fixture.passportCodec, fixture.signatures, authorityState, Clock.systemUTC());
            await(() -> activePassportVerifier.verify(signedPatientPassport).valid(),
                    Duration.ofSeconds(30), "current Passport currency at Satellite before local PDP call");
            var passportVerification = activePassportVerifier.verify(signedPatientPassport);
            assertTrue(passportVerification.valid(), "Satellite Passport verification failed: "
                    + passportVerification.status() + ", state=" + authorityState.state()
                    + ", registered=" + authorityState.registered()
                    + ", authority=" + authorityState.activeRevision()
                    + ", localHoldRequests=" + globalHoldRequests.get()
                    + ", deniedControlOperations=" + deniedControlOperations.get());
            assertEquals(AuthorityState.OPERATIONAL, authorityState.state(),
                    "Local Passport proof was current but Satellite state changed before PEP; " + channel.summary()
                            + ", deniedControlOperations=" + deniedControlOperations.get()
                            + ", essentialA=" + gateA.permitsEssentialOperation()
                            + ", essentialB=" + gateB.permitsEssentialOperation()
                            + ", publicationA=" + centralA.lastPublicationOutcome()
                            + ", publicationB=" + centralB.lastPublicationOutcome()
                            + ", membershipA=" + centralA.lastMembershipOutcome()
                            + ", membershipB=" + centralB.lastMembershipOutcome());
            assertTrue(authorityState.activeAuthority().isPresent(),
                    "Operational state must expose its exact current snapshot");
            var firstLocalDecision = activeSatellite.authorise(signedPatientPassport, fixture.request());
            assertEquals(DecisionOutcome.PERMIT, firstLocalDecision.outcome(),
                    "reason=" + firstLocalDecision.reason() + ", revision=" + firstLocalDecision.repositoryRevision()
                            + ", itemReasons=" + firstLocalDecision.itemDecisions().stream()
                            .map(Decision -> Decision.reason().name()).toList()
                            + ", stateAfter=" + authorityState.state() + ", revisionAfter="
                            + authorityState.activeRevision());
            var missingScope = localAuthoriser.authoriseWithRetrievalScope(
                    signedPatientPassport, fixture.request());
            assertEquals(DecisionOutcome.DENY, missingScope.decision().outcome());
            assertEquals(ReasonCode.NO_ROLE_RETRIEVAL_SCOPE, missingScope.decision().reason());
            assertTrue(missingScope.retrievalScope().isEmpty());
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(signedPatientPassport, fixture.request(CHANGE)).outcome());
            Instant expiredAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
            Passport expiredClaims = new Passport(UUID.randomUUID(), patientIdentity.identityId(),
                    "role.patient-reader", expiredAt.minusSeconds(600), expiredAt.minusSeconds(1),
                    fixture.ledger.currentAuthorityEpoch());
            SignedPassport expiredPassport = new PassportSigner(fixture.keys.getPrivate(), "central-live-key",
                    fixture.passportCodec, fixture.signatures).sign(expiredClaims);
            fixture.ledger.register(expiredClaims);
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(expiredPassport, fixture.request()).outcome());

            var committedRepository = fixture.store.current().orElseThrow();
            byte[] intactRepositoryBytes = committedRepository.canonicalContent();
            byte[] corruptRepositoryBytes = intactRepositoryBytes.clone();
            corruptRepositoryBytes[corruptRepositoryBytes.length - 1] = 'X';
            int holdRequestsBeforeCorruption = globalHoldRequests.get();
            try {
                ThemisCentralSatelliteIntegritySupport.replaceCommittedRepositoryBytes(fixture.dataSource,
                        committedRepository.revision().number(), corruptRepositoryBytes);
                await(() -> authorityState.state() == AuthorityState.BLOCKED
                                && globalHoldRequests.get() > holdRequestsBeforeCorruption,
                        Duration.ofSeconds(20), "Satellite withholding and HOLD_GLOBAL after committed corruption");
                assertEquals("THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE",
                        repositoryGates.lastGlobalHoldReason().get());
                assertEquals(DecisionOutcome.INDETERMINATE,
                        activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
                assertTrue(authorityState.activeAuthority().isEmpty());
            } finally {
                ThemisCentralSatelliteIntegritySupport.replaceCommittedRepositoryBytes(fixture.dataSource,
                        committedRepository.revision().number(), intactRepositoryBytes);
            }
            await(() -> authorityState.state() == AuthorityState.OPERATIONAL
                            && authorityState.activeRevision() != null
                            && authorityState.activeRevision().number() == 1,
                    Duration.ofSeconds(30), "Satellite reactivation after authoritative bytes are restored");
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            PolicyRepositoryContent changed = withRoleRetrievalScope(
                    withChangeGrant(loadFoundationPolicyRepository()));
            UUID pendingReleaseOperation = UUID.randomUUID();
            withholdNextReleaseAcknowledgement.set(true);
            JGroupsCentralManagementClient activeManagementClient = managementClient;
            assertThrows(CentralManagementFailureException.class, () -> activeManagementClient.load(changed,
                    pendingReleaseOperation, 1, signedAdministratorPassport));
            Occurrence withheldOccurrence = withheldReleaseOccurrence.get();
            assertTrue(withheldOccurrence != null);
            assertEquals(pendingReleaseOperation + ":2", withheldOccurrence.context());
            assertEquals(2, fixture.store.latestCommitted().orElseThrow().revision().number());
            assertEquals(1, fixture.store.current().orElseThrow().revision().number(),
                    "unconfirmed revision 2 must not become effective");
            assertEquals(1, managementClient.currentSnapshot(signedAdministratorPassport).revision().number(),
                    "Central snapshot publication must remain on revision 1 until audit reconciliation");
            assertEquals(AuthorityState.OPERATIONAL, authorityState.state());
            assertEquals(1, authorityState.activeRevision().number(),
                    "Satellite currency and distribution must remain on revision 1");
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            assertEquals(ReasonCode.NO_ROLE_RETRIEVAL_SCOPE,
                    localAuthoriser.authoriseWithRetrievalScope(signedPatientPassport, fixture.request())
                            .decision().reason(), "unconfirmed revision 2 scope must not become effective");

            assertEquals(2, managementClient.load(changed, pendingReleaseOperation, 1,
                    signedAdministratorPassport).number());
            Occurrence acceptedOccurrence = acceptedReleaseOccurrence.get();
            assertTrue(acceptedOccurrence != null);
            try (var connection = fixture.dataSource.getConnection();
                 var statement = connection.prepareStatement(
                         "SELECT operation_id, acknowledged_occurrence_id FROM themis_policy_revision_eligibility "
                                 + "WHERE revision_number = 2");
                 var rows = statement.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(pendingReleaseOperation, rows.getObject("operation_id", UUID.class));
                assertEquals(acceptedOccurrence.occurrenceId(),
                        rows.getObject("acknowledged_occurrence_id", UUID.class));
            }
            await(() -> authorityState.state() == net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState.OPERATIONAL
                            && authorityState.activeRevision() != null
                            && authorityState.activeRevision().number() == 2,
                    Duration.ofSeconds(30), "Satellite activation of the next full revision");
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request(CHANGE)).outcome());
            var activatedScope = localAuthoriser.authoriseWithRetrievalScope(
                    signedPatientPassport, fixture.request());
            assertEquals(DecisionOutcome.PERMIT, activatedScope.decision().outcome());
            assertEquals(Set.of(LOGGING_ORIGIN), activatedScope.retrievalScope().orElseThrow().originatingNodeIds());
            assertEquals(SCOPE_START, activatedScope.retrievalScope().orElseThrow().fromInclusive());
            assertEquals(SCOPE_END, activatedScope.retrievalScope().orElseThrow().toExclusive());
            assertEquals(authorityState.activeRevision(), activatedScope.decision().repositoryRevision());
            byte[] revisionTwoCanonicalContent = fixture.store.current().orElseThrow().canonicalContent();

            PolicyRepositoryContent intervalChanged = withRoleRetrievalScope(changed, Set.of(LOGGING_ORIGIN),
                    SCOPE_START.plus(Duration.ofDays(30)), SCOPE_END);
            UUID intervalChangeOperation = UUID.randomUUID();
            withholdNextReleaseAcknowledgement.set(true);
            assertThrows(CentralManagementFailureException.class, () -> activeManagementClient.load(intervalChanged,
                    intervalChangeOperation, 2, signedAdministratorPassport));
            assertEquals(3, fixture.store.latestCommitted().orElseThrow().revision().number());
            assertEquals(2, fixture.store.current().orElseThrow().revision().number());
            var beforeIntervalActivation = localAuthoriser.authoriseWithRetrievalScope(
                    signedPatientPassport, fixture.request());
            assertEquals(DecisionOutcome.PERMIT, beforeIntervalActivation.decision().outcome());
            assertEquals(SCOPE_START, beforeIntervalActivation.retrievalScope().orElseThrow().fromInclusive());
            assertEquals(2, beforeIntervalActivation.decision().repositoryRevision().number());
            assertEquals(3, managementClient.load(intervalChanged, intervalChangeOperation, 2,
                    signedAdministratorPassport).number());
            await(() -> authorityState.state() == AuthorityState.OPERATIONAL
                            && authorityState.activeRevision() != null
                            && authorityState.activeRevision().number() == 3,
                    Duration.ofSeconds(30), "Satellite activation of the revised Role time interval");
            var afterIntervalActivation = localAuthoriser.authoriseWithRetrievalScope(
                    signedPatientPassport, fixture.request());
            assertEquals(DecisionOutcome.PERMIT, afterIntervalActivation.decision().outcome());
            assertEquals(SCOPE_START.plus(Duration.ofDays(30)),
                    afterIntervalActivation.retrievalScope().orElseThrow().fromInclusive());
            assertEquals(3, afterIntervalActivation.decision().repositoryRevision().number());
            byte[] supersededRevisionBytes;
            try (var connection = fixture.dataSource.getConnection();
                 var statement = connection.prepareStatement(
                         "SELECT canonical_content FROM themis_policy_revision WHERE revision_number = ?")) {
                statement.setLong(1, 2);
                try (var rows = statement.executeQuery()) {
                    assertTrue(rows.next(), "superseded policy revision 2 must remain retained");
                    supersededRevisionBytes = rows.getBytes("canonical_content");
                    assertFalse(rows.next(), "revision number is unique");
                }
            }
            assertArrayEquals(revisionTwoCanonicalContent, supersededRevisionBytes,
                    "activating revision 3 must not rewrite superseded revision 2 bytes");
            assertEquals(SCOPE_START, fixture.repositoryCodec.decode(supersededRevisionBytes)
                    .roleRetrievalScopes().get("role.patient-reader").fromInclusive());

            auditUnavailable.set(true);
            assertThrows(CentralManagementFailureException.class,
                    () -> activeManagementClient.currentSnapshot(signedAdministratorPassport));
            assertEquals(3, fixture.store.current().orElseThrow().revision().number(),
                    "loss of new audit capture must not invalidate previously eligible authority");
            assertEquals(3, authorityState.activeRevision().number(),
                    "Satellite currency must retain its already verified eligible revision");
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            auditUnavailable.set(false);
            assertEquals(3, activeManagementClient.currentSnapshot(signedAdministratorPassport).revision().number());
            SignedSnapshot obsoleteSnapshot = fixture.snapshotSigner.sign(loadFoundationPolicyRepository(), 1);
            assertFalse(authorityState.activateSnapshot(obsoleteSnapshot, snapshotVerifier));
            assertEquals(AuthorityState.BLOCKED, authorityState.state());
            int denialsBeforeReactivation = deniedControlOperations.get();
            long reactivationDeadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
            while (System.nanoTime() < reactivationDeadline
                    && (authorityState.state() != AuthorityState.OPERATIONAL
                    || authorityState.activeRevision() == null
                    || authorityState.activeRevision().number() != 3)) {
                Thread.sleep(100);
            }
            if (authorityState.state() != AuthorityState.OPERATIONAL
                    || authorityState.activeRevision() == null || authorityState.activeRevision().number() != 3) {
                throw new IllegalStateException("Current snapshot handover remained blocked: registered="
                        + authorityState.registered() + ", lastKnown=" + authorityState.lastKnownRevision()
                        + ", activeRevision=" + authorityState.activeRevision()
                        + ", newPolicyDenials=" + (deniedControlOperations.get() - denialsBeforeReactivation));
            }
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request(CHANGE)).outcome());

            PolicyRepositoryContent withoutSatelliteAccess = ThemisCentralSatelliteSupport
                    .withoutSatelliteAccess(changed);
            assertEquals(4, managementClient.load(withoutSatelliteAccess, UUID.randomUUID(), 3,
                    signedAdministratorPassport).number());
            await(() -> authorityState.state() == AuthorityState.UNREGISTERED
                            && deniedControlOperations.get() > 0,
                    Duration.ofSeconds(30), "Satellite withdrawal after current control permission removal");
            assertTrue(fixture.eligibility.isEligible(satelliteIdentity, "role.themis-satellite-agent",
                    fixture.repositoryCodec.decode(fixture.store.current().orElseThrow().canonicalContent())));

            assertEquals(5, managementClient.load(intervalChanged, UUID.randomUUID(), 4,
                    signedAdministratorPassport).number());
            await(() -> authorityState.state() == AuthorityState.OPERATIONAL
                            && authorityState.activeRevision() != null
                            && authorityState.activeRevision().number() == 5,
                    Duration.ofSeconds(30), "Satellite re-registration after policy permission restoration");
            assertEquals(DecisionOutcome.PERMIT,
                    activeSatellite.authorise(signedPatientPassport, fixture.request(CHANGE)).outcome());

            SignedPassport operatorPassport = managementClient.changeSelectedRole(signedPatientPassport,
                    keycloak.userEvidence, "role.themis-operator", Duration.ofMinutes(30));
            await(() -> authorityState.check(signedPatientPassport.passport()) == PassportCurrencyStatus.REVOKED,
                    Duration.ofSeconds(30), "Satellite receipt of the selected-Role replacement");
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            SignedPassport switchedBack = managementClient.changeSelectedRole(operatorPassport,
                    keycloak.userEvidence, "role.patient-reader", Duration.ofMinutes(30));
            await(() -> authorityState.check(operatorPassport.passport()) == PassportCurrencyStatus.REVOKED,
                    Duration.ofSeconds(30), "Satellite receipt of the switch-back replacement");
            assertEquals(PassportCurrencyStatus.REVOKED, authorityState.check(signedPatientPassport.passport()));
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            await(() -> activeSatellite.authorise(switchedBack, fixture.request()).permits(),
                    Duration.ofSeconds(30), "Satellite activation of the replacement Passport currency");

            String policyDigest = fixture.repositoryCodec.sha256(fixture.store.current().map(stored ->
                    fixture.repositoryCodec.decode(stored.canonicalContent())).orElseThrow());
            managementClient.withdrawRole(signedAdministratorPassport, patientIdentity.identityId(),
                    "role.patient-reader", "LIVE_TEST_PATIENT_ROLE_WITHDRAWAL");
            await(() -> !activeSatellite.authorise(switchedBack, fixture.request()).permits(),
                    Duration.ofSeconds(30), "Satellite receipt of Patient Role withdrawal");
            SignedPassport currentAdministrator = managementClient.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(30));
            managementClient.grantRole(currentAdministrator, patientIdentity.identityId(), "role.patient-reader");
            assertEquals(PassportCurrencyStatus.REVOKED, authorityState.check(signedPatientPassport.passport()));
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(signedPatientPassport, fixture.request()).outcome());
            assertEquals(policyDigest, fixture.repositoryCodec.sha256(fixture.store.current().map(stored ->
                    fixture.repositoryCodec.decode(stored.canonicalContent())).orElseThrow()));
            SignedPassport restoredReader = managementClient.issue(keycloak.userEvidence, "role.patient-reader",
                    Duration.ofMinutes(30));
            await(() -> activeSatellite.authorise(restoredReader, fixture.request()).permits(),
                    Duration.ofSeconds(30), "Satellite acceptance after eligibility restoration");
            managementClient.revoke(restoredReader, keycloak.userEvidence, "LIVE_TEST_EXPLICIT_REVOCATION");
            await(() -> authorityState.check(restoredReader.passport()) == PassportCurrencyStatus.REVOKED,
                    Duration.ofSeconds(30), "Satellite receipt of explicit Passport revocation");
            assertEquals(DecisionOutcome.DENY,
                    activeSatellite.authorise(restoredReader, fixture.request()).outcome());

            currentAdministrator = managementClient.issue(keycloak.administratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(30));
            deniedControlOperations.set(0);
            managementClient.withdrawRole(currentAdministrator, satelliteIdentity.identityId(),
                    "role.themis-satellite-agent", "LIVE_TEST_SATELLITE_ROLE_WITHDRAWAL");
            await(() -> authorityState.state() == AuthorityState.UNREGISTERED
                            && deniedControlOperations.get() > 0,
                    Duration.ofSeconds(30), "Satellite withdrawal and denied re-registration");

            if (satellite != null) {
                satellite.close();
                satellite = null;
            }
            String currentAdministratorEvidence = keycloak.authenticate("themis-live-admin",
                    "themis-live-admin-password");
            String currentSatelliteEvidence = keycloak.authenticate("themis-live-user", "themis-live-password");
            currentAdministrator = managementClient.issue(currentAdministratorEvidence,
                    "role.themis-administrator", Duration.ofMinutes(30));
            managementClient.grantRole(currentAdministrator, satelliteIdentity.identityId(),
                    "role.themis-satellite-agent");
            ThemisCentralSatelliteSupport.assertJGroupsMemberCannotActivate(SATELLITE_ID,
                    currentSatelliteEvidence, "themis-live-cluster", incompatibleTrustConfig, fixture);
            if (managementClient != null) {
                managementClient.close();
                managementClient = null;
            }
            centralB.close();
            centralB = null;
            centralA.close();
            centralA = null;
            ThemisCentralSatelliteIntegritySupport.assertSatelliteUnavailableWhenLiveKeycloakIsDown(keycloak,
                    fixture, SATELLITE_ID, "themis-identity-unavailable-cluster",
                    ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts),
                    ThemisCentralSatelliteIntegritySupport.reservePort(reservedPorts), keyStore, storePassword,
                    heartbeatSigner, satelliteIdentity);
        } finally {
            if (managementClient != null) {
                managementClient.close();
            }
            if (satellite != null) {
                satellite.close();
            }
            if (centralB != null) {
                centralB.close();
            }
            if (centralA != null) {
                centralA.close();
            }
            database.stop();
            keycloak.close();
        }
    }

    private static net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage dispatch(
            CentralManagementEndpoint endpoint, CentralManagementMessageCodec codec,
            net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage request) {
        AtomicReference<byte[]> response = new AtomicReference<>();
        endpoint.handle(codec.encode(request), response::set);
        byte[] bytes = response.get();
        if (bytes == null) {
            throw new IllegalStateException("management endpoint did not return a response");
        }
        return codec.decode(bytes);
    }

    private static PolicyRepositoryContent withRoleRetrievalScope(PolicyRepositoryContent source) {
        return withRoleRetrievalScope(source, Set.of(LOGGING_ORIGIN), SCOPE_START, SCOPE_END);
    }

    private static PolicyRepositoryContent withRoleRetrievalScope(PolicyRepositoryContent source,
                                                                  Set<UUID> origins,
                                                                  Instant fromInclusive,
                                                                  Instant toExclusive) {
        return new PolicyRepositoryContent(source.softwareRelease(), source.policies(), source.profileItems(),
                source.profiles(), source.roles(), Map.of("role.patient-reader", new RoleRetrievalScope(
                        origins, fromInclusive, toExclusive)));
    }




}