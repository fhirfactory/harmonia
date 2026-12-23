/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves the deployment status identity has an independent, bounded fail-closed signature path. */
class DeploymentIdentityAssertionTest {
    private static final Instant NOW = Instant.parse("2026-12-07T10:00:00Z");
    private static final String CENTRAL_ID = "central-a";
    private static final String IDENTITY_ID = "oidc:" + "a".repeat(64);

    /** A valid assertion is accepted only for its configured target, identity and freshness window. */
    @Test
    @DisplayName("THEMIS-CENT-0001 Deployment status assertion is independently trusted and time bounded")
    void verifierRequiresTrustedKeyTargetIdentityAndFreshness() throws Exception {
        KeyPair keys = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        Ed25519SignatureService signatures = new Ed25519SignatureService();
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        TrustAnchors anchors = new TrustAnchors(Map.of("deployment-key", keys.getPublic()));
        DeploymentIdentityAssertionSigner signer = new DeploymentIdentityAssertionSigner(keys.getPrivate(),
                "deployment-key", json, signatures);
        DeploymentIdentityAssertionVerifier verifier = new DeploymentIdentityAssertionVerifier(() -> anchors,
                Set.of(IDENTITY_ID), json, signatures, Clock.fixed(NOW, ZoneOffset.UTC),
                Duration.ofSeconds(60), Duration.ofSeconds(5));
        SignedDeploymentIdentityAssertion valid = signer.sign(assertion(NOW));

        assertTrue(verifier.verify(valid, CENTRAL_ID).isPresent());
        assertFalse(verifier.verify(valid, "central-b").isPresent());
        assertFalse(new DeploymentIdentityAssertionVerifier(() -> anchors, Set.of("oidc:" + "b".repeat(64)),
                json, signatures, Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofSeconds(60), Duration.ofSeconds(5))
                .verify(valid, CENTRAL_ID).isPresent());

        byte[] invalidSignature = valid.signature();
        invalidSignature[0] ^= 0x01;
        assertFalse(verifier.verify(new SignedDeploymentIdentityAssertion(valid.keyId(), valid.canonicalClaims(),
                invalidSignature), CENTRAL_ID).isPresent());
        assertFalse(verifier.verify(signer.sign(assertion(NOW.minusSeconds(61))), CENTRAL_ID).isPresent());
        assertFalse(verifier.verify(signer.sign(assertion(NOW.plusSeconds(6))), CENTRAL_ID).isPresent());
    }

    private static DeploymentIdentityAssertion assertion(Instant issuedAt) {
        return new DeploymentIdentityAssertion(CENTRAL_ID, IDENTITY_ID, issuedAt, UUID.randomUUID());
    }
}