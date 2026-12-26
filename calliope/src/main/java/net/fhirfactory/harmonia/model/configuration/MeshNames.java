/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.util.HashSet;
import java.util.Map;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Local bootstrap selectors for one repeated Concept. Distinct Concepts may
 * reuse the same Names. Ambiguity is rejected before resolving any component.
 * @param names complete domain to Name allocation
 */
public record MeshNames(Map<Topic, Topic> names) {
    /** Validate both completeness and uniqueness with Calliope identity. */
    public MeshNames {
        names = Map.copyOf(names);
        names.keySet().forEach(MeshDomainEnum::fromId);
        if (names.size() != MeshDomainEnum.values().length
                || new HashSet<>(names.values()).size() != names.size()) {
            throw new IllegalArgumentException("Missing or ambiguous Mesh Names");
        }
    }

    /** Select the Name declared for the requested slot.
     * @param domain assigned communications slot
     * @return local bootstrap discriminator */
    public Topic name(MeshDomainEnum domain) {
        return names.get(domain.getId());
    }

    /** Reverse the validated one-to-one allocation. Never select among ambiguous Names.
     * @param name bootstrap discriminator
     * @return configured domain Topic */
    public Topic domain(Topic name) {
        for (var entry : names.entrySet()) {
            if (entry.getValue().equals(name)) return entry.getKey();
        }
        throw new IllegalArgumentException("Unknown Mesh Name");
    }
}
