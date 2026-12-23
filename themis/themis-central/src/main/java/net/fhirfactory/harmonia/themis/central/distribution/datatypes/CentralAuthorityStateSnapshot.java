/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution.datatypes;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/**
 * Pairing of the current committed repository head and Passport currency read under one consistent database
 * snapshot. The value exists so heartbeat generation never combines authority facts from different commit points.
 */
public record CentralAuthorityStateSnapshot(
        StoredPolicyRevision repository,
        AuthorityCurrencySnapshot currency) {
    /**
     * Requires both components of the consistent Central authority view.
     *
     * @param repository committed repository head and canonical content metadata
     * @param currency Passport epoch and revocation state read in the same transaction snapshot
     * @throws NullPointerException if either component is unavailable
     */
    public CentralAuthorityStateSnapshot {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(currency, "currency");
    }
}