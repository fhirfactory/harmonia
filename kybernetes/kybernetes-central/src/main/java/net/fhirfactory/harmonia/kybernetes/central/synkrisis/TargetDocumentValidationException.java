/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.synkrisis;

/**
 * Safe validation failure for an administrator-supplied target document. Callers expose only the reason token, never
 * the XML body or parser diagnostics.
 */
public final class TargetDocumentValidationException extends Exception {
    /**
     * Creates a validation failure with a non-sensitive reason code.
     *
     * @param reasonCode machine-readable reason without document content
     * @throws NullPointerException if {@code reasonCode} is null
     */
    public TargetDocumentValidationException(String reasonCode) {
        super(reasonCode);
    }
}