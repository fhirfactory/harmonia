/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.util.Objects;

/** Safe retrieval failure with bounded cause codes and no database or source payload diagnostics. */
public final class AuditStoreException extends RuntimeException {
    /** Bounded reason used for policy handling without retaining an unsafe database exception message. */
    private final Code code;

    /**
     * Creates a safe store exception without retaining implementation diagnostics that may disclose data.
     *
     * @param code bounded failure category
     */
    public AuditStoreException(Code code) {
        super(Objects.requireNonNull(code, "code").safeMessage());
        this.code = code;
    }

    /** @return bounded failure code */
    public Code getCode() {
        return code;
    }

    /** Bounded retrieval failure categories safe for callers and diagnostics. */
    public enum Code {
        /** No authoritative database connection or operation was available. */
        STORAGE_UNAVAILABLE("Authoritative audit storage is unavailable"),
        /** A persisted Context, Value, reference or native mapping failed integrity checks. */
        CORRUPT_RECORD("The authoritative audit record failed integrity checks");

        /** Preselected diagnostic text; callers cannot attach database or patient content. */
        private final String safeMessage;

        /** Associates a bounded category with its safe external message. */
        Code(String safeMessage) {
            this.safeMessage = safeMessage;
        }

        /** Returns the category's deliberately non-diagnostic exception message. */
        private String safeMessage() {
            return safeMessage;
        }
    }
}