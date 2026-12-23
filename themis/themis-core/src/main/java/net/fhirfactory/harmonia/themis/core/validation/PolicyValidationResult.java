/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.validation;

import java.util.List;
import java.util.Objects;
/**
 * Immutable collection of every safe issue found while validating one full repository candidate. An empty
 * list is the sole valid result; retaining all findings lets authoring and activation paths explain why a
 * candidate cannot become current without exposing its policy values.
 */
public record PolicyValidationResult(List<PolicyValidationIssue> issues) {
    /**
     * Captures the validator's issue list as an immutable result snapshot.
     *
     * @param issues safe structural findings for the candidate
     * @throws NullPointerException if issues is {@code null}
     */
    public PolicyValidationResult {
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
    }

    /**
     * Reports whether whole-repository validation found no structural or unsupported-policy issues.
     *
     * @return {@code true} only when the issue list is empty
     */
    public boolean valid() {
        return issues.isEmpty();
    }
}