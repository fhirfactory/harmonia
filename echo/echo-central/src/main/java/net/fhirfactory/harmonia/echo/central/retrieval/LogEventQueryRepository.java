/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.util.List;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Read-only Retrieval boundary returning only committed structured LogEvents. */
@FunctionalInterface
public interface LogEventQueryRepository {
    /** Executes one already-authorised, bounded query. */
    List<LogEvent> query(LogEventQuery query);
}