/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static net.fhirfactory.harmonia.echo.central.retrieval.LogRetrievalThemisPostgreSQLLiveSupport.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.LogCentralRuntime;
import net.fhirfactory.harmonia.echo.central.launch.RecoverableReaderDataSource;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.persistence.PersistenceAttempt;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Proves reader credential rejection/recovery cannot interrupt essential persistence or confuse empty results. */
class LogCentralReaderCredentialRecoveryTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
    private static final String DATABASE_PASSWORD = "echo-reader-recovery-live-password";
    private static final String INITIAL_READER_PASSWORD = "echo-reader-correct-password";
    private static final String ROTATED_READER_PASSWORD = "echo-reader-rotated-password";

    @Test
    @Timeout(value = 300, unit = TimeUnit.SECONDS)
    void rejectedReaderCredentialsDoNotAffectEssentialWritesAndRecoverInPlace(
            @TempDir Path credentialDirectory) throws Exception {
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        MutableClock clock = new MutableClock(now);
        Path readerSecret = privateFile(credentialDirectory.resolve("retrieval.password"), "incorrect-initial-secret");
        BlockingQueue<PersistenceAttempt> attempts = new LinkedBlockingQueue<>();
        AtomicInteger persistenceStarts = new AtomicInteger();
        AtomicInteger receiverStarts = new AtomicInteger();
        AtomicInteger viewerFactoryCalls = new AtomicInteger();
        ReaderSource readerSource = new ReaderSource();
        LogCentralRuntime runtime = null;

        try (KeycloakProviderFixture keycloak = KeycloakProviderFixture.start();
             PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                     .withDatabaseName("echo")
                     .withUsername("echo_admin")
                     .withPassword(DATABASE_PASSWORD)) {
            database.start();
            DataSource administrative = dataSource(database.getJdbcUrl(), "echo_admin", DATABASE_PASSWORD);
            createLoggingSchema(database, administrative);
            AuthorisationMaterial authority = authorisationMaterial(administrative, keycloak, clock, Set.of(NODE_ID));
            ThemisOperationGate themis = new ThemisOperationGate(authority.localAuthoriser(), authority.operations(),
                    clock);
            LogCentralPersistenceService persistence = new LogCentralPersistenceService(administrative,
                    16, 1, 1, Duration.ofMillis(10), clock, attempts::add, (evidence, state) -> null);
            runtime = new LogCentralRuntime(
                    new LogCentralRuntime.Lifecycle() {
                        /** Start and count the persistence service independently of reader startup. */
                        @Override
                        public void start() {
                            persistenceStarts.incrementAndGet();
                            persistence.start();
                        }

                        /** Release persistence after the recovery exercise. */
                        @Override
                        public void close() {
                            persistence.close();
                        }
                    },
                    new LogCentralRuntime.Lifecycle() {
                        /** Count receiver activation to detect unintended restart. */
                        @Override
                        public void start() {
                            receiverStarts.incrementAndGet();
                        }

                        /** The counting receiver owns no transport resources. */
                        @Override
                        public void close() {
                        }
                    },
                    () -> {
                        viewerFactoryCalls.incrementAndGet();
                        RecoverableReaderDataSource reader = readerSource.create(database.getJdbcUrl(), readerSecret);
                        LogEventQueryService queryService = new LogEventQueryService(reader, 100, Duration.ofDays(1),
                                TestSatelliteAttestations.verifier(NODE_ID));
                        LogRetrievalHttpServer server = new LogRetrievalHttpServer(
                                new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0),
                                authority.passportService(), themis, Duration.ofMinutes(5), queryService, clock);
                        readerSource.install(reader, server);
                        return LogCentralRuntime.ViewerAttempt.available(new LogCentralRuntime.Lifecycle() {
                            private volatile boolean started;

                            /** Check credentials before marking the viewer started. */
                            @Override
                            public void start() throws Exception {
                                reader.verifyLogin();
                                server.start();
                                started = true;
                            }

                            /** Require both successful startup and a functioning reader. */
                            @Override
                            public boolean functional() {
                                return started && reader.functional();
                            }

                            /** Refresh reader credentials without restarting essential logging. */
                            @Override
                            public void recover() throws Exception {
                                reader.refreshCredential();
                            }

                            /** Distinguish rejected reader credentials from listener startup failure. */
                            @Override
                            public String unavailableReasonCode() {
                                return reader.credentialRejected()
                                        ? LogCentralRuntime.ViewerAttempt.READER_UNAVAILABLE
                                        : LogCentralRuntime.ViewerAttempt.START_FAILED;
                            }

                            /** Close the viewer independently of essential logging. */
                            @Override
                            public void close() {
                                server.close();
                            }
                        });
                    });

            runtime.start();
            assertFalse(runtime.retrievalAvailable());
            assertTrue(readerSource.current().credentialRejected());

            LogEventFactory eventFactory = new LogEventFactory(NODE_ID, Clock.fixed(now, ZoneOffset.UTC));
            var firstEvent = eventFactory.create(LogSeverity.ERROR, LogComponent.APPLICATION,
                    LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
            assertTrue(TestSatelliteAttestations.admit(persistence, firstEvent));
            assertEquals(DeliveryOutcome.COMMITTED, completed(attempts).outcome());

            writeSecret(readerSecret, INITIAL_READER_PASSWORD);
            assertTrue(runtime.recoverRetrieval());
            assertTrue(runtime.retrievalAvailable());
            int factoriesAfterStartupRecovery = viewerFactoryCalls.get();
            String base = "http://127.0.0.1:" + readerSource.server().address().getPort() + "/api/v1/logevents";
            String identityEvidence = keycloak.authenticate("themis-live-user", "themis-live-password");
            HttpResponse<String> initialRead = request(base, "", identityEvidence);
            assertEquals(200, initialRead.statusCode(), initialRead.body());
            assertTrue(initialRead.body().contains(firstEvent.eventId().toString()));

            execute(administrative, "ALTER ROLE echo_log_reader PASSWORD '" + ROTATED_READER_PASSWORD + "'");
            HttpResponse<String> rejectedRead = request(base, "", identityEvidence);
            assertEquals(503, rejectedRead.statusCode(), rejectedRead.body());
            assertTrue(rejectedRead.body().contains("STORE_UNAVAILABLE"), rejectedRead.body());
            assertFalse(runtime.retrievalAvailable());

            var secondEvent = new LogEventFactory(NODE_ID, Clock.fixed(now.minusSeconds(2), ZoneOffset.UTC))
                    .create(LogSeverity.ERROR, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                            LogClassification.APPLICATION_EVENT);
            assertTrue(TestSatelliteAttestations.admit(persistence, secondEvent));
            assertEquals(DeliveryOutcome.COMMITTED, completed(attempts).outcome());

            writeSecret(readerSecret, ROTATED_READER_PASSWORD);
            assertTrue(runtime.recoverRetrieval());
            assertTrue(runtime.retrievalAvailable());
            assertEquals(factoriesAfterStartupRecovery, viewerFactoryCalls.get());
            assertEquals(1, persistenceStarts.get());
            assertEquals(1, receiverStarts.get());

            HttpResponse<String> recoveredRead = request(base, "", identityEvidence);
            assertEquals(200, recoveredRead.statusCode(), recoveredRead.body());
            assertTrue(recoveredRead.body().contains(firstEvent.eventId().toString()));
            assertTrue(recoveredRead.body().contains(secondEvent.eventId().toString()));
            HttpResponse<String> emptyRead = request(base, "?from=" + now.minusSeconds(3500) + "&to="
                    + now.minusSeconds(3400), identityEvidence);
            assertEquals(200, emptyRead.statusCode(), emptyRead.body());
            assertEquals("{\"events\":[]}", emptyRead.body());
        } finally {
            if (runtime != null) {
                runtime.close();
            }
        }
    }

    private static void createLoggingSchema(PostgreSQLContainer database, DataSource administrative) throws Exception {
        try (var connection = administrative.getConnection(); var statement = connection.createStatement();
             var input = LogCentralReaderCredentialRecoveryTest.class.getResourceAsStream("/db/log-event-schema.sql")) {
            assertNotNull(input, "Logging schema resource is missing");
            for (String sql : new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
        String migration = "/var/lib/postgresql/log-event-migration-001-source-provenance.sql";
        database.copyFileToContainer(MountableFile.forClasspathResource(
                "db/log-event-migration-001-source-provenance.sql"), migration);
        var result = database.execInContainer("psql", "-U", database.getUsername(), "-d",
                database.getDatabaseName(), "-v", "ON_ERROR_STOP=1", "-f", migration);
        assertEquals(0, result.getExitCode(), result.getStderr());
        try (var connection = administrative.getConnection(); var statement = connection.createStatement()) {
            statement.execute("CREATE ROLE echo_log_reader LOGIN PASSWORD '" + INITIAL_READER_PASSWORD + "'");
            statement.execute("GRANT USAGE ON SCHEMA logging TO echo_log_reader");
            statement.execute("GRANT SELECT ON logging.log_event, logging.log_event_provenance_epoch, "
                    + "logging.log_event_provenance_cutover "
                    + "TO echo_log_reader");
            statement.execute("GRANT EXECUTE ON FUNCTION logging.log_event_historical_digest(BIGINT, BIGINT) "
                    + "TO echo_log_reader");
        }
    }

    private static PGSimpleDataSource dataSource(String jdbcUrl, String user, String password) {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(jdbcUrl);
        source.setUser(user);
        source.setPassword(password);
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        return source;
    }

    private static void writeSecret(Path path, String secret) throws Exception {
        Files.writeString(path, secret);
        Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
    }

    private static Path privateFile(Path path, String secret) throws Exception {
        Files.createFile(path);
        writeSecret(path, secret);
        return path;
    }

    private static PersistenceAttempt completed(BlockingQueue<PersistenceAttempt> attempts) throws Exception {
        PersistenceAttempt result = attempts.poll(10, TimeUnit.SECONDS);
        assertNotNull(result, "essential persistence did not report a bounded outcome");
        return result;
    }

    private static void execute(DataSource dataSource, String sql) throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static HttpResponse<String> request(String base, String filters, String identityEvidence)
            throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + filters))
                .header("Authorization", "Bearer " + identityEvidence)
                .header("X-Harmonia-Requested-Role", ROLE_ID)
                .GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    /** Track the current reader pool and endpoint across credential recovery. */
    private static final class ReaderSource {
        private RecoverableReaderDataSource current;
        private LogRetrievalHttpServer server;

        synchronized RecoverableReaderDataSource create(String jdbcUrl, Path credentialFile) throws Exception {
            String initial = Files.readString(credentialFile);
            RecoverableReaderDataSource source = new RecoverableReaderDataSource(
                    dataSource(jdbcUrl, "echo_log_reader", initial),
                    () -> dataSource(jdbcUrl, "echo_log_reader", Files.readString(credentialFile)));
            current = source;
            return current;
        }

        synchronized void install(RecoverableReaderDataSource reader, LogRetrievalHttpServer retrieval) {
            current = reader;
            server = retrieval;
        }

        synchronized RecoverableReaderDataSource current() {
            return current;
        }

        synchronized LogRetrievalHttpServer server() {
            return server;
        }
    }

}
