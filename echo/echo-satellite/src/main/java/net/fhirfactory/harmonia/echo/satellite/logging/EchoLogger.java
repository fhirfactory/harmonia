/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.logging;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.delivery.LogSubmission;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import org.slf4j.Logger;

/**
 * Application-facing Logback adapter. Callers provide only bounded classifications; event identifiers and time come
 * from {@link LogEventFactory}, and arbitrary message text, object rendering and Throwable content are not accepted.
 */
public final class EchoLogger {
    static final String SAFE_MESSAGE_TEMPLATE = "HARMONIA_SAFE_EVENT {}";

    private final Logger logger;
    private final LogEventFactory eventFactory;
    private final LogEventForwarder forwarder;

    /**
     * Binds the application logger to the source-safe event factory.
     *
     * @param logger established Logback logger used for severity routing
     * @param eventFactory safe source event constructor with configured node identity
     * @param forwarder severity-aware delivery path invoked after the Logback appender returns
     * @throws NullPointerException if a required dependency is absent
     */
    public EchoLogger(Logger logger, LogEventFactory eventFactory, LogEventForwarder forwarder) {
        this.logger = Objects.requireNonNull(logger, "logger");
        this.eventFactory = Objects.requireNonNull(eventFactory, "eventFactory");
        this.forwarder = Objects.requireNonNull(forwarder, "forwarder");
    }

    /**
     * Creates one safe event, obtains the appender's privacy-checked console result, then performs severity-specific
     * delivery outside the framework callback so a blocked receiver cannot hold the Logback appender lock.
     *
     * @param severity supported level determining the later delivery domain
     * @param component allowlisted subsystem label
     * @param operation predefined operation classification
     * @param classification predefined safe diagnostic classification
     * @return event plus its exact caller-visible acceptance/admission outcome
     * @throws IllegalStateException if the Local-Logger appender is absent or rejects the event
     */
    public LogSubmission emit(LogSeverity severity, LogComponent component, LogOperation operation,
                              LogClassification classification) {
        LogEvent event = eventFactory.create(severity, component, operation, classification);
        SafeLogRecord record = new SafeLogRecord(event);
        switch (event.severity()) {
            case TRACE -> logger.trace(SAFE_MESSAGE_TEMPLATE, record);
            case DEBUG -> logger.debug(SAFE_MESSAGE_TEMPLATE, record);
            case INFO -> logger.info(SAFE_MESSAGE_TEMPLATE, record);
            case WARN -> logger.warn(SAFE_MESSAGE_TEMPLATE, record);
            case ERROR -> logger.error(SAFE_MESSAGE_TEMPLATE, record);
        }
        if (!record.mayForward()) {
            throw new IllegalStateException("Local-Logger did not establish safe console admission");
        }
        return new LogSubmission(event, forwarder.forward(event));
    }
}