/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import java.util.Objects;

/** Defensive signed envelope for a deployment identity assertion; possession alone does not grant normal processing. */
public final class SignedDeploymentIdentityAssertion {
    private final String keyId;
    private final byte[] canonicalClaims;
    private final byte[] signature;

    /**
     * Copies the signed claims and signature for later verification against deployment-managed trust anchors.
     *
     * @param keyId deployment-managed signing key identifier
     * @param canonicalClaims exact canonical assertion bytes
     * @param signature Ed25519 signature over the deployment-identity domain and canonical claims
     * @throws NullPointerException if a required value is absent
     * @throws IllegalArgumentException if the key ID or material size is invalid
     */
    public SignedDeploymentIdentityAssertion(String keyId, byte[] canonicalClaims, byte[] signature) {
        Objects.requireNonNull(keyId, "keyId");
        Objects.requireNonNull(canonicalClaims, "canonicalClaims");
        Objects.requireNonNull(signature, "signature");
        if (!keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || canonicalClaims.length == 0 || canonicalClaims.length > 4096
                || signature.length != 64) {
            throw new IllegalArgumentException("deployment identity signature material is malformed");
        }
        this.keyId = keyId;
        this.canonicalClaims = canonicalClaims.clone();
        this.signature = signature.clone();
    }

    /** @return deployment signing key identifier */
    public String keyId() {
        return keyId;
    }

    /** @return defensive copy of exact canonical signed claims */
    public byte[] canonicalClaims() {
        return canonicalClaims.clone();
    }

    /** @return defensive copy of the signature bytes */
    public byte[] signature() {
        return signature.clone();
    }

    @Override
    public String toString() {
        return "SignedDeploymentIdentityAssertion{keyId=" + keyId + ", claims=redacted, signature=redacted}";
    }
}