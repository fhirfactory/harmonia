/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.delivery;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/**
 * Event-specific Log-Central application acceptance. This acknowledgement never asserts JDBC commit or permanence.
 *
 * @param eventId exact event accepted by Central
 * @param domain delivery domain on which the request was received
 * @param receiverNodeId opaque identity of the accepting Central participant
 * @param acceptedAt time Central assumed responsibility
 * @param outcome always {@link DeliveryOutcome#ACCEPTED}; persistence has a separate result contract
 */
public record ApplicationAcknowledgement(UUID eventId, DeliveryDomain domain, UUID receiverNodeId,
                                         Instant acceptedAt, DeliveryOutcome outcome) {
    /** Enforces the receipt-only meaning and complete correlation fields of a valid application ACK. */
    public ApplicationAcknowledgement {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(domain, "domain");
        Objects.requireNonNull(receiverNodeId, "receiverNodeId");
        Objects.requireNonNull(acceptedAt, "acceptedAt");
        Objects.requireNonNull(outcome, "outcome");
        if (eventId.version() != 4 || receiverNodeId.version() != 4 || eventId.equals(receiverNodeId)) {
            throw new IllegalArgumentException("acknowledgement identities must be distinct random UUIDv4 values");
        }
        if (outcome != DeliveryOutcome.ACCEPTED) {
            throw new IllegalArgumentException("application acknowledgement must represent acceptance only");
        }
    }
}