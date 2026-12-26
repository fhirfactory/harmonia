/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/**
 * One current registry observation. A completed lifecycle transition alone
 * cannot establish that the component can perform its role.
 * @param lifecycle observed phase
 * @param state observed assessment
 */
public record ComponentObservation(LifecycleStateEnum lifecycle, OperationalState state) {
    /**
     * Rejects incomplete observations.
     * @throws NullPointerException if a phase or assessment is absent
     */
    public ComponentObservation {
        Objects.requireNonNull(lifecycle, "lifecycle");
        Objects.requireNonNull(state, "state");
    }
}
