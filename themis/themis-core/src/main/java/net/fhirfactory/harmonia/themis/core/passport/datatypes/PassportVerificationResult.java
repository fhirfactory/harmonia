/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport.datatypes;

import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;

import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
/** Passport verification result; claims are exposed only after all checks pass. */
public record PassportVerificationResult(PassportVerificationStatus status, Passport passport) {
    public PassportVerificationResult {
        Objects.requireNonNull(status, "status");
        if ((status == PassportVerificationStatus.VALID) != (passport != null)) {
            throw new IllegalArgumentException("only a valid result may expose Passport claims");
        }
    }

    public boolean valid() {
        return status == PassportVerificationStatus.VALID;
    }

    public Optional<Passport> verifiedPassport() {
        return Optional.ofNullable(passport);
    }
}