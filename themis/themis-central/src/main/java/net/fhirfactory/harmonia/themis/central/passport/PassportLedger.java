/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.passport;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.passport.PassportCurrency;

import net.fhirfactory.harmonia.themis.central.distribution.datatypes.AuthorityCurrencySnapshot;
/** Durable Central Passport issuance, atomic replacement and revocation boundary. */
public interface PassportLedger extends PassportCurrency {
    /** Creates/validates Passport lifecycle tables. */
    void initialize();

    /** Returns the current authority epoch, failing closed when unavailable. */
    long currentAuthorityEpoch();

    /** Returns one consistent full revocation view and its monotonic sequence. */
    AuthorityCurrencySnapshot currentCurrencySnapshot();

    /** Persists one signed-before-issue Passport without changing current epoch. */
    void register(Passport passport);

    /** Atomically records a replacement Passport and revokes its predecessor. */
    void replace(Passport current, Passport replacement);

    /** Revokes a Passport owned by the authenticated identity. */
    void revoke(Passport passport, String reasonCode);
}