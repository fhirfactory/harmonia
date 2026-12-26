/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.services;

import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshLifecycle;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Domain-qualified listener control. Session objects remain private. */
public interface GatewayPort extends MeshLifecycle {
    /** {@return registered WebSocket crossing identity} */
    Topic getComponentInstance();
    /** {@return live listener with a ready native endpoint} */
    boolean listening();
    /** {@return whether a new participant may currently enter} */
    boolean admitting();
    /** {@return gateway-local observations} */
    MeshEventCounter events();
    /** Validate and install settings for the next start.
     * @param proposed next-start snapshot while transport is stopped */
    void updateConfiguration(MeshConfiguration proposed);
    /** {@return installed listener settings} */
    MeshConfiguration getConfiguration();
}
