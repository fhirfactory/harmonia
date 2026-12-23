/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.util.Objects;

/**
 * Safe host-enforcement result; reason codes contain no payload, identity, or exception text.
 *
 * @param permitted whether the requested work class passed every applicable local and Themis check
 * @param reasonCode bounded non-sensitive machine-readable outcome
 */
public record ProcessingDecision(boolean permitted, String reasonCode) {
    /**
     * Requires a non-blank machine-readable result code.
     *
     * @throws NullPointerException if {@code reasonCode} is null
     * @throws IllegalArgumentException if {@code reasonCode} is not a safe uppercase reason token
     */
    public ProcessingDecision {
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("reasonCode is malformed");
        }
    }
}