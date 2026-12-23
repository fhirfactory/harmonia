/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.provenance;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;

/** Existing Satellite event-signature evidence retained with the exact source event accepted by Central. */
public record LogEventSourceAttestation(UUID signerNodeId, DeliveryDomain domain, byte[] signature) {
    /** Validates the bounded source identity and signature shape and keeps the signature immutable. */
    public LogEventSourceAttestation {
        Objects.requireNonNull(signerNodeId, "signerNodeId");
        Objects.requireNonNull(domain, "domain");
        if (signerNodeId.version() != 4 || signature == null || signature.length != 64) {
            throw new IllegalArgumentException("source attestation fields are invalid");
        }
        signature = signature.clone();
    }

    @Override
    public byte[] signature() {
        return signature.clone();
    }
}