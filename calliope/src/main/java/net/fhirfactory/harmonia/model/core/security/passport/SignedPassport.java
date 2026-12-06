/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.passport;

import java.util.Objects;

/** Signed Passport transport envelope; the signature must be verified before authority is used. */
public final class SignedPassport {
    private final Passport passport;
    private final String keyId;
    private final byte[] canonicalClaims;
    private final byte[] signature;

    /** Copies cryptographic material defensively; construction alone proves no authority. */
    public SignedPassport(Passport passport, String keyId, byte[] canonicalClaims, byte[] signature) {
        this.passport = Objects.requireNonNull(passport, "passport");
        if (keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("keyId has an invalid format");
        }
        this.keyId = keyId;
        this.canonicalClaims = Objects.requireNonNull(canonicalClaims, "canonicalClaims").clone();
        this.signature = Objects.requireNonNull(signature, "signature").clone();
        if (this.canonicalClaims.length == 0 || this.canonicalClaims.length > 64 * 1024
                || this.signature.length == 0) {
            throw new IllegalArgumentException("canonical claims and signature must not be empty");
        }
    }

    /** Returns the claims that require signature verification. */
    public Passport passport() {
        return passport;
    }

    /** Returns the deployment-managed signing key identifier. */
    public String keyId() {
        return keyId;
    }

    /** Returns a defensive copy of the exact signed claim bytes. */
    public byte[] canonicalClaims() {
        return canonicalClaims.clone();
    }

    /** Returns a defensive copy of the signature. */
    public byte[] signature() {
        return signature.clone();
    }
}