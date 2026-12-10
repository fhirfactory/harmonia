/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Independently checks the closed LogEvent representation and binds its origin to the trusted boundary identity. */
public final class ContextualLogEventValidator implements LogEventValidator {
    private final UUID expectedOriginatingNodeId;

    /** Binds one privacy boundary to its provisioned opaque UUIDv4 origin. */
    public ContextualLogEventValidator(UUID expectedOriginatingNodeId) {
        this.expectedOriginatingNodeId = Objects.requireNonNull(expectedOriginatingNodeId,
                "expectedOriginatingNodeId");
        if (expectedOriginatingNodeId.version() != 4) {
            throw new IllegalArgumentException("expectedOriginatingNodeId must be an opaque UUIDv4");
        }
    }

    /** Rejects absent or foreign-origin candidates without retaining or echoing their content. */
    @Override
    public PrivacyValidation validate(LogEvent event) {
        if (event == null || !expectedOriginatingNodeId.equals(event.originatingNodeId())) {
            return PrivacyValidation.rejected();
        }
        return PrivacyValidation.safeResult();
    }
}