/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.heartbeat.valuesets;

/** Distinguishable signed-heartbeat trust and freshness outcomes. */
public enum HeartbeatVerificationStatus {
    VALID,
    MALFORMED,
    UNKNOWN_KEY,
    INVALID_SIGNATURE,
    STALE,
    FUTURE,
    AUTHORITY_UNAVAILABLE
}