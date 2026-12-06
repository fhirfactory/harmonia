/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation.valuesets;

/** Safe, stable reasons for decisions without embedding request or clinical data. */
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
    AUTHORITY_UNAVAILABLE
}