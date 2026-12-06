/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport.valuesets;


import net.fhirfactory.harmonia.model.core.security.passport.Passport;

/** Local view of Central-owned revocation and Passport authority currency. */
public enum PassportCurrencyStatus {
    CURRENT,
    REVOKED,
    STALE,
    UNAVAILABLE
}