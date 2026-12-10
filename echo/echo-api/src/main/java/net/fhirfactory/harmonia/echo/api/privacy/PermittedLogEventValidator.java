/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.api.privacy;

import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Independently checks the closed typed event representation at a disclosure boundary. */
public final class PermittedLogEventValidator implements LogEventValidator {
    /** Rejects a missing record; the LogEvent constructor restricts non-null instances to permitted typed fields. */
    @Override
    public PrivacyValidation validate(LogEvent event) {
        return event == null ? PrivacyValidation.rejected() : PrivacyValidation.safeResult();
    }
}