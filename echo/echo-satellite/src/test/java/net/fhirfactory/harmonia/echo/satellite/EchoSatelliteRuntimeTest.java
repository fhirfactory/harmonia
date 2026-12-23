/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.LoggerContext;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationAuthoriser;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.satellite.delivery.EventDeliveryService;
import net.fhirfactory.harmonia.echo.satellite.logging.SafeConsoleWriter;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;
import net.fhirfactory.harmonia.echo.satellite.transport.EventTransport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Proves bootstrap/essential diagnostics remain locally available when governed delivery is not started. */
class EchoSatelliteRuntimeTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private LoggerContext context;
    private EchoSatelliteRuntime runtime;

    @AfterEach
    void tearDown() {
        if (runtime != null) {
            runtime.close();
        }
        if (context != null) {
            context.stop();
        }
    }

    @Test
    void essentialConsoleEvidenceDoesNotDependOnThemisOrProtectedTransport() {
        context = new LoggerContext();
        context.start();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        AtomicInteger authorisationCalls = new AtomicInteger();
        EchoOperationAuthoriser authoriser = operationId -> authorisationCalls.incrementAndGet();
        EventDeliveryService delivery = new EventDeliveryService(
                new StructuredLogEventValidator(NODE_ID), authoriser, new UnavailableTransport(), Set.of(UUID.randomUUID()),
                1, 1, Duration.ofMillis(20), Duration.ofMillis(50));
        runtime = new EchoSatelliteRuntime(context, NODE_ID, java.time.Clock.systemUTC(),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), delivery);

        SafeConsoleWriter.EmissionResult result = runtime.emitEssential(LogOperation.BOOTSTRAP,
                LogClassification.DEPENDENCY_UNAVAILABLE);

        String output = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(SafeConsoleWriter.EmissionResult.EMITTED, result);
        assertTrue(output.contains("component=ECHO_SATELLITE"));
        assertTrue(output.contains("operation=BOOTSTRAP"));
        assertTrue(output.contains("classification=DEPENDENCY_UNAVAILABLE"));
        assertFalse(output.contains("Throwable"));
        assertEquals(0, authorisationCalls.get());
    }

    private static final class UnavailableTransport implements EventTransport {
        @Override
        public void start(AcknowledgementListener listener) {
            throw new IllegalStateException("test transport must remain unused");
        }

        @Override
        public void send(DeliveryDomain domain, LogEvent event) {
            throw new IllegalStateException("essential console evidence must not use transport");
        }

        @Override
        public void close() {
        }
    }
}