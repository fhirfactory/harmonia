package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Relationship;

/**
 * Common, standalone foundation for canonical semantic elements. Subclasses expose only actual contained
 * {@code Element} values through {@link #collectChildren(List)} and only HCIM internal references through
 * {@link #collectReferences(List)}; ordinary datatype fields are inspected by their owning value and are not
 * implicitly treated as children or local bindings. Hooks append fields in declaration and occurrence order.
 * Call {@link #validate()} on the complete intended root to check containment and local-reference integrity.
 */
public abstract class Element {
    private final ElementDigest digest;
    private final List<LocalIdentifier> localIdentifiers = new ArrayList<>();
    private final List<InternalReference> internalReferences = new ArrayList<>();
    private final List<DataConceptAspect> aspects = new ArrayList<>();

    public Element() {
        this(ElementDigest.empty());
    }

    protected Element(ElementDigest digest) {
        this.digest = Objects.requireNonNull(digest, "digest");
    }

    public final ElementDigest digest() {
        return digest;
    }

    public final void addLocalIdentifier(LocalIdentifier identifier) {
        localIdentifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    public final void addInternalReference(InternalReference reference) {
        internalReferences.add(Objects.requireNonNull(reference, "reference"));
    }

    public final void addAspect(DataConceptAspect aspect) {
        aspects.add(Objects.requireNonNull(aspect, "aspect"));
    }

    public final List<LocalIdentifier> localIdentifiers() {
        return List.copyOf(localIdentifiers);
    }

    public final List<LocalIdentifier> identifiersIn(String scope, String qualifier) {
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(qualifier, "qualifier");
        return localIdentifiers.stream()
                .filter(identifier -> identifier.scope().equals(scope)
                        && identifier.qualifier().equals(qualifier))
                .toList();
    }

    /** Directly contained elements in the order supplied by this element's fields. */
    public final List<Element> children() {
        List<Element> children = new ArrayList<>();
        collectChildren(children);
        children.removeIf(Objects::isNull);
        return List.copyOf(children);
    }

    /** Depth-first pre-order traversal, excluding this element. */
    public final List<Element> descendants() {
        List<Element> tree = walkSubtree();
        return List.copyOf(tree.subList(1, tree.size()));
    }

    public final Optional<Element> findLocal(LocalIdentifier key) {
        Objects.requireNonNull(key, "key");
        Element found = null;
        for (Element element : walkSubtree()) {
            for (LocalIdentifier identifier : element.localIdentifiers) {
                if (identifier.equals(key)) {
                    if (found != null) {
                        throw new ElementValidationException(
                                ElementValidationException.Reason.DUPLICATE_LOCAL_IDENTIFIER,
                                "Local identifier occurs more than once in this subtree");
                    }
                    found = element;
                }
            }
        }
        return Optional.ofNullable(found);
    }

    /** References attached to this element, including field and aspect qualifications. */
    public final List<InternalReference> internalReferences() {
        List<InternalReference> references = new ArrayList<>(internalReferences);
        collectReferences(references);
        for (DataConceptAspect aspect : aspects) {
            references.addAll(aspect.references());
        }
        references.removeIf(Objects::isNull);
        return List.copyOf(references);
    }

    public final List<InternalReference> referencesInSubtree() {
        List<InternalReference> references = new ArrayList<>();
        for (Element element : walkSubtree()) {
            references.addAll(element.internalReferences());
        }
        return List.copyOf(references);
    }

    /** Directly contained relationships; references to external relationships remain references. */
    public final List<Relationship> relationships() {
        return children().stream()
                .filter(Relationship.class::isInstance)
                .map(Relationship.class::cast)
                .toList();
    }

    public final List<DataConceptAspect> aspects() {
        return List.copyOf(aspects);
    }

    /** Resolves only a Local reference within this element's contained subtree. */
    public final Optional<Element> resolveLocal(InternalReference reference) {
        Objects.requireNonNull(reference, "reference");
        if (reference instanceof Local local) {
            return findLocal(local.target());
        }
        return Optional.empty();
    }

    /** Validates containment, root-wide local-key uniqueness and local-reference targets. */
    public final void validate() {
        List<Element> tree = walkSubtree();
        Map<LocalIdentifier, Element> identifiers = new LinkedHashMap<>();
        for (Element element : tree) {
            for (LocalIdentifier identifier : element.localIdentifiers) {
                if (identifiers.putIfAbsent(identifier, element) != null) {
                    throw new ElementValidationException(
                            ElementValidationException.Reason.DUPLICATE_LOCAL_IDENTIFIER,
                            "Duplicate local identifier in the contained root");
                }
            }
        }
        for (Element element : tree) {
            for (InternalReference reference : element.internalReferences()) {
                if (reference instanceof Local local && !identifiers.containsKey(local.target())) {
                    throw new ElementValidationException(
                            ElementValidationException.Reason.UNRESOLVED_LOCAL_REFERENCE,
                            "Local reference does not resolve in the contained root");
                }
            }
        }
    }

    /** Subclasses append contained field values in declaration and occurrence order. */
    protected void collectChildren(List<Element> children) {
    }

    /** Subclasses append reference-valued fields in declaration order. */
    protected void collectReferences(List<InternalReference> references) {
    }

    private List<Element> walkSubtree() {
        List<Element> order = new ArrayList<>();
        IdentityHashMap<Element, Boolean> active = new IdentityHashMap<>();
        IdentityHashMap<Element, Boolean> complete = new IdentityHashMap<>();
        Deque<TraversalFrame> pending = new ArrayDeque<>();

        order.add(this);
        active.put(this, Boolean.TRUE);
        pending.push(new TraversalFrame(this, children().iterator()));
        while (!pending.isEmpty()) {
            TraversalFrame frame = pending.peek();
            if (!frame.children().hasNext()) {
                pending.pop();
                active.remove(frame.element());
                complete.put(frame.element(), Boolean.TRUE);
                continue;
            }
            Element child = frame.children().next();
            if (active.containsKey(child)) {
                throw new ElementValidationException(
                        ElementValidationException.Reason.CONTAINMENT_CYCLE,
                        "Containment cycle detected");
            }
            if (complete.containsKey(child)) {
                throw new ElementValidationException(
                        ElementValidationException.Reason.SHARED_CONTAINMENT,
                        "An element occurs more than once in the contained tree");
            }
            active.put(child, Boolean.TRUE);
            order.add(child);
            pending.push(new TraversalFrame(child, child.children().iterator()));
        }
        return order;
    }

    private record TraversalFrame(Element element, Iterator<Element> children) {
    }
}