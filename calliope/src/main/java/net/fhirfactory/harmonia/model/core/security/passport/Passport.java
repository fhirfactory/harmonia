/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.passport;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Immutable identity-to-Role authority issued and maintained by Themis Central. It refers to exactly
 * one selected Role rather than embedding grants or assigning an ordinary profile independently, so
 * the current policy composition is resolved from the repository at the stated authority epoch.
 * Structural validity here does not establish current eligibility, signature trust, expiry at use
 * time, or revocation; those checks belong to Passport verification and currency services.
 */
public record Passport(
        UUID passportId,
        String identityId,
        String selectedRoleId,
        Instant issuedAt,
        Instant expiresAt,
        long authorityEpoch) {
    /**
     * Validates the immutable Passport claims that can be checked without consulting Central authority.
     * Runtime verification must still establish signature trust, current eligibility, expiry, and
     * revocation before this value is used to permit an operation.
     *
     * @param passportId unique identifier for this Passport lifecycle instance
     * @param identityId stable identity subject identifier
     * @param selectedRoleId the one Role assigned to this identity
     * @param issuedAt issuance instant
     * @param expiresAt exclusive expiry instant, later than issuance
     * @param authorityEpoch non-negative epoch used to detect changed authority
     * @throws NullPointerException if a required claim is absent
     * @throws IllegalArgumentException if identity or Role is blank, expiry is not later than issuance,
     *         or the authority epoch is negative
     */
    public Passport {
        Objects.requireNonNull(passportId, "passportId");
        requireText(identityId, "identityId");
        requireText(selectedRoleId, "selectedRoleId");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(expiresAt, "expiresAt");
        if (!expiresAt.isAfter(issuedAt)) {
            throw new IllegalArgumentException("expiresAt must be after issuedAt");
        }
        if (authorityEpoch < 0) {
            throw new IllegalArgumentException("authorityEpoch must not be negative");
        }
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    /**
     * Redacts identity and authority claims from routine object rendering to avoid accidental disclosure.
     *
     * @return a constant redacted representation that contains no Passport claims
     */
    @Override
    public String toString() {
        return "Passport{redacted}";
    }
}