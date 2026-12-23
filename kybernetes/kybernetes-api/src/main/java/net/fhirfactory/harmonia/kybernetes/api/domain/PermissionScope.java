/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Maximum processing class a host may admit under a current control grant. */
public enum PermissionScope {
    /** No processing class is admitted. */
    WITHHELD,
    /** Existing ingress admission may proceed, but downstream normal processing is not granted. */
    INGRESS_ONLY,
    /** Only operations explicitly classified as essential may proceed during a restriction. */
    ESSENTIAL,
    /** Normal processing is eligible, subject to local readiness and operation-level Themis authorisation. */
    NORMAL
}