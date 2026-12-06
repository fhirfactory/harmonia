/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;

import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
/** Satellite-local view of signed revocation/authority state last received from Central. */
@FunctionalInterface
public interface PassportCurrency {
    /** Returns current, revoked, stale or unavailable without making a network call per decision. */
    PassportCurrencyStatus check(Passport passport);
}