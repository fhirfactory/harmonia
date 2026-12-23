/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.provenance;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Supplies isolated historical/current signatures and rotation trust only to Echo Central tests. */
public final class LegacyTestAttestations {
    private static final ConcurrentMap<UUID, KeyPair> KEYS = new ConcurrentHashMap<>();
    private static final LogWireCodec CODEC = new LogWireCodec();
    private static final Ed25519SignatureService SIGNATURES = new Ed25519SignatureService();

    private LegacyTestAttestations() {
    }

    public static KeyPair keyPair(UUID origin) {
        return KEYS.computeIfAbsent(origin, ignored -> {
            try {
                return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
            } catch (Exception unavailable) {
                throw new IllegalStateException("test Satellite key could not be created");
            }
        });
    }

    public static LogEventSourceAttestation signCurrent(LogEvent event, KeyPair keys) {
        return sign(event, LogMessageProvenance.digest(CODEC.encode(new LogEventMessage(event))), keys);
    }

    public static LogEventSourceAttestation signLegacy(LogEvent event, UUID legacyCorrelationId, KeyPair keys) {
        return sign(event, LogMessageProvenance.digest(LegacyLogEventSignedContent.encode(event, legacyCorrelationId)),
                keys);
    }

    public static SatelliteSourceAttestationVerifier verifier(UUID origin, KeyPair currentKey,
                                                               List<KeyPair> historicalKeys,
                                                               Set<String> compromisedFingerprints) {
        Map<String, java.security.PublicKey> current = Map.of(origin.toString(), currentKey.getPublic());
        TrustAnchors anchors = new TrustAnchors(current);
        Map<String, List<java.security.PublicKey>> historical = new HashMap<>();
        if (!historicalKeys.isEmpty()) {
            historical.put(origin.toString(), historicalKeys.stream().map(KeyPair::getPublic).toList());
        }
        SatelliteVerificationTrust verificationTrust = new SatelliteVerificationTrust(anchors, historical,
                compromisedFingerprints);
        return new SatelliteSourceAttestationVerifier(anchors, verificationTrust, CODEC);
    }

    private static LogEventSourceAttestation sign(LogEvent event, byte[] digest, KeyPair keys) {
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
}