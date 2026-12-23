/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Signs short-lived deployment identity assertions independently of PostgreSQL, Keycloak and Kleio. */
public final class DeploymentIdentityAssertionSigner {
    private static final String SIGNATURE_DOMAIN = "THEMIS-DEPLOYMENT-IDENTITY";
    private final PrivateKey privateKey;
    private final String keyId;
    private final CanonicalJsonCodec codec;
    private final Ed25519SignatureService signatures;

    /**
     * Configures protected deployment signing material and canonical assertion encoding.
     *
     * @param privateKey deployment-protected Ed25519 private key
     * @param keyId stable deployment key identifier
     * @param codec canonical bounded JSON codec
     * @param signatures domain-separated Ed25519 service
     * @throws NullPointerException if a required dependency is absent
     */
    public DeploymentIdentityAssertionSigner(PrivateKey privateKey, String keyId, CanonicalJsonCodec codec,
                                             Ed25519SignatureService signatures) {
        this.privateKey = Objects.requireNonNull(privateKey, "privateKey");
        this.keyId = Objects.requireNonNull(keyId, "keyId");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

    /**
     * Signs the exact deployment identity, target, time and nonce claims.
     *
     * @param assertion validated deployment assertion claims
     * @return defensive signed transport envelope
     * @throws GeneralSecurityException if Ed25519 signing fails
     */
    public SignedDeploymentIdentityAssertion sign(DeploymentIdentityAssertion assertion)
            throws GeneralSecurityException {
        byte[] claims = Objects.requireNonNull(assertion, "assertion").canonicalBytes(codec);
        return new SignedDeploymentIdentityAssertion(keyId, claims,
                signatures.sign(privateKey, SIGNATURE_DOMAIN, keyId, claims));
    }
}