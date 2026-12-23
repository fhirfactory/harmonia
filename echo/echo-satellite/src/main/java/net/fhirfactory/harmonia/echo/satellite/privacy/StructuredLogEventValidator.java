/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.privacy;

import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.ContextualLogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;

/**
 * Boundary validator for the closed LogEvent model. It rejects absent events, mismatched transport provenance and
 * implausible event time; event construction already excludes text, Throwable, FHIR payload and caller-rendered fields.
 */
public final class StructuredLogEventValidator implements LogEventValidator {
    private final ContextualLogEventValidator validator;

    /**
     * Binds one validation boundary to its provisioned originating node identity.
     *
     * @param expectedOriginatingNodeId configured UUIDv4 expected at this source or transport boundary
     * @throws NullPointerException if the expected identity is absent
     * @throws IllegalArgumentException if the expected identity is not UUIDv4
     */
    public StructuredLogEventValidator(UUID expectedOriginatingNodeId) {
        validator = new ContextualLogEventValidator(expectedOriginatingNodeId);
    }

    /** Independently rejects absent, foreign-origin or implausibly timed events without retaining candidate data. */
    @Override
    public PrivacyValidation validate(LogEvent event) {
        return validator.validate(event);
    }
}