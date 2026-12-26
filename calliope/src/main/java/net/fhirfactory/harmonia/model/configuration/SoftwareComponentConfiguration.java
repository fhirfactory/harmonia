/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Resolved configuration for a component. The provider validates the mutable supplied
 * declaration before constructing this snapshot. Subclasses must retain only deeply
 * immutable values and defensively copy input collections and their elements.
 */
public class SoftwareComponentConfiguration extends ConfigurationObject {
    /** Function assigned by the resolved configuration. */
    private final Topic componentRole;

    /**
     * Captures the resolved Role independently of configuration selection.
     * @param componentRole assigned component function
     * @throws NullPointerException if the Role is absent
     */
    public SoftwareComponentConfiguration(Topic componentRole) {
        this.componentRole = Objects.requireNonNull(componentRole, "componentRole");
    }

    /** {@return immutable Role used to establish the component identity} */
    public final Topic getComponentRole() {
        return componentRole;
    }
}
