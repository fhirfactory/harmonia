/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/**
 * Produces domain-separated signed Central heartbeats using deployment-managed private-key material. The heartbeat
 * codec defines the canonical payload and the Ed25519 service binds the heartbeat-specific domain and key ID,
 * preventing the same signature from being reused as a repository snapshot or Passport signature.
 */
public final class CentralHeartbeatSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.heartbeat.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final CentralHeartbeatCodec codec;
    private final Ed25519SignatureService signatures;

    /**
     * Installs the signing key and the canonical/signature services for Central currency messages.
     *
     * @param signingKey private Ed25519 key held by the Central authority boundary
     * @param keyId configured identifier bound into each signature
     * @param codec canonical heartbeat payload codec
     * @param signatures domain-separated Ed25519 signing service
     * @throws NullPointerException if any dependency is {@code null}
     */
    public CentralHeartbeatSigner(PrivateKey signingKey, String keyId, CentralHeartbeatCodec codec,
                                  Ed25519SignatureService signatures) {
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        this.keyId = Objects.requireNonNull(keyId, "keyId");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

    /**
     * Canonically serializes and signs the supplied heartbeat for its dedicated signature domain.
     *
     * @param heartbeat authority state to distribute
     * @return envelope containing the state, exact canonical bytes and Ed25519 signature
     * @throws NullPointerException if heartbeat is {@code null}
     * @throws IllegalStateException if the cryptographic provider cannot sign the canonical payload
     */
    public SignedCentralHeartbeat sign(CentralAuthorityHeartbeat heartbeat) {
        byte[] payload = codec.encode(heartbeat);
        try {
            return new SignedCentralHeartbeat(heartbeat, keyId, payload,
                    signatures.sign(signingKey, SIGNATURE_DOMAIN, keyId, payload));
        } catch (GeneralSecurityException failure) {
            throw new IllegalStateException("Central heartbeat signing failed", failure);
        }
    }
}