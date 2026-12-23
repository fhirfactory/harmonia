/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.datatypes;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationUnitDigestEntryNames;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * One immutable, qualified characteristic in an {@link InformationUnitDigest}.
 *
 * <p>The qualifier identifies the characteristic and the value supplies its
 * complete Topic representation. Topic identity does not include versions,
 * so this value compares both Topics using their version-qualified canonical
 * forms. Its diagnostic rendering deliberately omits both potentially
 * sensitive Topics.</p>
 */
public final class DigestEntry {
    private static final Map<InformationUnitDigestEntryNames, Topic> STANDARD_QUALIFIERS =
            standardQualifiers();

    private final Topic qualifier;
    private final Topic value;

    private DigestEntry(Topic qualifier, Topic value) {
        this.qualifier = qualifier;
        this.value = value;
    }

    /**
     * Creates an immutable entry from complete non-null Topics.
     *
     * @param qualifier exact version-qualified characteristic key
     * @param value exact version-qualified characteristic value
     * @return the new entry
     * @throws InformationModelException with {@code MISSING_INPUT} when either Topic is null
     */
    public static DigestEntry of(Topic qualifier, Topic value) {
        return new DigestEntry(ModelChecks.required(qualifier, "digest.qualifier"),
                ModelChecks.required(value, "digest.value"));
    }

    /**
     * Resolves a release-defined name to its deterministic, versioned Topic.
     *
     * @param name standard vocabulary constant
     * @return the immutable standard qualifier Topic
     * @throws InformationModelException with {@code MISSING_INPUT} when name is null
     */
    public static Topic standardQualifier(InformationUnitDigestEntryNames name) {
        return STANDARD_QUALIFIERS.get(ModelChecks.required(name, "digest.standardName"));
    }

    /**
     * Returns the complete versioned qualifier Topic without normalizing its entry versions.
     *
     * @return the complete qualifier Topic
     */
    public Topic qualifier() {
        return qualifier;
    }

    /**
     * Returns the complete versioned value Topic without normalizing its entry versions.
     *
     * @return the complete value Topic
     */
    public Topic value() {
        return value;
    }

    /** Compares both Topics with their entry versions included. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DigestEntry entry)) {
            return false;
        }
        return qualifier.getCanonicalNameWithVersion().equals(entry.qualifier.getCanonicalNameWithVersion())
                && value.getCanonicalNameWithVersion().equals(entry.value.getCanonicalNameWithVersion());
    }

    /** Hashes the same version-qualified Topic data used by {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return 31 * qualifier.getCanonicalNameWithVersion().hashCode()
                + value.getCanonicalNameWithVersion().hashCode();
    }

    /** Returns a safe diagnostic that does not reveal either Topic. */
    @Override
    public String toString() {
        return "DigestEntry[redacted]";
    }

    private static Map<InformationUnitDigestEntryNames, Topic> standardQualifiers() {
        EnumMap<InformationUnitDigestEntryNames, Topic> qualifiers =
                new EnumMap<>(InformationUnitDigestEntryNames.class);
        for (InformationUnitDigestEntryNames name : InformationUnitDigestEntryNames.values()) {
            qualifiers.put(name, Topic.fromCanonicalNameWithVersion(name.getCanonicalNameWithVersion()));
        }
        return Collections.unmodifiableMap(qualifiers);
    }
}