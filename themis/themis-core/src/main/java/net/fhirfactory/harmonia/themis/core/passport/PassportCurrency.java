/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.passport;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
/**
 * Satellite-local check against the latest verified Central revocation and authority currency state. The check
 * must not perform a network round trip for every decision; if state is stale, missing or known to revoke this
 * Passport, the corresponding non-current status prevents local authorisation.
 */
@FunctionalInterface
public interface PassportCurrency {
    /**
     * Determines whether the verified local authority view still recognizes this Passport as current.
     *
     * @param passport signed claims already checked for structural and cryptographic validity
     * @return current, revoked, stale or unavailable status; only current permits continued evaluation
     */
    PassportCurrencyStatus check(Passport passport);
}