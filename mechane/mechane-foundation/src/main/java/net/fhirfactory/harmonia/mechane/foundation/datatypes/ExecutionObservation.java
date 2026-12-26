/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.datatypes;

import java.time.Duration;
import java.time.Instant;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionStateEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;

/**
 * Immutable inspection or diagnostic sample. A broker must aggregate transient
 * samples by owner, role and category without retaining an Instance time series.
 * No behaviour, result or failure text is included.
 * @param plant local plant Instance
 * @param category service or transient work
 * @param owner owning component Instance
 * @param role execution purpose
 * @param instance allocated managed execution Instance, independent of JVM workers
 * @param state latest lifecycle observation
 * @param submitted submission instant, absent before a registered service starts
 * @param started invocation start or null before dispatch
 * @param completed completion instant or null before termination
 * @param elapsed monotonic invocation duration, zero before execution
 * @param timedOut whether the invocation exceeded its configured timeout
 */
public record ExecutionObservation(Topic plant, ThreadCategoryEnum category, Topic owner, Topic role,
                                   Topic instance, ExecutionStateEnum state, Instant submitted, Instant started,
                                   Instant completed, Duration elapsed, boolean timedOut) {
    /** {@return the bounded set of dimensions for an aggregate series} */
    public ExecutionDimensions dimensions() {
        return new ExecutionDimensions(plant, category, owner, role);
    }

    /** {@return whether cancellation is outstanding or has completed} */
    public boolean cancellationRequested() {
        return state == ExecutionStateEnum.CANCELLATION_REQUESTED || state == ExecutionStateEnum.CANCELLED;
    }
}
