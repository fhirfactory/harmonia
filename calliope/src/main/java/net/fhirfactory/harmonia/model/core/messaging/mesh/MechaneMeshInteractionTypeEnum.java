/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.messaging.mesh;

/** Version one wire names. Only replies may carry correlation. */
public enum MechaneMeshInteractionTypeEnum {
    /** Invoke one target. */
    RMI_REQUEST,
    /** Complete one invocation. */
    RMI_RESPONSE,
    /** Deliver to every subscriber. */
    MESSAGE,
    /** Report aggregate completion. */
    MESSAGE_RESPONSE,
    /** Deliver without a reply. */
    NOTIFICATION,
    /** Probe endpoint wellbeing. */
    HEARTBEAT_CHALLENGE,
    /** Echo a live probe. */
    HEARTBEAT_RESPONSE,
    /** Renew a membership association. */
    ENDPOINT_ANNOUNCEMENT;

    /** {@return true when a request identifier is mandatory} */
    public boolean response() {
        return this == RMI_RESPONSE || this == MESSAGE_RESPONSE || this == HEARTBEAT_RESPONSE;
    }
}
