/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap.datatypes;

import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
/**
 * Outcome of a restricted Bootstrap policy evaluation combined with protected occurrence-journal confirmation.
 * The grouped policy decision alone is insufficient to permit the operation: authorization also requires durable
 * local evidence and a verified actor identity, while failures retain only a bounded safe code.
 */
public record BootstrapAuthorizationResult(
        GroupedAuthorisationDecision decision,
        boolean occurrenceDurablyRecorded,
        String failureCode,
        String authorizedIdentityId) {
    /**
     * Captures the policy decision, journal confirmation and verified actor without conflating them.
     *
     * @param decision grouped Bootstrap policy decision, absent for failures before adjudication
     * @param occurrenceDurablyRecorded whether protected local journalling was confirmed
     * @param failureCode optional bounded safe failure identifier
     * @param authorizedIdentityId verified actor identifier when identity was established
     * @throws IllegalArgumentException if failureCode is not a bounded uppercase identifier
     */
    public BootstrapAuthorizationResult {
        if (failureCode != null && !failureCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("failureCode has an invalid format");
        }
    }

    /**
     * Reports whether policy, identity and protected local occurrence evidence jointly establish Bootstrap permit.
     *
     * @return {@code true} only when decision permits, evidence is durable and no failure code is present
     */
    public boolean permits() {
        return decision != null && decision.permits() && occurrenceDurablyRecorded
                && failureCode == null && authorizedIdentityId != null;
    }
}