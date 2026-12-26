/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import java.util.List;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ComponentObservation;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/**
 * Restricted access to the plant's Kybernetes-owned membership and logical topology.
 * Implementations publish changes atomically and reject unavailable operations with
 * IllegalStateException. All arguments are required. Calls must be bounded and must
 * never call back into the registering component. Registration conveys no readiness.
 */
public interface ComponentRegistry {
    /**
     * Adds one live occurrence and its initial assessment in a single operation.
     * @param concept component kind
     * @param role configured function
     * @param instance locally generated identity
     * @param state current local assessment
     * @throws IllegalStateException on duplicate identity or unavailable registry, leaving membership unchanged
     */
    void register(Topic concept, Topic role, Topic instance, OperationalState state);

    /**
     * Records the latest local assessment without changing containment.
     * @param instance registered occurrence
     * @param state immutable assessment with disclosure-safe explanations
     * @throws IllegalStateException for an unknown instance or unavailable registry
     */
    void report(Topic instance, OperationalState state);

    /**
     * Reads logical containment independently of CDI ownership.
     * @param instance registered occurrence
     * @return containing instance, empty if no containment is assigned
     * @throws IllegalStateException for an unknown instance or unavailable registry
     */
    Optional<Topic> parentOf(Topic instance);

    /**
     * Ends local membership without destroying any CDI object.
     * @param instance registered occurrence
     * @throws IllegalStateException if withdrawal cannot be confirmed
     */
    void withdraw(Topic instance);

    /** Plant-only operations on the same Kybernetes registry used for registration. */
    interface Plant extends ComponentRegistry {
        /**
         * Establishes local membership services before root registration, without remote
         * dependencies. Kybernetes retains ownership through final withdrawal.
         * @param configuration resolved local tree
         * @throws IllegalStateException if local registry access cannot be established
         */
        void establishLocalRegistry(ProcessingPlantConfiguration configuration);

        /**
         * Observes all configured occurrences of a required Concept in the plant.
         * A partial, ambiguous or stale view must never be returned as a complete set.
         * @param plant registered root Instance
         * @param concept required versioned Concept
         * @return immutable observations, empty if no matching component exists
         * @throws IllegalStateException when completeness or freshness cannot be established
         */
        List<ComponentObservation> observe(Topic plant, Topic concept);
    }
}
