/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Local Workshop declaration for Kybernetes. Role assignments are explicit.
 * The maps contain configuration only, never live registrations or transport settings.
 */
public final class MeshNodeConfiguration extends SoftwareComponentConfiguration {
    private final Topic plantRole;
    private final Topic controllerRole;
    private final Map<Topic, Topic> endpoints;
    private final Map<Topic, Topic> repeaters;
    private final Map<Topic, Topic> gateways;

    /**
     * Require all native domains and either both complete Bridge groups or neither.
     * @param role Workshop function
     * @param plantRole configured containing plant
     * @param controllerRole single coordinator within the Workshop
     * @param endpoints domain to native endpoint Role
     * @param repeaters domain to repeater Role for Bridge plants
     * @param gateways domain to gateway Role for Bridge plants
     */
    public MeshNodeConfiguration(Topic role, Topic plantRole, Topic controllerRole,
            Map<Topic, Topic> endpoints, Map<Topic, Topic> repeaters, Map<Topic, Topic> gateways) {
        super(role);
        this.plantRole = Objects.requireNonNull(plantRole);
        this.controllerRole = Objects.requireNonNull(controllerRole);
        this.endpoints = Map.copyOf(endpoints);
        this.repeaters = Map.copyOf(repeaters);
        this.gateways = Map.copyOf(gateways);
        var domains = this.endpoints.keySet();
        domains.forEach(MeshDomainEnum::fromId);
        if (domains.size() != MeshDomainEnum.values().length
                || !this.repeaters.keySet().equals(this.gateways.keySet())
                || !this.repeaters.isEmpty() && !domains.equals(this.repeaters.keySet()))
            throw new IllegalArgumentException("Incomplete Workshop declaration");
    }

    /** {@return containing plant Role} */
    public Topic plantRole() { return plantRole; }
    /** {@return coordinating sibling Role} */
    public Topic controllerRole() { return controllerRole; }
    /** {@return immutable native Role assignments} */
    public Map<Topic, Topic> endpoints() { return endpoints; }
    /** {@return immutable router Role assignments} */
    public Map<Topic, Topic> repeaters() { return repeaters; }
    /** {@return immutable listener Role assignments} */
    public Map<Topic, Topic> gateways() { return gateways; }

    /**
     * Replacement cannot change containment or the identities of live registrations.
     * @param other proposed snapshot
     * @return whether both declarations describe the same Workshop
     */
    public boolean sameAllocation(MeshNodeConfiguration other) {
        return getComponentRole().equals(other.getComponentRole()) && plantRole.equals(other.plantRole)
                && controllerRole.equals(other.controllerRole) && endpoints.equals(other.endpoints)
                && repeaters.equals(other.repeaters) && gateways.equals(other.gateways);
    }
}
