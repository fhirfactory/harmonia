/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;

/**
 * Explicit integration target. Its owner interprets the functional bytes and enforces
 * authorisation.
 */
@FunctionalInterface
public interface MeshListener {
    /**
     * Validate functional security context and policy before acting on the delivery.
     *
     * @param parcel immutable delivery including provenance
     * @return RMI return bytes, ignored for fan-out
     * @throws Exception for functional rejection or invocation failure
     */
    byte[] invoke(MechaneMeshParcel parcel) throws Exception;
}
