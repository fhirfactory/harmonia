/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import static net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.DataSourceFixture;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/** Reusable live management, integrity and eligibility assertions for the two-Central scenario. */
final class SatelliteReleaseChecks {
    static final UUID LOGGING_ORIGIN = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
    static final Instant SCOPE_START = Instant.parse("2020-01-01T00:00:00Z");
    static final Instant SCOPE_END = Instant.parse("2035-01-01T00:00:00Z");

    /** Drive management under a restricted grant, keeping ordinary issuance withheld. */
    static void restrictedManagement(DataSourceFixture fixture, KeycloakProviderFixture keycloak,
            JGroupsCentralManagementClient managementClient, SignedPassport signedAdministratorPassport) throws Exception {
            net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource splitPermission =
                    net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.scoped(
                            () -> false, () -> true, operation -> Set.of(
                                    EssentialOperation.POLICY_SNAPSHOT, EssentialOperation.PASSPORT_RENEWAL,
                                    EssentialOperation.PASSPORT_REVOCATION).contains(operation));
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

    }

    /** Verify current Passport enforcement and block publication during authoritative corruption. */
    static void integrity(DataSourceFixture fixture, ThemisCentralSatelliteIntegritySupport.CentralGates repositoryGates,
            AtomicInteger globalHoldRequests, VerifiedIdentity patientIdentity, SignedPassport signedPatientPassport,
            SatelliteAuthorityState authorityState, SatelliteLocalAuthoriser localAuthoriser, SatelliteAgent activeSatellite)
            throws Exception {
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
    }

    /** A withheld release remains ineligible until a replay confirms the original occurrence. */
    static PolicyRepositoryContent release(DataSourceFixture fixture, JGroupsCentralManagementClient managementClient,
            AtomicBoolean withholdNextReleaseAcknowledgement, AtomicReference<Occurrence> withheldReleaseOccurrence,
            AtomicReference<Occurrence> acceptedReleaseOccurrence, SignedPassport signedAdministratorPassport,
            SignedPassport signedPatientPassport, SatelliteAuthorityState authorityState,
            SatelliteLocalAuthoriser localAuthoriser, SatelliteAgent activeSatellite) throws Exception {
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
            assertEquals(withheldOccurrence, acceptedOccurrence);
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
        return changed;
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

    static PolicyRepositoryContent withRoleRetrievalScope(PolicyRepositoryContent source) {
        return withRoleRetrievalScope(source, Set.of(LOGGING_ORIGIN), SCOPE_START, SCOPE_END);
    }

    static PolicyRepositoryContent withRoleRetrievalScope(PolicyRepositoryContent source,
                                                                  Set<UUID> origins,
                                                                  Instant fromInclusive,
                                                                  Instant toExclusive) {
        return new PolicyRepositoryContent(source.softwareRelease(), source.policies(), source.profileItems(),
                source.profiles(), source.roles(), Map.of("role.patient-reader", new RoleRetrievalScope(
                        origins, fromInclusive, toExclusive)));
    }

}
