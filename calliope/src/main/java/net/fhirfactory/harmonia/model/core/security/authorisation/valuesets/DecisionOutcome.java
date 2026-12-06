/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.authorisation.valuesets;

/** Distinguishable decision classes; only PERMIT allows a governed operation. */
public enum DecisionOutcome {
    PERMIT,
    DENY,
    INDETERMINATE,
    INVALID_REQUEST,
    UNSUPPORTED_POLICY,
    NOT_REGISTERED
}