/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.util.Objects;

/** Signed canonical transport envelope for a Central authority heartbeat. */
public final class SignedCentralHeartbeat {
    private final CentralAuthorityHeartbeat heartbeat;
    private final String keyId;
    private final byte[] canonicalPayload;
    private final byte[] signature;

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

    public CentralAuthorityHeartbeat heartbeat() {
        return heartbeat;
    }

    public String keyId() {
        return keyId;
    }

    public byte[] canonicalPayload() {
        return canonicalPayload.clone();
    }

    public byte[] signature() {
        return signature.clone();
    }
}