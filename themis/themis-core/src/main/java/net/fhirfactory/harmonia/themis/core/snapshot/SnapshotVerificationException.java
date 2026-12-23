/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.snapshot;

/**
 * Checked failure indicating that a complete repository snapshot could not establish trusted, intact and valid
 * authority. Messages are intended to identify the failed gate without embedding policy payloads or credentials.
 */
public final class SnapshotVerificationException extends Exception {
    /**
     * Creates a verification failure without retaining a lower-level cause.
     *
     * @param message safe description of the failed verification gate
     */
    public SnapshotVerificationException(String message) {
        super(message);
    }

    /**
     * Creates a verification failure while retaining the internal cause for controlled diagnosis.
     *
     * @param message safe description of the failed verification gate
     * @param cause underlying decoding, trust or cryptographic failure
     */
    public SnapshotVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}