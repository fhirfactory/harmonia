/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.validation;

import java.util.Objects;

/** Safe structural policy error identified without logging policy payloads. */
public record PolicyValidationIssue(Code code, String path) {
    /** Stable validation categories for callers and reports. */
    public enum Code {
        EMPTY_REPOSITORY,
        KEY_ID_MISMATCH,
        MISSING_REFERENCE,
        ROLE_CONTAINMENT,
        PROFILE_CYCLE,
        EMPTY_ITEM,
        UNSUPPORTED_STRATEGY,
        UNSUPPORTED_BOUNDARY
    }

    /** Requires a stable category and safe structural path. */
    public PolicyValidationIssue {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(path, "path");
    }
}