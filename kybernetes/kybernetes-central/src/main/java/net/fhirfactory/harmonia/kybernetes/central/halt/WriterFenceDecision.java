/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.util.Objects;

/**
 * Fail-closed decision for one observed PostgreSQL writer endpoint.
 *
 * @param permitted whether the current endpoint passed identity, timeline, role and uniqueness checks
 * @param reasonCode bounded non-sensitive reason
 */
public record WriterFenceDecision(boolean permitted, String reasonCode) {
    /**
     * Validates the bounded non-sensitive reason.
     *
     * @throws NullPointerException if {@code reasonCode} is null
     * @throws IllegalArgumentException if the reason code is malformed
     */
    public WriterFenceDecision {
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("writer fence reason is malformed");
        }
    }
}