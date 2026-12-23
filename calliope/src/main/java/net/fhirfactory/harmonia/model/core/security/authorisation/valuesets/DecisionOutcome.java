/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.authorisation.valuesets;

/**
 * Closed classification of an authorisation evaluation, retaining invalid, unsupported, unregistered,
 * denied and indeterminate results instead of collapsing them into an ambiguous Boolean. Only
 * {@link #PERMIT} authorises a governed operation; all other values are fail-closed outcomes.
 */
public enum DecisionOutcome {
    PERMIT,
    DENY,
    INDETERMINATE,
    INVALID_REQUEST,
    UNSUPPORTED_POLICY,
    NOT_REGISTERED
}