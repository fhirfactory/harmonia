/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport.valuesets;


import net.fhirfactory.harmonia.model.core.security.passport.Passport;

/** Distinguishable Passport trust, temporal and revocation results. */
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