/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.EnumSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.MountableFile;

/** Bounded child-process, TLS, PostgreSQL and protected-material helpers for the distributed control-plane proof. */
public final class KybernetesDistributedTestSupport {
    static final String ECHO_WRITER = "echo_writer";
    static final String ECHO_WRITER_PASSWORD = "kybernetes-echo-writer-test-password";

    private KybernetesDistributedTestSupport() {
    }

    static Path protectedFile(Path file, String value) throws IOException {
        Files.writeString(file, value);
        Files.setPosixFilePermissions(file, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return file;
    }

    static Path protectedBytes(Path file, byte[] value) throws IOException {
        Files.write(file, value);
        Files.setPosixFilePermissions(file, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        return file;
    }

    static KeyPair ed25519KeyPair() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    static Path privateKeyFile(Path file, KeyPair pair) throws IOException {
        return protectedFile(file, Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()));
    }

    static Path publicKeyFile(Path file, PublicKey key) throws IOException {
        return protectedFile(file, Base64.getEncoder().encodeToString(key.getEncoded()));
    }

    static Path randomBase64Secret(Path file, int keyBytes) throws IOException {
        byte[] key = new byte[keyBytes];
        new SecureRandom().nextBytes(key);
        try {
            return protectedFile(file, Base64.getEncoder().encodeToString(key));
        } finally {
            java.util.Arrays.fill(key, (byte) 0);
        }
    }

    /** Create isolated loopback TLS identity and matching trust material for the bounded witness. */
    public static TlsMaterial createTlsMaterial(Path directory) throws Exception {
        Files.createDirectories(directory);
        Path serverStore = directory.resolve("central-server.p12");
        Path certificate = directory.resolve("central-server.pem");
        Path clientTrustStore = directory.resolve("central-ca.p12");
        Path storePassword = protectedFile(directory.resolve("central-tls.password"),
                "kybernetes-central-tls-password");
        Path trustPassword = protectedFile(directory.resolve("central-trust.password"),
                "kybernetes-client-trust-password");
        runKeytool(directory, "-genkeypair", "-alias", "kybernetes-server", "-keyalg", "RSA", "-keysize", "2048",
                "-validity", "30", "-storetype", "PKCS12", "-keystore", serverStore.toString(),
                "-storepass:file", storePassword.toString(), "-keypass:file", storePassword.toString(), "-dname",
                "CN=localhost", "-ext", "SAN=dns:localhost,ip:127.0.0.1", "-noprompt");
        runKeytool(directory, "-exportcert", "-alias", "kybernetes-server", "-keystore", serverStore.toString(),
                "-storepass:file", storePassword.toString(), "-rfc", "-file", certificate.toString());
        runKeytool(directory, "-importcert", "-alias", "kybernetes-server", "-file", certificate.toString(),
                "-storetype", "PKCS12", "-keystore", clientTrustStore.toString(), "-storepass:file",
                trustPassword.toString(), "-noprompt");
        protectExisting(serverStore);
        protectExisting(clientTrustStore);
        return new TlsMaterial(serverStore, certificate, clientTrustStore, storePassword, trustPassword);
    }

    static Path createSigningKeyStore(Path file, Path passwordFile) throws Exception {
        Files.createDirectories(file.getParent());
        runKeytool(file.getParent(), "-genkeypair", "-alias", "central-live-key", "-keyalg", "Ed25519",
                "-storetype", "PKCS12", "-keystore", file.toString(), "-storepass:file", passwordFile.toString(),
                "-keypass:file", passwordFile.toString(), "-dname", "CN=Themis Central Test", "-validity", "30",
                "-noprompt");
        protectExisting(file);
        return file;
    }

    static void applyEchoSchemaAndMigration(GenericContainer<?> postgres) throws Exception {
        postgres.copyFileToContainer(MountableFile.forClasspathResource("db/log-event-schema.sql"),
                "/var/lib/postgresql/log-event-schema.sql");
        CentralProcessHaSupport.run(postgres, "psql", "-U", CentralProcessHaSupport.DB_USER, "-d",
                CentralProcessHaSupport.DB_NAME,
                "-v", "ON_ERROR_STOP=1", "-f", "/var/lib/postgresql/log-event-schema.sql");
        postgres.copyFileToContainer(MountableFile.forClasspathResource(
                        "db/log-event-migration-001-source-provenance.sql"),
                "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
        CentralProcessHaSupport.run(postgres, "psql", "-U", CentralProcessHaSupport.DB_USER, "-d",
                CentralProcessHaSupport.DB_NAME,
                "-v", "ON_ERROR_STOP=1", "-f", "/var/lib/postgresql/log-event-migration-001-source-provenance.sql");
    }

    static void createEchoWriterRole(DataSource administrator) throws Exception {
        executeSql(administrator, "CREATE ROLE " + ECHO_WRITER + " LOGIN PASSWORD '"
                + ECHO_WRITER_PASSWORD + "'");
        executeSql(administrator, "GRANT CONNECT ON DATABASE " + CentralProcessHaSupport.DB_NAME
                + " TO " + ECHO_WRITER);
        executeSql(administrator, "GRANT USAGE ON SCHEMA logging TO " + ECHO_WRITER);
        executeSql(administrator, "GRANT INSERT ON logging.log_event TO " + ECHO_WRITER);
        executeSql(administrator, "GRANT USAGE, SELECT ON SEQUENCE logging.log_event_storage_sequence_seq TO "
                + ECHO_WRITER);
    }

    static DataSource echoWriterDataSource(String jdbcUrl) {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(jdbcUrl);
        source.setUser(ECHO_WRITER);
        source.setPassword(ECHO_WRITER_PASSWORD);
        source.setApplicationName("kybernetes-echo-live-test");
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        source.setLoginTimeout(5);
        return source;
    }

    static String serverAddress(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             var statement = connection.prepareStatement("SELECT inet_server_addr()::text");
             var result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("PostgreSQL returned no server address");
            }
            return result.getString(1);
        }
    }

    static Process startJavaChild(String mainClass, Path configuration, Path log) throws IOException {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        return new ProcessBuilder(java.toString(), "-cp", classpath, mainClass, configuration.toString())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
    }

    static void awaitMarker(Process process, Path log, String marker, Duration timeout) throws Exception {
        awaitMarker(process, log, log, marker, timeout);
    }

    static void awaitMarker(Process process, Path markerFile, Path diagnosticLog, String marker,
                            Duration timeout) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (Files.exists(markerFile) && Files.readString(markerFile).contains(marker)) {
                return;
            }
            if (!process.isAlive()) {
                throw new IllegalStateException("child process exited before bounded readiness: " + marker
                        + "; safeStatus=" + safeStatusMarkers(diagnosticLog));
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("child process readiness timed out: " + marker
                + "; safeStatus=" + safeStatusMarkers(diagnosticLog));
    }

    static int reservePort(Set<Integer> reserved) throws IOException {
        return CentralBootstrapProcessSupport.reservePort(reserved);
    }

    static void executeSql(DataSource dataSource, String sql) throws SQLException {
        try (Connection connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    static void awaitStoredSignedEvent(DataSource reader, java.util.UUID eventId) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        long count = 0;
        while (System.nanoTime() < deadline) {
            count = storedSignedEventCount(reader, eventId);
            if (count > 0) {
                return;
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded Echo persistence did not store the signed event; count=" + count);
    }

    /**
     * Echo permits exact replay after uncertain delivery. Inspect all rows for the ID in one snapshot.
     * Only the storage sequence may differ. Filtering unsigned rows before comparison would hide conflicts.
     */
    private static long storedSignedEventCount(DataSource reader, java.util.UUID eventId) throws SQLException {
        try (Connection connection = reader.getConnection();
             var statement = connection.prepareStatement("""
                     SELECT count(*),
                            count(*) FILTER (WHERE source_provenance = 'SIGNED' AND source_signature IS NOT NULL
                                             AND source_signature_format = 3 AND correlation_id IS NULL),
                            count(DISTINCT (originating_node_id, occurred_at, severity, component, operation,
                                            classification, source_signature, source_signature_format,
                                            source_provenance, correlation_id))
                     FROM logging.log_event WHERE event_id = ?
                     """)) {
            statement.setObject(1, eventId);
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Echo event lookup returned no result");
                }
                long copies = rows.getLong(1);
                if (copies != rows.getLong(2) || rows.getLong(3) > 1) {
                    throw new IllegalStateException("Unsigned or conflicting Echo event copies");
                }
                return copies;
            }
        }
    }

    private static void runKeytool(Path directory, String... arguments) throws Exception {
        Path keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
        List<String> command = new ArrayList<>();
        command.add(keytool.toString());
        command.addAll(List.of(arguments));
        Process process = new ProcessBuilder(command).directory(directory.toFile())
                .redirectErrorStream(true).start();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("bounded TLS test-certificate process did not terminate");
            }
            throw new IllegalStateException("bounded TLS test-certificate generation timed out");
        }
        if (process.exitValue() != 0) {
            throw new IllegalStateException("bounded TLS test-certificate command failed");
        }
    }

    private static void protectExisting(Path file) throws IOException {
        Files.setPosixFilePermissions(file, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
    }

    private static String safeStatusMarkers(Path log) {
        try {
            return Files.readAllLines(log).stream()
                    .filter(line -> line.startsWith("KYBERNETES_") || line.startsWith("THEMIS_CENTRAL_STATUS="))
                    .limit(8).map(line -> line.substring(0, Math.min(line.length(), 256)))
                    .collect(java.util.stream.Collectors.joining(" | "));
        } catch (IOException unavailable) {
            return "STATUS_MARKERS_UNAVAILABLE";
        }
    }

    /** Bundle ephemeral participant trust and key material for the disposable topology. */
    public record TlsMaterial(Path serverKeyStore, Path certificate, Path trustStore, Path serverPasswordFile,
                       Path trustPasswordFile) {
    }
}