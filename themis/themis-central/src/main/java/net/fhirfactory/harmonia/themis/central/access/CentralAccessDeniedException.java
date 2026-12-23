/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.access;

/**
 * Runtime denial raised when Central cannot establish the identity or Themis policy authority required for an
 * operation. It is an enforcement result, not a storage or transaction failure, and its message should remain
 * non-sensitive so authentication evidence and policy payloads never enter routine diagnostics.
 */
public final class CentralAccessDeniedException extends RuntimeException {
    /**
     * Creates a denial with a safe operational explanation.
     *
     * @param message non-sensitive description of the withheld operation
     */
    public CentralAccessDeniedException(String message) {
        super(message);
    }
}