/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets;

import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Closed communications vocabulary shared by native and bridged participants. */
public enum MeshDomainEnum {
    /** ControlPlaneMetrics traffic. */
    CONTROL_PLANE_METRICS("Mesh=Communications.Domain=ControlPlaneMetrics"),
    /** ControlPlaneConfiguration traffic. */
    CONTROL_PLANE_CONFIGURATION("Mesh=Communications.Domain=ControlPlaneConfiguration"),
    /** Logging traffic. */
    LOGGING("Mesh=Communications.Domain=Logging"),
    /** Authorisation traffic. */
    AUTHORISATION("Mesh=Communications.Domain=Authorisation"),
    /** Audit traffic. */
    AUDIT("Mesh=Communications.Domain=Audit"),
    /** UserSpaceRMI traffic. */
    USER_SPACE_RMI("Mesh=Communications.Domain=UserSpaceRMI");

    private final Topic id;

    MeshDomainEnum(String canonical) {
        id = Topic.fromCanonicalName(canonical);
    }

    /** {@return the immutable communications identity} */
    public Topic getId() {
        return id;
    }

    /**
     * Select by Calliope identity, including its version-independent equality.
     * @param id configured Topic
     * @return exactly one supported domain
     * @throws IllegalArgumentException for absent or unknown domains
     */
    public static MeshDomainEnum fromId(Topic id) {
        for (var value : values()) {
            if (value.id.equals(id)) return value;
        }
        throw new IllegalArgumentException("Unknown Mesh domain");
    }
}
