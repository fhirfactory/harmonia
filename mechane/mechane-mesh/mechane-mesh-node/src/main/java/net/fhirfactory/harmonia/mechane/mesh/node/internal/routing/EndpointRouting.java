/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.routing;

import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Internal CDI view for wiring an endpoint to its own controller table.
 * Public discovery clients use MeshDiscovery without transport addresses.
 */
public interface EndpointRouting {
    /** {@return whether the local controller admits functional traffic beyond discovery} */
    boolean admitting();

    /**
     * Select an existing table without creating or configuring a domain.
     * @param id communications Topic
     * @return the controller-owned routing table
     */
    DomainRoutingTable domain(Topic id);
}
