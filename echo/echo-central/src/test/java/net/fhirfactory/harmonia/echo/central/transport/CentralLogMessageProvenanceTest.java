/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.junit.jupiter.api.Test;

/** Proves Central event admission identity is cryptographic and bound to the exact event/domain content. */
class CentralLogMessageProvenanceTest {
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final UUID SATELLITE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");
    private final LogWireCodec codec = new LogWireCodec();
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();

    @Test
    void acceptsOnlyExactEventSignedByTheTrustedNodeKey() throws Exception {
        KeyPair satelliteKeys = signingKeys();
        CentralLogMessageProvenance verifier = verifier(satelliteKeys.getPublic());
        LogEvent event = event(SATELLITE_ID, LogSeverity.ERROR);
        SignedLogEventMessage signed = signEvent(event, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                satelliteKeys);

        assertEquals(SATELLITE_ID, verifier.verifiedSatelliteNode(signed, DeliveryDomain.SYNCHRONOUS));

        LogEvent altered = event(SATELLITE_ID, LogSeverity.ERROR);
        SignedLogEventMessage replayed = new SignedLogEventMessage(SATELLITE_ID, DeliveryDomain.SYNCHRONOUS,
                altered, signed.contentDigest(), signed.signature());
        assertNull(verifier.verifiedSatelliteNode(replayed, DeliveryDomain.SYNCHRONOUS));
    }

    @Test
    void rejectsCrossDomainReplayAndUntrustedSigner() throws Exception {
        KeyPair satelliteKeys = signingKeys();
        CentralLogMessageProvenance verifier = verifier(satelliteKeys.getPublic());
        LogEvent asynchronous = event(SATELLITE_ID, LogSeverity.INFO);
        SignedLogEventMessage crossDomain = signEvent(asynchronous, DeliveryDomain.SYNCHRONOUS,
                DeliveryDomain.ASYNCHRONOUS, satelliteKeys);
        assertNull(verifier.verifiedSatelliteNode(crossDomain, DeliveryDomain.ASYNCHRONOUS));

        UUID outsiderId = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
        KeyPair outsiderKeys = signingKeys();
        SignedLogEventMessage outsider = signEvent(event(outsiderId, LogSeverity.ERROR),
                DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS, outsiderKeys);
        assertNull(verifier.verifiedSatelliteNode(outsider, DeliveryDomain.SYNCHRONOUS));
    }

    private CentralLogMessageProvenance verifier(java.security.PublicKey satelliteKey) throws Exception {
        KeyPair centralKeys = signingKeys();
        return new CentralLogMessageProvenance(CENTRAL_ID, centralKeys.getPrivate(),
                new TrustAnchors(Map.of(SATELLITE_ID.toString(), satelliteKey)), codec);
    }

    private SignedLogEventMessage signEvent(LogEvent event, DeliveryDomain signedDomain,
                                            DeliveryDomain envelopeDomain, KeyPair signer) throws Exception {
        byte[] digest = LogMessageProvenance.digest(codec.encode(new LogEventMessage(event)));
        byte[] input = LogMessageProvenance.eventSigningInput(signedDomain, event.originatingNodeId(),
                event.eventId(), digest);
        byte[] signature = signatures.sign(signer.getPrivate(), LogMessageProvenance.EVENT_SIGNATURE_PURPOSE,
                event.originatingNodeId().toString(), input);
        return new SignedLogEventMessage(event.originatingNodeId(), envelopeDomain, event, digest, signature);
    }

    private static LogEvent event(UUID nodeId, LogSeverity severity) {
        return new LogEventFactory(nodeId, Clock.fixed(NOW, ZoneOffset.UTC)).create(severity,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private static KeyPair signingKeys() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }
}