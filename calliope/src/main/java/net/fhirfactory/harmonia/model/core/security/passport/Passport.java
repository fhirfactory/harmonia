/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.passport;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Reference-based identity authority identifying exactly one selected Role.
 * It carries no flattened grants or separately assigned ordinary profile.
 */
public record Passport(
        UUID passportId,
        String identityId,
        String selectedRoleId,
        Instant issuedAt,
        Instant expiresAt,
        long authorityEpoch) {
    /** Validates structural lifecycle facts; current eligibility and revocation are runtime concerns. */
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

    @Override
    public String toString() {
        return "Passport{redacted}";
    }
}