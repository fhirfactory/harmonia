/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.time.Clock;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.containers.Network;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Real PostgreSQL and Keycloak evidence for the Bootstrap post-commit journal uncertainty window and retry. */
class BootstrapJournalReconciliationLiveIT {
    @Test
    @DisplayName("THEMIS-BOOT-0004, THEMIS-JOURNAL-0002.02 Post-commit retry reconciles without a second revision")
    void postCommitJournalFailureIsReconciledAgainstLivePostgres(@TempDir Path directory) throws Exception {
        KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
        Network network = Network.newNetwork();
        PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withDatabaseName("themis").withUsername("themis")
                .withPassword("bootstrap-live-db-password").withExposedPorts(5432)
                .waitingFor(org.testcontainers.containers.wait.strategy.Wait.forLogMessage(
                        ".*database system is ready to accept connections.*\\n", 1)
                        .withStartupTimeout(java.time.Duration.ofMinutes(2)));
        try {
            database.start();
            DataSource dataSource = new DriverManagerDataSource(database.getJdbcUrl(),
                    database.getUsername(), database.getPassword());
            awaitDatabase(dataSource);
            CanonicalJsonCodec json = new CanonicalJsonCodec();
            PolicyRepositoryCodec codec = new PolicyRepositoryCodec(json);
            PolicyValidator validator = new PolicyValidator();
            JdbcPolicyRepositoryStore store = new JdbcPolicyRepositoryStore(dataSource);
            store.initialize();
            PolicyRepositoryContent initial = new AuthorisationDictionaryGenerator(json, codec, validator)
                    .loadDefaultPolicyRepository();
            byte[] hmacKey = new java.security.SecureRandom().generateSeed(32);
            Path journalDirectory = Files.createDirectory(directory.resolve("bootstrap-journal"));
            Files.setPosixFilePermissions(journalDirectory, EnumSet.of(PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
            FileOccurrenceJournal durableJournal = new FileOccurrenceJournal(
                    journalDirectory.resolve("occurrences.jsonl"), hmacKey, json);
            AtomicInteger completionAttempts = new AtomicInteger();
            OccurrenceJournal failFirstCompletion = new OccurrenceJournal() {
                @Override
                public void append(Occurrence occurrence) throws JournalException {
                    if (occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_COMMITTED_")
                            && completionAttempts.incrementAndGet() == 1) {
                        throw new JournalException("controlled post-commit evidence failure");
                    }
                    if (occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_RECONCILED_")) {
                        completionAttempts.incrementAndGet();
                    }
                    durableJournal.append(occurrence);
                }

                @Override
                public List<Occurrence> replay() throws JournalException {
                    return durableJournal.replay();
                }
            };
            Clock clock = Clock.systemUTC();
            var requests = new BootstrapOperationRequestFactory("central-bootstrap-live", clock);
            BootstrapAuthority authority = new BootstrapAuthority(keycloak.verifier,
                    Set.of(keycloak.bootstrap.identityId()), bootstrapPolicyContent(),
                    "bootstrap-role", requests.adjudicator(validator), store, codec, validator, failFirstCompletion,
                    (signal, reason) -> { }, () -> true, clock);
            ThemisBootstrapRepositoryLoader loader = new ThemisBootstrapRepositoryLoader(authority, store, codec,
                    validator, failFirstCompletion, occurrence -> true, (signal, reason) -> { }, clock);
            UUID operationId = UUID.randomUUID();

            BootstrapOutcomeUncertainException unresolved = assertThrows(BootstrapOutcomeUncertainException.class,
                    () -> loader.loadInitial(initial, operationId, keycloak.bootstrapEvidence,
                            requests.initialRepositoryLoadRequest()));
            assertEquals(operationId, unresolved.operationId());
            RepositoryRevision committed = unresolved.committedRevision();
            assertEquals(1, committed.number());
            assertTrue(store.current().isEmpty(),
                    "a committed Bootstrap revision without reconciled release evidence is not effective");
            try (var connection = dataSource.getConnection();
                 var statement = connection.prepareStatement(
                         "SELECT count(*) FROM themis_policy_revision WHERE operation_id = ?")) {
                statement.setObject(1, operationId);
                try (var rows = statement.executeQuery()) {
                    assertTrue(rows.next());
                    assertEquals(1, rows.getLong(1), "the durable commit must remain available for reconciliation");
                }
            }
            assertEquals(1, durableJournal.replay().size(), "only the authorization occurrence is durable yet");

            RepositoryRevision retried = loader.loadInitial(initial, operationId, keycloak.bootstrapEvidence,
                    requests.initialRepositoryLoadRequest());

            assertEquals(committed, retried);
            assertEquals(1, store.current().orElseThrow().revision().number());
            assertEquals(operationId, store.current().orElseThrow().operationId());
            assertEquals(2, completionAttempts.get());
            assertEquals(1, durableJournal.replay().stream().filter(occurrence ->
                    occurrence.occurrenceId().equals(operationId)
                            && occurrence.outcomeCode().equals("INITIAL_REPOSITORY_LOAD_RECONCILED_1")).count());
            assertTrue(durableJournal.replay().stream().allMatch(occurrence ->
                    occurrence.actorIdentity().equals(keycloak.bootstrap.identityId())));
            System.out.println("THEMIS_BOOTSTRAP_RECONCILED operationId=" + operationId
                    + " revision=" + retried.number() + " journalOccurrences=" + durableJournal.replay().size());
            authority.completeBootstrap();
            assertEquals(BootstrapState.OPERATIONAL, authority.state());
        } finally {
            database.stop();
            network.close();
            keycloak.close();
        }
    }

    private static PolicyRepositoryContent bootstrapPolicyContent() {
        List<TopicMask> functions = List.of(TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_ROLE_GRANT", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), functions,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), functions,
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Initial repository load",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy
                .ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                java.util.Map.of("bootstrap.policy", new NamedPolicy("bootstrap.policy", "Restricted bootstrap")),
                java.util.Map.of(item.id(), item),
                java.util.Map.of("bootstrap.profile", new AuthorisationProfile("bootstrap.profile", "Bootstrap",
                        List.of(item.id()), List.of())),
                java.util.Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role",
                        List.of(), List.of("bootstrap.profile"))));
    }

    private static void awaitDatabase(DataSource dataSource) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        Exception lastFailure = null;
        while (System.nanoTime() < deadline) {
            try (var connection = dataSource.getConnection();
                 var statement = connection.createStatement();
                 var rows = statement.executeQuery("SELECT 1")) {
                if (rows.next() && rows.getInt(1) == 1) {
                    return;
                }
            } catch (Exception failure) {
                lastFailure = failure;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded Bootstrap PostgreSQL connection readiness expired", lastFailure);
    }
}