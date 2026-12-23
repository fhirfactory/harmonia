/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat.datatypes;

import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.valuesets.HeartbeatVerificationStatus;
/**
 * Heartbeat-verification outcome that exposes Central authority state only after every trust, signature,
 * canonical-content and freshness check succeeds. Failure statuses intentionally carry no heartbeat so callers
 * cannot accidentally consume stale or unauthenticated currency information.
 */
public record HeartbeatVerificationResult(HeartbeatVerificationStatus status,
                                          CentralAuthorityHeartbeat heartbeat) {
    /**
     * Enforces that heartbeat authority is present exactly for the fully valid status.
     *
     * @param status explicit trust/freshness result
     * @param heartbeat verified state, present only for {@link HeartbeatVerificationStatus#VALID}
     * @throws NullPointerException if status is {@code null}
     * @throws IllegalArgumentException if status and heartbeat presence disagree
     */
    public HeartbeatVerificationResult {
        Objects.requireNonNull(status, "status");
        if ((status == HeartbeatVerificationStatus.VALID) != (heartbeat != null)) {
            throw new IllegalArgumentException("only a valid result may expose heartbeat state");
        }
    }

    /**
     * Exposes heartbeat state only when the verification result is valid.
     *
     * @return verified state when status is valid, otherwise empty
     */
    public Optional<CentralAuthorityHeartbeat> verifiedHeartbeat() {
        return Optional.ofNullable(heartbeat);
    }
}