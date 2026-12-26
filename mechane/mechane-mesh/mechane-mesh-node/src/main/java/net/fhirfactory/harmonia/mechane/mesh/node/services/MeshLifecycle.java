/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/** Existing Foundation operations needed by the current plant binding. */
public interface MeshLifecycle {
    /** {@return current registration identity} */
    Topic getComponentInstance();
    /** {@return live Kybernetes containment observation} */
    Optional<Topic> getParentInstance();
    /** Resolve and register before transport acquisition. */
    void initialise();
    /** {@return latest component assessment} */
    OperationalState getOperationalState();
    /** {@return current local assessment sampled by the coordinator} */
    OperationalState reassess();
    /** Start using the installed snapshot. */
    void start();
    /** Quiesce for restart. */
    void stop();
    /** Release terminally. */
    void shutdown();
    /** {@return current Foundation phase} */
    LifecycleStateEnum getLifecycleState();
}
