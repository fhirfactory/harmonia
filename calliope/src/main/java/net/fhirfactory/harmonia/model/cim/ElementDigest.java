package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;

public final class ElementDigest {
    private static final ElementDigest EMPTY = new ElementDigest(List.of());

    private final List<ElementDigestEntry> entries;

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

    public static ElementDigest empty() {
        return EMPTY;
    }

    public static ElementDigest of(ElementDigestEntry... entries) {
        Objects.requireNonNull(entries, "entries");
        return of(List.of(entries));
    }

    public static ElementDigest of(Collection<? extends ElementDigestEntry> entries) {
        Objects.requireNonNull(entries, "entries");
        return entries.isEmpty() ? EMPTY : new ElementDigest(entries);
    }

    public List<ElementDigestEntry> entries() {
        return entries;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int size() {
        return entries.size();
    }

    public Optional<ElementDigestEntry> entry(int sequence) {
        return entries.stream()
                .filter(entry -> entry.sequence() == sequence)
                .findFirst();
    }

    public List<ElementDigestEntry> select(TopicMask qualifierMask, TopicMask structureMask) {
        Objects.requireNonNull(qualifierMask, "qualifierMask");
        Objects.requireNonNull(structureMask, "structureMask");
        return entries.stream()
                .filter(entry -> entry.matches(qualifierMask, structureMask))
                .toList();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof ElementDigest digest && entries.equals(digest.entries);
    }

    @Override
    public int hashCode() {
        return entries.hashCode();
    }

    @Override
    public String toString() {
        return "ElementDigest{entries=" + entries + '}';
    }
}