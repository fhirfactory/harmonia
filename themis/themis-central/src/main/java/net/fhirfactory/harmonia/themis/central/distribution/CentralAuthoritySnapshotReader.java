/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.util.Optional;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.CentralAuthorityStateSnapshot;
/** Reads the repository head and Passport currency as one repeatable database snapshot. */
@FunctionalInterface
public interface CentralAuthoritySnapshotReader {
    Optional<CentralAuthorityStateSnapshot> current();
}