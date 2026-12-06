/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/** Creates Ed25519-signed Passport envelopes for locally verifiable authority. */
public final class PassportSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.passport.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final PassportCodec codec;
    private final Ed25519SignatureService signatures;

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

    /** Signs claims; signature verification remains mandatory at every use site. */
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