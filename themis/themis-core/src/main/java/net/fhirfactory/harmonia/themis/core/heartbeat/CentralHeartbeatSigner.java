/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/** Signs Central heartbeat state independently from snapshot and Passport envelopes. */
public final class CentralHeartbeatSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.heartbeat.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final CentralHeartbeatCodec codec;
    private final Ed25519SignatureService signatures;

    public CentralHeartbeatSigner(PrivateKey signingKey, String keyId, CentralHeartbeatCodec codec,
                                  Ed25519SignatureService signatures) {
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        this.keyId = Objects.requireNonNull(keyId, "keyId");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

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