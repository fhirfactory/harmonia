/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation.datatypes;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralServiceStatus;

/** Immutable local readiness observation; it is not a Kybernetes clearance or distributed processing permission. */
public record CentralStatusReport(CentralServiceStatus status, boolean localHold,
                                  Map<String, Boolean> readinessFacts) {
    /**
     * Captures a safe lifecycle state and immutable readiness facts for management diagnostics.
     *
     * @param status local Central lifecycle classification
     * @param localHold whether this instance currently withholds normal operations
     * @param readinessFacts named local prerequisites and their observed Boolean state
     * @throws NullPointerException if status or readinessFacts is absent
     */
    public CentralStatusReport {
        Objects.requireNonNull(status, "status");
        readinessFacts = Map.copyOf(Objects.requireNonNull(readinessFacts, "readinessFacts"));
        if (readinessFacts.entrySet().stream().anyMatch(entry -> entry.getKey() == null || entry.getKey().isBlank()
                || entry.getValue() == null)) {
            throw new IllegalArgumentException("readiness fact names and values must be present");
        }
    }
}