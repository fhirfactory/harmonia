/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.snapshot;

/** Safe failure to establish snapshot integrity, trust or policy validity. */
public final class SnapshotVerificationException extends Exception {
    public SnapshotVerificationException(String message) {
        super(message);
    }

    public SnapshotVerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}