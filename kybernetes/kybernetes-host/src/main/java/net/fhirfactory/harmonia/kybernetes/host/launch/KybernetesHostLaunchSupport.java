/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.launch;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.io.Reader;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** Protected deployment material readers shared by the CentralEngine and Agent launchers. */
public final class KybernetesHostLaunchSupport {
    private static final long MAX_SECRET_BYTES = 64 * 1024;
    private static final Set<PosixFilePermission> GROUP_OR_OTHER = EnumSet.of(
            PosixFilePermission.GROUP_READ, PosixFilePermission.GROUP_WRITE, PosixFilePermission.GROUP_EXECUTE,
            PosixFilePermission.OTHERS_READ, PosixFilePermission.OTHERS_WRITE, PosixFilePermission.OTHERS_EXECUTE);

    private KybernetesHostLaunchSupport() {
    }

    /**
     * Reads bounded UTF-8 material only from an owner-protected, regular non-symlink file.
     *
     * @param file absolute deployment-managed path
     * @return stripped UTF-8 text
     * @throws IOException if the file is absent, unprotected, malformed or outside the size bound
     * @throws NullPointerException if {@code file} is null
     */
    public static String readProtectedText(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        if (!file.isAbsolute() || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("protected material must be an absolute regular file");
        }
        Set<PosixFilePermission> permissions;
        try {
            permissions = Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS);
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("owner-only file permissions cannot be verified", unsupported);
        }
        if (!permissions.contains(PosixFilePermission.OWNER_READ)
                || !java.util.Collections.disjoint(permissions, GROUP_OR_OTHER)) {
            throw new IOException("protected material must be readable by its owner only");
        }
        long size = Files.size(file);
        if (size < 1 || size > MAX_SECRET_BYTES) {
            throw new IOException("protected material has an invalid size");
        }
        byte[] bytes = Files.readAllBytes(file);
        try {
            if (bytes.length < 1 || bytes.length > MAX_SECRET_BYTES) {
                throw new IOException("protected material changed outside its size bound");
            }
            String value = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString().strip();
            if (value.isEmpty()) {
                throw new IOException("protected material is empty");
            }
            return value;
        } catch (CharacterCodingException invalid) {
            throw new IOException("protected material is not valid UTF-8", invalid);
        } finally {
            Arrays.fill(bytes, (byte) 0);
        }
    }

    /**
     * Loads a UTF-8 deployment properties file without inheriting implicit relative-path semantics.
     *
     * @param file absolute regular properties file
     * @return loaded properties
     * @throws IOException if the file is absent, relative, non-regular or unreadable
     */
    public static Properties loadProperties(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        if (!file.isAbsolute() || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("configuration must be an absolute regular file");
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    /**
     * Returns a required, stripped property while rejecting blank values.
     *
     * @param properties deployment properties
     * @param key exact property name
     * @return stripped configured value
     * @throws IllegalArgumentException if the value is absent or blank
     */
    public static String required(Properties properties, String key) {
        Objects.requireNonNull(properties, "properties");
        String value = properties.getProperty(Objects.requireNonNull(key, "key"));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " is required");
        }
        return value.strip();
    }

    /**
     * Resolves a required absolute path without consulting the process working directory.
     *
     * @param properties deployment properties
     * @param key exact property name
     * @return normalised absolute path
     * @throws IllegalArgumentException if the property is missing, invalid or relative
     */
    public static Path absolutePath(Properties properties, String key) {
        Path path = Path.of(required(properties, key));
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException(key + " must be an absolute path");
        }
        return path.normalize();
    }

    /**
     * Parses a unique, non-empty comma-separated list of bounded identifier values.
     *
     * @param properties deployment properties
     * @param key exact property name
     * @return immutable values in configuration order
     * @throws IllegalArgumentException if a value is missing, malformed or duplicated
     */
    public static java.util.List<String> identifiers(Properties properties, String key) {
        java.util.List<String> values = java.util.Arrays.stream(required(properties, key).split(",", -1))
                .map(String::strip).toList();
        if (values.isEmpty() || values.stream().anyMatch(value -> !value.matches(
                "[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) || values.stream().distinct().count() != values.size()) {
            throw new IllegalArgumentException(key + " must contain unique bounded identifiers");
        }
        return values;
    }

    /**
     * Parses a strictly positive bounded millisecond value into a {@link java.time.Duration}.
     *
     * @param properties deployment properties
     * @param key exact property name
     * @param maximum maximum accepted duration in milliseconds
     * @return configured positive duration
     * @throws IllegalArgumentException if the value is missing, non-numeric or outside the bound
     */
    public static java.time.Duration positiveMillis(Properties properties, String key, long maximum) {
        long millis;
        try {
            millis = Long.parseLong(required(properties, key));
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(key + " must be an integer number of milliseconds", invalid);
        }
        if (millis < 1 || millis > maximum) {
            throw new IllegalArgumentException(key + " is outside its supported duration bound");
        }
        return java.time.Duration.ofMillis(millis);
    }

    /**
     * Builds one encrypted/authenticated JGroups stack from a named property prefix and protected key material.
     *
     * @param properties deployment properties
     * @param prefix property namespace such as {@code mesh.transport}
     * @return validated transport configuration
     * @throws IOException if a protected keystore password cannot be read
     */
    public static JGroupsTransportConfiguration transport(Properties properties, String prefix) throws IOException {
        Path keyStore = absolutePath(properties, prefix + ".keyStore");
        requireOwnerOnly(keyStore);
        Path passwordFile = absolutePath(properties, prefix + ".passwordFile");
        return new JGroupsTransportConfiguration(required(properties, prefix + ".bindAddress"),
                integer(properties, prefix + ".bindPort"), addressList(properties, prefix + ".initialHosts"),
                addressList(properties, prefix + ".allowedMemberHosts"), keyStore.toString(),
                required(properties, prefix + ".keyStoreType"), readProtectedText(passwordFile),
                required(properties, prefix + ".keyAlias"));
    }

    /**
     * Loads deployment-owned Ed25519 verification anchors from Base64-encoded X.509 public-key files.
     *
     * @param keyFiles stable Themis key IDs mapped to protected public-key files
     * @return immutable trusted-key set
     * @throws Exception if a key cannot be read or decoded
     * @throws NullPointerException if {@code keyFiles} is null
     * @throws IllegalArgumentException if the mapping is empty or a key ID is invalid
     */
    public static TrustAnchors loadTrustAnchors(Map<String, Path> keyFiles) throws Exception {
        Objects.requireNonNull(keyFiles, "keyFiles");
        if (keyFiles.isEmpty()) {
            throw new IllegalArgumentException("at least one Themis trust anchor is required");
        }
        KeyFactory factory = KeyFactory.getInstance("Ed25519");
        Map<String, PublicKey> keys = new java.util.HashMap<>();
        for (Map.Entry<String, Path> entry : keyFiles.entrySet()) {
            byte[] encoded = Base64.getDecoder().decode(readProtectedText(entry.getValue()));
            keys.put(entry.getKey(), factory.generatePublic(new X509EncodedKeySpec(encoded)));
            Arrays.fill(encoded, (byte) 0);
        }
        return new TrustAnchors(keys);
    }

    /**
     * Builds a server TLS context using an owner-protected private-key store and password file.
     *
     * @param keyStoreFile absolute key-store path
     * @param keyStoreType configured JCA key-store type
     * @param passwordFile owner-only key-store password path
     * @return initialized TLS context
     * @throws Exception if the key store or credential is unavailable or invalid
     */
    public static SSLContext serverTlsContext(Path keyStoreFile, String keyStoreType, Path passwordFile)
            throws Exception {
        char[] password = readProtectedText(passwordFile).toCharArray();
        try {
            KeyStore keyStore = loadKeyStore(keyStoreFile, keyStoreType, password);
            KeyManagerFactory managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            managers.init(keyStore, password);
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(managers.getKeyManagers(), null, null);
            return context;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /**
     * Builds a client TLS context using only the deployment-configured trust store.
     *
     * @param trustStoreFile absolute trust-store path
     * @param trustStoreType configured JCA key-store type
     * @param passwordFile owner-only trust-store password path
     * @return initialized TLS context with the default hostname verifier retained by {@code HttpClient}
     * @throws Exception if the trust store or credential is unavailable or invalid
     */
    public static SSLContext clientTlsContext(Path trustStoreFile, String trustStoreType, Path passwordFile)
            throws Exception {
        char[] password = readProtectedText(passwordFile).toCharArray();
        try {
            KeyStore trustStore = loadKeyStore(trustStoreFile, trustStoreType, password);
            TrustManagerFactory managers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            managers.init(trustStore);
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, managers.getTrustManagers(), null);
            return context;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /**
     * Reads and decodes the current opaque Themis Passport header, allowing credential-file renewal without restart.
     *
     * @param passportFile owner-only file containing one {@link SignedPassportHeaderCodec} value
     * @param passportCodec canonical Themis Passport claims codec
     * @return untrusted envelope for direct submission to the configured Themis Satellite
     * @throws IOException if protected material is unavailable
     * @throws IllegalArgumentException if the header is malformed; Themis still verifies trust and currency
     */
    public static SignedPassport readSignedPassport(Path passportFile, PassportCodec passportCodec) throws IOException {
        Objects.requireNonNull(passportCodec, "passportCodec");
        return SignedPassportHeaderCodec.decode(readProtectedText(passportFile), passportCodec::decode);
    }

    private static KeyStore loadKeyStore(Path file, String type, char[] password) throws Exception {
        Objects.requireNonNull(file, "file");
        if (!file.isAbsolute() || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("key store must be an absolute regular file");
        }
        try {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS);
            if (!permissions.contains(PosixFilePermission.OWNER_READ)
                    || !java.util.Collections.disjoint(permissions, GROUP_OR_OTHER)) {
                throw new IOException("key store is accessible by group or other users");
            }
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("key-store permissions cannot be verified", unsupported);
        }
        KeyStore keyStore = KeyStore.getInstance(Objects.requireNonNull(type, "type"));
        try (var input = Files.newInputStream(file)) {
            keyStore.load(input, password);
        } catch (CertificateException invalid) {
            throw new IOException("key store contains invalid certificate material", invalid);
        }
        return keyStore;
    }

    private static void requireOwnerOnly(Path file) throws IOException {
        if (!file.isAbsolute() || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("protected key store must be an absolute regular file");
        }
        try {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(file, LinkOption.NOFOLLOW_LINKS);
            if (!permissions.contains(PosixFilePermission.OWNER_READ)
                    || !java.util.Collections.disjoint(permissions, GROUP_OR_OTHER)) {
                throw new IOException("protected key store permissions are not owner-only");
            }
        } catch (UnsupportedOperationException unsupported) {
            throw new IOException("key-store permissions cannot be verified", unsupported);
        }
    }

    private static int integer(Properties properties, String key) {
        try {
            return Integer.parseInt(required(properties, key));
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(key + " must be an integer", invalid);
        }
    }

    private static java.util.List<String> addressList(Properties properties, String key) {
        java.util.List<String> values = java.util.Arrays.stream(required(properties, key).split(",", -1))
                .map(String::strip).toList();
        if (values.stream().anyMatch(String::isBlank) || values.stream().distinct().count() != values.size()) {
            throw new IllegalArgumentException(key + " must contain unique explicit member addresses");
        }
        return values;
    }
}