/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.util.Objects;

/**
 * Safe Agent-side heartbeat, observation or deregistration outcome.
 *
 * @param status update outcome
 * @param reasonCode bounded non-sensitive reason token
 */
public record AgentUpdateResponse(Status status, String reasonCode) {
    /** Confirmed, rejected and unresolved outcomes are not collapsed. */
    public enum Status {
        /** The server explicitly confirmed the update. */
        ACCEPTED,
        /** The request was explicitly refused. */
        REJECTED,
        /** The remote outcome is unknown and must not be treated as applied. */
        UNRESOLVED
    }

    /**
     * Validates a non-sensitive result code.
     *
     * @throws NullPointerException if status or reason code is null
     * @throws IllegalArgumentException if reason code syntax is invalid
     */
    public AgentUpdateResponse {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Agent update response is malformed");
        }
    }
}