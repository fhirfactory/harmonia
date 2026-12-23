/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/**
 * A numerator-to-denominator quantity ratio whose denominator constraints depend on the selected FHIR release.
 * @param numerator numerator quantity; it co-occurs with the denominator
 * @param denominator denominator quantity; represented as SimpleQuantity for R5
 * @param release FHIR release governing the ratio shape
 * @param metadata element identifiers and extensions
 */
public record Ratio(Quantity numerator, Quantity denominator, FhirRelease release,
        ElementMetadata metadata) implements DataValue {
    /** Normalizes defaults and enforces numerator/denominator and release-specific constraints.
     * @param numerator numerator quantity; it co-occurs with the denominator
     * @param denominator denominator quantity; represented as SimpleQuantity for R5
     * @param release FHIR release governing the ratio shape
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if only one quantity is present, the ratio is empty, or R5 denominator rules
     *         are violated
     */
    public Ratio {
        release = release == null ? FhirRelease.R5 : release;
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if ((numerator == null) != (denominator == null)) {
            throw new IllegalArgumentException("Ratio numerator and denominator must co-occur (rat-1)");
        }
        if (numerator == null && metadata.extensions().isEmpty()) {
            throw new IllegalArgumentException("Empty Ratio is not a valid FHIR element (ele-1)");
        }
        if (release == FhirRelease.R5 && denominator != null
                && Checks.exists(denominator.comparator(), "comparator", denominator.metadata())) {
            throw new IllegalArgumentException("FHIR R5 Ratio denominator is SimpleQuantity");
        }
    }

    /** Creates a ratio using R5 semantics and empty element metadata.
     * @param numerator numerator quantity
     * @param denominator denominator quantity
     */
    public Ratio(Quantity numerator, Quantity denominator) {
        this(numerator, denominator, FhirRelease.R5, ElementMetadata.empty());
    }

    /** Creates an R5 ratio using the narrower SimpleQuantity denominator type.
     * @param numerator numerator quantity
     * @param denominator denominator quantity without comparator semantics
     */
    public Ratio(Quantity numerator, SimpleQuantity denominator) {
        this(numerator, denominator == null ? null : denominator.asQuantity(), FhirRelease.R5,
                ElementMetadata.empty());
    }

    /** Creates a ratio for a selected FHIR release without explicit element metadata.
     * @param numerator numerator quantity
     * @param denominator denominator quantity
     * @param release FHIR release governing the ratio shape
     */
    public Ratio(Quantity numerator, Quantity denominator, FhirRelease release) {
        this(numerator, denominator, release, ElementMetadata.empty());
    }

    /** Returns the R5 SimpleQuantity-shaped denominator without its disallowed comparator.
     * @return denominator as a SimpleQuantity, or {@code null} when no denominator is present
     * @throws IllegalStateException if this ratio is not using FHIR R5 semantics
     */
    public SimpleQuantity simpleDenominator() {
        if (release != FhirRelease.R5) {
            throw new IllegalStateException("SimpleQuantity denominator applies to FHIR R5 Ratio");
        }
        return denominator == null ? null : new SimpleQuantity(denominator.value(), denominator.unit(),
                denominator.system(), denominator.code(), denominator.metadata());
    }
}