/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.util.Optional;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.CentralAuthorityStateSnapshot;
/**
 * Reads repository head and Passport currency from one consistent database transaction snapshot. Combining them
 * prevents a Satellite heartbeat from advertising a repository revision paired with unrelated or partially
 * updated revocation state; absence means Central cannot currently establish a complete authority view.
 */
@FunctionalInterface
public interface CentralAuthoritySnapshotReader {
    /**
     * Obtains one consistent current view for heartbeat construction.
     *
     * @return repository and Passport currency state together, or empty when no complete view is available
     */
    Optional<CentralAuthorityStateSnapshot> current();
}