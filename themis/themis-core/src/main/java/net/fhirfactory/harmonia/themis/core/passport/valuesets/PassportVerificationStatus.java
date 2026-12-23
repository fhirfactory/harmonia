/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.passport.valuesets;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/**
 * Distinct Passport trust, integrity, temporal-validity and currency outcomes. Only {@link #VALID} exposes claims;
 * every other status—including unknown key, revocation, stale authority and unavailable dependencies—must fail
 * closed and retain its specific diagnostic classification.
 */
public enum PassportVerificationStatus {
    VALID,
    MALFORMED,
    UNKNOWN_KEY,
    INVALID_SIGNATURE,
    NOT_YET_VALID,
    EXPIRED,
    REVOKED,
    STALE,
    AUTHORITY_UNAVAILABLE
}