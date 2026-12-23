/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.passport;

import java.time.Duration;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Central-owned lifecycle contract for issuing, renewing and revoking a single-Role Passport. Implementations
 * authenticate evidence, verify Role eligibility, persist authoritative lifecycle state and sign returned
 * Passports; the interface exposes no provider SDK or persistence mechanism to application callers.
 */
public interface PassportAuthority {
    /**
     * Authenticates the supplied evidence and issues a time-bounded Passport only when the identity is eligible
     * for the requested selected Role.
     *
     * @param identityEvidence opaque OIDC/OAuth evidence to verify at Central
     * @param selectedRoleId stable identifier of the one requested Role
     * @param lifetime requested positive validity duration, subject to deployment policy
     * @return signed Passport backed by committed authoritative lifecycle state
     */
    SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime);

    /**
     * Reauthenticates the holder and renews only if the existing Passport and selected Role remain eligible;
     * successful renewal terminates the replaced Passport in authoritative state.
     *
     * @param current signed Passport being renewed
     * @param identityEvidence fresh identity evidence for the same verified identity
     * @param lifetime requested positive validity duration, subject to deployment policy
     * @return newly signed Passport after the replacement lifecycle state is committed
     */
    SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime);

    /**
     * Reauthenticates the current holder and atomically replaces exactly the supplied predecessor with a different
     * eligible Role selection. No other independently issued Passport is implicitly included in this transition.
     *
     * @param current signed Passport whose selected Role is being changed
     * @param identityEvidence fresh identity evidence for the same verified identity
     * @param selectedRoleId stable identifier of the newly selected, eligible Role
     * @param lifetime requested positive validity duration, subject to deployment policy
     * @return signed replacement after the predecessor is durably terminated
     */
    SignedPassport changeSelectedRole(SignedPassport current, String identityEvidence,
                                      String selectedRoleId, Duration lifetime);

    /**
     * Records revocation and advances the authoritative currency state so local verifiers can reject stale use.
     *
     * @param passport signed Passport to revoke
     * @param identityEvidence evidence used to authenticate the revoking actor
     * @param reasonCode governed non-sensitive reason identifier for the revocation
     */
    void revoke(SignedPassport passport, String identityEvidence, String reasonCode);
}