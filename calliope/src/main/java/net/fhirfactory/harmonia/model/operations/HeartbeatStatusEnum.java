/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

/** Result of the latest completed generic heartbeat assessment. */
public enum HeartbeatStatusEnum {
    /** No assessment has yet established heartbeat validity. */
    UNKNOWN,
    /** The most recently assessed response was verified as valid. */
    VALID,
    /** The most recently assessed response was invalid. */
    INVALID,
    /** The most recently assessed response expired without timely completion. */
    EXPIRED
}