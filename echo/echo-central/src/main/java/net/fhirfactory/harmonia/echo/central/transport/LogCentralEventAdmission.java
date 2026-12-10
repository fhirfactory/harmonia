/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.transport;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.ContextualLogEventValidator;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;

/** Applies an independent source-bound privacy check, Themis gate and actual bounded ownership before Central ACK. */
public final class LogCentralEventAdmission implements LogCentralEventHandler {
    private final LogCentralPersistenceService persistence;
    private final ThemisOperationGate themis;
    private final SignedPassport centralServicePassport;

    /** Binds event admission to the live Central writer and its provisioned Themis service Passport. */
    public LogCentralEventAdmission(LogCentralPersistenceService persistence, ThemisOperationGate themis,
                                    SignedPassport centralServicePassport) {
        this.persistence = Objects.requireNonNull(persistence, "persistence");
        this.themis = Objects.requireNonNull(themis, "themis");
        this.centralServicePassport = Objects.requireNonNull(centralServicePassport, "centralServicePassport");
    }

    /** Returns false for wrong-domain, foreign-origin, unsafe, denied or full-capacity events; none receive an ACK. */
    @Override
    public boolean admit(DeliveryDomain domain, LogEvent event, UUID authenticatedSatelliteNodeId) {
        if (domain == null || event == null || authenticatedSatelliteNodeId == null
                || event.severity().deliveryDomain() != domain
                || !new ContextualLogEventValidator(authenticatedSatelliteNodeId).validate(event).safe()) {
            return false;
        }
        try {
            themis.requirePermit(centralServicePassport,
                    AuthorisationDictionary.ECHO_ACKNOWLEDGEMENT_OPERATION);
        } catch (EchoOperationDeniedException denied) {
            return false;
        }
        return persistence.admit(event);
    }
}