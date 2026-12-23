/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.logging;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;

/**
 * Accepts only the private typed marker from {@link EchoLogger}; arbitrary framework messages, parameters, MDC and
 * exception proxies are suppressed. Console output is independently checked before delivery is attempted.
 */
public final class LocalLoggerAppender extends AppenderBase<ILoggingEvent> {
    private final LogEventValidator validator;
    private final SafeConsoleWriter console;

    /**
     * Configures independent appender-source and console validations; network delivery runs after this callback returns.
     *
     * @param validator appender admission validator
     * @param console independent Local-Logger console writer
     * @throws NullPointerException if a required dependency is absent
     */
    public LocalLoggerAppender(LogEventValidator validator, SafeConsoleWriter console) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.console = Objects.requireNonNull(console, "console");
    }

    /** Processes only a single fixed-pattern SafeLogRecord and suppresses unchecked framework content. */
    @Override
    protected void append(ILoggingEvent loggingEvent) {
        SafeLogRecord safeRecord = safeRecord(loggingEvent);
        if (safeRecord == null || !safeRecord.beginConsoleProcessing()) {
            return;
        }
        Map<String, String> context;
        try {
            context = loggingEvent.getMDCPropertyMap();
        } catch (RuntimeException unavailable) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        if (loggingEvent.getThrowableProxy() != null || context != null && !context.isEmpty()) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        LogEvent event = safeRecord.event();
        if (!event.sourceCreated()) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        PrivacyValidation validation;
        try {
            validation = validator.validate(event);
        } catch (RuntimeException unavailable) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        if (validation == null || !validation.safe()) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        SafeConsoleWriter.EmissionResult consoleResult = console.emit(event);
        if (consoleResult == SafeConsoleWriter.EmissionResult.SUPPRESSED_UNSAFE) {
            safeRecord.markRejected();
            console.emitSuppressionNotice();
            return;
        }
        safeRecord.markConsoleReady();
    }

    private static SafeLogRecord safeRecord(ILoggingEvent loggingEvent) {
        if (loggingEvent == null || !EchoLogger.SAFE_MESSAGE_TEMPLATE.equals(loggingEvent.getMessage())) {
            return null;
        }
        Object[] arguments = loggingEvent.getArgumentArray();
        if (arguments == null || arguments.length != 1 || !(arguments[0] instanceof SafeLogRecord safeRecord)) {
            return null;
        }
        return safeRecord;
    }
}