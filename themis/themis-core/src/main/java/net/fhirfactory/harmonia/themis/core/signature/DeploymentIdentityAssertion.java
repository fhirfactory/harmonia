/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Immutable bounded claim that one deployment identity requests a local Central status observation. */
public record DeploymentIdentityAssertion(String centralNodeId, String deploymentIdentityId,
                                          Instant issuedAt, UUID assertionId) {
    /**
     * Validates identity, timestamp and replay-correlation claims before signing or verification.
     *
     * @param centralNodeId target Central deployment identity
     * @param deploymentIdentityId protected identity selected by deployment configuration
     * @param issuedAt trusted issue time
     * @param assertionId unique request assertion identifier
     * @throws NullPointerException if a required claim is absent
     * @throws IllegalArgumentException if either identity is malformed
     */
    public DeploymentIdentityAssertion {
        Objects.requireNonNull(centralNodeId, "centralNodeId");
        Objects.requireNonNull(deploymentIdentityId, "deploymentIdentityId");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(assertionId, "assertionId");
        if (!centralNodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !deploymentIdentityId.matches("oidc:[0-9a-f]{64}")) {
            throw new IllegalArgumentException("deployment assertion identity is malformed");
        }
    }

    /**
     * Encodes exact canonical claims for domain-separated Ed25519 signing.
     *
     * @param codec canonical bounded JSON codec
     * @return canonical bytes covered by the deployment identity signature
     */
    public byte[] canonicalBytes(CanonicalJsonCodec codec) {
        Objects.requireNonNull(codec, "codec");
        return codec.encode(Map.of("assertionId", assertionId.toString(), "centralNodeId", centralNodeId,
                "deploymentIdentityId", deploymentIdentityId, "issuedAt", issuedAt.toString()));
    }

    /**
     * Reconstructs typed claims only from the exact four-field canonical representation.
     *
     * @param bytes signed canonical claims
     * @param codec canonical bounded JSON codec
     * @return validated deployment identity assertion
     * @throws IllegalArgumentException if fields or canonical bytes are invalid
     */
    public static DeploymentIdentityAssertion fromCanonicalBytes(byte[] bytes, CanonicalJsonCodec codec) {
        Map<String, Object> values = object(Objects.requireNonNull(codec, "codec").decodeCanonical(bytes));
        if (values.size() != 4 || !values.keySet().containsAll(
                java.util.Set.of("assertionId", "centralNodeId", "deploymentIdentityId", "issuedAt"))) {
            throw new IllegalArgumentException("deployment assertion has missing or unknown claims");
        }
        try {
            return new DeploymentIdentityAssertion(text(values.get("centralNodeId")),
                    text(values.get("deploymentIdentityId")), Instant.parse(text(values.get("issuedAt"))),
                    UUID.fromString(text(values.get("assertionId"))));
        } catch (RuntimeException invalid) {
            throw new IllegalArgumentException("deployment assertion claim is malformed", invalid);
        }
    }

    private static Map<String, Object> object(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("deployment assertion must be a JSON object");
        }
        java.util.HashMap<String, Object> copy = new java.util.HashMap<>();
        map.forEach((key, child) -> {
            if (!(key instanceof String text)) {
                throw new IllegalArgumentException("deployment assertion key must be text");
            }
            copy.put(text, child);
        });
        return copy;
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("deployment assertion claim must be text");
        }
        return text;
    }
}