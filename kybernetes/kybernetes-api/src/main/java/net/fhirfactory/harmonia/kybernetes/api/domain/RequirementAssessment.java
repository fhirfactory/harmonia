/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.util.Objects;

/**
 * Safe, machine-readable result for one target requirement.
 *
 * @param requirementId administrator-declared target obligation identity
 * @param componentId registered component identity to which the obligation applies
 * @param outcome qualified reconciliation outcome
 * @param requiredInstances minimum number declared by the target
 * @param verifiedAvailableInstances number of fresh verified matching instances
 */
public record RequirementAssessment(String requirementId, String componentId, RequirementOutcome outcome,
                                    int requiredInstances, int verifiedAvailableInstances) {
    /**
     * Validates identifiers and non-negative counts. Counts are evidence for this one declared obligation and do not
     * imply that other target requirements were assessed or satisfied.
     *
     * @throws NullPointerException if an identifier or outcome is null
     * @throws IllegalArgumentException if identifiers or instance counts are invalid
     */
    public RequirementAssessment {
        Objects.requireNonNull(requirementId, "requirementId");
        Objects.requireNonNull(componentId, "componentId");
        Objects.requireNonNull(outcome, "outcome");
        if (!requirementId.matches("[a-z][A-Za-z0-9._-]{0,127}")
                || !componentId.matches("[a-z][A-Za-z0-9._-]{0,127}")
                || requiredInstances < 1 || verifiedAvailableInstances < 0) {
            throw new IllegalArgumentException("requirement assessment is malformed");
        }
    }
}