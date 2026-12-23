/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.util.Objects;

/**
 * Safe result for heartbeat renewal or component observation persistence.
 *
 * @param status confirmed acceptance, rejection, or unresolved transaction outcome
 * @param reasonCode bounded non-sensitive reason
 */
public record StateUpdateResult(Status status, String reasonCode) {
    /** Result distinguishes confirmed state update, rejection and unresolved outcome. */
    public enum Status {
        /** The state write was confirmed or matched an identical idempotent retry. */
        ACCEPTED,
        /** The write was rejected because current identity, ordering, or bounds did not match. */
        REJECTED,
        /** The write outcome could not be established. */
        UNRESOLVED
    }

    /**
     * Validates fixed non-sensitive result codes.
     *
     * @throws NullPointerException if status or reason is null
     * @throws IllegalArgumentException if the reason code is malformed
     */
    public StateUpdateResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("reasonCode is malformed");
        }
    }
}