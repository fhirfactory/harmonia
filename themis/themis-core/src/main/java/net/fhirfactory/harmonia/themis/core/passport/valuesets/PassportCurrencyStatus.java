/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.passport.valuesets;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/**
 * Local currency result derived from verified Central authority state. Only {@link #CURRENT} allows Passport
 * evaluation to continue; revoked, stale and unavailable states all prevent authorisation without collapsing
 * their distinct operational meaning.
 */
public enum PassportCurrencyStatus {
    CURRENT,
    REVOKED,
    STALE,
    UNAVAILABLE
}