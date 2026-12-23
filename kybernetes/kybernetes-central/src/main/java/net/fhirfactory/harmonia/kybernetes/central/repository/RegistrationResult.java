/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;

/**
 * Durable registration or deregistration outcome for one exact process incarnation.
 *
 * @param status transaction outcome
 * @param identity assigned/current identity, present only for acceptance
 * @param reasonCode bounded non-sensitive reason
 */
public record RegistrationResult(Status status, ComponentIdentity identity, String reasonCode) {
    /** Distinguishes accepted identity, rejection and unresolved transaction outcome. */
    public enum Status {
        /** The durable lifecycle operation is confirmed. */
        ACCEPTED,
        /** The request was durably rejected. */
        REJECTED,
        /** PostgreSQL could not establish whether the operation committed. */
        UNRESOLVED
    }

    /**
     * Requires an identity only for an accepted registration result and a safe reason code.
     *
     * @throws NullPointerException if status or reason is null
     * @throws IllegalArgumentException if identity presence conflicts with outcome or reason syntax is invalid
     */
    public RegistrationResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                || status == Status.ACCEPTED && identity == null
                || status != Status.ACCEPTED && identity != null) {
            throw new IllegalArgumentException("registration result is malformed");
        }
    }
}