/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

/**
 * Immutable ordered set of model-local matching descriptors attached to an element.
 * Sequence values are unique within this digest and determine the stable entry order.
 */
public final class ElementDigest {
    /** Shared empty digest. */
    private static final ElementDigest EMPTY = new ElementDigest(List.of());

    /** Entries ordered by their unique sequence values. */
    private final List<ElementDigestEntry> entries;

    /** Validates and stores a digest's unique sequence entries.
     * @param entries descriptors to order and retain
     * @throws NullPointerException if the collection or an entry is {@code null}
     * @throws ElementValidationException if sequence values are duplicated
     */
    private ElementDigest(Collection<? extends ElementDigestEntry> entries) {
        Objects.requireNonNull(entries, "entries");
        List<ElementDigestEntry> ordered = new ArrayList<>(entries.size());
        for (ElementDigestEntry entry : entries) {
            ordered.add(Objects.requireNonNull(entry, "entry"));
        }
        ordered.sort(Comparator.comparingInt(ElementDigestEntry::sequence));
        for (int index = 1; index < ordered.size(); index++) {
            if (ordered.get(index - 1).sequence() == ordered.get(index).sequence()) {
                throw new ElementValidationException(
                        ElementValidationException.Reason.DUPLICATE_DIGEST_SEQUENCE,
                        "Digest sequence numbers must be unique");
            }
        }
        this.entries = List.copyOf(ordered);
    }

    /** Returns the shared digest with no entries.
     * @return immutable empty digest
     */
    public static ElementDigest empty() {
        return EMPTY;
    }

    /** Creates a digest from entries, ordering them by sequence.
     * @param entries descriptors to retain
     * @return empty digest when no entries are supplied, otherwise an immutable ordered digest
     * @throws NullPointerException if the array or any entry is {@code null}
     * @throws ElementValidationException if sequence values are duplicated
     */
    public static ElementDigest of(ElementDigestEntry... entries) {
        Objects.requireNonNull(entries, "entries");
        return of(List.of(entries));
    }

    /** Creates a digest from a collection, ordering entries by sequence.
     * @param entries descriptors to retain
     * @return empty digest when the collection is empty, otherwise an immutable ordered digest
     * @throws NullPointerException if the collection or any entry is {@code null}
     * @throws ElementValidationException if sequence values are duplicated
     */
    public static ElementDigest of(Collection<? extends ElementDigestEntry> entries) {
        Objects.requireNonNull(entries, "entries");
        return entries.isEmpty() ? EMPTY : new ElementDigest(entries);
    }

    /** Returns entries in ascending sequence order.
     * @return immutable ordered entries
     */
    public List<ElementDigestEntry> entries() {
        return entries;
    }

    /** Indicates whether this digest contains entries.
     * @return {@code true} when no entries are present
     */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** Returns the number of descriptors in this digest.
     * @return entry count
     */
    public int size() {
        return entries.size();
    }

    /** Finds the entry with the specified sequence.
     * @param sequence sequence value to look up
     * @return matching entry, or empty when no entry has that sequence
     */
    public Optional<ElementDigestEntry> entry(int sequence) {
        return entries.stream()
                .filter(entry -> entry.sequence() == sequence)
                .findFirst();
    }

    /** Selects entries matching both topic masks, preserving digest order.
     * @param qualifierMask mask applied to each entry's qualifier topic
     * @param structureMask mask applied to each entry's structure topic
     * @return immutable matching entries in ascending sequence order
     * @throws NullPointerException if either mask is {@code null}
     */
    public List<ElementDigestEntry> select(TopicMask qualifierMask, TopicMask structureMask) {
        Objects.requireNonNull(qualifierMask, "qualifierMask");
        Objects.requireNonNull(structureMask, "structureMask");
        return entries.stream()
                .filter(entry -> entry.matches(qualifierMask, structureMask))
                .toList();
    }

    /** Compares digests by their ordered entries.
     * @param other object to compare
     * @return {@code true} when {@code other} is an equal digest
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof ElementDigest digest && entries.equals(digest.entries);
    }

    /** Returns a hash consistent with ordered entry equality.
     * @return digest hash code
     */
    @Override
    public int hashCode() {
        return entries.hashCode();
    }

    /** Returns a diagnostic representation containing entries.
     * @return digest description
     */
    @Override
    public String toString() {
        return "ElementDigest{entries=" + entries + '}';
    }
}