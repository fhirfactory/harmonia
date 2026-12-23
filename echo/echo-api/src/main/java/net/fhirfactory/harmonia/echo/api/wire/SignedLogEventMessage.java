/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;

/** Event envelope whose Ed25519 signature binds the provisioned node, delivery domain, event identity and digest. */
public record SignedLogEventMessage(UUID signerNodeId, DeliveryDomain domain, LogEvent event,
                                    byte[] contentDigest, byte[] signature) implements LogWireMessage {
    /** Validates signer/content correspondence and takes defensive copies of cryptographic byte arrays. */
    public SignedLogEventMessage {
        Objects.requireNonNull(signerNodeId, "signerNodeId");
        Objects.requireNonNull(domain, "domain");
        Objects.requireNonNull(event, "event");
        if (signerNodeId.version() != 4 || !signerNodeId.equals(event.originatingNodeId())
                || event.severity().deliveryDomain() != domain || contentDigest == null
                || contentDigest.length != LogMessageProvenance.DIGEST_BYTES || signature == null
                || signature.length != 64) {
            throw new IllegalArgumentException("signed event provenance fields are invalid");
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