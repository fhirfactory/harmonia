/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.passport;

import java.util.Objects;
/**
 * Defensive transport envelope pairing Passport claims with the exact canonical bytes and signature
 * supplied by the issuing authority. This Calliope value transports evidence only: construction does
 * not validate the encoding, identify a trusted key, or confer authority, so Core verification is
 * mandatory before Satellite or an application relies on the enclosed Passport.
 */
public final class SignedPassport {
    private final Passport passport;
    private final String keyId;
    private final byte[] canonicalClaims;
    private final byte[] signature;

    /**
     * Copies signed material so that later mutation of caller-owned arrays cannot change the evidence.
     * The key identifier is constrained for stable lookup, while cryptographic verification remains a
     * separate operation against configured trust anchors.
     *
     * @param passport claims represented by the signed envelope
     * @param keyId deployment-managed identifier of the signing key
     * @param canonicalClaims exact canonical claim bytes covered by the signature
     * @param signature signature over the domain-separated canonical claims
     * @throws NullPointerException if a required argument is {@code null}
     * @throws IllegalArgumentException if the key identifier is malformed or cryptographic data is empty,
     *         or if canonical claims exceed the supported size limit
     */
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

    /**
     * Returns the Passport claims transported with this envelope; callers must not treat them as trusted
     * until the signature, key trust and currency have been verified.
     *
     * @return immutable Passport claims carried by this envelope
     */
    public Passport passport() {
        return passport;
    }

    /**
     * Returns the key identifier to resolve against the configured signing trust set.
     *
     * @return deployment-managed signing-key identifier
     */
    public String keyId() {
        return keyId;
    }

    /**
     * Returns the exact bytes that the signer claims to have covered, isolated from caller mutation.
     *
     * @return a new array containing the canonical claim bytes
     */
    public byte[] canonicalClaims() {
        return canonicalClaims.clone();
    }

    /**
     * Returns the signature bytes for verification by the trusted cryptographic service.
     *
     * @return a new array containing the signature
     */
    public byte[] signature() {
        return signature.clone();
    }
}