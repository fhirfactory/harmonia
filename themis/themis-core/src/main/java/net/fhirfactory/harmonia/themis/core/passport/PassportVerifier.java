/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport;

import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.SignatureException;
import java.time.Clock;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.passport.PassportCurrency;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/** Verifies signed Passport claims, time validity and current local revocation authority. */
public final class PassportVerifier {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.passport.v1";
    private final Supplier<TrustAnchors> trustAnchors;
    private final PassportCodec codec;
    private final Ed25519SignatureService signatures;
    private final PassportCurrency currency;
    private final Clock clock;

    public PassportVerifier(Supplier<TrustAnchors> trustAnchors, PassportCodec codec,
                            Ed25519SignatureService signatures, PassportCurrency currency, Clock clock) {
        this.trustAnchors = Objects.requireNonNull(trustAnchors, "trustAnchors");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Withholds claims for every invalid, expired, revoked or uncertain result. */
    public PassportVerificationResult verify(SignedPassport signedPassport) {
        if (signedPassport == null) {
            return result(PassportVerificationStatus.MALFORMED);
        }
        TrustAnchors anchors;
        try {
            anchors = trustAnchors.get();
        } catch (RuntimeException unavailable) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        if (anchors == null) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        PublicKey key = anchors.verificationKeys().get(signedPassport.keyId());
        if (key == null) {
            return result(PassportVerificationStatus.UNKNOWN_KEY);
        }
        byte[] claims = signedPassport.canonicalClaims();
        Passport decoded;
        try {
            decoded = codec.decode(claims);
        } catch (RuntimeException malformed) {
            return result(PassportVerificationStatus.MALFORMED);
        }
        if (!decoded.equals(signedPassport.passport())) {
            return result(PassportVerificationStatus.MALFORMED);
        }
        try {
            if (!signatures.verify(key, SIGNATURE_DOMAIN, signedPassport.keyId(), claims,
                    signedPassport.signature())) {
                return result(PassportVerificationStatus.INVALID_SIGNATURE);
            }
        } catch (SignatureException invalidSignature) {
            return result(PassportVerificationStatus.INVALID_SIGNATURE);
        } catch (GeneralSecurityException unavailable) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        java.time.Instant now;
        try {
            now = clock.instant();
        } catch (RuntimeException unavailable) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        if (decoded.issuedAt().isAfter(now)) {
            return result(PassportVerificationStatus.NOT_YET_VALID);
        }
        if (!decoded.expiresAt().isAfter(now)) {
            return result(PassportVerificationStatus.EXPIRED);
        }
        PassportCurrencyStatus currencyStatus;
        try {
            currencyStatus = currency.check(decoded);
        } catch (RuntimeException unavailable) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        if (currencyStatus == null) {
            return result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        return switch (currencyStatus) {
            case CURRENT -> new PassportVerificationResult(PassportVerificationStatus.VALID, decoded);
            case REVOKED -> result(PassportVerificationStatus.REVOKED);
            case STALE -> result(PassportVerificationStatus.STALE);
            case UNAVAILABLE -> result(PassportVerificationStatus.AUTHORITY_UNAVAILABLE);
        };
    }

    private static PassportVerificationResult result(PassportVerificationStatus status) {
        return new PassportVerificationResult(status, null);
    }
}