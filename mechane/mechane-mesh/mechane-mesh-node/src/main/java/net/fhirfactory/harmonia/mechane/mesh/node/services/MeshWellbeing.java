/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.model.configuration.MeshNodeConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/** Workshop view for local observations and stopped configuration maintenance. */
public interface MeshWellbeing {
    /** {@return Workshop registration} */
    Topic getComponentInstance();
    /** {@return registered plant} */
    Optional<Topic> getParentInstance();
    /** {@return current Workshop phase} */
    LifecycleStateEnum getLifecycleState();
    /** {@return latest aggregate} */
    OperationalState getOperationalState();
    /** {@return aggregate across the Workshop's registered participants} */
    OperationalState reassess();
    /** {@return Workshop observations} */
    MeshEventCounter events();
    /** {@return current Workshop allocation} */
    MeshNodeConfiguration getConfiguration();
    /** Install a compatible stopped snapshot.
     * @param proposed local Workshop allocation */
    void updateConfiguration(MeshNodeConfiguration proposed);
}
