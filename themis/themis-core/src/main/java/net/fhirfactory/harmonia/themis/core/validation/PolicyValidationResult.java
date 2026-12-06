/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.validation;

import java.util.List;
import java.util.Objects;

/** Immutable full-repository validation result. */
public record PolicyValidationResult(List<PolicyValidationIssue> issues) {
    /** Copies safe validation issues. */
    public PolicyValidationResult {
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
    }

    /** {@return whether the candidate has no errors.} */
    public boolean valid() {
        return issues.isEmpty();
    }
}