/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;

/**
 * Immutable execution request. Behaviour, identity verification and allocation are separate.
 * @param category explicitly selected execution category
 * @param owner requesting component Instance, checked against its live binding
 * @param role purpose of this managed execution
 * @param timeout optional positive budget per invocation, measured from execution start
 * @param metricsEnabled request individual observations when enabled for the category
 */
public record ExecutionConfiguration(ThreadCategoryEnum category, Topic owner, Topic role,
                                     Optional<Duration> timeout, boolean metricsEnabled) {
    /**
     * Reject incomplete or unusable settings before reserving resources.
     * @throws NullPointerException for a missing field
     * @throws IllegalArgumentException for a nonpositive execution timeout
     * @throws ArithmeticException for a timeout exceeding the nanosecond range
     */
    public ExecutionConfiguration {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(role, "role");
        timeout.ifPresent(value -> {
            if (value.toNanos() <= 0) throw new IllegalArgumentException("Timeout must be positive");
        });
    }
}
