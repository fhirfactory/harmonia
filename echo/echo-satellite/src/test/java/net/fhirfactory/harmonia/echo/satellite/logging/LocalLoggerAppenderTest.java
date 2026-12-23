/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.Status;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.LogSubmission;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Proves source construction, appender privacy suppression and console/transport outcome independence. */
class LocalLoggerAppenderTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private LoggerContext context;
    private ch.qos.logback.classic.Logger applicationLogger;
    private final ByteArrayOutputStream consoleBytes = new ByteArrayOutputStream();
    private final List<LogEvent> forwarded = new ArrayList<>();
    private LocalLoggerAppender appender;
    private AppenderBase<ILoggingEvent> observer;
    private ILoggingEvent lastObservedEvent;
    private EchoLogger echoLogger;

    @BeforeEach
    void setUp() {
        context = new LoggerContext();
        context.setMDCAdapter(new LogbackMDCAdapter());
        context.start();
        applicationLogger = context.getLogger("echo.application.test");
        applicationLogger.setLevel(Level.TRACE);
        attach(new PrintStream(consoleBytes, true, StandardCharsets.UTF_8),
                new StructuredLogEventValidator(NODE_ID));
        observer = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                lastObservedEvent = event;
            }
        };
        observer.setContext(context);
        observer.setName("echo-test-observer");
        observer.start();
        applicationLogger.addAppender(observer);
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.getMDCAdapter().clear();
        }
        if (appender != null) {
            applicationLogger.detachAppender(appender);
            appender.stop();
        }
        if (observer != null) {
            applicationLogger.detachAppender(observer);
            observer.stop();
        }
        if (context != null) {
            context.stop();
        }
    }

    @Test
    void logbackDispatchesThePrivateTypedArgumentToTheAppender() {
        LogEvent event = new LogEventFactory(NODE_ID,
                Clock.fixed(Instant.parse("2026-12-09T20:08:00Z"), ZoneOffset.UTC))
                .create(LogSeverity.INFO, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                        LogClassification.APPLICATION_EVENT);
        SafeLogRecord record = new SafeLogRecord(event);
        assertTrue(appender.isStarted());
        assertTrue(applicationLogger.isAttached(appender));

        applicationLogger.info(EchoLogger.SAFE_MESSAGE_TEMPLATE, record);

        assertNotNull(lastObservedEvent);
        assertEquals(EchoLogger.SAFE_MESSAGE_TEMPLATE, lastObservedEvent.getMessage());
        assertSame(record, lastObservedEvent.getArgumentArray()[0]);
        List<String> appenderErrors = context.getStatusManager().getCopyOfStatusList().stream()
                .filter(status -> status.getLevel() == Status.ERROR)
                .map(status -> {
                    if (status.getThrowable() == null) {
                        return status.getMessage() + " (no exception)";
                    }
                    return status.getMessage() + " (" + status.getThrowable().getClass().getName() + " at "
                            + java.util.Arrays.stream(status.getThrowable().getStackTrace()).limit(4).toList() + ")";
                })
                .toList();
        assertTrue(appenderErrors.isEmpty(), appenderErrors.toString());
        String consoleOutput = consoleBytes.toString(StandardCharsets.UTF_8);
        assertTrue(consoleOutput.contains("HARMONIA_LOG_EVENT_SUPPRESSED")
                || consoleOutput.contains("severity=INFO"), consoleOutput);
        assertTrue(record.mayForward(), "Console disposition was not ready; output=" + consoleOutput);
    }

    @Test
    void restoredNonSourceEventCannotReachLocalConsole() {
        LogEvent restored = LogEventFactory.restoreTrusted(UUID.randomUUID(), NODE_ID,
                Instant.parse("2026-12-09T20:08:00Z"), LogSeverity.INFO, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
        SafeLogRecord record = new SafeLogRecord(restored);

        applicationLogger.info(EchoLogger.SAFE_MESSAGE_TEMPLATE, record);

        String output = consoleBytes.toString(StandardCharsets.UTF_8);
        assertFalse(record.mayForward());
        assertFalse(output.contains(restored.eventId().toString()));
        assertTrue(output.contains("HARMONIA_LOG_EVENT_SUPPRESSED"));
    }

    @Test
    void sourceBoundaryRejectsImplausiblyFutureEventTime() {
        Instant future = Instant.now().plus(java.time.Duration.ofDays(2));
        LogEvent event = new LogEventFactory(NODE_ID, Clock.fixed(future, ZoneOffset.UTC)).create(LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertFalse(new StructuredLogEventValidator(NODE_ID).validate(event).safe());
    }

    @Test
    void allSeveritiesUseSafeConsoleAndTheirFixedDeliveryOutcome() {
        List<LogSeverity> severities = List.of(LogSeverity.TRACE, LogSeverity.DEBUG, LogSeverity.INFO,
                LogSeverity.WARN, LogSeverity.ERROR);

        for (LogSeverity severity : severities) {
            LogSubmission submission = echoLogger.emit(severity, LogComponent.APPLICATION,
                    LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
            DeliveryOutcome expected = severity.deliveryDomain() == DeliveryDomain.ASYNCHRONOUS
                    ? DeliveryOutcome.PENDING : DeliveryOutcome.ACCEPTED;
            assertEquals(expected, submission.outcome());
        }

        String output = consoleBytes.toString(StandardCharsets.UTF_8);
        assertEquals(5, forwarded.size());
        for (LogSeverity severity : severities) {
            assertTrue(output.contains("severity=" + severity.name()));
        }
        assertFalse(output.contains("HARMONIA_SAFE_EVENT"));
    }

    @Test
    void rawMessageThrowableAndDiagnosticContextNeverReachConsoleOrForwarding() {
        applicationLogger.info("SYNTHETIC_MRN_MARKER {}", "SYNTHETIC_MRN_MARKER");
        applicationLogger.error("untrusted exception", new IllegalStateException("SYNTHETIC_EXCEPTION_MARKER"));

        context.getMDCAdapter().put("diagnostic", "SYNTHETIC_CONTEXT_MARKER");
        assertThrows(IllegalStateException.class, () -> echoLogger.emit(LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT));

        String output = consoleBytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, forwarded.size());
        assertFalse(output.contains("SYNTHETIC_MRN_MARKER"));
        assertFalse(output.contains("SYNTHETIC_EXCEPTION_MARKER"));
        assertFalse(output.contains("SYNTHETIC_CONTEXT_MARKER"));
        assertTrue(output.contains("HARMONIA_LOG_EVENT_SUPPRESSED"));
    }

    @Test
    void failedConsoleWriteDoesNotChangeTheDeliveryOutcome() {
        attach(new PrintStream(new OutputStream() {
            @Override
            public void write(int value) throws IOException {
                throw new IOException("synthetic console failure");
            }
        }), new StructuredLogEventValidator(NODE_ID));

        LogSubmission submission = echoLogger.emit(LogSeverity.INFO, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertEquals(DeliveryOutcome.PENDING, submission.outcome());
        assertEquals(1, forwarded.size());
    }

    @Test
    void independentConsoleValidationFailureSuppressesDelivery() {
        attach(new PrintStream(consoleBytes, true, StandardCharsets.UTF_8), event -> PrivacyValidation.rejected());

        assertThrows(IllegalStateException.class, () -> echoLogger.emit(LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT));

        assertEquals(0, forwarded.size());
        assertTrue(consoleBytes.toString(StandardCharsets.UTF_8).contains("HARMONIA_LOG_EVENT_SUPPRESSED"));
    }

    private void attach(PrintStream output, LogEventValidator consoleValidator) {
        if (appender != null) {
            applicationLogger.detachAppender(appender);
            appender.stop();
        }
        SafeConsoleWriter console = new SafeConsoleWriter(output, consoleValidator);
        appender = new LocalLoggerAppender(new StructuredLogEventValidator(NODE_ID), console);
        appender.setContext(context);
        appender.setName("echo-local-logger-test");
        appender.start();
        applicationLogger.addAppender(appender);
        LogEventFactory factory = new LogEventFactory(NODE_ID,
                Clock.fixed(Instant.parse("2026-12-09T20:08:00Z"), ZoneOffset.UTC));
        echoLogger = new EchoLogger(applicationLogger, factory, event -> {
            forwarded.add(event);
            return event.severity().deliveryDomain() == DeliveryDomain.ASYNCHRONOUS
                    ? DeliveryOutcome.PENDING : DeliveryOutcome.ACCEPTED;
        });
    }
}