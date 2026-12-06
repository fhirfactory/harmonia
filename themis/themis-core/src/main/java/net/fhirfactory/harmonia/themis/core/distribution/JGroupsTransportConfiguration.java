/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.distribution;

import java.util.List;
import java.util.Objects;

/** External-secret-backed JGroups TCP stack configuration with encrypted payloads and authenticated joins. */
public record JGroupsTransportConfiguration(
        String bindAddress,
        int bindPort,
        List<String> initialHosts,
        List<String> allowedMemberHosts,
        String keyStoreName,
        String keyStoreType,
        String keyStorePassword,
        String keyAlias) {
    /** Validates network endpoints and keeps all cryptographic material outside repository defaults. */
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

    /** Produces a bounded XML stack with TCP discovery, fixed-member AUTH and AES SYM_ENCRYPT. */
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