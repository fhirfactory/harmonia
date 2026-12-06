/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.adjudication.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;

/** Fail-closed validation outcome without retaining potentially sensitive request details. */
public record RequestValidationResult(boolean valid, ReasonCode reason) {
    public RequestValidationResult {
        Objects.requireNonNull(reason, "reason");
        if (valid && reason != ReasonCode.VERIFIED_REQUEST_FACTS) {
            throw new IllegalArgumentException("valid request facts require the verified-facts sentinel");
        }
        if (!valid && reason == ReasonCode.VERIFIED_REQUEST_FACTS) {
            throw new IllegalArgumentException("invalid request facts cannot use the verified-facts sentinel");
        }
    }

    public static RequestValidationResult validFacts() {
        return new RequestValidationResult(true, ReasonCode.VERIFIED_REQUEST_FACTS);
    }

    public static RequestValidationResult invalidFacts(ReasonCode reason) {
        return new RequestValidationResult(false, reason);
    }
}