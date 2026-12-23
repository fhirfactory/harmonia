/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.distribution;

import java.util.List;
import java.util.Objects;
/**
 * Immutable deployment configuration for an encrypted and authenticated JGroups TCP control stack. Discovery
 * and membership endpoints are explicit, while keystore credentials are injected from an external secret
 * source rather than repository defaults. The rendered stack contains the password and therefore must be
 * treated as secret-bearing configuration, not logged or persisted in diagnostics.
 */
public record JGroupsTransportConfiguration(
        String bindAddress,
        int bindPort,
        List<String> initialHosts,
        List<String> allowedMemberHosts,
        String keyStoreName,
        String keyStoreType,
        String keyStorePassword,
        String keyAlias) {
    /**
     * Validates explicit endpoints and secret-bearing keystore settings before stack generation.
     *
     * @param bindAddress address on which the local transport listens
     * @param bindPort valid TCP port for the local transport
     * @param initialHosts non-empty JGroups host[port] discovery list
     * @param allowedMemberHosts non-empty authenticated host/port membership allowlist
     * @param keyStoreName externally provisioned keystore path or name
     * @param keyStoreType allowed keystore representation, such as JKS or PKCS12
     * @param keyStorePassword externally supplied password of at least the configured minimum length
     * @param keyAlias signing/encryption key alias in the keystore
     * @throws NullPointerException if required values or lists are absent
     * @throws IllegalArgumentException if ports, endpoints, keystore type or required text are invalid
     */
    public JGroupsTransportConfiguration {
        requireText(bindAddress, "bindAddress");
        if (bindPort < 1 || bindPort > 65_535) {
            throw new IllegalArgumentException("bindPort is outside the TCP port range");
        }
        initialHosts = List.copyOf(Objects.requireNonNull(initialHosts, "initialHosts"));
        if (initialHosts.isEmpty() || initialHosts.stream().anyMatch(host -> !validEndpoint(host, '[', ']'))) {
            throw new IllegalArgumentException("initialHosts must contain explicit host[port] entries");
        }
        allowedMemberHosts = List.copyOf(Objects.requireNonNull(allowedMemberHosts, "allowedMemberHosts"));
        if (allowedMemberHosts.isEmpty() || allowedMemberHosts.stream().anyMatch(host -> !validEndpoint(host, '/', '\0'))) {
            throw new IllegalArgumentException("allowedMemberHosts must contain explicit host/port entries");
        }
        requireText(keyStoreName, "keyStoreName");
        requireText(keyStoreType, "keyStoreType");
        if (!keyStoreType.matches("JKS|JCEKS|PKCS12")) {
            throw new IllegalArgumentException("keyStoreType is not an allowed keystore type");
        }
        requireText(keyAlias, "keyAlias");
        if (keyStorePassword == null || keyStorePassword.length() < 12) {
            throw new IllegalArgumentException("keystore password must contain at least 12 characters");
        }
    }

    /**
     * Renders the configured TCP stack with fixed-member authentication and AES symmetric payload encryption.
     * XML metacharacters are escaped, but the returned XML embeds the keystore password and must be handled as
     * secret material by the deployment bootstrapper.
     *
     * @return complete JGroups stack XML containing the configured endpoints and secret-backed encryption settings
     */
    public String stackXml() {
        String hosts = String.join(",", initialHosts);
        return """
                <config xmlns=\"urn:org:jgroups\">
                  <TCP bind_addr=\"%s\" bind_port=\"%d\" port_range=\"0\" />
                  <TCPPING initial_hosts=\"%s\" port_range=\"0\" />
                  <MERGE3 />
                  <FD_SOCK2 />
                  <FD_ALL3 timeout=\"9000\" interval=\"3000\" />
                  <VERIFY_SUSPECT2 />
                  <SYM_ENCRYPT keystore_name=\"%s\" keystore_type=\"%s\"
                              store_password=\"%s\" key_password=\"%s\" alias=\"%s\"
                              sym_algorithm=\"AES\" />
                  <pbcast.NAKACK2 />
                  <UNICAST3 />
                  <pbcast.STABLE />
                  <FRAG4 />
                  <AUTH auth_class=\"org.jgroups.auth.FixedMembershipToken\" />
                  <pbcast.GMS join_timeout=\"5000\" />
                </config>
                """.formatted(xml(bindAddress), bindPort, xml(hosts), xml(keyStoreName), xml(keyStoreType),
                xml(keyStorePassword), xml(keyStorePassword), xml(keyAlias));
    }

    /**
     * Redacts the keystore password while retaining non-secret topology information for diagnostics.
     *
     * @return safe configuration summary without cryptographic password material
     */
    @Override
    public String toString() {
        return "JGroupsTransportConfiguration{bindAddress=" + bindAddress + ", bindPort=" + bindPort
                + ", initialHosts=" + initialHosts + ", keyStoreName=" + keyStoreName
                + ", memberAllowlist=" + allowedMemberHosts + ", encryptionKey=redacted}";
    }

    private static String xml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    private static boolean validEndpoint(String value, char separator, char closing) {
        if (value == null) {
            return false;
        }
        int split = value.lastIndexOf(separator);
        if (split <= 0 || split == value.length() - 1) {
            return false;
        }
        String host = value.substring(0, split);
        String portText = closing == '\0' ? value.substring(split + 1)
                : value.substring(split + 1, value.length() - 1);
        if (host.isBlank() || closing != '\0' && value.charAt(value.length() - 1) != closing
                || !portText.matches("[1-9][0-9]{0,4}")) {
            return false;
        }
        try {
            int port = Integer.parseInt(portText);
            return port <= 65_535;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }
}