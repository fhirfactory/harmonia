/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.time.Instant;
import java.util.Objects;

/** Current verified terminal time paired with the stable qualified loss report. */
record LossDisposition(LossReport report, Instant terminalAt) {
    LossDisposition {
        Objects.requireNonNull(report, "report");
        Objects.requireNonNull(terminalAt, "terminalAt");
    }
}