/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

/**
 * One immutable paired selector for a Digest qualifier and its value.
 *
 * <p>Both masks are tested against the same {@link DigestEntry}; the value
 * mask is evaluated only after the qualifier mask matches. A positive match
 * is information selection only and does not grant access or authority.</p>
 */
public final class DigestMaskCriterion {
    private final TopicMask qualifierMask;
    private final TopicMask valueMask;

    private DigestMaskCriterion(TopicMask qualifierMask, TopicMask valueMask) {
        this.qualifierMask = qualifierMask;
        this.valueMask = valueMask;
    }

    /**
     * Creates a paired criterion from two non-null TopicMasks.
     *
     * @param qualifierMask mask applied to the entry qualifier
     * @param valueMask mask applied to the value on that same entry
     * @return the immutable criterion
     * @throws InformationModelException with {@code MISSING_INPUT} when either mask is null
     */
    public static DigestMaskCriterion of(TopicMask qualifierMask, TopicMask valueMask) {
        return new DigestMaskCriterion(ModelChecks.required(qualifierMask, "digestMask.qualifierMask"),
                ModelChecks.required(valueMask, "digestMask.valueMask"));
    }

    /**
     * Returns the selector evaluated against each entry qualifier.
     *
     * @return the qualifier-side selector
     */
    public TopicMask qualifierMask() {
        return qualifierMask;
    }

    /**
     * Returns the selector evaluated against the value on that same entry.
     *
     * @return the value-side selector
     */
    public TopicMask valueMask() {
        return valueMask;
    }

    /**
     * Tests both masks against the same entry, short-circuiting on qualifier failure.
     *
     * @param entry complete Digest entry
     * @return true only when both masks match the corresponding Topic
     * @throws InformationModelException with {@code MISSING_INPUT} when entry is null
     */
    public boolean matches(DigestEntry entry) {
        DigestEntry checked = ModelChecks.required(entry, "digestMask.entry");
        return qualifierMask.matches(checked.qualifier()) && valueMask.matches(checked.value());
    }

    /** Equality is based on the paired masks, independent of any criterion name. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DigestMaskCriterion criterion
                && qualifierMask.equals(criterion.qualifierMask) && valueMask.equals(criterion.valueMask);
    }

    /** Hashes the same paired masks used by {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(qualifierMask, valueMask);
    }

    /** Returns a safe diagnostic without mask expressions. */
    @Override
    public String toString() {
        return "DigestMaskCriterion[redacted]";
    }
}