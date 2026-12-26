/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import java.util.Optional;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Mechane's local XML bootstrap boundary. Independent of Kybernetes connectivity,
 * this capability parses, validates and assembles the entire configured tree.
 * @param <C> immutable application root including all configured subordinates
 */
@FunctionalInterface
public interface ProcessingPlantConfigurationLoader<C extends ProcessingPlantConfiguration> {
    /**
     * Loads the configured application file without starting contained components.
     * @param concept plant kind
     * @param name optional selection discriminator
     * @return complete validated local configuration
     * @throws IllegalStateException on unavailable, ambiguous or invalid input
     */
    C load(Topic concept, Optional<Topic> name);
}
