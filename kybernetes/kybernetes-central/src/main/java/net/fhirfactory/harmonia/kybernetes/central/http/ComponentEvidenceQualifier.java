/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import java.util.List;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/** Host-controlled qualification policy; client-supplied quality claims are never accepted as evidence. */
@FunctionalInterface
public interface ComponentEvidenceQualifier {
    /**
     * Qualifies an authenticated component report using trusted deployment evidence sources.
     *
     * @param passport authenticated Themis caller
     * @param identity exact registered process incarnation
     * @param componentId target-facing component identifier
     * @param capabilities bounded claimed capability identifiers
     * @param availability bounded reported state
     * @return source-established qualification, or {@link EvidenceQuality#UNVERIFIED} on uncertainty
     */
    EvidenceQuality qualify(SignedPassport passport, ComponentIdentity identity, String componentId,
                            List<String> capabilities, Availability availability);
}