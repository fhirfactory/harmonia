/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.management;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;

/** Local readiness observation carried by the transport-independent Central management contract. */
public record CentralManagementStatusReport(CentralManagementStatus status, boolean localHold,
                                            Map<String, Boolean> readinessFacts) {
    /**
     * Captures a safe lifecycle state and immutable readiness facts without asserting a global Kybernetes clearance.
     *
     * @param status local Central lifecycle classification
     * @param localHold whether this Central currently withholds normal operations
     * @param readinessFacts named local prerequisites and their observed Boolean state
     * @throws NullPointerException if status or readinessFacts is absent
     * @throws IllegalArgumentException if readiness facts contain a blank identity or missing Boolean
     */
    public CentralManagementStatusReport {
        Objects.requireNonNull(status, "status");
        readinessFacts = Map.copyOf(Objects.requireNonNull(readinessFacts, "readinessFacts"));
        if (readinessFacts.entrySet().stream().anyMatch(entry -> entry.getKey() == null || entry.getKey().isBlank()
                || entry.getValue() == null)) {
            throw new IllegalArgumentException("readiness fact names and values must be present");
        }
    }
}