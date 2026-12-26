/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.services;

import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshLifecycle;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;

/** Restricted router management surface. */
public interface RouterPort extends MeshLifecycle {
    /** {@return whether the local GossipRouter is running} */
    boolean listening();
    /** {@return active snapshot} */
    MeshConfiguration getConfiguration();
    /** Validate and install settings for the next start.
     * @param proposed next-start settings */
    void updateConfiguration(MeshConfiguration proposed);
}
