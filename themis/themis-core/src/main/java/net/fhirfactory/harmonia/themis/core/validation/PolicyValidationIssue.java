/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.validation;

import java.util.Objects;
/**
 * Safe structural diagnostic for one repository validation failure. The path identifies a governed repository
 * location without embedding policy payload values, allowing authoring tools to point to a problem while keeping
 * rule content out of ordinary diagnostics.
 */
public record PolicyValidationIssue(Code code, String path) {
    /**
     * Stable structural and support categories consumed by validation callers and reports. The codes avoid copying
     * policy data into errors while distinguishing malformed composition from valid but unsupported semantics.
     */
    public enum Code {
        EMPTY_REPOSITORY,
        KEY_ID_MISMATCH,
        MISSING_REFERENCE,
        ROLE_CONTAINMENT,
        PROFILE_CYCLE,
        EMPTY_ITEM,
        UNSUPPORTED_STRATEGY,
        UNSUPPORTED_BOUNDARY,
        INVALID_RETRIEVAL_SCOPE
    }

    /**
     * Requires a known category and a structural path that can identify the invalid repository location.
     *
     * @param code stable validation category
     * @param path non-null location within repository content, without policy payload text
     * @throws NullPointerException if either value is {@code null}
     */
    public PolicyValidationIssue {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(path, "path");
    }
}