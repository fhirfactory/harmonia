/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite.authority.valuesets;

/** Satellite operational availability; BLOCKED is the default-deny state. */
public enum AuthorityState {
    UNREGISTERED,
    BLOCKED,
    OPERATIONAL
}