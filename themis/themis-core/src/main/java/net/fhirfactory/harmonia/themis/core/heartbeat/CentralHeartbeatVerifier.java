/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.datatypes.HeartbeatVerificationResult;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.valuesets.HeartbeatVerificationStatus;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
/**
 * Verifies deployment trust, Ed25519 signature, canonical object/payload correspondence and bounded freshness
 * before exposing heartbeat authority state. Each failure maps to a distinct status so an unknown key, stale
 * heartbeat, malformed envelope or unavailable trust/clock cannot be confused with valid currency.
 */
public final class CentralHeartbeatVerifier {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.heartbeat.v1";
    private final Supplier<TrustAnchors> trustAnchors;
    private final CentralHeartbeatCodec codec;
    private final Ed25519SignatureService signatures;
    private final Clock clock;
    private final Duration maximumAge;
    private final Duration maximumFutureSkew;

    /**
     * Configures key lookup, canonical decoding, signature verification, clock and permitted time window.
     *
     * @param trustAnchors supplier for current deployment-managed verification keys
     * @param codec canonical heartbeat payload decoder
     * @param signatures domain-separated signature verifier
     * @param clock trusted time source used for freshness checks
     * @param maximumAge positive maximum age accepted for an issued heartbeat
     * @param maximumFutureSkew non-negative allowance for issuer clock skew into the future
     * @throws NullPointerException if a required dependency or duration is {@code null}
     * @throws IllegalArgumentException if maximumAge is not positive or future skew is negative
     */
    public CentralHeartbeatVerifier(Supplier<TrustAnchors> trustAnchors, CentralHeartbeatCodec codec,
                                    Ed25519SignatureService signatures, Clock clock,
                                    Duration maximumAge, Duration maximumFutureSkew) {
        this.trustAnchors = Objects.requireNonNull(trustAnchors, "trustAnchors");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumAge = positive(maximumAge, "maximumAge");
        this.maximumFutureSkew = Objects.requireNonNull(maximumFutureSkew, "maximumFutureSkew");
        if (maximumFutureSkew.isNegative()) {
            throw new IllegalArgumentException("maximumFutureSkew must not be negative");
        }
    }

    /**
     * Checks trust, signature, canonical equality and issued-at bounds in that order; authority state is returned
     * only for the {@link HeartbeatVerificationStatus#VALID} result.
     *
     * @param signed signed heartbeat envelope to verify
     * @return explicit verification status and heartbeat state only when fully valid
     */
    public HeartbeatVerificationResult verify(SignedCentralHeartbeat signed) {
        if (signed == null) {
            return result(HeartbeatVerificationStatus.MALFORMED);
        }
        TrustAnchors anchors;
        try {
            anchors = trustAnchors.get();
        } catch (RuntimeException unavailable) {
            return result(HeartbeatVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        if (anchors == null) {
            return result(HeartbeatVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        PublicKey key = anchors.verificationKeys().get(signed.keyId());
        if (key == null) {
            return result(HeartbeatVerificationStatus.UNKNOWN_KEY);
        }
        byte[] payload = signed.canonicalPayload();
        try {
            if (!signatures.verify(key, SIGNATURE_DOMAIN, signed.keyId(), payload, signed.signature())) {
                return result(HeartbeatVerificationStatus.INVALID_SIGNATURE);
            }
        } catch (GeneralSecurityException failure) {
            return result(HeartbeatVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        CentralAuthorityHeartbeat heartbeat;
        try {
            heartbeat = codec.decode(payload);
            if (!heartbeat.equals(signed.heartbeat())) {
                return result(HeartbeatVerificationStatus.MALFORMED);
            }
        } catch (RuntimeException invalid) {
            return result(HeartbeatVerificationStatus.MALFORMED);
        }
        try {
            Instant now = clock.instant();
            if (heartbeat.issuedAt().isAfter(now.plus(maximumFutureSkew))) {
                return result(HeartbeatVerificationStatus.FUTURE);
            }
            if (heartbeat.issuedAt().isBefore(now.minus(maximumAge))) {
                return result(HeartbeatVerificationStatus.STALE);
            }
        } catch (RuntimeException unavailableClock) {
            return result(HeartbeatVerificationStatus.AUTHORITY_UNAVAILABLE);
        }
        return new HeartbeatVerificationResult(HeartbeatVerificationStatus.VALID, heartbeat);
    }

    /** Receiving a verified heartbeat cannot extend its original verification age ceiling. */
    public Duration maximumAge() { return maximumAge; }

    /** Keeps age configuration strictly positive so stale-heartbeat rejection cannot be disabled accidentally. */
    private static Duration positive(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }

    private static HeartbeatVerificationResult result(HeartbeatVerificationStatus status) {
        return new HeartbeatVerificationResult(status, null);
    }
}