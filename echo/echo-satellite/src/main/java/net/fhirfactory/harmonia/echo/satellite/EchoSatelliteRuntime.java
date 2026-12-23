/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import java.io.PrintStream;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.satellite.delivery.EventDeliveryService;
import net.fhirfactory.harmonia.echo.satellite.logging.EchoLogger;
import net.fhirfactory.harmonia.echo.satellite.logging.LocalLoggerAppender;
import net.fhirfactory.harmonia.echo.satellite.logging.SafeConsoleWriter;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;

/**
 * In-process Log-Satellite lifecycle wiring for an existing Logback context. It owns no new process or service
 * boundary; the host supplies Themis and JGroups components already covered by their respective runtime lifecycles.
 */
public final class EchoSatelliteRuntime implements AutoCloseable {
    private final ch.qos.logback.classic.Logger logger;
    private final LocalLoggerAppender appender;
    private final SafeConsoleWriter console;
    private final EventDeliveryService delivery;
    private final LogEventFactory eventFactory;
    private final EchoLogger echoLogger;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Configures a dedicated safe logger whose output cannot propagate to unrelated framework appenders.
     *
     * @param context existing started Logback context
     * @param originatingNodeId provisioned opaque runtime identity
     * @param clock trusted source clock
     * @param console local console stream; it remains independent of distributed delivery
     * @param delivery bounded dual-domain delivery service with Themis and JGroups dependencies
     * @throws IllegalArgumentException if the host Logback context has not started
     */
    public EchoSatelliteRuntime(LoggerContext context, UUID originatingNodeId, Clock clock, PrintStream console,
                                EventDeliveryService delivery) {
        Objects.requireNonNull(context, "context");
        if (!context.isStarted()) {
            throw new IllegalArgumentException("the host Logback context must be started before Echo attachment");
        }
        this.delivery = Objects.requireNonNull(delivery, "delivery");
        StructuredLogEventValidator sourceValidator = new StructuredLogEventValidator(originatingNodeId);
        StructuredLogEventValidator consoleValidator = new StructuredLogEventValidator(originatingNodeId);
        this.logger = context.getLogger("net.fhirfactory.harmonia.echo");
        this.logger.setLevel(Level.TRACE);
        this.logger.setAdditive(false);
        this.console = new SafeConsoleWriter(Objects.requireNonNull(console, "console"), consoleValidator);
        this.appender = new LocalLoggerAppender(sourceValidator, this.console);
        appender.setContext(context);
        appender.setName("HARMONIA_LOCAL_LOGGER");
        this.eventFactory = new LogEventFactory(originatingNodeId, Objects.requireNonNull(clock, "clock"));
        this.echoLogger = new EchoLogger(logger, eventFactory, delivery);
    }

    /** Starts protected delivery before exposing the appender and source facade to the host. */
    public synchronized void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Echo Satellite runtime is already started or closed");
        }
        try {
            delivery.start();
            appender.start();
            logger.addAppender(appender);
        } catch (RuntimeException unavailable) {
            logger.detachAppender(appender);
            appender.stop();
            delivery.close();
            closed.set(true);
            throw new IllegalStateException("Echo Satellite runtime could not start safely");
        }
    }

    /** Returns the typed application-facing facade only after its safe local appender is active. */
    public EchoLogger logger() {
        if (!started.get() || closed.get()) {
            throw new IllegalStateException("Echo Satellite runtime is not active");
        }
        return echoLogger;
    }

    /**
     * Writes an essential safe local diagnostic without Themis, JGroups, ACK or persistence dependencies.
     *
     * @param operation predefined operational phase
     * @param classification predefined safe outcome
     * @return the independent console validation and output result
     */
    public SafeConsoleWriter.EmissionResult emitEssential(LogOperation operation, LogClassification classification) {
        return console.emit(eventFactory.create(LogSeverity.ERROR, LogComponent.ECHO_SATELLITE,
                operation, classification));
    }

    /** Detaches source logging before applying the delivery service's bounded shutdown contract. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        logger.detachAppender(appender);
        appender.stop();
        delivery.close();
    }
}