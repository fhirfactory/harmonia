/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

/** Independent PHI-safe console alternate used when the primary operational observer cannot emit a loss report. */
final class EssentialLossReportConsoleChannel implements LossReportChannel {
    @Override
    public boolean emit(LossReport report) {
        try {
            System.err.println(report.safeDiagnostic());
            return !System.err.checkError();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}