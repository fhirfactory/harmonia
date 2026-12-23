/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;

/**
 * Safe Agent-side registration outcome returned by the Central CP-Mesh API; it never retains Passport or response text.
 *
 * @param status registration result category
 * @param identity assigned incarnation, present only for {@link Status#ACCEPTED}
 * @param reasonCode bounded non-sensitive reason token
 */
public record AgentRegistrationResponse(Status status, ComponentIdentity identity, String reasonCode) {
    /** Confirmed registration, rejection and unresolved authority outcomes remain distinct. */
    public enum Status {
        /** Central confirmed the registration and assigned the supplied process incarnation. */
        ACCEPTED,
        /** Central explicitly rejected the request. */
        REJECTED,
        /** The client cannot establish whether Central applied the request. */
        UNRESOLVED
    }

    /**
     * Validates the accepted identity/result correspondence and safe reason code.
     *
     * @throws NullPointerException if status or reason code is null
     * @throws IllegalArgumentException if identity presence conflicts with status or reason syntax is invalid
     */
    public AgentRegistrationResponse {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                || status == Status.ACCEPTED && identity == null
                || status != Status.ACCEPTED && identity != null) {
            throw new IllegalArgumentException("Agent registration response is malformed");
        }
    }
}