/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.heartbeat.datatypes;

import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;

import net.fhirfactory.harmonia.themis.core.heartbeat.valuesets.HeartbeatVerificationStatus;
/** Heartbeat result that exposes state only after signature and freshness checks succeed. */
public record HeartbeatVerificationResult(HeartbeatVerificationStatus status,
                                          CentralAuthorityHeartbeat heartbeat) {
    public HeartbeatVerificationResult {
        Objects.requireNonNull(status, "status");
        if ((status == HeartbeatVerificationStatus.VALID) != (heartbeat != null)) {
            throw new IllegalArgumentException("only a valid result may expose heartbeat state");
        }
    }

    public Optional<CentralAuthorityHeartbeat> verifiedHeartbeat() {
        return Optional.ofNullable(heartbeat);
    }
}