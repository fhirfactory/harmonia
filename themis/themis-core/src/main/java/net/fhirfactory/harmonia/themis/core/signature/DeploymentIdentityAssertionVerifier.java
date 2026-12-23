/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import java.security.GeneralSecurityException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Validates short-lived deployment identity assertions against protected trust and identity allowlists. */
public final class DeploymentIdentityAssertionVerifier {
    private static final String SIGNATURE_DOMAIN = "THEMIS-DEPLOYMENT-IDENTITY";
    private final Supplier<TrustAnchors> trustAnchors;
    private final Set<String> deploymentIdentityIds;
    private final CanonicalJsonCodec codec;
    private final Ed25519SignatureService signatures;
    private final Clock clock;
    private final Duration maximumAge;
    private final Duration futureSkew;

    /**
     * Configures an independent, bounded verification path usable while the normal repository is unavailable.
     *
     * @param trustAnchors protected deployment key set supplier
     * @param deploymentIdentityIds explicit identities authorized to inspect local status
     * @param codec canonical bounded JSON codec
     * @param signatures Ed25519 verification service
     * @param clock trusted timestamp source
     * @param maximumAge maximum accepted assertion age
     * @param futureSkew permitted clock difference into the future
     * @throws NullPointerException if an input is absent
     * @throws IllegalArgumentException if identity set is empty or either time bound is non-positive
     */
    public DeploymentIdentityAssertionVerifier(Supplier<TrustAnchors> trustAnchors,
                                               Set<String> deploymentIdentityIds,
                                               CanonicalJsonCodec codec,
                                               Ed25519SignatureService signatures,
                                               Clock clock, Duration maximumAge, Duration futureSkew) {
        this.trustAnchors = Objects.requireNonNull(trustAnchors, "trustAnchors");
        this.deploymentIdentityIds = Set.copyOf(Objects.requireNonNull(deploymentIdentityIds,
                "deploymentIdentityIds"));
        if (this.deploymentIdentityIds.isEmpty()
                || this.deploymentIdentityIds.stream().anyMatch(identity -> identity == null
                || !identity.matches("oidc:[0-9a-f]{64}"))) {
            throw new IllegalArgumentException("deployment identity allowlist is empty or malformed");
        }
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumAge = positive(maximumAge, "maximumAge");
        this.futureSkew = positive(futureSkew, "futureSkew");
    }

    /**
     * Verifies signature, exact canonical bytes, target, deployment identity and bounded freshness.
     *
     * @param signed signed claims to validate
     * @param expectedCentralNodeId local Central identity that the assertion must name
     * @return verified identity claims, or empty when any authority fact is unavailable or invalid
     */
    public Optional<VerifiedDeploymentIdentity> verify(SignedDeploymentIdentityAssertion signed,
                                                       String expectedCentralNodeId) {
        if (signed == null || expectedCentralNodeId == null) {
            return Optional.empty();
        }
        try {
            TrustAnchors anchors = trustAnchors.get();
            if (anchors == null) {
                return Optional.empty();
            }
            var key = anchors.verificationKeys().get(signed.keyId());
            if (key == null) {
                return Optional.empty();
            }
            byte[] claims = signed.canonicalClaims();
            if (!signatures.verify(key, SIGNATURE_DOMAIN, signed.keyId(), claims, signed.signature())) {
                return Optional.empty();
            }
            DeploymentIdentityAssertion assertion = DeploymentIdentityAssertion.fromCanonicalBytes(claims, codec);
            if (!java.util.Arrays.equals(claims, assertion.canonicalBytes(codec))
                    || !assertion.centralNodeId().equals(expectedCentralNodeId)
                    || !deploymentIdentityIds.contains(assertion.deploymentIdentityId())) {
                return Optional.empty();
            }
            Instant now = clock.instant();
            if (assertion.issuedAt().isAfter(now.plus(futureSkew))
                    || Duration.between(assertion.issuedAt(), now).compareTo(maximumAge) > 0) {
                return Optional.empty();
            }
            return Optional.of(new VerifiedDeploymentIdentity(assertion.centralNodeId(),
                    assertion.deploymentIdentityId(), assertion.issuedAt(), assertion.assertionId()));
        } catch (RuntimeException | GeneralSecurityException unavailable) {
            return Optional.empty();
        }
    }

    private static Duration positive(Duration duration, String field) {
        Objects.requireNonNull(duration, field);
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return duration;
    }

    /** Verified deployment identity used only for the explicitly bounded local status operation. */
    public record VerifiedDeploymentIdentity(String centralNodeId, String deploymentIdentityId,
                                             Instant assertedAt, java.util.UUID assertionId) {
        /** Validates the facts retained after signature and deployment policy verification. */
        public VerifiedDeploymentIdentity {
            Objects.requireNonNull(centralNodeId, "centralNodeId");
            Objects.requireNonNull(deploymentIdentityId, "deploymentIdentityId");
            Objects.requireNonNull(assertedAt, "assertedAt");
            Objects.requireNonNull(assertionId, "assertionId");
        }
    }
}