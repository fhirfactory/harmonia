/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.identity;

/** Verifies external OIDC/OAuth evidence without exposing provider SDK types. */
@FunctionalInterface
public interface IdentityEvidenceVerifier {
    /**
     * Verifies evidence against configured issuer, audience and signature trust.
     * Implementations must not log or persist the evidence value.
     *
     * @param identityEvidence opaque external identity evidence
     * @return provider-independent verified identity facts
     * @throws IdentityVerificationException if evidence is invalid or authority unavailable
     */
    VerifiedIdentity verify(String identityEvidence) throws IdentityVerificationException;
}