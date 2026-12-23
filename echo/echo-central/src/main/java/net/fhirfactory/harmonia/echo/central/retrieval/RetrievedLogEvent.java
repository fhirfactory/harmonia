/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** A safe typed event paired with an explicit, non-inferred source-provenance disclosure status. */
public record RetrievedLogEvent(LogEvent event, SourceProvenanceStatus sourceProvenance) {
    public RetrievedLogEvent {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(sourceProvenance, "sourceProvenance");
    }
}