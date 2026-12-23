/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.identity;

/**
 * Typed failure boundary for identity verification so callers can distinguish authentication failure from
 * successful identity establishment. Messages and causes are supplied by implementations; they must not
 * include bearer credentials or sensitive token claims when constructing this exception.
 */
public final class IdentityVerificationException extends Exception {
    /**
     * Creates a verification failure without attaching an underlying cause.
     *
     * @param message non-sensitive explanation suitable for controlled diagnostics
     */
    public IdentityVerificationException(String message) {
        super(message);
    }

    /**
     * Creates a verification failure while retaining the cause for internal diagnosis.
     *
     * @param message non-sensitive explanation suitable for controlled diagnostics
     * @param cause underlying verification or provider failure
     */
    public IdentityVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}