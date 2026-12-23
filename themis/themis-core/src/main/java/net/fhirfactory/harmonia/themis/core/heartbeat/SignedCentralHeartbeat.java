/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.util.Objects;
/**
 * Defensive signed transport envelope for Central authority heartbeat state. The object and its canonical payload
 * are retained together so verification can detect substitution; construction validates only envelope shape,
 * not signature trust, payload correspondence or freshness.
 */
public final class SignedCentralHeartbeat {
    private final CentralAuthorityHeartbeat heartbeat;
    private final String keyId;
    private final byte[] canonicalPayload;
    private final byte[] signature;

    /**
     * Captures the exact canonical payload and signature defensively for later verification.
     *
     * @param heartbeat decoded heartbeat object asserted by the envelope
     * @param keyId deployment-managed signing key identifier
     * @param canonicalPayload exact canonical heartbeat bytes covered by the signature
     * @param signature signature over the heartbeat-specific domain and payload
     * @throws NullPointerException if a required value or byte array is {@code null}
     * @throws IllegalArgumentException if key ID is malformed or payload/signature is empty or oversized
     */
    public SignedCentralHeartbeat(CentralAuthorityHeartbeat heartbeat, String keyId,
                                  byte[] canonicalPayload, byte[] signature) {
        this.heartbeat = Objects.requireNonNull(heartbeat, "heartbeat");
        if (keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("keyId has an invalid format");
        }
        this.keyId = keyId;
        this.canonicalPayload = Objects.requireNonNull(canonicalPayload, "canonicalPayload").clone();
        this.signature = Objects.requireNonNull(signature, "signature").clone();
        if (this.canonicalPayload.length == 0 || this.canonicalPayload.length > 1024 * 1024
                || this.signature.length == 0) {
            throw new IllegalArgumentException("heartbeat payload and signature must be non-empty and bounded");
        }
    }

    /**
     * Returns the decoded object that the verifier must compare with the canonical payload.
     *
     * @return immutable heartbeat state carried by the envelope
     */
    public CentralAuthorityHeartbeat heartbeat() {
        return heartbeat;
    }

    /**
     * Returns the deployment key identifier used for trust-anchor lookup.
     *
     * @return stable signing key identifier
     */
    public String keyId() {
        return keyId;
    }

    /**
     * Returns a copy of the exact signed canonical heartbeat bytes.
     *
     * @return defensive copy of canonical payload
     */
    public byte[] canonicalPayload() {
        return canonicalPayload.clone();
    }

    /**
     * Returns a copy of the cryptographic signature for verification.
     *
     * @return defensive copy of the signature bytes
     */
    public byte[] signature() {
        return signature.clone();
    }
}