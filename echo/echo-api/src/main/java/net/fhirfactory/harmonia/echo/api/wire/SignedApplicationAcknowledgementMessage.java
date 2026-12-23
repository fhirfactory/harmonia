/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/** ACK envelope binding the accepted event, delivery domain, Central receiver, acceptance time and signed digest. */
public record SignedApplicationAcknowledgementMessage(UUID signerNodeId,
        ApplicationAcknowledgement acknowledgement, byte[] contentDigest, byte[] signature)
        implements LogWireMessage {
    /** Requires an accepted ACK from its signing Central and defensively copies cryptographic bytes. */
    public SignedApplicationAcknowledgementMessage {
        Objects.requireNonNull(signerNodeId, "signerNodeId");
        Objects.requireNonNull(acknowledgement, "acknowledgement");
        if (signerNodeId.version() != 4 || !signerNodeId.equals(acknowledgement.receiverNodeId())
                || acknowledgement.outcome() != DeliveryOutcome.ACCEPTED || contentDigest == null
                || contentDigest.length != LogMessageProvenance.DIGEST_BYTES || signature == null
                || signature.length != 64) {
            throw new IllegalArgumentException("signed acknowledgement provenance fields are invalid");
        }
        contentDigest = contentDigest.clone();
        signature = signature.clone();
    }

    @Override
    public byte[] contentDigest() {
        return contentDigest.clone();
    }

    @Override
    public byte[] signature() {
        return signature.clone();
    }
}