/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import net.fhirfactory.harmonia.model.configuration.MeshNames;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Local plant selection metadata available after initial configuration bootstrap. */
@FunctionalInterface
public interface MeshBootstrap {
    /** Look up local configuration discriminators.
     * @param concept required repeated component kind
     * @return validated local Names for that kind */
    MeshNames names(Topic concept);
}
