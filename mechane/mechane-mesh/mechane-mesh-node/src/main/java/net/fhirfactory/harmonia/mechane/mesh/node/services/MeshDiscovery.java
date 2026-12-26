/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import java.util.Optional;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.HeartbeatSnapshot;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/** Controller operations scoped by an explicit communications Topic. */
public interface MeshDiscovery extends MeshLifecycle {
    /** {@return fresh assessment across all six domains, without performing network probes} */
    OperationalState reassess();
    /** Resolve a unique eligible peer.
     * @param domain communications identity
     * @param role requested endpoint function
     * @return eligible instance */
    Topic resolveEndpointInstance(Topic domain, Topic role);
    /** Inspect the live ownership assertion.
     * @param domain communications identity
     * @param endpoint observed participant
     * @return asserted plant while eligible */
    Optional<Topic> assertedPlant(Topic domain, Topic endpoint);
    /** Read the latest eligible assessment.
     * @param domain communications identity
     * @param id observed participant
     * @return last eligible assessment */
    Optional<HeartbeatSnapshot> wellbeing(Topic domain, Topic id);
    /** Validate and install settings for the next start.
     * @param proposed complete replacement while stopped */
    void updateConfiguration(MeshControllerConfiguration proposed);
}
