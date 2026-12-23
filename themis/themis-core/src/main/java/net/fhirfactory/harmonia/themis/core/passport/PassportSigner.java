/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.passport;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/**
 * Creates domain-separated Ed25519 Passport envelopes for later local verification. Claims are canonically
 * encoded and signed with a dedicated Passport purpose string; this class does not issue, renew or revoke
 * Passport authority, and its private key remains under the owning Central deployment's custody.
 */
public final class PassportSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.passport.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final PassportCodec codec;
    private final Ed25519SignatureService signatures;

    /**
     * Configures the private signing key, its deployment key ID and the claim/signature codecs.
     *
     * @param signingKey private Ed25519 key held by Central
     * @param keyId stable trusted identifier included in the signature input
     * @param codec canonical Passport claim codec
     * @param signatures domain-separated Ed25519 service
     * @throws NullPointerException if a required dependency is {@code null}
     * @throws IllegalArgumentException if keyId is malformed
     */
    public PassportSigner(PrivateKey signingKey, String keyId, PassportCodec codec,
                          Ed25519SignatureService signatures) {
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        if (keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("keyId has an invalid format");
        }
        this.keyId = keyId;
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

    /**
     * Canonically encodes and signs Passport claims; every consumer must still verify trust, validity and currency.
     *
     * @param passport immutable claims authorized by the caller's lifecycle operation
     * @return defensive signed envelope for local cryptographic verification
     * @throws NullPointerException if passport is {@code null}
     * @throws IllegalStateException if the JDK Ed25519 provider cannot sign the claims
     */
    public SignedPassport sign(Passport passport) {
        byte[] claims = codec.encode(passport);
        try {
            byte[] signature = signatures.sign(signingKey, SIGNATURE_DOMAIN, keyId, claims);
            return new SignedPassport(passport, keyId, claims, signature);
        } catch (GeneralSecurityException failure) {
            throw new IllegalStateException("Passport signing failed", failure);
        }
    }
}