/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation.valuesets;

/**
 * Stable non-sensitive explanation codes for authorisation outcomes and authority failures. These
 * values support safe diagnostics without copying request facts, patient information or clinical data
 * into a decision record; they do not alter the permit semantics of {@link DecisionOutcome}.
 */
public enum ReasonCode {
    PERMITTED,
    VERIFIED_REQUEST_FACTS,
    NO_COMPLETE_GRANT,
    INVALID_REQUEST,
    UNTRUSTED_REQUEST_FACTS,
    IU_REVISION_UNAVAILABLE,
    IU_REQUIREMENT_MISMATCH,
    INVALID_PASSPORT,
    EXPIRED_PASSPORT,
    REVOKED_PASSPORT,
    STALE_REPOSITORY,
    REPOSITORY_UNAVAILABLE,
    UNSUPPORTED_BLOCKING_STRATEGY,
    UNSUPPORTED_BOUNDARY,
    UNREGISTERED_CONTEXT,
    NO_ROLE_RETRIEVAL_SCOPE,
    AUTHORITY_UNAVAILABLE
}