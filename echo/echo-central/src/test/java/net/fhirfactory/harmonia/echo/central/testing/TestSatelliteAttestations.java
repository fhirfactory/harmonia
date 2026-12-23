/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.testing;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Supplies isolated Ed25519 Satellite identities for component fixtures without weakening production verification. */
public final class TestSatelliteAttestations {
    private static final ConcurrentMap<UUID, KeyPair> KEYS = new ConcurrentHashMap<>();
    private static final LogWireCodec CODEC = new LogWireCodec();
    private static final Ed25519SignatureService SIGNATURES = new Ed25519SignatureService();

    private TestSatelliteAttestations() {
    }

    /** Signs one fixture event using the same canonical purpose, digest and domain inputs as a Satellite. */
    public static LogEventSourceAttestation sign(LogEvent event) {
        KeyPair keys = keys(event.originatingNodeId());
        byte[] digest = LogMessageProvenance.digest(CODEC.encode(new LogEventMessage(event)));
        byte[] input = LogMessageProvenance.eventSigningInput(event.severity().deliveryDomain(),
                event.originatingNodeId(), event.eventId(), digest);
        try {
            byte[] signature = SIGNATURES.sign(keys.getPrivate(), LogMessageProvenance.EVENT_SIGNATURE_PURPOSE,
                    event.originatingNodeId().toString(), input);
            return new LogEventSourceAttestation(event.originatingNodeId(), event.severity().deliveryDomain(),
                    signature);
        } catch (Exception unavailable) {
            throw new IllegalStateException("test Satellite signature could not be created");
        }
    }

    /** Creates a verifier trusting exactly the listed fixture identities. */
    public static SatelliteSourceAttestationVerifier verifier(UUID... signerNodeIds) {
        Map<String, java.security.PublicKey> anchors = new HashMap<>();
        for (UUID signerNodeId : signerNodeIds) {
            anchors.put(signerNodeId.toString(), keys(signerNodeId).getPublic());
        }
        return new SatelliteSourceAttestationVerifier(new TrustAnchors(anchors), CODEC);
    }

    /** Admits a fixture through the production persistence API with a valid test Satellite signature. */
    public static boolean admit(LogCentralPersistenceService persistence, LogEvent event) {
        return persistence.admit(event, sign(event));
    }

    private static KeyPair keys(UUID signerNodeId) {
        return KEYS.computeIfAbsent(signerNodeId, ignored -> {
            try {
                return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            } catch (Exception unavailable) {
                throw new IllegalStateException("test Satellite key could not be created");
            }
        });
    }
}