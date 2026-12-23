/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;

/** Distinguishes verified source signatures from migration-qualified unsigned history without inferring proof. */
final class PersistedProvenanceClassifier {
    private static final String SIGNED = "SIGNED";
    private static final String HISTORICAL_UNSIGNED = "HISTORICAL_UNSIGNED";
    private static final int LEGACY_FORMAT = 2;
    private static final int CURRENT_FORMAT = 3;

    private final SatelliteSourceAttestationVerifier sourceVerifier;

    PersistedProvenanceClassifier(SatelliteSourceAttestationVerifier sourceVerifier) {
        this.sourceVerifier = Objects.requireNonNull(sourceVerifier, "sourceVerifier");
    }

    /** Fails closed for unknown markers, malformed proof, untrusted keys and unsigned rows outside a verified epoch. */
    SourceProvenanceStatus classify(long storageSequence, LogEvent event, UUID legacyCorrelationId,
                                    byte[] sourceSignature, Integer signatureFormat, String provenance,
                                    List<HistoricalProvenanceEpochs.Epoch> epochs) {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(epochs, "epochs");
        if (SIGNED.equals(provenance)) {
            return classifySigned(event, legacyCorrelationId, sourceSignature, signatureFormat);
        }
        if (HISTORICAL_UNSIGNED.equals(provenance) && sourceSignature == null && signatureFormat == null
                && HistoricalProvenanceEpochs.contains(storageSequence, epochs)) {
            return SourceProvenanceStatus.HISTORICAL_UNVERIFIED;
        }
        throw new LogEventDisclosureException();
    }

    private SourceProvenanceStatus classifySigned(LogEvent event, UUID legacyCorrelationId,
                                                   byte[] sourceSignature, Integer signatureFormat) {
        if (sourceSignature == null || sourceSignature.length != 64 || signatureFormat == null) {
            throw new LogEventDisclosureException();
        }
        LogEventSourceAttestation attestation;
        try {
            attestation = new LogEventSourceAttestation(event.originatingNodeId(),
                    event.severity().deliveryDomain(), sourceSignature);
        } catch (RuntimeException invalid) {
            throw new LogEventDisclosureException();
        }
        boolean verified = switch (signatureFormat) {
            case LEGACY_FORMAT -> legacyCorrelationId != null
                    && sourceVerifier.verifiesLegacy(event, legacyCorrelationId, attestation);
            case CURRENT_FORMAT -> legacyCorrelationId == null && sourceVerifier.verifies(event, attestation);
            default -> false;
        };
        if (!verified) {
            throw new LogEventDisclosureException();
        }
        return SourceProvenanceStatus.VERIFIED;
    }
}