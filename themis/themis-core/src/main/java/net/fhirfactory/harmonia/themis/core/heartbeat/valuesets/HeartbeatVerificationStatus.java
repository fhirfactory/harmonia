/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat.valuesets;

/**
 * Distinct heartbeat trust, integrity and freshness outcomes. Only {@link #VALID} exposes currency state;
 * malformed input, unknown keys, invalid signatures, stale/future issue times and unavailable authority each
 * remain explicit so Satellite can fail closed for the correct reason.
 */
public enum HeartbeatVerificationStatus {
    VALID,
    MALFORMED,
    UNKNOWN_KEY,
    INVALID_SIGNATURE,
    STALE,
    FUTURE,
    AUTHORITY_UNAVAILABLE
}