/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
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
    /** Matching descriptors supplied for this semantic element. */
    private final ElementDigest digest;
    /** Local designations scoped to the contained root. */
    private final List<LocalIdentifier> localIdentifiers = new ArrayList<>();
    /** References attached directly to this element. */
    private final List<InternalReference> internalReferences = new ArrayList<>();
    /** Coded assertions and qualifications attached to this element. */
    private final List<DataConceptAspect> aspects = new ArrayList<>();

    /** Creates an element with no matching descriptors. */
    public Element() {
        this(ElementDigest.empty());
    }

    /** Creates an element carrying the supplied matching descriptors.
     * @param digest ordered descriptors used to identify or select this element in its model context
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected Element(ElementDigest digest) {
        this.digest = Objects.requireNonNull(digest, "digest");
    }

    /** Returns the matching descriptors attached to this element.
     * @return immutable structural digest
     */
    public final ElementDigest digest() {
        return digest;
    }

    /** Adds a designation that can be resolved within the contained root.
     * @param identifier root-scoped local identifier
     * @throws NullPointerException if {@code identifier} is {@code null}
     */
    public final void addLocalIdentifier(LocalIdentifier identifier) {
        localIdentifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    /** Adds a model-local navigation reference without resolving or fetching its target.
     * @param reference local, snapshot, or current-state reference
     * @throws NullPointerException if {@code reference} is {@code null}
     */
    public final void addInternalReference(InternalReference reference) {
        internalReferences.add(Objects.requireNonNull(reference, "reference"));
    }

    /** Adds a coded assertion and its optional qualifications to this element.
     * @param aspect assertion occurrence
     * @throws NullPointerException if {@code aspect} is {@code null}
     */
    public final void addAspect(DataConceptAspect aspect) {
        aspects.add(Objects.requireNonNull(aspect, "aspect"));
    }

    /** Returns local identifiers in their insertion order.
     * @return immutable ordered identifiers
     */
    public final List<LocalIdentifier> localIdentifiers() {
        return List.copyOf(localIdentifiers);
    }

    /** Selects local identifiers by exact scope and qualifier.
     * @param scope local identifier scope
     * @param qualifier local identifier qualifier
     * @return matching identifiers in insertion order
     * @throws NullPointerException if {@code scope} or {@code qualifier} is {@code null}
     */
    public final List<LocalIdentifier> identifiersIn(String scope, String qualifier) {
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(qualifier, "qualifier");
        return localIdentifiers.stream()
                .filter(identifier -> identifier.scope().equals(scope)
                        && identifier.qualifier().equals(qualifier))
                .toList();
    }

    /** Directly contained elements in field and occurrence order.
     * @return immutable list of non-null child elements
     */
    public final List<Element> children() {
        List<Element> children = new ArrayList<>();
        collectChildren(children);
        children.removeIf(Objects::isNull);
        return List.copyOf(children);
    }

    /** Returns descendants in depth-first pre-order, excluding this element.
     * @return immutable ordered descendant list
     * @throws ElementValidationException if containment contains a cycle or shared child
     */
    public final List<Element> descendants() {
        List<Element> tree = walkSubtree();
        return List.copyOf(tree.subList(1, tree.size()));
    }

    /** Finds the unique element carrying a local identifier within this contained root.
     * @param key root-scoped identifier to resolve
     * @return matching element, or empty when no element carries the identifier
     * @throws NullPointerException if {@code key} is {@code null}
     * @throws ElementValidationException if the identifier occurs more than once or containment is invalid
     */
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

    /** References attached directly to this element, including relationship endpoints and aspect qualifications.
     * @return immutable references in field/aspect occurrence order; duplicates are retained
     */
    public final List<InternalReference> internalReferences() {
        List<InternalReference> references = new ArrayList<>(internalReferences);
        collectReferences(references);
        for (DataConceptAspect aspect : aspects) {
            references.addAll(aspect.references());
        }
        references.removeIf(Objects::isNull);
        return List.copyOf(references);
    }

    /** Collects references from this element and every contained descendant.
     * @return immutable references in depth-first element order, retaining duplicates
     * @throws ElementValidationException if containment contains a cycle or shared child
     */
    public final List<InternalReference> referencesInSubtree() {
        List<InternalReference> references = new ArrayList<>();
        for (Element element : walkSubtree()) {
            references.addAll(element.internalReferences());
        }
        return List.copyOf(references);
    }

    /** Returns directly contained relationships; references to external relationships remain references.
     * @return immutable relationships in child order
     */
    public final List<Relationship> relationships() {
        return children().stream()
                .filter(Relationship.class::isInstance)
                .map(Relationship.class::cast)
                .toList();
    }

    /** Returns coded assertions attached to this element in insertion order.
     * @return immutable aspect list
     */
    public final List<DataConceptAspect> aspects() {
        return List.copyOf(aspects);
    }

    /** Resolves only a {@link Local} reference within this element's contained subtree.
     * Snapshot and Current references are not resolved by this in-memory operation.
     * @param reference reference to inspect
     * @return locally designated element, or empty for a non-local or unresolved reference
     * @throws NullPointerException if {@code reference} is {@code null}
     * @throws ElementValidationException if a matching local identifier is duplicated or containment is invalid
     */
    public final Optional<Element> resolveLocal(InternalReference reference) {
        Objects.requireNonNull(reference, "reference");
        if (reference instanceof Local local) {
            return findLocal(local.target());
        }
        return Optional.empty();
    }

    /** Validates containment, root-wide local-key uniqueness, and every local-reference target.
     * @throws ElementValidationException if containment cycles or sharing exist, local identifiers are duplicated,
     *         or a local reference has no target in this root
     */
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

    /** Subclasses append actual contained Element-valued fields in declaration and occurrence order.
     * @param children mutable accumulator receiving contained elements
     */
    protected void collectChildren(List<Element> children) {
    }

    /** Subclasses append reference-valued fields in declaration order.
     * @param references mutable accumulator receiving internal references
     */
    protected void collectReferences(List<InternalReference> references) {
    }

    /** Walks the contained tree, rejecting cycles and repeated child identity.
     * @return depth-first pre-order including this root
     * @throws ElementValidationException if a containment cycle or shared child is encountered
     */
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

    /** Iterative depth-first traversal state for one element and its remaining child iterator.
     * @param element current containment element
     * @param children iterator over its remaining children
     */
    private record TraversalFrame(Element element, Iterator<Element> children) {
    }
}