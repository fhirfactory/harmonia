/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts;

import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/** Resolves protected metadata for the exact IU revision through a trusted enforcement boundary. */
@FunctionalInterface
public interface TrustedInformationUnitFacts {
    /** Returns verified, unavailable or invalid metadata for the exact requested reference. */
    InformationUnitFacts resolve(InformationUnitReference reference);
}