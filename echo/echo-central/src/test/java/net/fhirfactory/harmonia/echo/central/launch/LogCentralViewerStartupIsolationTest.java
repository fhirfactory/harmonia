/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.Clock;
import java.time.Duration;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.LogCentralRuntime;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * C3.2 regression for Candidate 002 review B3. Viewer-only Retrieval and Themis-management settings and credentials
 * must not prevent loading the essential Echo Central receipt/persistence configuration.
 */
class LogCentralViewerStartupIsolationTest {
    @Test
    void missingRetrievalReaderCredentialDoesNotPreventEssentialConfiguration(@TempDir Path directory)
            throws Exception {
        Path configuration = fixture(directory);
        Files.delete(directory.resolve("retrieval.password"));

        LogCentralConfiguration loaded = assertDoesNotThrow(() -> LogCentralConfiguration.load(configuration));

        assertEquals(2, loaded.deliveryChannels().size());
        assertTrue(loaded.viewerConfigurationAttempt().configuration().isEmpty());
        assertEquals(LogCentralConfiguration.ViewerConfigurationAttempt.UNAVAILABLE,
                loaded.viewerConfigurationAttempt().reasonCode());
    }

    @Test
    void missingThemisManagementCredentialDoesNotPreventEssentialConfiguration(@TempDir Path directory)
            throws Exception {
        Path configuration = fixture(directory);
        Files.delete(directory.resolve("management.password"));

        LogCentralConfiguration loaded = assertDoesNotThrow(() -> LogCentralConfiguration.load(configuration));

        assertEquals(2, loaded.deliveryChannels().size());
        assertTrue(loaded.viewerConfigurationAttempt().configuration().isEmpty());
        assertEquals(LogCentralConfiguration.ViewerConfigurationAttempt.UNAVAILABLE,
                loaded.viewerConfigurationAttempt().reasonCode());
    }

    @Test
    void absentViewerSectionDoesNotPreventEssentialConfiguration(@TempDir Path directory) throws Exception {
        Path configuration = fixture(directory);
        String essentialOnly = Files.readAllLines(configuration).stream()
                .filter(line -> !line.startsWith("retrieval.") && !line.startsWith("themis."))
                .reduce("", (left, right) -> left + right + System.lineSeparator());
        Files.writeString(configuration, essentialOnly);

        LogCentralConfiguration loaded = assertDoesNotThrow(() -> LogCentralConfiguration.load(configuration));

        assertEquals(2, loaded.persistenceWriters());
        assertFalse(loaded.viewerConfigurationAttempt().configuration().isPresent());
    }

    @Test
    void restoredViewerCredentialCanBeLoadedWithoutReloadingEssentialConfiguration(@TempDir Path directory)
            throws Exception {
        Path configurationFile = fixture(directory);
        Path retrievalPassword = directory.resolve("retrieval.password");
        Files.delete(retrievalPassword);
        LogCentralConfiguration configuration = LogCentralConfiguration.load(configurationFile);

        assertTrue(configuration.refreshViewerConfiguration().configuration().isEmpty());
        privateFile(retrievalPassword, "reader-secret-restored");

        LogCentralConfiguration.ViewerConfigurationAttempt recovered = configuration.refreshViewerConfiguration();

        assertTrue(recovered.configuration().isPresent());
        assertEquals("AVAILABLE", recovered.reasonCode());
    }

    @Test
    void missingViewerCredentialDoesNotStopReceiptOrRealPersistenceAndCanRecover(@TempDir Path directory)
            throws Exception {
        Path configurationFile = fixture(directory);
        Files.delete(directory.resolve("retrieval.password"));
        LogCentralConfiguration configuration = LogCentralConfiguration.load(configurationFile);
        UUID nodeId = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
        CountDownLatch committed = new CountDownLatch(1);
        AtomicBoolean receiverStarted = new AtomicBoolean();
        LogCentralPersistenceService persistence = new LogCentralPersistenceService(dataSource(committed),
                8, 1, 1, Duration.ofMillis(10), Clock.systemUTC(), attempt -> { }, (evidence, state) -> Optional.empty());
        LogCentralRuntime runtime = new LogCentralRuntime(
                new LogCentralRuntime.Lifecycle() {
                    @Override
                    public void start() {
                        persistence.start();
                    }

                    @Override
                    public void close() {
                        persistence.close();
                    }
                },
                new LogCentralRuntime.Lifecycle() {
                    @Override
                    public void start() {
                        receiverStarted.set(true);
                    }

                    @Override
                    public void close() {
                    }
                },
                () -> {
                    LogCentralConfiguration.ViewerConfigurationAttempt viewer =
                            configuration.refreshViewerConfiguration();
                    return viewer.configuration().isPresent()
                            ? LogCentralRuntime.ViewerAttempt.available(new LogCentralRuntime.Lifecycle() {
                                @Override
                                public void start() {
                                }

                                @Override
                                public void close() {
                                }
                            })
                            : LogCentralRuntime.ViewerAttempt.unavailable(viewer.reasonCode());
                });

        try {
            runtime.start();
            assertTrue(receiverStarted.get());
            assertFalse(runtime.retrievalAvailable());
            var event = new LogEventFactory(nodeId, Clock.systemUTC()).create(LogSeverity.ERROR,
                    LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

            assertTrue(TestSatelliteAttestations.admit(persistence, event));
            assertTrue(committed.await(2, TimeUnit.SECONDS));
            awaitPendingCount(persistence, 0);

            privateFile(directory.resolve("retrieval.password"), "reader-secret-restored");
            assertTrue(runtime.recoverRetrieval());
            assertTrue(runtime.retrievalAvailable());
        } finally {
            runtime.close();
        }
    }

    /** Writes the same complete protected deployment shape as the existing configuration fixture. */
    static Path fixture(Path directory) throws IOException {
        UUID centralId = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
        UUID satelliteId = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
        Path jdbcPassword = privateFile(directory.resolve("jdbc.password"), "secret-value");
        Path retrievalPassword = privateFile(directory.resolve("retrieval.password"), "reader-secret-value");
        Path syncPassword = privateFile(directory.resolve("sync.password"), "secret-value");
        Path asyncPassword = privateFile(directory.resolve("async.password"), "secret-value");
        Path managementPassword = privateFile(directory.resolve("management.password"), "secret-value");
        Path signingPassword = privateFile(directory.resolve("signing.password"), "secret-value");
        Path syncKeyStore = privateFile(directory.resolve("sync.jceks"), "not-loaded-by-config");
        Path asyncKeyStore = privateFile(directory.resolve("async.jceks"), "not-loaded-by-config");
        Path managementKeyStore = privateFile(directory.resolve("management.jceks"), "not-loaded-by-config");
        Path signingKeyStore = privateFile(directory.resolve("signing.p12"), "not-loaded-by-config");
        Path satellitePublicKey = directory.resolve("satellite-public.pem");
        Files.writeString(satellitePublicKey, "public key fixture");
        Path properties = directory.resolve("echo-central.properties");
        String content = """
                central.nodeId=%s
                retrieval.bindAddress=127.0.0.1
                retrieval.port=8098
                database.jdbcUrl=jdbc:postgresql://db.example.internal:5432/harmonia
                database.username=echo_log_writer
                database.passwordFile=%s
                retrieval.database.jdbcUrl=jdbc:postgresql://db.example.internal:5432/harmonia
                retrieval.database.username=echo_log_reader
                retrieval.database.passwordFile=%s
                retrieval.maximumResults=1000
                retrieval.maximumTimeRangeSeconds=86400
                persistence.capacity=128
                persistence.batchSize=16
                persistence.writers=2
                persistence.retryDelayMillis=1000
                signing.keyStore=%s
                signing.keyStoreType=PKCS12
                signing.passwordFile=%s
                signing.keyAlias=%s
                signing.satelliteTrustAnchors=%s=%s
                jgroups.synchronous.clusterName=Log-Event-Synchronous
                jgroups.synchronous.bindAddress=127.0.0.1
                jgroups.synchronous.bindPort=7801
                jgroups.synchronous.initialHosts=127.0.0.1[7801]
                jgroups.synchronous.allowedMemberHosts=127.0.0.1/7801
                jgroups.synchronous.keyStore=%s
                jgroups.synchronous.keyStoreType=JCEKS
                jgroups.synchronous.passwordFile=%s
                jgroups.synchronous.keyAlias=echo-sync
                jgroups.asynchronous.clusterName=Log-Event-Asynchronous
                jgroups.asynchronous.bindAddress=127.0.0.1
                jgroups.asynchronous.bindPort=7802
                jgroups.asynchronous.initialHosts=127.0.0.1[7802]
                jgroups.asynchronous.allowedMemberHosts=127.0.0.1/7802
                jgroups.asynchronous.keyStore=%s
                jgroups.asynchronous.keyStoreType=JCEKS
                jgroups.asynchronous.passwordFile=%s
                jgroups.asynchronous.keyAlias=echo-async
                themis.memberId=echo-central-retrieval
                themis.centralNodeId=themis-central-001
                themis.clusterName=Themis-Central-Management
                themis.requestTimeoutMillis=3000
                themis.operatorPassportLifetimeSeconds=120
                themis.transport.bindAddress=127.0.0.1
                themis.transport.bindPort=7901
                themis.transport.initialHosts=127.0.0.1[7901]
                themis.transport.allowedMemberHosts=127.0.0.1/7901
                themis.transport.keyStore=%s
                themis.transport.keyStoreType=JCEKS
                themis.transport.passwordFile=%s
                themis.transport.keyAlias=themis-management
                """.formatted(centralId, jdbcPassword, retrievalPassword, signingKeyStore, signingPassword, centralId,
                satelliteId, satellitePublicKey, syncKeyStore, syncPassword, asyncKeyStore, asyncPassword,
                managementKeyStore, managementPassword);
        Files.writeString(properties, content);
        return properties;
    }

    static Path privateFile(Path path, String content) throws IOException {
        Files.writeString(path, content);
        Files.setPosixFilePermissions(path, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return path;
    }

    private static DataSource dataSource(CountDownLatch committed) {
        PreparedStatement statement = proxy(PreparedStatement.class, (method, arguments) -> switch (method) {
            case "setObject", "setString", "setBytes", "setInt", "close", "addBatch" -> null;
            case "executeBatch" -> new int[] {1};
            default -> throw new UnsupportedOperationException(method);
        });
        Connection connection = proxy(Connection.class, (method, arguments) -> switch (method) {
            case "setAutoCommit", "rollback", "close" -> null;
            case "prepareStatement" -> statement;
            case "commit" -> {
                committed.countDown();
                yield null;
            }
            default -> throw new UnsupportedOperationException(method);
        });
        return proxy(DataSource.class, (method, arguments) -> switch (method) {
            case "getConnection" -> connection;
            default -> throw new UnsupportedOperationException(method);
        });
    }

    private static void awaitPendingCount(LogCentralPersistenceService persistence, int expected)
            throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            if (persistence.pendingCount() == expected) {
                return;
            }
            Thread.sleep(2);
        }
        assertEquals(expected, persistence.pendingCount());
    }

    private static <T> T proxy(Class<T> type, Invocation invocation) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, arguments) -> invocation.invoke(method.getName(), arguments)));
    }

    @FunctionalInterface
    private interface Invocation {
        Object invoke(String method, Object[] arguments) throws Throwable;
    }
}
