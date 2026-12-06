/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.ZoneOffset;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperationRequestFactory;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityProvisioner;
import net.fhirfactory.harmonia.themis.central.bootstrap.ThemisBootstrapRepositoryLoader;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
/** Live primary/standby PostgreSQL HA and two Central service instances sharing the authoritative head. */
class ThemisPostgresHaLiveIT {
    private static final String DB_NAME = "themis";
    private static final String DB_USER = "themis";
    private static final String DB_PASSWORD = "themis-live-password";
    private static final String REPLICATION_PASSWORD = "replication-password";
    private static final Instant FIXED_NOW = Instant.parse("2026-01-01T00:00:00Z");
    private static final Topic REPOSITORY_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "System:1=Harmonia.Resource:1=PolicyRepository");
    private static final Topic LOAD_FUNCTION = Topic.fromCanonicalName("Function=POLICY_REPOSITORY_LOAD");
    private static final Topic READ_FUNCTION = Topic.fromCanonicalName("Function=POLICY_REPOSITORY_READ");
    private static final InformationUnitReference REPOSITORY_IU = new InformationUnitReference(REPOSITORY_CONCEPT,
            UUID.fromString("cf48ca73-a6cc-45d2-8e61-30acb97c4179"), 1);

    @Test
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
            PolicyRepositoryContent bootstrapPolicy = bootstrapPolicy();
            FileOccurrenceJournal journal = new FileOccurrenceJournal(
                    evidenceDirectory.resolve("protected/themis-bootstrap-occurrences.jsonl"),
                    new byte[32], new CanonicalJsonCodec());
            BootstrapAuthority bootstrapAuthority = new BootstrapAuthority(identityVerifier,
                    Set.of(bootstrapIdentity.identityId()), bootstrapPolicy, "bootstrap-role", bootstrapAdjudicator,
                    firstStore, repositoryCodec, validator, journal, (signal, reason) -> { }, () -> true, time);
            ThemisBootstrapRepositoryLoader bootstrapLoader = new ThemisBootstrapRepositoryLoader(
                    bootstrapAuthority, firstStore, repositoryCodec, validator, journal,
                    (signal, reason) -> { }, time);
            AuthorisationRequest bootstrapRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "bootstrap.initial.load", List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT,
                    List.of(), REPOSITORY_IU, bootstrapFunction, time.instant(), "bootstrap-deployment-mount")));
            RepositoryRevision initialRevision = bootstrapLoader.loadInitial(initial, UUID.randomUUID(),
                    "live-bootstrap", bootstrapRequest);
            assertEquals(1, initialRevision.number());
            AuthorisationRequest bootstrapRoleRequest = new AuthorisationRequest(UUID.randomUUID(),
                    "bootstrap.role.grant", List.of(new AuthorisationRequestItem(REPOSITORY_CONCEPT,
                    List.of(), REPOSITORY_IU, bootstrapRoleGrant, time.instant(), "bootstrap-deployment-mount")));
            BootstrapRoleEligibilityProvisioner roleProvisioner = new BootstrapRoleEligibilityProvisioner(
                    identityVerifier, bootstrapAuthority, roleEligibility, firstStore, repositoryCodec,
                    validator, journal, (signal, reason) -> { }, time);
            VerifiedIdentity managerIdentity = identityVerifier.verify("live-manager");
            long bootstrapAssignedEpoch = roleProvisioner.provision("live-bootstrap", "live-manager", "manager",
                    bootstrapRoleRequest);
            assertEquals(passportLedger.currentAuthorityEpoch(), bootstrapAssignedEpoch);
            bootstrapAuthority.completeBootstrap();
            assertEquals(BootstrapState.OPERATIONAL, bootstrapAuthority.state());
            assertEquals(4, journal.replay().size());

            KeyMaterial keys = KeyMaterial.create();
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
            var requestFactory = repositoryRequestFactory(time);
            var policyAuthorizer = new PolicyBasedRepositoryOperationAuthorizer(
                    policyAdjudicator(validator, time), requestFactory);
            var serviceA = new PolicyRepositoryManagementService(firstStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });
            var serviceB = new PolicyRepositoryManagementService(secondStore, repositoryCodec, validator,
                    passportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });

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
                    signedManager, ready, start));
            Future<CommitAttempt> second = workers.submit(() -> tryCommit(serviceB, candidateB, operationB,
                    signedManager, ready, start));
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
            assertEquals(revisionTwo, firstStore.commit(repositoryCodec.encode(winningCandidate),
                    repositoryCodec.sha256(winningCandidate), winningAttempt.operationId(),
                    signedManager.passport().identityId(), 0));
            assertThrows(OperationIdConflictException.class, () -> firstStore.commit(
                    repositoryCodec.encode(winningCandidate), repositoryCodec.sha256(winningCandidate),
                    winningAttempt.operationId(), "oidc:" + "f".repeat(64), 0));

            RepositoryRevision revisionThree = serviceA.load(losingCandidate, losingAttempt.operationId(),
                    revisionTwo.number(), signedManager);
            assertEquals(3, revisionThree.number());
            var signedSnapshot = serviceB.currentSnapshot(signedManager);
            assertEquals(revisionThree, signedSnapshot.revision());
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
            assertEquals(revisionThree, recovered);
            var promotedPassportVerifier = new PassportVerifier(() -> trustAnchors, passportCodec,
                    signatureService, promotedLedger, time);
            JdbcIdentityRoleEligibility promotedRoleEligibility = new JdbcIdentityRoleEligibility(promotedDataSource);
            promotedRoleEligibility.initialize();
            var promotedService = new PolicyRepositoryManagementService(promotedStore, repositoryCodec, validator,
                    promotedPassportVerifier, policyAuthorizer, snapshotSigner, occurrence -> true,
                    (signal, reason) -> { });
            assertEquals(revisionThree, promotedService.currentSnapshot(signedManager).revision());
            IdentityRoleAssignmentService assignments = new IdentityRoleAssignmentService(promotedRoleEligibility,
                    promotedStore, repositoryCodec, validator, promotedPassportVerifier, policyAuthorizer,
                    occurrence -> true, (signal, reason) -> { }, time);
            VerifiedIdentity targetIdentity = identityVerifier.verify("live-target");
            long assignedEpoch = assignments.grant(signedManager, targetIdentity.identityId(), "manager");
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
        }
    }

    private static PolicyAdjudicator policyAdjudicator(PolicyValidator validator, Clock clock) {
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext("policy.repository.load", REPOSITORY_CONCEPT, LOAD_FUNCTION));
        registry.register(new AuthorisationContext("policy.repository.read", REPOSITORY_CONCEPT, READ_FUNCTION));
        registry.register(new AuthorisationContext("policy.role.assign", REPOSITORY_CONCEPT,
                Topic.fromCanonicalName("Function=ROLE_ASSIGN")));
        registry.register(new AuthorisationContext("policy.role.revoke", REPOSITORY_CONCEPT,
                Topic.fromCanonicalName("Function=ROLE_REVOKE")));
        AuthorisationContextFactsSource factsSource = (contextId, request) -> {
            Topic function = switch (contextId) {
                case "policy.repository.load" -> LOAD_FUNCTION;
                case "policy.repository.read" -> READ_FUNCTION;
                case "policy.role.assign" -> Topic.fromCanonicalName("Function=ROLE_ASSIGN");
                default -> Topic.fromCanonicalName("Function=ROLE_REVOKE");
            };
            return new RequestContextFacts(FactsStatus.VERIFIED, REPOSITORY_CONCEPT, function,
                    request.associatedInstant(), request.associatedLocation());
        };
        var contextFacts = new RegisteredRequestContextFactsProvider(registry, factsSource);
        var iuFacts = (net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts) reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, REPOSITORY_IU, List.of());
        return new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                new RequestValidator(iuFacts, contextFacts), new CompleteItemAdjudicator(), clock);
    }

    private static RepositoryOperationRequestFactory repositoryRequestFactory(Clock clock) {
        return operation -> {
            String contextId = switch (operation) {
                case LOAD -> "policy.repository.load";
                case READ -> "policy.repository.read";
                case ROLE_ASSIGN -> "policy.role.assign";
                case ROLE_REVOKE -> "policy.role.revoke";
            };
            Topic function = switch (operation) {
                case LOAD -> LOAD_FUNCTION;
                case READ -> READ_FUNCTION;
                case ROLE_ASSIGN -> Topic.fromCanonicalName("Function=ROLE_ASSIGN");
                case ROLE_REVOKE -> Topic.fromCanonicalName("Function=ROLE_REVOKE");
            };
            AuthorisationRequestItem item = new AuthorisationRequestItem(REPOSITORY_CONCEPT, List.of(),
                    REPOSITORY_IU, function, clock.instant(), "central-control-boundary");
            return new AuthorisationRequest(UUID.randomUUID(), contextId, List.of(item));
        };
    }

    private static PolicyRepositoryContent repositoryContent(String policyName) {
        List<TopicMask> managementFunctions = List.of(
                TopicMask.fromCanonicalExpression("Function=POLICY_REPOSITORY_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=POLICY_REPOSITORY_READ", false),
                TopicMask.fromCanonicalExpression("Function=ROLE_ASSIGN", false),
                TopicMask.fromCanonicalExpression("Function=ROLE_REVOKE", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), managementFunctions,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), managementFunctions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("manager.item", "Repository management",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("manager.policy", new NamedPolicy("manager.policy", policyName)), Map.of(item.id(), item),
                Map.of("manager.profile", new AuthorisationProfile("manager.profile", "Manager",
                        List.of(item.id()), List.of())),
                Map.of("manager", new Role("manager", "Manager Role", List.of(), List.of("manager.profile"))));
    }

    private static PolicyRepositoryContent bootstrapPolicy() {
        List<TopicMask> bootstrapFunction = List.of(
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_ROLE_GRANT", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), bootstrapFunction,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), bootstrapFunction,
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Initial repository load",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("bootstrap.policy", new NamedPolicy("bootstrap.policy", "Restricted bootstrap")),
                Map.of(item.id(), item),
                Map.of("bootstrap.profile", new AuthorisationProfile("bootstrap.profile", "Bootstrap",
                        List.of(item.id()), List.of())),
                Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role",
                        List.of(), List.of("bootstrap.profile"))));
    }

    private record CommitAttempt(UUID operationId, boolean committed) {
    }

    private static final class KeyMaterial {
        private final java.security.KeyPair pair;

        private KeyMaterial(java.security.KeyPair pair) {
            this.pair = pair;
        }

        private static KeyMaterial create() throws Exception {
            return new KeyMaterial(java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair());
        }

        private java.security.PrivateKey privateKey() {
            return pair.getPrivate();
        }

        private java.security.PublicKey publicKey() {
            return pair.getPublic();
        }
    }
}