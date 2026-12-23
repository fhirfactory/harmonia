/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.util.Objects;

/** Safe outcome of an independent LogEvent boundary check; it carries no rejected content or diagnostic text. */
public record PrivacyValidation(boolean safe, Code code) {
    /** Identifies only a bounded validation outcome and prevents ambiguous safe/unsafe combinations. */
    public PrivacyValidation {
        Objects.requireNonNull(code, "code");
        if (safe != (code == Code.SAFE)) {
            throw new IllegalArgumentException("privacy result code does not match its safety outcome");
        }
    }

    /** Creates the positive result after the boundary has independently checked the typed event. */
    public static PrivacyValidation safeResult() {
        return new PrivacyValidation(true, Code.SAFE);
    }

    /** Creates a rejection without preserving or echoing the unsafe candidate. */
    public static PrivacyValidation rejected() {
        return new PrivacyValidation(false, Code.UNSAFE_OR_UNCHECKED);
    }

    /** Bounded status values suitable for safe diagnostic reporting. */
    public enum Code {
        SAFE,
        UNSAFE_OR_UNCHECKED
    }
}