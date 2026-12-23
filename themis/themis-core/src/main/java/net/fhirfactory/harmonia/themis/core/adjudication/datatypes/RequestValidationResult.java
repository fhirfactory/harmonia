/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
/**
 * Privacy-preserving result of trusted-fact validation. It records only whether facts were established and a
 * safe reason code, avoiding retention or accidental logging of request values while keeping unavailable,
 * mismatched and malformed authority distinguishable.
 */
public record RequestValidationResult(boolean valid, ReasonCode reason, String invocationContext) {
    /** Until independent invocation evidence is checked, no context-sensitive item can match. */
    public RequestValidationResult(boolean valid, ReasonCode reason) {
        this(valid, reason, null);
    }

    /**
     * Enforces the unique sentinel for successful validation and forbids using it for a failure result.
     *
     * @param valid whether all facts were authoritatively verified
     * @param reason verified sentinel or non-sensitive failure reason
     * @throws NullPointerException if reason is {@code null}
     * @throws IllegalArgumentException if validity and the verified-facts sentinel disagree
     */
    public RequestValidationResult {
        Objects.requireNonNull(reason, "reason");
        if (valid && reason != ReasonCode.VERIFIED_REQUEST_FACTS) {
            throw new IllegalArgumentException("valid request facts require the verified-facts sentinel");
        }
        if (!valid && reason == ReasonCode.VERIFIED_REQUEST_FACTS) {
            throw new IllegalArgumentException("invalid request facts cannot use the verified-facts sentinel");
        }
    }

    /**
     * Creates the canonical successful result without retaining any validated request values.
     *
     * @return successful validation sentinel
     */
    public static RequestValidationResult validFacts() {
        return new RequestValidationResult(true, ReasonCode.VERIFIED_REQUEST_FACTS);
    }

    /**
     * Creates a non-permit validation result with a reason that does not expose request data.
     *
     * @param reason reason explaining why required facts were not established
     * @return invalid validation result
     * @throws NullPointerException if reason is {@code null}
     * @throws IllegalArgumentException if reason is the successful verified-facts sentinel
     */
    public static RequestValidationResult invalidFacts(ReasonCode reason) {
        return new RequestValidationResult(false, reason);
    }
}