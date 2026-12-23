/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.util.List;

/**
 * Human name represented as structured parts while retaining the supplied order of repeated given, prefix, and suffix
 * values.
 * @param use intended or historical use of the name
 * @param text complete name as a displayable text form
 * @param family family or surname component
 * @param given ordered given-name components
 * @param prefix ordered titles or prefixes
 * @param suffix ordered qualifications or suffixes
 * @param period period during which this name applies
 * @param metadata element identifiers and extensions
 */
public record HumanName(NameUse use, String text, String family, List<String> given,
        List<String> prefix, List<String> suffix, Period period, ElementMetadata metadata) implements DataValue {
    /** Normalizes repeated values and validates primitive metadata alignment.
     * @param use intended or historical use of the name
     * @param text complete name as a displayable text form
     * @param family family or surname component
     * @param given ordered given-name components
     * @param prefix ordered titles or prefixes
     * @param suffix ordered qualifications or suffixes
     * @param period period during which this name applies
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if the name is empty under the FHIR element-content rule
     */
    public HumanName {
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        given = Checks.primitiveList(given, "given", metadata);
        prefix = Checks.primitiveList(prefix, "prefix", metadata);
        suffix = Checks.primitiveList(suffix, "suffix", metadata);
        Checks.validatePrimitiveMetadata(metadata, Checks.scalar("use", use), Checks.scalar("text", text),
                Checks.scalar("family", family), Checks.repeated("given", given), Checks.repeated("prefix", prefix),
                Checks.repeated("suffix", suffix));
        if (use == null && text == null && family == null && given.isEmpty() && prefix.isEmpty()
                && suffix.isEmpty() && period == null && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty HumanName is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates a human name without explicit element metadata.
     * @param use intended or historical use of the name
     * @param text complete name as a displayable text form
     * @param family family or surname component
     * @param given ordered given-name components
     * @param prefix ordered titles or prefixes
     * @param suffix ordered qualifications or suffixes
     * @param period period during which this name applies
     */
    public HumanName(NameUse use, String text, String family, List<String> given,
            List<String> prefix, List<String> suffix, Period period) {
        this(use, text, family, given, prefix, suffix, period, ElementMetadata.empty());
    }
}