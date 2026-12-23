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
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationUnitDigestEntryNames;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

/**
 * An immutable snapshot of selected, version-qualified InformationUnit characteristics.
 *
 * <p>Each map key is the qualifier's complete canonical Topic including its
 * entry versions. This allows different versions of the same Topic identity
 * to coexist without changing {@link Topic#equals(Object)}. Digest selection
 * is a neutral data operation: it does not authorise access, publication or
 * forwarding. The explicit readable projection contains potentially sensitive
 * values and must only be given to an appropriately authorised consumer.</p>
 */
public final class InformationUnitDigest {
    private final Map<String, DigestEntry> entries;

    private InformationUnitDigest(Map<String, DigestEntry> entries) {
        this.entries = Map.copyOf(entries);
    }

    /**
     * Creates a valid Digest with no entries.
     *
     * @return a new empty Digest value
     */
    public static InformationUnitDigest empty() {
        return new InformationUnitDigest(Map.of());
    }

    /**
     * Creates a Digest from entries, rejecting repeated exact versioned qualifiers.
     *
     * @param entries caller-owned collection of complete entries
     * @return a defensive immutable snapshot
     * @throws InformationModelException for null input/elements or duplicate exact qualifiers
     */
    public static InformationUnitDigest of(Collection<DigestEntry> entries) {
        ModelChecks.required(entries, "digest.entries");
        Map<String, DigestEntry> copied = new HashMap<>();
        for (DigestEntry entry : entries) {
            DigestEntry checked = ModelChecks.required(entry, "digest.entry");
            String key = checked.qualifier().getCanonicalNameWithVersion();
            if (copied.containsKey(key)) {
                throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT,
                        "digest.qualifier");
            }
            copied.put(key, checked);
        }
        return new InformationUnitDigest(copied);
    }

    /**
     * Reports whether this Digest contains no entries.
     *
     * @return true when the Digest contains no entries
     */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /**
     * Returns the immutable map of version-qualified qualifier keys to full entries.
     *
     * @return an immutable typed view, possibly empty
     */
    public Map<String, DigestEntry> getEntries() {
        return entries;
    }

    /**
     * Returns an explicit readable projection of version-qualified qualifiers and values.
     *
     * <p>Unlike {@link #toString()}, this projection intentionally exposes the
     * Digest data. Callers remain responsible for access and disclosure policy.</p>
     *
     * @return immutable map from complete qualifier canonical names to complete value canonical names
     */
    public Map<String, String> toReadableMap() {
        Map<String, String> readable = new HashMap<>();
        entries.forEach((key, entry) -> readable.put(key, entry.value().getCanonicalNameWithVersion()));
        return Map.copyOf(readable);
    }

    /**
     * Looks up the value by the exact version-qualified qualifier.
     *
     * @param qualifier complete key Topic
     * @return the original complete value Topic, or empty when absent
     * @throws InformationModelException with {@code MISSING_INPUT} when qualifier is null
     */
    public Optional<Topic> getValue(Topic qualifier) {
        return getEntry(qualifier).map(DigestEntry::value);
    }

    /**
     * Looks up the value by an exact release-defined qualifier.
     *
     * @param name standard vocabulary constant
     * @return the original complete value Topic, or empty when absent
     * @throws InformationModelException with {@code MISSING_INPUT} when name is null
     */
    public Optional<Topic> getValue(InformationUnitDigestEntryNames name) {
        return getValue(DigestEntry.standardQualifier(name));
    }

    /**
     * Looks up the full entry by the exact version-qualified qualifier.
     *
     * @param qualifier complete key Topic
     * @return the original entry, or empty when absent
     * @throws InformationModelException with {@code MISSING_INPUT} when qualifier is null
     */
    public Optional<DigestEntry> getEntry(Topic qualifier) {
        Topic checked = ModelChecks.required(qualifier, "digest.qualifier");
        return Optional.ofNullable(entries.get(checked.getCanonicalNameWithVersion()));
    }

    /**
     * Looks up the full entry by an exact release-defined qualifier.
     *
     * @param name standard vocabulary constant
     * @return the original entry, or empty when absent
     * @throws InformationModelException with {@code MISSING_INPUT} when name is null
     */
    public Optional<DigestEntry> getEntry(InformationUnitDigestEntryNames name) {
        return getEntry(DigestEntry.standardQualifier(name));
    }

    /**
     * Returns every entry whose qualifier matches the supplied TopicMask.
     *
     * @param qualifierMask neutral qualifier selector
     * @return immutable map retaining the original version-qualified keys and entries
     * @throws InformationModelException with {@code MISSING_INPUT} when qualifierMask is null
     */
    public Map<String, DigestEntry> getEntriesByMask(TopicMask qualifierMask) {
        TopicMask checked = ModelChecks.required(qualifierMask, "digest.qualifierMask");
        Map<String, DigestEntry> selected = new HashMap<>();
        entries.forEach((key, entry) -> {
            if (checked.matches(entry.qualifier())) {
                selected.put(key, entry);
            }
        });
        return Map.copyOf(selected);
    }

    /**
     * Returns every entry whose value matches the supplied TopicMask.
     *
     * @param valueMask neutral value selector
     * @return immutable map retaining the original version-qualified keys and entries
     * @throws InformationModelException with {@code MISSING_INPUT} when valueMask is null
     */
    public Map<String, DigestEntry> getEntriesByValueMask(TopicMask valueMask) {
        TopicMask checked = ModelChecks.required(valueMask, "digest.valueMask");
        Map<String, DigestEntry> selected = new HashMap<>();
        entries.forEach((key, entry) -> {
            if (checked.matches(entry.value())) {
                selected.put(key, entry);
            }
        });
        return Map.copyOf(selected);
    }

    /**
     * Returns the immutable union selected by the supplied named criteria.
     *
     * @param mask neutral named criteria; no match is a valid empty Digest
     * @return a new Digest containing matching original entries
     * @throws InformationModelException with {@code MISSING_INPUT} when mask is null
     */
    public InformationUnitDigest filter(InformationUnitDigestMask mask) {
        return ModelChecks.required(mask, "digest.mask").filter(this);
    }

    /**
     * Adds or replaces the entry at its exact version-qualified key.
     *
     * @param entry complete replacement or new entry
     * @return this Digest for an identical existing entry, otherwise a new snapshot
     * @throws InformationModelException with {@code MISSING_INPUT} when entry is null
     */
    public InformationUnitDigest add(DigestEntry entry) {
        DigestEntry checked = ModelChecks.required(entry, "digest.entry");
        String key = checked.qualifier().getCanonicalNameWithVersion();
        if (checked.equals(entries.get(key))) {
            return this;
        }
        Map<String, DigestEntry> updated = new HashMap<>(entries);
        updated.put(key, checked);
        return new InformationUnitDigest(updated);
    }

    /**
     * Removes the exact version-qualified qualifier.
     *
     * @param qualifier complete key Topic
     * @return this Digest when the key is absent, otherwise a new snapshot
     * @throws InformationModelException with {@code MISSING_INPUT} when qualifier is null
     */
    public InformationUnitDigest remove(Topic qualifier) {
        Topic checked = ModelChecks.required(qualifier, "digest.qualifier");
        String key = checked.getCanonicalNameWithVersion();
        if (!entries.containsKey(key)) {
            return this;
        }
        Map<String, DigestEntry> updated = new HashMap<>(entries);
        updated.remove(key);
        return new InformationUnitDigest(updated);
    }

    /**
     * Applies additions/replacements and removals as one validated immutable update.
     *
     * <p>Every exact qualifier may be targeted once across both collections.
     * An addition replaces an existing value at that key. All input is checked
     * before a result is created, so invalid batches expose no partial Digest.</p>
     *
     * @param additions entries to add or replace
     * @param removals exact qualifier Topics to remove
     * @return this Digest for an empty or all-no-op update, otherwise a new snapshot
     * @throws InformationModelException for null collections/elements or duplicate targets
     */
    public InformationUnitDigest edit(Collection<DigestEntry> additions, Collection<Topic> removals) {
        ModelChecks.required(additions, "digest.additions");
        ModelChecks.required(removals, "digest.removals");
        Set<String> targets = new HashSet<>();
        Collection<DigestEntry> checkedAdditions = new ArrayList<>(additions.size());
        Collection<String> checkedRemovals = new ArrayList<>(removals.size());
        for (DigestEntry entry : additions) {
            DigestEntry checked = ModelChecks.required(entry, "digest.entry");
            String key = checked.qualifier().getCanonicalNameWithVersion();
            requireUniqueTarget(targets, key);
            checkedAdditions.add(checked);
        }
        for (Topic qualifier : removals) {
            Topic checked = ModelChecks.required(qualifier, "digest.qualifier");
            String key = checked.getCanonicalNameWithVersion();
            requireUniqueTarget(targets, key);
            checkedRemovals.add(key);
        }

        Map<String, DigestEntry> updated = new HashMap<>(entries);
        checkedRemovals.forEach(updated::remove);
        for (DigestEntry entry : checkedAdditions) {
            updated.put(entry.qualifier().getCanonicalNameWithVersion(), entry);
        }
        return updated.equals(entries) ? this : new InformationUnitDigest(updated);
    }

    /** Compares version-qualified entry mappings without depending on insertion order. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof InformationUnitDigest digest && entries.equals(digest.entries);
    }

    /** Hashes the same version-qualified mapping used by {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return entries.hashCode();
    }

    /** Returns a safe diagnostic without qualifiers or values. */
    @Override
    public String toString() {
        return "InformationUnitDigest[redacted]";
    }

    private static void requireUniqueTarget(Set<String> targets, String key) {
        if (!targets.add(key)) {
            throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT, "digest.target");
        }
    }
}