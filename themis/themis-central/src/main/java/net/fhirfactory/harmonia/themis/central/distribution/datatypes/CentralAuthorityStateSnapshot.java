/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution.datatypes;

import java.util.Objects;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/** Repository head and Passport currency read from one database snapshot. */
public record CentralAuthorityStateSnapshot(
        StoredPolicyRevision repository,
        AuthorityCurrencySnapshot currency) {
    public CentralAuthorityStateSnapshot {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(currency, "currency");
    }
}