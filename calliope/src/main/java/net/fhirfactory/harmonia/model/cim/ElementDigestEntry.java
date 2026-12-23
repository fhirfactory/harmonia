package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

public final class ElementDigestEntry {
    private final int sequence;
    private final Topic qualifier;
    private final Topic structure;
    private final String value;

    public ElementDigestEntry(int sequence, Topic qualifier, Topic structure, String value) {
        if (sequence < 0) {
            throw new IllegalArgumentException("sequence must be non-negative");
        }
        this.sequence = sequence;
        this.qualifier = Objects.requireNonNull(qualifier, "qualifier");
        this.structure = Objects.requireNonNull(structure, "structure");
        this.value = Objects.requireNonNull(value, "value");
    }

    public int sequence() {
        return sequence;
    }

    public Topic qualifier() {
        return qualifier;
    }

    public Topic structure() {
        return structure;
    }

    public String value() {
        return value;
    }

    public boolean matches(TopicMask qualifierMask, TopicMask structureMask) {
        Objects.requireNonNull(qualifierMask, "qualifierMask");
        Objects.requireNonNull(structureMask, "structureMask");
        return qualifierMask.matches(qualifier) && structureMask.matches(structure);
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(sequence, qualifier, structure, value);
    }

    @Override
    public String toString() {
        return "ElementDigestEntry{sequence=" + sequence
                + ", qualifier=" + qualifier
                + ", structure=" + structure
                + ", valueLength=" + value.length()
                + '}';
    }
}