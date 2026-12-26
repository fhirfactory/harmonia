/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.services;

import java.util.List;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/** Plant operations available to the local CDI host. */
public interface BridgePlant {
    /** {@return current local and configured remote assessment} */
    OperationalState reassess();
    /** {@return actual plant phase for listener admission} */
    LifecycleStateEnum getLifecycleState();
    /** Start the registered plant. */
    void start();
    /** Stop for replacement or restart. */
    void stop();
    /** Release terminally. */
    void shutdown();
    /** {@return unconfirmed Foundation release steps} */
    List<ShutdownStepEnum> getUnconfirmedShutdownSteps();
    /** {@return stable local Instance} */
    Topic getComponentInstance();
    /** Validate and install settings for the next start.
     * @param proposed replacement local bootstrap */
    void updateConfiguration(MeshBridgeConfiguration proposed);
}
