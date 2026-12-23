/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

/** One model-local matching descriptor, keyed by sequence and classified by qualifier and structure topics. */
public final class ElementDigestEntry {
    /** Stable order and lookup key within an element digest. */
    private final int sequence;
    /** Topic identifying the descriptor's qualifier. */
    private final Topic qualifier;
    /** Topic identifying the descriptor's structure. */
    private final Topic structure;
    /** Descriptor content; diagnostic rendering exposes only its length. */
    private final String value;

    /** Creates a descriptor with a unique non-negative sequence and required topic/value data.
     * @param sequence non-negative ordering key within the owning digest
     * @param qualifier topic classifying the descriptor qualifier
     * @param structure topic classifying the descriptor structure
     * @param value descriptor content
     * @throws IllegalArgumentException if {@code sequence} is negative
     * @throws NullPointerException if a topic or {@code value} is {@code null}
     */
    public ElementDigestEntry(int sequence, Topic qualifier, Topic structure, String value) {
        if (sequence < 0) {
            throw new IllegalArgumentException("sequence must be non-negative");
        }
        this.sequence = sequence;
        this.qualifier = Objects.requireNonNull(qualifier, "qualifier");
        this.structure = Objects.requireNonNull(structure, "structure");
        this.value = Objects.requireNonNull(value, "value");
    }

    /** Returns the ordering key.
     * @return non-negative sequence
     */
    public int sequence() {
        return sequence;
    }

    /** Returns the qualifier topic.
     * @return non-null qualifier topic
     */
    public Topic qualifier() {
        return qualifier;
    }

    /** Returns the structure topic.
     * @return non-null structure topic
     */
    public Topic structure() {
        return structure;
    }

    /** Returns the descriptor content.
     * @return non-null descriptor value
     */
    public String value() {
        return value;
    }

    /** Tests whether both supplied masks match this descriptor's topics.
     * @param qualifierMask mask applied to {@link #qualifier()}
     * @param structureMask mask applied to {@link #structure()}
     * @return {@code true} when both topic masks match
     * @throws NullPointerException if either mask is {@code null}
     */
    public boolean matches(TopicMask qualifierMask, TopicMask structureMask) {
        Objects.requireNonNull(qualifierMask, "qualifierMask");
        Objects.requireNonNull(structureMask, "structureMask");
        return qualifierMask.matches(qualifier) && structureMask.matches(structure);
    }

    /** Compares all descriptor fields.
     * @param other object to compare
     * @return {@code true} when {@code other} has the same sequence, topics, and value
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ElementDigestEntry entry)) {
            return false;
        }
        return sequence == entry.sequence
                && qualifier.equals(entry.qualifier)
                && structure.equals(entry.structure)
                && value.equals(entry.value);
    }

    /** Returns a hash consistent with descriptor equality.
     * @return descriptor hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(sequence, qualifier, structure, value);
    }

    /** Returns a diagnostic representation that omits the descriptor value itself.
     * @return description with sequence, topics, and value length
     */
    @Override
    public String toString() {
        return "ElementDigestEntry{sequence=" + sequence
                + ", qualifier=" + qualifier
                + ", structure=" + structure
                + ", valueLength=" + value.length()
                + '}';
    }
}