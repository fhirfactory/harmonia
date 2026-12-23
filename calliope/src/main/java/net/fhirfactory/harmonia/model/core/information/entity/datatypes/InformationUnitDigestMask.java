/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.datatypes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

/**
 * An immutable named union of paired Digest qualifier/value selectors.
 *
 * <p>Criteria are ORed with each other, while each criterion requires both
 * masks to match one and the same Digest entry. This value performs neutral
 * Boolean selection only; it does not authorise disclosure, publication,
 * subscription or forwarding. Its {@code toString()} is redacted. The
 * explicit readable projection may contain sensitive mask expressions.</p>
 */
public final class InformationUnitDigestMask {
    private final Map<String, DigestMaskCriterion> criteria;

    private InformationUnitDigestMask(Map<String, DigestMaskCriterion> criteria) {
        this.criteria = Map.copyOf(criteria);
    }

    /**
     * Creates a valid mask with no criteria, which therefore matches nothing.
     *
     * @return a new empty mask
     */
    public static InformationUnitDigestMask empty() {
        return new InformationUnitDigestMask(Map.of());
    }

    /**
     * Creates a defensive named-criteria snapshot from a map, rejecting duplicate textual names
     * when the map implementation exposes them as distinct keys.
     *
     * @param criteria caller-owned map of names to paired criteria
     * @return an immutable mask
     * @throws InformationModelException for null/blank names, null criteria or duplicate textual names
     */
    public static InformationUnitDigestMask of(Map<String, DigestMaskCriterion> criteria) {
        ModelChecks.required(criteria, "digestMask.criteria");
        Map<String, DigestMaskCriterion> copy = new HashMap<>();
        criteria.forEach((name, criterion) -> copyUnique(copy, name, criterion));
        return new InformationUnitDigestMask(copy);
    }

    /**
     * Creates a defensive named-criteria snapshot and rejects duplicate names before map collapse.
     *
     * @param criteria caller-owned collection of name/criterion pairs
     * @return an immutable mask
     * @throws InformationModelException for null elements, invalid names, null criteria or duplicates
     */
    public static InformationUnitDigestMask of(Collection<Map.Entry<String, DigestMaskCriterion>> criteria) {
        ModelChecks.required(criteria, "digestMask.criteria");
        Map<String, DigestMaskCriterion> copy = new HashMap<>();
        for (Map.Entry<String, DigestMaskCriterion> entry : criteria) {
            Map.Entry<String, DigestMaskCriterion> checked = ModelChecks.required(entry, "digestMask.entry");
            String name = validateName(checked.getKey());
            DigestMaskCriterion criterion = ModelChecks.required(checked.getValue(), "digestMask.criterion");
            if (copy.containsKey(name)) {
                throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT,
                        "digestMask.name");
            }
            copy.put(name, criterion);
        }
        return new InformationUnitDigestMask(copy);
    }

    /**
     * Reports whether the mask contains no criteria.
     *
     * @return true when the mask contains no criteria
     */
    public boolean isEmpty() {
        return criteria.isEmpty();
    }

    /**
     * Returns the immutable name-to-criterion mapping.
     *
     * @return immutable named criteria
     */
    public Map<String, DigestMaskCriterion> getCriteria() {
        return criteria;
    }

    /**
     * Returns one named criterion.
     *
     * @param maskCriterionName non-null, non-blank criterion name
     * @return the criterion or empty when the valid name is absent
     * @throws InformationModelException for a null or blank name
     */
    public Optional<DigestMaskCriterion> getCriterion(String maskCriterionName) {
        return Optional.ofNullable(criteria.get(validateName(maskCriterionName)));
    }

    /**
     * Returns an explicit role-preserving readable projection of the criteria.
     *
     * <p>Each inner map has {@code qualifier} and {@code value} roles. A
     * universal mask is represented by {@code universal}; an ordinary mask
     * uses {@code expression=&lt;canonical expression&gt;;includeContainedElements=&lt;boolean&gt;}.
     * Expressions may be sensitive, so this projection is not diagnostic output.</p>
     *
     * @return immutable name-to-role-to-description maps
     */
    public Map<String, Map<String, String>> toReadableMap() {
        Map<String, Map<String, String>> readable = new HashMap<>();
        criteria.forEach((name, criterion) -> readable.put(name, Map.of(
                "qualifier", describe(criterion.qualifierMask()),
                "value", describe(criterion.valueMask()))));
        return Map.copyOf(readable);
    }

    /**
     * Returns whether any entry in the Digest matches any named criterion.
     *
     * @param digest Digest to inspect
     * @return true on the first paired criterion match; false for empty input or mask
     * @throws InformationModelException with {@code MISSING_INPUT} when digest is null
     */
    public boolean matches(InformationUnitDigest digest) {
        InformationUnitDigest checked = ModelChecks.required(digest, "digestMask.digest");
        for (DigestEntry entry : checked.getEntries().values()) {
            for (DigestMaskCriterion criterion : criteria.values()) {
                if (criterion.matches(entry)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns a new Digest containing the complete union selected by this mask.
     *
     * @param digest Digest to inspect
     * @return new independent immutable Digest, possibly empty
     * @throws InformationModelException with {@code MISSING_INPUT} when digest is null
     */
    public InformationUnitDigest filter(InformationUnitDigest digest) {
        InformationUnitDigest checked = ModelChecks.required(digest, "digestMask.digest");
        Collection<DigestEntry> selected = new ArrayList<>();
        for (DigestEntry entry : checked.getEntries().values()) {
            for (DigestMaskCriterion criterion : criteria.values()) {
                if (criterion.matches(entry)) {
                    selected.add(entry);
                    break;
                }
            }
        }
        return InformationUnitDigest.of(selected);
    }

    /**
     * Selects entries using only the supplied pair, independent of this mask's stored criteria.
     *
     * @param digest Digest to inspect
     * @param qualifierMask qualifier-side selector
     * @param valueMask value-side selector
     * @return new independent immutable Digest, possibly empty
     * @throws InformationModelException with {@code MISSING_INPUT} when any argument is null
     */
    public InformationUnitDigest filter(InformationUnitDigest digest, TopicMask qualifierMask,
                                        TopicMask valueMask) {
        InformationUnitDigest checkedDigest = ModelChecks.required(digest, "digestMask.digest");
        DigestMaskCriterion criterion = DigestMaskCriterion.of(qualifierMask, valueMask);
        Collection<DigestEntry> selected = new ArrayList<>();
        for (DigestEntry entry : checkedDigest.getEntries().values()) {
            if (criterion.matches(entry)) {
                selected.add(entry);
            }
        }
        return InformationUnitDigest.of(selected);
    }

    /**
     * Adds or replaces a name using the default upsert behavior.
     *
     * @param maskCriterionName non-blank name to add or replace
     * @param criterion non-null paired criterion
     * @return this for an identical existing mapping, otherwise a new mask
     */
    public InformationUnitDigestMask add(String maskCriterionName, DigestMaskCriterion criterion) {
        return add(maskCriterionName, criterion, true);
    }

    /**
     * Adds/upserts a criterion, optionally rejecting an existing name.
     *
     * @param maskCriterionName valid non-blank name
     * @param criterion non-null criterion
     * @param overwrite false rejects any existing name, including an identical criterion
     * @return this for a valid no-op, otherwise a new immutable mask
     * @throws InformationModelException for invalid arguments or an existing name when overwrite is false
     */
    public InformationUnitDigestMask add(String maskCriterionName, DigestMaskCriterion criterion,
                                         boolean overwrite) {
        String name = validateName(maskCriterionName);
        DigestMaskCriterion checked = ModelChecks.required(criterion, "digestMask.criterion");
        if (!overwrite && criteria.containsKey(name)) {
            throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT,
                    "digestMask.name");
        }
        return upsert(name, checked);
    }

    /**
     * Replaces or inserts a name using the default upsert behavior.
     *
     * @param maskCriterionName non-blank name to replace or insert
     * @param criterion non-null paired criterion
     * @return this for an identical existing mapping, otherwise a new mask
     */
    public InformationUnitDigestMask replace(String maskCriterionName, DigestMaskCriterion criterion) {
        return replace(maskCriterionName, criterion, false);
    }

    /**
     * Replaces/upserts a criterion, optionally requiring that its name exists.
     *
     * @param maskCriterionName valid non-blank name
     * @param criterion non-null criterion
     * @param mustExist true rejects an absent name
     * @return this for a valid no-op, otherwise a new immutable mask
     * @throws InformationModelException for invalid arguments or an absent name when mustExist is true
     */
    public InformationUnitDigestMask replace(String maskCriterionName, DigestMaskCriterion criterion,
                                             boolean mustExist) {
        String name = validateName(maskCriterionName);
        DigestMaskCriterion checked = ModelChecks.required(criterion, "digestMask.criterion");
        if (mustExist && !criteria.containsKey(name)) {
            throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT,
                    "digestMask.name");
        }
        return upsert(name, checked);
    }

    /**
     * Removes a criterion; removing a valid absent name is a no-op.
     *
     * @param maskCriterionName non-blank name to remove
     * @return this when the name is absent, otherwise a new mask
     * @throws InformationModelException for a null or blank name
     */
    public InformationUnitDigestMask remove(String maskCriterionName) {
        String name = validateName(maskCriterionName);
        if (!criteria.containsKey(name)) {
            return this;
        }
        Map<String, DigestMaskCriterion> updated = new HashMap<>(criteria);
        updated.remove(name);
        return new InformationUnitDigestMask(updated);
    }

    /**
     * Atomically upserts all entries in the supplied map.
     *
     * @param additions non-null map of names to criteria
     * @return this for an empty or all-no-op batch, otherwise a new mask
     * @throws InformationModelException for invalid names, null criteria or duplicate textual names
     */
    public InformationUnitDigestMask add(Map<String, DigestMaskCriterion> additions) {
        return upsertAll(additions);
    }

    /**
     * Atomically upserts all entries in the supplied map.
     *
     * @param replacements non-null map of names to criteria
     * @return this for an empty or all-no-op batch, otherwise a new mask
     * @throws InformationModelException for invalid names, null criteria or duplicate textual names
     */
    public InformationUnitDigestMask replace(Map<String, DigestMaskCriterion> replacements) {
        return upsertAll(replacements);
    }

    /**
     * Atomically removes the supplied names; valid absent names are no-ops.
     *
     * @param maskCriterionNames non-null set of valid names
     * @return this for an empty or all-absent update, otherwise a new immutable mask
     * @throws InformationModelException for null or blank names
     */
    public InformationUnitDigestMask remove(Set<String> maskCriterionNames) {
        ModelChecks.required(maskCriterionNames, "digestMask.names");
        Set<String> names = new HashSet<>();
        for (String name : maskCriterionNames) {
            names.add(validateName(name));
        }
        Map<String, DigestMaskCriterion> updated = new HashMap<>(criteria);
        names.forEach(updated::remove);
        return updated.equals(criteria) ? this : new InformationUnitDigestMask(updated);
    }

    /** Equality reflects the complete name-to-criterion mapping, not insertion order. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof InformationUnitDigestMask mask && criteria.equals(mask.criteria);
    }

    /** Hashes the same mapping used by {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return criteria.hashCode();
    }

    /** Returns a safe diagnostic without names or mask expressions. */
    @Override
    public String toString() {
        return "InformationUnitDigestMask[redacted]";
    }

    private InformationUnitDigestMask upsertAll(Map<String, DigestMaskCriterion> additions) {
        ModelChecks.required(additions, "digestMask.criteria");
        Map<String, DigestMaskCriterion> checked = new HashMap<>();
        additions.forEach((name, criterion) -> copyUnique(checked, name, criterion));
        Map<String, DigestMaskCriterion> updated = new HashMap<>(criteria);
        updated.putAll(checked);
        return updated.equals(criteria) ? this : new InformationUnitDigestMask(updated);
    }

    private InformationUnitDigestMask upsert(String name, DigestMaskCriterion criterion) {
        if (criterion.equals(criteria.get(name))) {
            return this;
        }
        Map<String, DigestMaskCriterion> updated = new HashMap<>(criteria);
        updated.put(name, criterion);
        return new InformationUnitDigestMask(updated);
    }

    private static void copyUnique(Map<String, DigestMaskCriterion> destination, String name,
                                   DigestMaskCriterion criterion) {
        String checkedName = validateName(name);
        DigestMaskCriterion checkedCriterion = ModelChecks.required(criterion, "digestMask.criterion");
        if (destination.putIfAbsent(checkedName, checkedCriterion) != null) {
            throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT,
                    "digestMask.name");
        }
    }

    private static String validateName(String name) {
        return ModelChecks.requiredText(name, "digestMask.name");
    }

    private static String describe(TopicMask mask) {
        if (mask.isUniversal()) {
            return "universal";
        }
        return "expression=" + mask.getCanonicalExpression() + ";includeContainedElements="
                + mask.isIncludeContainedElements();
    }
}