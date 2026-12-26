/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.time.Duration;
import java.util.Objects;

/**
 * Independent resource budgets for the two categories of one plant.
 * @param primaryServices retained service registrations
 * @param transientActivity discrete work with automatic removal after termination
 */
public record MoiraiConfiguration(Pool primaryServices, Pool transientActivity) {
    /**
     * Requires explicit budgets for both categories.
     * @throws NullPointerException if either pool is absent
     */
    public MoiraiConfiguration {
        Objects.requireNonNull(primaryServices, "primaryServices");
        Objects.requireNonNull(transientActivity, "transientActivity");
    }

    /**
     * A bounded execution category. All time budgets use monotonic nanoseconds.
     * @param virtualThreads use Java virtual workers instead of platform workers
     * @param concurrency positive maximum simultaneous invocations
     * @param pending maximum additional waiting submissions, including delayed work
     * @param drainTimeout nonnegative grace period before cancellation during drain
     * @param terminationTimeout positive maximum wait after requesting termination
     * @param metricsEnabled publish category observations and permit execution observations
     */
    public record Pool(boolean virtualThreads, int concurrency, int pending,
                       Duration drainTimeout, Duration terminationTimeout, boolean metricsEnabled) {
        /**
         * Validates capacity and exact duration conversion before allocation.
         * @throws NullPointerException for missing durations
         * @throws IllegalArgumentException if capacities or time budgets are outside their ranges
         * @throws ArithmeticException if a duration cannot be represented in nanoseconds
         */
        public Pool {
            if (concurrency < 1 || pending < 0 || (long) concurrency + pending > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Invalid execution capacity");
            }
            if (drainTimeout.toNanos() < 0 || terminationTimeout.toNanos() <= 0) {
                throw new IllegalArgumentException("Invalid termination budgets");
            }
        }
    }
}
