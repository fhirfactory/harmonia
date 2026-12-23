/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;

/**
 * Host-supplied evidence source for one locally supervised software component. The provider reports a bounded local
 * view only; Central assigns the evidence quality and decides whether it is fresh and sufficient for readiness.
 */
@FunctionalInterface
public interface AgentHealthProvider {
    /**
     * Reads component-local availability and declared capability evidence without serializing arbitrary objects.
     * Implementations should return only stable capability identifiers and must not expose component payloads.
     *
     * @return bounded availability and capability observation
     * @throws Exception if the local health source cannot provide a reliable observation
     */
    LocalComponentStatus observe() throws Exception;

    /**
     * Small, bounded local report; its evidence quality is assigned by Central.
     *
     * @param availability local source availability
     * @param capabilities stable capability identifiers claimed by the local component
     */
    record LocalComponentStatus(Availability availability, java.util.Set<String> capabilities) {
        /**
         * Validates and freezes the status report so later provider mutation cannot alter an in-flight observation.
         *
         * @throws NullPointerException if availability or the capability set is null
         * @throws IllegalArgumentException if any capability identifier is malformed
         */
        public LocalComponentStatus {
            java.util.Objects.requireNonNull(availability, "availability");
            capabilities = java.util.Set.copyOf(java.util.Objects.requireNonNull(capabilities, "capabilities"));
            if (capabilities.stream().anyMatch(value -> value == null
                    || !value.matches("[a-z][A-Za-z0-9._-]{0,127}"))) {
                throw new IllegalArgumentException("component capability is malformed");
            }
        }
    }
}