/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.wire.ApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Verifies Satellite event provenance and signs accepted Central ACKs using existing Themis cryptographic services. */
final class CentralLogMessageProvenance {
    private final UUID centralNodeId;
    private final PrivateKey signingKey;
    private final SatelliteSourceAttestationVerifier satelliteSourceVerifier;
    private final LogWireCodec codec;
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();

    /** Binds one provisioned Central signing key to its immutable deployment trust snapshot. */
    CentralLogMessageProvenance(UUID centralNodeId, PrivateKey signingKey, TrustAnchors satelliteTrustAnchors,
                                LogWireCodec codec) {
        this.centralNodeId = Objects.requireNonNull(centralNodeId, "centralNodeId");
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        this.satelliteSourceVerifier = new SatelliteSourceAttestationVerifier(
                Objects.requireNonNull(satelliteTrustAnchors, "satelliteTrustAnchors"), codec);
        this.codec = Objects.requireNonNull(codec, "codec");
        if (centralNodeId.version() != 4 || !isEd25519(signingKey.getAlgorithm())) {
            throw new IllegalArgumentException("Central signing identity must be a provisioned Ed25519 UUIDv4 key");
        }
    }

    /** Rejects unsigned, altered, cross-domain or untrusted events before invoking Central admission. */
    UUID verifiedSatelliteNode(SignedLogEventMessage signed, DeliveryDomain receivedOn) {
        return verifiedSourceAttestation(signed, receivedOn).map(LogEventSourceAttestation::signerNodeId)
                .orElse(null);
    }

    /** Returns the authenticated Satellite signature for exact forwarding into the admitted persistence record. */
    Optional<LogEventSourceAttestation> verifiedSourceAttestation(SignedLogEventMessage signed,
                                                                  DeliveryDomain receivedOn) {
        return satelliteSourceVerifier.verify(signed, receivedOn);
    }

    /** Signs an ACK whose accepted event and receipt fields are supplied by the actual Central admission. */
    SignedApplicationAcknowledgementMessage signAcknowledgement(ApplicationAcknowledgement acknowledgement) {
        byte[] digest = LogMessageProvenance.digest(codec.encode(new ApplicationAcknowledgementMessage(acknowledgement)));
        byte[] input = LogMessageProvenance.acknowledgementSigningInput(acknowledgement, centralNodeId, digest);
        try {
            byte[] signature = signatures.sign(signingKey, LogMessageProvenance.ACK_SIGNATURE_PURPOSE,
                    centralNodeId.toString(), input);
            return new SignedApplicationAcknowledgementMessage(centralNodeId, acknowledgement, digest, signature);
        } catch (GeneralSecurityException | RuntimeException unavailable) {
            throw new IllegalStateException("Central acknowledgement provenance signing failed safely");
        }
    }

    private static boolean isEd25519(String algorithm) {
        return "ED25519".equalsIgnoreCase(algorithm) || "EDDSA".equalsIgnoreCase(algorithm);
    }
}