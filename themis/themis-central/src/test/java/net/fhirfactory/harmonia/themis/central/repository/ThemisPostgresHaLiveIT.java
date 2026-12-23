/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapOutcomeUncertainException;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityProvisioner;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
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
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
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
/** Live primary/standby PostgreSQL HA and two Central service instances sharing the authoritative head. */
class ThemisPostgresHaLiveIT {
    private static final String DB_NAME = "themis";
    private static final String DB_USER = "themis";
    private static final String DB_PASSWORD = "themis-live-password";
    private static final String REPLICATION_PASSWORD = "replication-password";
    private static final Instant FIXED_NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Topic REPOSITORY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "System:1=Harmonia.Resource:1=PolicyRepository");
    private static final InformationUnitReference REPOSITORY_IU = new InformationUnitReference(REPOSITORY_CONCEPT,
            UUID.fromString("cf48ca73-a6cc-45d2-8e61-30acb97c4179"), 1);

    @Test
    @DisplayName("THEMIS-REPO-0001, THEMIS-REPO-0002.01-.06, THEMIS-REPO-0003.01-.03, "
            + "THEMIS-REPO-0004/.0005/.0006.01/.02, THEMIS-AUDIT-0001.01/.0002.01, "
            + "THEMIS-BOOT-0002/.0004, THEMIS-JOURNAL-0001.05/.0002.02, "
            + "THEMIS-REPO-0007")
    void activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion(
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path evidenceDirectory) throws Exception {
        Network network = Network.newNetwork();
        GenericContainer<?> primary = null;
        GenericContainer<?> standby = null;
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            primary = primaryContainer(network);
            primary.start();
            configureReplication(primary);
            DataSource primaryDataSource = dataSource(primary);
            standby = standbyContainer(network);
            standby.start();
            awaitSynchronousStandby(primaryDataSource);

            PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(new CanonicalJsonCodec());
            PolicyValidator validator = new PolicyValidator();
            JdbcPolicyRepositoryStore firstStore = new JdbcPolicyRepositoryStore(primaryDataSource);
            JdbcPolicyRepositoryStore secondStore = new JdbcPolicyRepositoryStore(dataSource(primary));
            JdbcPassportLedger passportLedger = new JdbcPassportLedger(primaryDataSource);
            JdbcIdentityRoleEligibility roleEligibility = new JdbcIdentityRoleEligibility(primaryDataSource);
            firstStore.initialize();
            passportLedger.initialize();
            roleEligibility.initialize();
            PolicyRepositoryContent initial = repositoryContent("manager-v1");
            var time = Clock.fixed(Instant.now().truncatedTo(ChronoUnit.MICROS), ZoneOffset.UTC);
            var identityVerifier = (net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier) evidence ->
                    new VerifiedIdentity("issuer", evidence, time.instant());
            VerifiedIdentity bootstrapIdentity = identityVerifier.verify("live-bootstrap");
            Topic bootstrapFunction = Topic.fromCanonicalName("Function=BOOTSTRAP_LOAD");
            Topic bootstrapRoleGrant = Topic.fromCanonicalName("Function=BOOTSTRAP_ROLE_GRANT");
            var bootstrapRegistry = new InMemoryAuthorisationContextRegistry();
            bootstrapRegistry.register(new AuthorisationContext("bootstrap.initial.load",
                    REPOSITORY_CONCEPT, bootstrapFunction));
            bootstrapRegistry.register(new AuthorisationContext("bootstrap.role.grant",
                    REPOSITORY_CONCEPT, bootstrapRoleGrant));
            var bootstrapContextFacts = new RegisteredRequestContextFactsProvider(bootstrapRegistry,
                    (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, REPOSITORY_CONCEPT,
                            contextId.equals("bootstrap.role.grant") ? bootstrapRoleGrant : bootstrapFunction,
                            request.associatedInstant(),
                            request.associatedLocation()));
            var bootstrapIuFacts = (net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts) reference ->
                    new InformationUnitFacts(FactsStatus.VERIFIED, REPOSITORY_IU, List.of());
            var bootstrapAdjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                    new RequestValidator(bootstrapIuFacts, bootstrapContextFacts), new CompleteItemAdjudicator(), time);
            PolicyRepositoryContent bootstrapPolicy = PostgresHaTestSupport.bootstrapPolicy();
            FileOccurrenceJournal journal = new FileOccurrenceJournal(
                    evidenceDirectory.resolve("protected/themis-bootstrap-occurrences.jsonl"),
                    new byte[32], new CanonicalJsonCodec());
            AtomicInteger bootstrapJournalAppendCount = new AtomicInteger();
            OccurrenceJournal uncertainBootstrapJournal = new OccurrenceJournal() {
                @Override
                public void append(Occurrence occurrence) throws JournalException {
                    boolean completion = occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_COMMITTED_")
                            || occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_RECONCILED_");
                    if (completion && bootstrapJournalAppendCount.incrementAndGet() == 1) {
                        throw new JournalException("controlled post-commit bootstrap completion loss");
                    }
                    journal.append(occurrence);
                }

                @Override
                public List<Occurrence> replay() throws JournalException {
                    return journal.replay();
                }
            };
            BootstrapAuthority bootstrapAuthority = new BootstrapAuthority(identityVerifier,
                    Set.of(bootstrapIdentity.identityId()), bootstrapPolicy, "bootstrap-role", bootstrapAdjudicator,
                    firstStore, repositoryCodec, validator, uncertainBootstrapJournal,
                    (signal, reason) -> { }, () -> true, time);
            ThemisBootstrapRepositoryLoader bootstrapLoader = new ThemisBootstrapRepositoryLoader(
                    bootstrapAuthority, firstStore, repositoryCodec, validator, uncertainBootstrapJournal,
                    occurrence -> true, (signal, reason) -> { }, time);
            AuthorisationRequest bootstrapRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "bootstrap.initial.load", List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT,
                    List.of(), REPOSITORY_IU, bootstrapFunction, time.instant(), "bootstrap-deployment-mount")));
            UUID initialOperationId = UUID.randomUUID();
            BootstrapOutcomeUncertainException uncertainBootstrap = assertThrows(
                    BootstrapOutcomeUncertainException.class, () -> bootstrapLoader.loadInitial(initial,
                            initialOperationId, "live-bootstrap", bootstrapRequest));
            assertEquals(initialOperationId, uncertainBootstrap.operationId());
            assertTrue(firstStore.current().isEmpty(),
                    "committed Bootstrap authority must remain unpublished before eligibility confirmation");
            assertEquals(initialOperationId, firstStore.latestCommitted().orElseThrow().operationId());
            assertEquals(1, journal.replay().size());
            AuthorisationRequest bootstrapRetryRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "bootstrap.initial.load", List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT,
                    List.of(), REPOSITORY_IU, bootstrapFunction, time.instant(), "bootstrap-deployment-mount")));
            RepositoryRevision initialRevision = bootstrapLoader.loadInitial(initial, initialOperationId,
                    "live-bootstrap", bootstrapRetryRequest);
            assertEquals(1, initialRevision.number());
            assertEquals(1, firstStore.current().orElseThrow().revision().number());
            assertEquals(2, bootstrapJournalAppendCount.get());
            try (Connection connection = primaryDataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT count(*) FROM themis_policy_revision");
                 var rows = statement.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(1, rows.getLong(1));
            }
            AuthorisationRequest bootstrapRoleRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "bootstrap.role.grant", List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT,
                    List.of(), REPOSITORY_IU, bootstrapRoleGrant, time.instant(), "bootstrap-deployment-mount")));
            BootstrapRoleEligibilityProvisioner roleProvisioner = new BootstrapRoleEligibilityProvisioner(
                    identityVerifier, bootstrapAuthority, roleEligibility, firstStore, repositoryCodec,
                    validator, uncertainBootstrapJournal, (signal, reason) -> { }, time);
            VerifiedIdentity managerIdentity = identityVerifier.verify("live-manager");
            VerifiedIdentity secondaryIdentity = identityVerifier.verify("live-secondary");
            roleProvisioner.provision("live-bootstrap", "live-manager", "manager", bootstrapRoleRequest);
            long operatorAssignedEpoch = roleProvisioner.provision("live-bootstrap", "live-operator", "operator",
                    new AuthorisationRequest(UUID.randomUUID(), "bootstrap.role.grant",
                            List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT, List.of(), REPOSITORY_IU,
                                    bootstrapRoleGrant, time.instant(), "bootstrap-deployment-mount"))));
            assertEquals(passportLedger.currentAuthorityEpoch(), operatorAssignedEpoch);
            bootstrapAuthority.completeBootstrap();
            assertEquals(BootstrapState.OPERATIONAL, bootstrapAuthority.state());
            assertEquals(7, journal.replay().size());

            PostgresHaTestSupport.KeyMaterial keys = PostgresHaTestSupport.createKeys();
            var signatureService = new Ed25519SignatureService();
            var passportCodec = new PassportCodec(new CanonicalJsonCodec());
            var passportSigner = new PassportSigner(keys.privateKey(), "central-live-key", passportCodec,
                    signatureService);
            var trustAnchors = new TrustAnchors(Map.of("central-live-key", keys.publicKey()));
            var passportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec,
                    signatureService, passportLedger, time);
            PassportService passportService = new PassportService(identityVerifier,
                    roleEligibility, firstStore, repositoryCodec, validator, passportLedger,
                    passportSigner, passportVerifier, occurrence -> true, (signal, reason) -> { },
                    time, Duration.ofHours(1));
            SignedPassport signedManager = passportService.issue("live-manager", "manager", Duration.ofMinutes(45));
            var snapshotSigner = new SnapshotSigner(keys.privateKey(), "central-live-key", repositoryCodec,
                    validator, signatureService);
            var operationCatalogue = new InfrastructureOperationCatalogue(new AuthorisationDictionaryGenerator(
                    new CanonicalJsonCodec(), repositoryCodec, validator));
            var operationPolicy = new CentralOperationPolicy(operationCatalogue, validator, time,
                    "central-ha", Set.of("satellite-ha"));
            var policyAuthorizer = new PolicyBasedRepositoryOperationAuthorizer(
                    operationPolicy.adjudicator(), operationPolicy);
            var serviceA = new PolicyRepositoryManagementService(firstStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });
            var serviceB = new PolicyRepositoryManagementService(secondStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });
            IdentityRoleAssignmentService roleAssignments = new IdentityRoleAssignmentService(roleEligibility,
                    firstStore, repositoryCodec, validator, passportVerifier, policyAuthorizer,
                    occurrence -> true, (signal, reason) -> { }, time);

            PolicyRepositoryContent unassignedCandidate = repositoryContent("unassigned-role-load");
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.load(unassignedCandidate,
                    UUID.randomUUID(), 1, null));
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.currentSnapshot(null));
            SignedPassport operatorPassport = passportService.issue("live-operator", "operator", Duration.ofMinutes(30));
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.load(unassignedCandidate,
                    UUID.randomUUID(), 1, operatorPassport));
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.currentSnapshot(operatorPassport));
            roleAssignments.grant(signedManager, secondaryIdentity.identityId(), "operator");
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.load(unassignedCandidate,
                    UUID.randomUUID(), 1, signedManager));
            assertThrows(CentralAccessDeniedException.class, () -> serviceA.currentSnapshot(signedManager));
            SignedPassport currentManager = passportService.issue("live-manager", "manager", Duration.ofMinutes(45));

            PolicyRepositoryContent candidateA = repositoryContent("manager-v2-a");
            PolicyRepositoryContent candidateB = repositoryContent("manager-v2-b");
            assertThrows(CentralAccessDeniedException.class,
                    () -> serviceA.load(candidateA, UUID.randomUUID(), 1, null));
            assertEquals(1, firstStore.current().orElseThrow().revision().number());
            UUID operationA = UUID.randomUUID();
            UUID operationB = UUID.randomUUID();
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);
            Future<CommitAttempt> first = workers.submit(() -> tryCommit(serviceA, candidateA, operationA,
                    currentManager, ready, start));
            Future<CommitAttempt> second = workers.submit(() -> tryCommit(serviceB, candidateB, operationB,
                    currentManager, ready, start));
            assertTrue(ready.await(10, java.util.concurrent.TimeUnit.SECONDS));
            start.countDown();
            CommitAttempt firstAttempt = first.get(45, java.util.concurrent.TimeUnit.SECONDS);
            CommitAttempt secondAttempt = second.get(45, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(firstAttempt.committed() ^ secondAttempt.committed(),
                    "exactly one active Central instance should commit against the same expected head");
            CommitAttempt losingAttempt = firstAttempt.committed() ? secondAttempt : firstAttempt;
            PolicyRepositoryContent losingCandidate = firstAttempt.committed() ? candidateB : candidateA;
            CommitAttempt winningAttempt = firstAttempt.committed() ? firstAttempt : secondAttempt;
            PolicyRepositoryContent winningCandidate = firstAttempt.committed() ? candidateA : candidateB;
            RepositoryRevision revisionTwo = firstStore.current().orElseThrow().revision();
            assertEquals(2, revisionTwo.number());
            UUID unconfirmedOperation = UUID.randomUUID();
            AtomicInteger unconfirmedAuditCalls = new AtomicInteger();
            PolicyRepositoryContent unconfirmedCandidate = repositoryContent("manager-v3-unconfirmed");
            var unconfirmedService = new PolicyRepositoryManagementService(firstStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner,
                    occurrence -> unconfirmedAuditCalls.incrementAndGet() == 1, (signal, reason) -> { });
            RepositoryAuditUnconfirmedException unconfirmed = assertThrows(RepositoryAuditUnconfirmedException.class,
                    () -> unconfirmedService.load(unconfirmedCandidate,
                            unconfirmedOperation, revisionTwo.number(), currentManager));
            assertEquals(3, unconfirmed.committedRevision().number());
            assertEquals(3, firstStore.latestCommitted().orElseThrow().revision().number());
            assertEquals(2, firstStore.current().orElseThrow().revision().number(),
                    "the previous eligible revision must remain effective during reconciliation");
            assertEquals(revisionTwo, serviceB.currentSnapshot(currentManager).revision(),
                    "the peer Central must publish the same effective revision");
            PolicyRepositoryContent blockedCandidate = repositoryContent("manager-v3-blocked-by-pending");
            assertThrows(RevisionEligibilityPendingException.class, () -> firstStore.commit(
                    repositoryCodec.encode(blockedCandidate), repositoryCodec.sha256(blockedCandidate),
                    UUID.randomUUID(), currentManager.passport().identityId(), revisionTwo.number()));
            AtomicReference<Occurrence> acknowledgedCompletion = new AtomicReference<>();
            var reconciliationService = new PolicyRepositoryManagementService(firstStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner, occurrence -> {
                        if (occurrence.outcomeCode().equals("POLICY_REPOSITORY_LOAD_COMMITTED")) {
                            acknowledgedCompletion.set(occurrence);
                        }
                        return true;
                    }, (signal, reason) -> { });
            RepositoryRevision revisionThree = reconciliationService.load(unconfirmedCandidate, unconfirmedOperation,
                    revisionTwo.number(), currentManager);
            Occurrence acceptedOccurrence = acknowledgedCompletion.get();
            assertTrue(acceptedOccurrence != null, "the controlled audit port must observe the exact replayed occurrence");
            assertThrows(EligibilityCorrelationException.class, () -> firstStore.confirmEligibility(UUID.randomUUID(),
                    revisionThree, UUID.randomUUID()));
            assertThrows(EligibilityCorrelationException.class, () -> firstStore.confirmEligibility(unconfirmedOperation,
                    new RepositoryRevision(revisionThree.number(), "f".repeat(64)), UUID.randomUUID()));
            assertEquals(EligibilityConfirmationResult.ALREADY_CONFIRMED, firstStore.confirmEligibility(
                    unconfirmedOperation, revisionThree, acceptedOccurrence.occurrenceId()));
            try (Connection connection = primaryDataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT operation_id, acknowledged_occurrence_id FROM themis_policy_revision_eligibility "
                                 + "WHERE revision_number = ?")) {
                statement.setLong(1, revisionThree.number());
                try (var rows = statement.executeQuery()) {
                    assertTrue(rows.next());
                    assertEquals(unconfirmedOperation, rows.getObject("operation_id", UUID.class));
                    assertEquals(acceptedOccurrence.occurrenceId(),
                            rows.getObject("acknowledged_occurrence_id", UUID.class));
                    assertFalse(rows.next(), "idempotent acknowledgement replay must not create another eligibility row");
                }
            }
            assertEquals(revisionThree, serviceB.currentSnapshot(currentManager).revision(),
                    "the peer Central must observe the atomic eligible transition");
            assertEquals(revisionTwo, firstStore.commit(repositoryCodec.encode(winningCandidate),
                    repositoryCodec.sha256(winningCandidate), winningAttempt.operationId(),
                    currentManager.passport().identityId(), 0));
            assertEquals(revisionTwo, firstStore.commit(repositoryCodec.encode(winningCandidate),
                    repositoryCodec.sha256(winningCandidate), winningAttempt.operationId(),
                    currentManager.passport().identityId(), 0));
            assertThrows(OperationIdConflictException.class, () -> firstStore.commit(
                    repositoryCodec.encode(winningCandidate), repositoryCodec.sha256(winningCandidate),
                    winningAttempt.operationId(), "oidc:" + "f".repeat(64), 0));
            PolicyRepositoryContent changedOperationContent = repositoryContent("replayed-operation-content-change");
            assertThrows(OperationIdConflictException.class, () -> firstStore.commit(
                    repositoryCodec.encode(changedOperationContent), repositoryCodec.sha256(changedOperationContent),
                    winningAttempt.operationId(), currentManager.passport().identityId(), 0));

            RepositoryRevision revisionFour = serviceA.load(losingCandidate, losingAttempt.operationId(),
                    revisionThree.number(), currentManager);
            assertEquals(4, revisionFour.number());
            RepositoryRevision faultRecoveryHead = RepositoryCommitFailurePlan.execute(primaryDataSource,
                    repositoryCodec, revisionFour.number(), repositoryContent("manager-v4-ack-lost"),
                    repositoryContent("manager-v5-precommit-failure"),
                    repositoryContent("manager-v5-committed-lookup-unknown"),
                    repositoryContent("manager-v6-uncommitted-lookup-unknown"));
            assertEquals(6, faultRecoveryHead.number());
            PostgresHaTestSupport.verifyAuditBoundaries(primaryDataSource, firstStore, repositoryCodec, validator,
                    passportVerifier, snapshotSigner, roleEligibility, passportLedger, passportSigner,
                    identityVerifier, policyAuthorizer, currentManager, time);
            var signedSnapshot = serviceB.currentSnapshot(currentManager);
            assertEquals(faultRecoveryHead, signedSnapshot.revision());
            new CryptographicSnapshotVerifier(() -> trustAnchors, repositoryCodec, validator, signatureService)
                    .verify(signedSnapshot);
            assertSynchronousStandby(primaryDataSource);

            primary.stop();
            promoteStandby(standby);
            DataSource promotedDataSource = dataSource(standby);
            awaitWritable(promotedDataSource);
            JdbcPolicyRepositoryStore promotedStore = new JdbcPolicyRepositoryStore(promotedDataSource);
            JdbcPassportLedger promotedLedger = new JdbcPassportLedger(promotedDataSource);
            RepositoryRevision recovered = promotedStore.current().orElseThrow().revision();
            assertEquals(faultRecoveryHead, recovered);
            var promotedPassportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec,
                    signatureService, promotedLedger, time);
            JdbcIdentityRoleEligibility promotedRoleEligibility = new JdbcIdentityRoleEligibility(promotedDataSource);
            promotedRoleEligibility.initialize();
            var promotedService = new PolicyRepositoryManagementService(promotedStore, repositoryCodec, validator,
                    promotedPassportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });
            assertEquals(faultRecoveryHead, promotedService.currentSnapshot(currentManager).revision());
            IdentityRoleAssignmentService assignments = new IdentityRoleAssignmentService(promotedRoleEligibility,
                    promotedStore, repositoryCodec, validator, promotedPassportVerifier, policyAuthorizer,
                    occurrence -> true, (signal, reason) -> { }, time);
            VerifiedIdentity targetIdentity = identityVerifier.verify("live-target");
            long assignedEpoch = assignments.grant(currentManager, targetIdentity.identityId(), "manager");
            assertEquals(promotedLedger.currentAuthorityEpoch(), assignedEpoch);
            PassportService promotedPassportService = new PassportService(identityVerifier,
                    promotedRoleEligibility, promotedStore, repositoryCodec, validator, promotedLedger,
                    passportSigner, promotedPassportVerifier, occurrence -> true,
                    (signal, reason) -> { }, time, Duration.ofHours(1));
            SignedPassport updatedManager = promotedPassportService.issue("live-manager", "manager",
                    Duration.ofMinutes(30));
            SignedPassport targetPassport = promotedPassportService.issue("live-target", "manager",
                    Duration.ofMinutes(30));
            long withdrawnEpoch = assignments.withdraw(updatedManager, targetIdentity.identityId(), "manager",
                    "LIVE_ROLE_WITHDRAWAL");
            assertEquals(promotedLedger.currentAuthorityEpoch(), withdrawnEpoch);
            assertEquals(PassportCurrencyStatus.STALE, promotedLedger.check(targetPassport.passport()));
            assertFalse(promotedRoleEligibility.isEligible(targetIdentity, "manager", repositoryContent("current")));
        } finally {
            workers.shutdownNow();
            if (standby != null) {
                standby.stop();
            }
            if (primary != null) {
                primary.stop();
            }
            network.close();
        }
    }

    private static PostgreSQLContainer primaryContainer(Network network) {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network)
                .withNetworkAliases("themis-primary")
                .withDatabaseName(DB_NAME)
                .withUsername(DB_USER)
                .withPassword(DB_PASSWORD)
                .withExposedPorts(5432)
                .withCommand("postgres", "-c", "wal_level=replica", "-c", "max_wal_senders=10",
                        "-c", "max_replication_slots=10", "-c", "listen_addresses=*")
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    private static GenericContainer<?> standbyContainer(Network network) {
        String script = "mkdir -p \"$PGDATA\" && chown -R postgres:postgres /var/lib/postgresql/data "
                + "&& chmod 700 \"$PGDATA\" "
                + "&& exec gosu postgres bash -ec 'until pg_isready -h themis-primary -U replicator; "
                + "do sleep 1; done; PGPASSWORD=" + REPLICATION_PASSWORD
                + " pg_basebackup --dbname=\"host=themis-primary port=5432 user=replicator password="
                + REPLICATION_PASSWORD + " application_name=themis_standby\" -D \"$PGDATA\" -Fp -Xs -P -R "
                + "-S themis_standby_slot; exec postgres -D \"$PGDATA\" -c hot_standby=on'";
        return new GenericContainer<>(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network)
                .withNetworkAliases("themis-standby")
                .withEnv("PGDATA", "/var/lib/postgresql/data/pgdata")
                .withExposedPorts(5432)
                .withCommand("bash", "-ec", script)
                .waitingFor(Wait.forLogMessage(".*ready to accept read-only connections.*\\n", 1)
                        .withStartupTimeout(Duration.ofMinutes(2)));
    }

    private static void configureReplication(GenericContainer<?> primary) throws Exception {
        run(primary, "psql", "-U", DB_USER, "-d", "postgres", "-c",
                "CREATE ROLE replicator WITH REPLICATION LOGIN ENCRYPTED PASSWORD '" + REPLICATION_PASSWORD + "'");
        run(primary, "psql", "-U", DB_USER, "-d", "postgres", "-c",
                "SELECT pg_create_physical_replication_slot('themis_standby_slot')");
        run(primary, "bash", "-ec", "printf '\\nhost replication replicator 0.0.0.0/0 scram-sha-256\\n' "
                + ">> \"$PGDATA/pg_hba.conf\"; psql -U \"$POSTGRES_USER\" -d \"$POSTGRES_DB\" "
                + "-c 'SELECT pg_reload_conf()'");
    }

    private static void run(GenericContainer<?> container, String... command) throws Exception {
        var result = container.execInContainer(command);
        assertEquals(0, result.getExitCode(), result.getStdout() + result.getStderr());
    }

    private static DataSource dataSource(GenericContainer<?> container) {
        String url = primaryDataSourceUrl(container, DB_NAME);
        return new DriverManagerDataSource(url, DB_USER, DB_PASSWORD);
    }

    private static String primaryDataSourceUrl(GenericContainer<?> container, String database) {
        return "jdbc:postgresql://" + container.getHost() + ":" + container.getMappedPort(5432)
                + "/" + database + "?connectTimeout=5&socketTimeout=15&sslmode=disable";
    }

    private static void awaitSynchronousStandby(DataSource dataSource) throws Exception {
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_standby_names = 'FIRST 1 (themis_standby)'");
        executeSql(dataSource, "ALTER SYSTEM SET synchronous_commit = 'on'");
        executeSql(dataSource, "SELECT pg_reload_conf()");
        awaitQuery(dataSource,
                "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'themis_standby' "
                        + "AND state = 'streaming' AND sync_state = 'sync'", 1);
    }

    private static void assertSynchronousStandby(DataSource dataSource) throws Exception {
        awaitQuery(dataSource,
                "SELECT count(*) FROM pg_stat_replication WHERE application_name = 'themis_standby' "
                        + "AND state = 'streaming' AND sync_state = 'sync'", 1);
    }

    private static void awaitWritable(DataSource dataSource) throws Exception {
        awaitQuery(dataSource, "SELECT CASE WHEN NOT pg_is_in_recovery() THEN 1 ELSE 0 END", 1);
    }

    private static void awaitQuery(DataSource dataSource, String sql, long expected) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        Exception lastFailure = null;
        while (System.nanoTime() < deadline) {
            try (var connection = dataSource.getConnection();
                 var statement = connection.prepareStatement(sql);
                 var rows = statement.executeQuery()) {
                if (rows.next() && rows.getLong(1) == expected) {
                    return;
                }
            } catch (Exception failure) {
                lastFailure = failure;
            }
            Thread.sleep(250);
        }
        throw new IllegalStateException("bounded PostgreSQL state transition did not complete", lastFailure);
    }

    private static void executeSql(DataSource dataSource, String sql) throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void promoteStandby(GenericContainer<?> standby) throws Exception {
        run(standby, "bash", "-ec", "gosu postgres pg_ctl -D \"$PGDATA\" -w -t 30 promote");
    }

    private static CommitAttempt tryCommit(PolicyRepositoryManagementService service,
                                           PolicyRepositoryContent candidate,
                                           UUID operationId,
                                           SignedPassport passport,
                                           CountDownLatch ready,
                                           CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
            throw new IllegalStateException("active Central commit barrier timed out");
        }
        try {
            service.load(candidate, operationId, 1, passport);
            return new CommitAttempt(operationId, true);
        } catch (ConcurrentRevisionException conflict) {
            return new CommitAttempt(operationId, false);
        } catch (RevisionEligibilityPendingException pending) {
            return new CommitAttempt(operationId, false);
        }
    }


    private static PolicyRepositoryContent repositoryContent(String policyName) {
        return PostgresHaTestSupport.repositoryContent(policyName);
    }

    private record CommitAttempt(UUID operationId, boolean committed) {
    }

}