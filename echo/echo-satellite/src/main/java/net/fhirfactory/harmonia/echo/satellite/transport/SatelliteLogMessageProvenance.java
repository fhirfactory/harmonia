/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.transport;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.wire.ApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.SignedApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Uses Themis Ed25519 signing and deployment trust anchors at the Satellite transport boundary. */
final class SatelliteLogMessageProvenance {
    private final UUID localNodeId;
    private final PrivateKey signingKey;
    private final TrustAnchors centralTrustAnchors;
    private final LogWireCodec codec;
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();

    /** Binds one provisioned Satellite key to its stable node identity and trusted Central keys. */
    SatelliteLogMessageProvenance(UUID localNodeId, PrivateKey signingKey, TrustAnchors centralTrustAnchors,
                                  LogWireCodec codec) {
        this.localNodeId = Objects.requireNonNull(localNodeId, "localNodeId");
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        this.centralTrustAnchors = Objects.requireNonNull(centralTrustAnchors, "centralTrustAnchors");
        this.codec = Objects.requireNonNull(codec, "codec");
        if (localNodeId.version() != 4 || !isEd25519(signingKey.getAlgorithm())) {
            throw new IllegalArgumentException("Satellite signing identity must be a provisioned Ed25519 UUIDv4 key");
        }
    }

    /** Signs one complete typed event under the key ID derived from its provisioned node identity. */
    SignedLogEventMessage signEvent(DeliveryDomain domain, LogEvent event) {
        byte[] digest = LogMessageProvenance.digest(codec.encode(new LogEventMessage(event)));
        byte[] input = LogMessageProvenance.eventSigningInput(domain, localNodeId, event.eventId(), digest);
        try {
            byte[] signature = signatures.sign(signingKey, LogMessageProvenance.EVENT_SIGNATURE_PURPOSE,
                    localNodeId.toString(), input);
            return new SignedLogEventMessage(localNodeId, domain, event, digest, signature);
        } catch (GeneralSecurityException | RuntimeException unavailable) {
            throw new IllegalStateException("Echo event provenance signing failed safely");
        }
    }

    /** Verifies an ACK from a configured Central key and returns only its signed, correlated typed contents. */
    VerifiedAcknowledgement verifyAcknowledgement(SignedApplicationAcknowledgementMessage signed,
                                                  DeliveryDomain receivedOn) {
        if (signed == null || receivedOn == null || signed.acknowledgement().domain() != receivedOn) {
            return null;
        }
        UUID signerNodeId = signed.signerNodeId();
        PublicKey publicKey = centralTrustAnchors.verificationKeys().get(signerNodeId.toString());
        if (publicKey == null) {
            return null;
        }
        ApplicationAcknowledgement acknowledgement = signed.acknowledgement();
        byte[] expectedDigest = LogMessageProvenance.digest(codec.encode(
                new ApplicationAcknowledgementMessage(acknowledgement)));
        if (!LogMessageProvenance.matchesDigest(signed.contentDigest(), expectedDigest)) {
            return null;
        }
        byte[] input = LogMessageProvenance.acknowledgementSigningInput(acknowledgement, signerNodeId,
                expectedDigest);
        try {
            if (!signatures.verify(publicKey, LogMessageProvenance.ACK_SIGNATURE_PURPOSE,
                    signerNodeId.toString(), input, signed.signature())) {
                return null;
            }
            return new VerifiedAcknowledgement(acknowledgement, signerNodeId);
        } catch (GeneralSecurityException | RuntimeException invalid) {
            return null;
        }
    }

    private static boolean isEd25519(String algorithm) {
        return "ED25519".equalsIgnoreCase(algorithm) || "EDDSA".equalsIgnoreCase(algorithm);
    }

    record VerifiedAcknowledgement(ApplicationAcknowledgement acknowledgement, UUID signerNodeId) {
    }
}