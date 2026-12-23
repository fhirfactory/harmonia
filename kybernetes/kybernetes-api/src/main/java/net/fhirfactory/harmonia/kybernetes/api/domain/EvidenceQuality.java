/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Qualification of an observation; only verified evidence can establish operational readiness. */
public enum EvidenceQuality {
    /** The evidence is qualified for the decision within its stated identity, scope, and freshness bounds. */
    VERIFIED,
    /** The evidence is usable only with its stated limitation and cannot satisfy verified-only obligations. */
    QUALIFIED,
    /** The evidence has not been validated sufficiently for a readiness or permission decision. */
    UNVERIFIED
}