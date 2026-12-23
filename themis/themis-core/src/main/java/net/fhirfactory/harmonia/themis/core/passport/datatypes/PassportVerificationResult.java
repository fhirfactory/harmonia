/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.passport.datatypes;

import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
/**
 * Passport verification result that withholds identity claims unless cryptographic, temporal and current-authority
 * checks all succeed. This invariant makes invalid or uncertain results safe to pass across local application
 * boundaries without callers accidentally consuming unverified claims.
 */
public record PassportVerificationResult(PassportVerificationStatus status, Passport passport) {
    /**
     * Enforces that the Passport is present exactly when the status is valid.
     *
     * @param status explicit verification outcome
     * @param passport verified claims, present only for {@link PassportVerificationStatus#VALID}
     * @throws NullPointerException if status is {@code null}
     * @throws IllegalArgumentException if status and claim presence disagree
     */
    public PassportVerificationResult {
        Objects.requireNonNull(status, "status");
        if ((status == PassportVerificationStatus.VALID) != (passport != null)) {
            throw new IllegalArgumentException("only a valid result may expose Passport claims");
        }
    }

    /**
     * Indicates whether all Passport verification gates succeeded.
     *
     * @return {@code true} only for the valid status
     */
    public boolean valid() {
        return status == PassportVerificationStatus.VALID;
    }

    /**
     * Returns claims only for a fully valid Passport result.
     *
     * @return verified Passport when valid, otherwise empty
     */
    public Optional<Passport> verifiedPassport() {
        return Optional.ofNullable(passport);
    }
}