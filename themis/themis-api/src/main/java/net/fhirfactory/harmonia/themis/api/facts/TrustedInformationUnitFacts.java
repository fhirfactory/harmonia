/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts;

import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
/**
 * Trusted enforcement-boundary contract for resolving protected security metadata at the exact requested
 * InformationUnit revision. Implementations must not silently resolve a different revision or infer empty
 * requirements when the authoritative source is unavailable.
 */
@FunctionalInterface
public interface TrustedInformationUnitFacts {
    /**
     * Resolves exact-revision metadata and reports unavailable or invalid authority as a distinct status.
     *
     * @param reference exact InformationUnit identity and revision to resolve
     * @return verified facts bound to that reference, or an explicit failure status
     * @throws NullPointerException if the reference is {@code null}
     */
    InformationUnitFacts resolve(InformationUnitReference reference);
}