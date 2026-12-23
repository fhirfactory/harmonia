/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.provenance;

import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Verifies the established provisioned Satellite signature without introducing an alternate provenance source. */
public final class SatelliteSourceAttestationVerifier {
    private final TrustAnchors admissionTrustAnchors;
    private final SatelliteVerificationTrust verificationTrust;
    private final LogWireCodec codec;
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();

    /** Uses one immutable deployment trust snapshot and the canonical bounded Logging wire codec. */
    public SatelliteSourceAttestationVerifier(TrustAnchors trustAnchors, LogWireCodec codec) {
        this(trustAnchors, SatelliteVerificationTrust.currentOnly(trustAnchors), codec);
    }

    /** Keeps ingress tied to current anchors while persisted verification may also use deployment-retained keys. */
    public SatelliteSourceAttestationVerifier(TrustAnchors admissionTrustAnchors,
                                             SatelliteVerificationTrust verificationTrust,
                                             LogWireCodec codec) {
        this.admissionTrustAnchors = Objects.requireNonNull(admissionTrustAnchors, "admissionTrustAnchors");
        this.verificationTrust = Objects.requireNonNull(verificationTrust, "verificationTrust");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    /** Returns persisted proof only after the signed envelope, domain, origin and exact event content verify. */
    public Optional<LogEventSourceAttestation> verify(SignedLogEventMessage signed, DeliveryDomain receivedOn) {
        if (signed == null || receivedOn == null || signed.domain() != receivedOn
                || !signed.signerNodeId().equals(signed.event().originatingNodeId())
                || signed.event().severity().deliveryDomain() != receivedOn) {
            return Optional.empty();
        }
        byte[] expectedDigest = LogMessageProvenance.digest(codec.encode(new LogEventMessage(signed.event())));
        if (!LogMessageProvenance.matchesDigest(signed.contentDigest(), expectedDigest)) {
            return Optional.empty();
        }
        LogEventSourceAttestation attestation = new LogEventSourceAttestation(signed.signerNodeId(),
                signed.domain(), signed.signature());
        return verifiesCurrent(signed.event(), attestation) ? Optional.of(attestation) : Optional.empty();
    }

    /** Recomputes the current canonical event digest and verifies stored proof with authorised retained public keys. */
    public boolean verifies(LogEvent event, LogEventSourceAttestation attestation) {
        if (!validAttestation(event, attestation)) {
            return false;
        }
        byte[] digest = LogMessageProvenance.digest(codec.encode(new LogEventMessage(event)));
        return verifiesWithKeys(event, attestation, digest,
                verificationTrust.persistedVerificationKeys(attestation.signerNodeId()));
    }

    /** Verifies Candidate 004's exact v2 representation without restoring its legacy field into the current model. */
    public boolean verifiesLegacy(LogEvent event, UUID legacyCorrelationId,
                                  LogEventSourceAttestation attestation) {
        if (!validAttestation(event, attestation)) {
            return false;
        }
        byte[] legacy;
        try {
            legacy = LegacyLogEventSignedContent.encode(event, legacyCorrelationId);
        } catch (RuntimeException invalid) {
            return false;
        }
        return verifiesWithKeys(event, attestation, LogMessageProvenance.digest(legacy),
                verificationTrust.persistedVerificationKeys(attestation.signerNodeId()));
    }

    private boolean verifiesCurrent(LogEvent event, LogEventSourceAttestation attestation) {
        if (!validAttestation(event, attestation)) {
            return false;
        }
        PublicKey publicKey = admissionTrustAnchors.verificationKeys().get(attestation.signerNodeId().toString());
        byte[] digest = LogMessageProvenance.digest(codec.encode(new LogEventMessage(event)));
        return publicKey != null && verifiesWithKeys(event, attestation, digest, java.util.List.of(publicKey));
    }

    private static boolean validAttestation(LogEvent event, LogEventSourceAttestation attestation) {
        return event != null && attestation != null
                && attestation.signerNodeId().equals(event.originatingNodeId())
                && attestation.domain() == event.severity().deliveryDomain();
    }

    private boolean verifiesWithKeys(LogEvent event, LogEventSourceAttestation attestation, byte[] digest,
                                     java.util.List<PublicKey> keys) {
        byte[] input = LogMessageProvenance.eventSigningInput(attestation.domain(), attestation.signerNodeId(),
                event.eventId(), digest);
        for (PublicKey key : keys) {
            try {
                if (signatures.verify(key, LogMessageProvenance.EVENT_SIGNATURE_PURPOSE,
                        attestation.signerNodeId().toString(), input, attestation.signature())) {
                    return true;
                }
            } catch (GeneralSecurityException | RuntimeException invalid) {
                // Continue only across the bounded deployment key set for the same stable origin.
            }
        }
        return false;
    }
}