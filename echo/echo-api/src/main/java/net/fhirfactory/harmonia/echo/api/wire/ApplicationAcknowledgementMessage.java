/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;

/** Typed wire envelope for an event-specific application acceptance ACK. */
public record ApplicationAcknowledgementMessage(ApplicationAcknowledgement acknowledgement)
        implements LogWireMessage {
    /** Rejects an absent acknowledgement before encoding. */
    public ApplicationAcknowledgementMessage {
        Objects.requireNonNull(acknowledgement, "acknowledgement");
    }
}