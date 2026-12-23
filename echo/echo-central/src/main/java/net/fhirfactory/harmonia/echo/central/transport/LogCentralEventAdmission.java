/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventTimePrecision;
import net.fhirfactory.harmonia.echo.api.privacy.ContextualLogEventValidator;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;

/** Applies an independent source-bound privacy check, Themis gate and actual bounded ownership before Central ACK. */
public final class LogCentralEventAdmission implements LogCentralEventHandler {
    private final LogCentralPersistenceService persistence;
    private final ThemisOperationGate themis;
    private final SignedPassport centralServicePassport;
    private final SatelliteSourceAttestationVerifier sourceVerifier;

    /** Binds event admission to the live Central writer and its provisioned Themis service Passport. */
    public LogCentralEventAdmission(LogCentralPersistenceService persistence, ThemisOperationGate themis,
                                    SignedPassport centralServicePassport,
                                    SatelliteSourceAttestationVerifier sourceVerifier) {
        this.persistence = Objects.requireNonNull(persistence, "persistence");
        this.themis = Objects.requireNonNull(themis, "themis");
        this.centralServicePassport = Objects.requireNonNull(centralServicePassport, "centralServicePassport");
        this.sourceVerifier = Objects.requireNonNull(sourceVerifier, "sourceVerifier");
    }

    /** Returns false for wrong-domain, foreign-origin, unsafe, denied or full-capacity events; none receive an ACK. */
    @Override
    public boolean admit(DeliveryDomain domain, LogEvent event, LogEventSourceAttestation sourceAttestation) {
        if (domain == null || event == null || sourceAttestation == null
                || sourceAttestation.domain() != domain
                || !sourceAttestation.signerNodeId().equals(event.originatingNodeId())
                || event.severity().deliveryDomain() != domain
                || !LogEventTimePrecision.isMicrosecondAligned(event.occurredAt())
                || !sourceVerifier.verifies(event, sourceAttestation)
                || !new ContextualLogEventValidator(sourceAttestation.signerNodeId()).validate(event).safe()) {
            return false;
        }
        try {
            themis.requirePermit(centralServicePassport,
                    AuthorisationDictionary.ECHO_ACKNOWLEDGEMENT_OPERATION);
        } catch (EchoOperationDeniedException denied) {
            return false;
        }
        return persistence.admit(event, sourceAttestation);
    }
}