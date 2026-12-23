/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.transport;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.wire.ApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.SignedApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.junit.jupiter.api.Test;

/** Proves Satellite ACK verification rejects replay across event, delivery domain, receiver and acceptance time. */
class SatelliteLogMessageProvenanceTest {
    private static final UUID SATELLITE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");
    private final LogWireCodec codec = new LogWireCodec();
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();

    @Test
    void verifiesExactTrustedCentralAcknowledgement() throws Exception {
        KeyPair centralKeys = signingKeys();
        SatelliteLogMessageProvenance verifier = verifier(centralKeys.getPublic());
        SignedApplicationAcknowledgementMessage signed = sign(ack(UUID.randomUUID(), DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, NOW), centralKeys);

        assertNotNull(verifier.verifyAcknowledgement(signed, DeliveryDomain.SYNCHRONOUS));
    }

    @Test
    void rejectsAckReplayAcrossEventDomainReceiverAndAcceptanceTime() throws Exception {
        KeyPair centralKeys = signingKeys();
        SatelliteLogMessageProvenance verifier = verifier(centralKeys.getPublic());
        UUID eventId = UUID.randomUUID();
        ApplicationAcknowledgement accepted = ack(eventId, DeliveryDomain.SYNCHRONOUS, CENTRAL_ID, NOW);
        SignedApplicationAcknowledgementMessage signed = sign(accepted, centralKeys);

        assertNull(verifier.verifyAcknowledgement(signed, DeliveryDomain.ASYNCHRONOUS));
        assertNull(verifier.verifyAcknowledgement(new SignedApplicationAcknowledgementMessage(CENTRAL_ID,
                ack(UUID.randomUUID(), DeliveryDomain.SYNCHRONOUS, CENTRAL_ID, NOW),
                signed.contentDigest(), signed.signature()), DeliveryDomain.SYNCHRONOUS));
        assertNull(verifier.verifyAcknowledgement(new SignedApplicationAcknowledgementMessage(CENTRAL_ID,
                ack(eventId, DeliveryDomain.ASYNCHRONOUS, CENTRAL_ID, NOW),
                signed.contentDigest(), signed.signature()), DeliveryDomain.ASYNCHRONOUS));
        assertNull(verifier.verifyAcknowledgement(new SignedApplicationAcknowledgementMessage(CENTRAL_ID,
                ack(eventId, DeliveryDomain.SYNCHRONOUS, CENTRAL_ID, NOW.plusSeconds(1)),
                signed.contentDigest(), signed.signature()), DeliveryDomain.SYNCHRONOUS));
    }

    @Test
    void rejectsValidSignatureFromUntrustedCentralKey() throws Exception {
        UUID outsiderId = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
        KeyPair trustedCentral = signingKeys();
        KeyPair outsider = signingKeys();
        SatelliteLogMessageProvenance verifier = verifier(trustedCentral.getPublic());

        assertNull(verifier.verifyAcknowledgement(sign(ack(UUID.randomUUID(), DeliveryDomain.SYNCHRONOUS,
                outsiderId, NOW), outsider), DeliveryDomain.SYNCHRONOUS));
    }

    private SatelliteLogMessageProvenance verifier(java.security.PublicKey centralKey) throws Exception {
        KeyPair localKeys = signingKeys();
        return new SatelliteLogMessageProvenance(SATELLITE_ID, localKeys.getPrivate(),
                new TrustAnchors(Map.of(CENTRAL_ID.toString(), centralKey)), codec);
    }

    private SignedApplicationAcknowledgementMessage sign(ApplicationAcknowledgement acknowledgement, KeyPair signer)
            throws Exception {
        byte[] digest = LogMessageProvenance.digest(codec.encode(new ApplicationAcknowledgementMessage(acknowledgement)));
        byte[] input = LogMessageProvenance.acknowledgementSigningInput(acknowledgement,
                acknowledgement.receiverNodeId(), digest);
        byte[] signature = signatures.sign(signer.getPrivate(), LogMessageProvenance.ACK_SIGNATURE_PURPOSE,
                acknowledgement.receiverNodeId().toString(), input);
        return new SignedApplicationAcknowledgementMessage(acknowledgement.receiverNodeId(), acknowledgement,
                digest, signature);
    }

    private static ApplicationAcknowledgement ack(UUID eventId, DeliveryDomain domain, UUID receiverId,
                                                  Instant acceptedAt) {
        return new ApplicationAcknowledgement(eventId, domain, receiverId, acceptedAt, DeliveryOutcome.ACCEPTED);
    }

    private static KeyPair signingKeys() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }
}