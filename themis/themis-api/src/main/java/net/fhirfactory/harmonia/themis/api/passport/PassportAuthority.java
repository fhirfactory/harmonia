/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.passport;

import java.time.Duration;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
/** Central-owned issue, renewal, validity and revocation boundary for Passports. */
public interface PassportAuthority {
    /** Issues a Passport only for a verified identity and one eligible selected Role. */
    SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime);

    /** Renews only current identity and Role authority, terminating the replaced Passport. */
    SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime);

    /** Revokes the Passport and advances authoritative currency state. */
    void revoke(SignedPassport passport, String identityEvidence, String reasonCode);
}