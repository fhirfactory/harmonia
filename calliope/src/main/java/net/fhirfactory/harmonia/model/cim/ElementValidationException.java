/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

/** Reports structural or reference-integrity violations in an Element containment root. */
public final class ElementValidationException extends RuntimeException {
    /** Identifies the kind of model validation failure. */
    public enum Reason {
        /** A child link reaches an active ancestor during containment traversal. */
        CONTAINMENT_CYCLE,
        /** The same child identity occurs more than once in one contained tree. */
        SHARED_CONTAINMENT,
        /** A root-scoped local identifier is assigned to multiple elements. */
        DUPLICATE_LOCAL_IDENTIFIER,
        /** A local reference has no target in the contained root. */
        UNRESOLVED_LOCAL_REFERENCE,
        /** An element digest contains duplicate sequence values. */
        DUPLICATE_DIGEST_SEQUENCE
    }

    /** Machine-readable validation failure category. */
    private final Reason reason;

    /** Creates a validation exception with a reason and human-readable detail.
     * @param reason failure category
     * @param message diagnostic message
     */
    public ElementValidationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    /** Returns the categorized validation failure.
     * @return non-null reason
     */
    public Reason reason() {
        return reason;
    }
}