/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import java.util.Optional;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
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

    /**
     * Kybernetes access reserved for the root. Ordinary components retain lookup only.
     * A local provider must exist independently of any operational Central or Satellite.
     * @param <C> immutable root configuration
     */
    interface Plant<C extends ProcessingPlantConfiguration> extends ConfigurationServer<C> {
        /**
         * Establishes local managed state for subsequent resolution without remote access.
         * @param initial validated XML tree
         * @throws IllegalStateException if local bootstrap cannot be confirmed
         */
        void initialConfigurationBootstrap(C initial);

        /**
         * Reconciles with applicable authority before each start. Never silently replace
         * the effective settings or call back into the plant under its lifecycle lock.
         * @param effective snapshot currently installed by the plant
         * @return true only if the effective configuration is confirmed for operation
         * @throws IllegalStateException if reconciliation fails
         */
        boolean configurationReconciliation(C effective);
    }
}
