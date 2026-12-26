/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationComponent;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * An application component with a permanent three-Topic identity. Concept describes
 * what it is, Role describes its function and Instance distinguishes individual
 * occurrences. The caller supplies a unique Instance. Inherited structural identifiers,
 * relationships and digest retain their separate meaning and threading requirements.
 * Only identity publication is atomic. No runtime registration is implied.
 */
public class SoftwareComponent extends ApplicationComponent {
    /** One complete immutable publication unit. */
    private record ComponentIdentity(Topic concept, Topic role, Topic instance) {}

    /** Null only during deferred construction. */
    private final AtomicReference<ComponentIdentity> identity = new AtomicReference<>();

    /**
     * Creates an identified application component with an empty structural digest.
     * @param concept kind of component
     * @param role assigned function
     * @param instance unique occurrence
     * @throws NullPointerException if any Topic is null
     */
    public SoftwareComponent(Topic concept, Topic role, Topic instance) {
        establishIdentity(concept, role, instance);
    }

    /** Allows a specialisation to resolve identity after construction, before use. */
    protected SoftwareComponent() {}

    /**
     * Publishes the entire identity once. Invalid input leaves the slot available.
     * @param concept kind of component
     * @param role assigned function
     * @param instance unique occurrence
     * @throws NullPointerException if any Topic is null
     * @throws IllegalStateException if another establishment already succeeded
     */
    protected final void establishIdentity(Topic concept, Topic role, Topic instance) {
        var value = new ComponentIdentity(Objects.requireNonNull(concept, "concept"),
                Objects.requireNonNull(role, "role"), Objects.requireNonNull(instance, "instance"));
        if (!identity.compareAndSet(null, value)) {
            throw new IllegalStateException("Component identity already established");
        }
    }

    /** Returns the complete publication or rejects premature access. */
    private ComponentIdentity identity() {
        ComponentIdentity value = identity.get();
        if (value == null) {
            throw new IllegalStateException("Component identity unavailable");
        }
        return value;
    }

    /**
     * {@return kind of component shared across occurrences}
     * @throws IllegalStateException before identity establishment
     */
    public final Topic getComponentConcept() {
        return identity().concept();
    }

    /**
     * {@return assigned function within the solution}
     * @throws IllegalStateException before identity establishment
     */
    public final Topic getComponentRole() {
        return identity().role();
    }

    /**
     * {@return identity of this occurrence}
     * @throws IllegalStateException before identity establishment
     */
    public final Topic getComponentInstance() {
        return identity().instance();
    }
}
