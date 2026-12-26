/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation;

import java.util.Optional;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Restricted Kybernetes lookup over already bootstrapped configuration. Composition
 * supplies a binding for the required snapshot type without recursively constructing
 * the requesting component.
 * @param <C> deeply immutable resolved snapshot
 */
@FunctionalInterface
public interface ConfigurationServer<C extends SoftwareComponentConfiguration> {
    /**
     * Selects one authorised snapshot. The optional name discriminates configurations
     * of the same concept. Selection never grants permission to execute.
     * @param concept required component kind
     * @param name optional selection discriminator, never null
     * @return complete validated configuration including the assigned Role
     * @throws IllegalStateException if unavailable, missing or ambiguous
     */
    C resolve(Topic concept, Optional<Topic> name);
}
