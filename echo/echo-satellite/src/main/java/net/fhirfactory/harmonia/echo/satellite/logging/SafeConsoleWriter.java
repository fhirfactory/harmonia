/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.satellite.logging;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;

/**
 * Source-local console boundary for ordinary events and essential infrastructure diagnostics. It independently checks
 * each structured event and formats only allowlisted typed fields; it never relies on Log-Central or an appender.
 */
public final class SafeConsoleWriter {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ISO_INSTANT;
    private final PrintStream output;
    private final LogEventValidator validator;

    /**
     * Binds a console sink to its own privacy validator, separate from satellite admission validation.
     *
     * @param output console stream designated by the host
     * @param validator independent console-boundary validator
     * @throws NullPointerException if a required dependency is absent
     */
    public SafeConsoleWriter(PrintStream output, LogEventValidator validator) {
        this.output = Objects.requireNonNull(output, "output");
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    /**
     * Validates and writes one structured event without allowing arbitrary caller content into the output line.
     *
     * @param event candidate event to validate
     * @return whether the event was safely written, independently found unsafe, or could not reach the console
     */
    public EmissionResult emit(LogEvent event) {
        PrivacyValidation validation;
        try {
            validation = validator.validate(event);
        } catch (RuntimeException unavailable) {
            return EmissionResult.SUPPRESSED_UNSAFE;
        }
        if (validation == null || !validation.safe()) {
            return EmissionResult.SUPPRESSED_UNSAFE;
        }
        if (!event.sourceCreated()) {
            return EmissionResult.SUPPRESSED_UNSAFE;
        }
        output.println(format(event));
        return output.checkError() ? EmissionResult.OUTPUT_UNAVAILABLE : EmissionResult.EMITTED;
    }

    /** Emits one static fallback diagnostic when content validation itself failed; no rejected data is echoed. */
    public void emitSuppressionNotice() {
        output.println("HARMONIA_LOG_EVENT_SUPPRESSED: unsafe_or_unchecked");
    }

    /** Emits a fixed delivery diagnostic without coupling that outcome to a privacy-rejection classification. */
    public void emitDeliveryUnavailableNotice() {
        output.println("HARMONIA_LOG_DELIVERY_UNAVAILABLE");
    }

    private static String format(LogEvent event) {
        return "time=" + TIMESTAMP.format(event.occurredAt())
                + " severity=" + event.severity().name()
                + " component=" + event.component().name()
                + " operation=" + event.operation().name()
                + " classification=" + event.classification().name()
                + " eventId=" + event.eventId()
                + " originNodeId=" + event.originatingNodeId()
                + " correlationId=" + event.correlationId();
    }

    /** Separates safe-event validation from the independent health of the local console sink. */
    public enum EmissionResult {
        EMITTED,
        OUTPUT_UNAVAILABLE,
        SUPPRESSED_UNSAFE
    }
}