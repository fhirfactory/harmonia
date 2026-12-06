/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap.datatypes;

import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;

/** Bootstrap result requiring both a PERMIT decision and durable source journalling. */
public record BootstrapAuthorizationResult(
        GroupedAuthorisationDecision decision,
        boolean occurrenceDurablyRecorded,
        String failureCode,
        String authorizedIdentityId) {
    public BootstrapAuthorizationResult {
        if (failureCode != null && !failureCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("failureCode has an invalid format");
        }
    }

    /** Returns true only when the policy permits and the protected journal confirmed persistence. */
    public boolean permits() {
        return decision != null && decision.permits() && occurrenceDurablyRecorded
                && failureCode == null && authorizedIdentityId != null;
    }
}