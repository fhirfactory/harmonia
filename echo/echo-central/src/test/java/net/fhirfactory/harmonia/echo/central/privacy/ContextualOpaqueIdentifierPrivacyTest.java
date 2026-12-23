/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.privacy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.privacy.ContextualLogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventCandidateDisclosureValidator;
import net.fhirfactory.harmonia.echo.central.retrieval.LogEventDisclosureException;
import net.fhirfactory.harmonia.echo.central.persistence.LossBasis;
import net.fhirfactory.harmonia.echo.central.persistence.LossReport;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.satellite.logging.SafeConsoleWriter;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * C3.3 / LOGGING-PRIVACY-0004.03 negative probes. Each synthetic marker is a syntactically valid UUID carrying
 * version nibble 4 and therefore satisfies Candidate 002's representation allowlist. Each nevertheless encodes a
 * synthetic clinical identifier (or is not a random RFC 9562 identifier at all), so its use as an "opaque" event or
 * event identity would disclose prohibited information. Every independent boundary must reject it without
 * echoing it, while a random identifier remains a passing positive control.
 *
 * <p>Markers are synthetic: {@code 009876543210} and {@code MRN0042} are not real patient identifiers.</p>
 */
class ContextualOpaqueIdentifierPrivacyTest {
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.MICROS);
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final UUID NODE = UUID.fromString("5f0c1a2e-8b7d-4c3e-9a61-2d4b7e8f9a10");
    private static final UUID SAFE_EVENT = UUID.fromString("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6");

    /** Synthetic contextually unsafe identifiers that Candidate 002 accepted because version() == 4. */
    static Stream<Arguments> contextuallyUnsafeIdentifiers() {
        return Stream.of(
                Arguments.of("zero-padded synthetic MRN 009876543210",
                        UUID.fromString("00000000-0000-4000-8000-009876543210")),
                Arguments.of("decimal-only synthetic MRN digits",
                        UUID.fromString("98765432-1098-4765-8321-098765432109")),
                Arguments.of("ASCII-hex synthetic MRN0042 with padding",
                        UUID.fromString("4d524e30-3034-4200-8000-000000000000")),
                Arguments.of("repeated low-entropy synthetic identifier pattern",
                        UUID.fromString("12121212-1212-4121-9212-121212121212")),
                Arguments.of("non-RFC-variant identifier with version nibble 4",
                        UUID.fromString("3f2a9c1e-7b4d-4e8a-c6f1-2d9e8b7a6c5f")));
    }

    @ParameterizedTest(name = "Central/Satellite admission rejects eventId: {0}")
    @MethodSource("contextuallyUnsafeIdentifiers")
    void admissionBoundariesRejectContextuallyUnsafeEventIdentifier(String marker, UUID unsafe) {
        LogEvent event = restored(unsafe);

        assertFalse(new ContextualLogEventValidator(NODE, CLOCK).validate(event).safe(), marker);
        assertFalse(new StructuredLogEventValidator(NODE).validate(event).safe(), marker);
    }

    @ParameterizedTest(name = "Retrieval typed disclosure rejects: {0}")
    @MethodSource("contextuallyUnsafeIdentifiers")
    void retrievalTypedDisclosureRejectsContextuallyUnsafeIdentifiers(String marker, UUID unsafe) {
        PermittedLogEventValidator validator = new PermittedLogEventValidator(CLOCK);

        assertFalse(validator.validate(restored(unsafe)).safe(), marker);
    }

    @ParameterizedTest(name = "Retrieval raw-row disclosure rejects without echo: {0}")
    @MethodSource("contextuallyUnsafeIdentifiers")
    void retrievalRawRowDisclosureRejectsWithoutEchoingTheMarker(String marker, UUID unsafe) {
        LogEventCandidateDisclosureValidator validator = new LogEventCandidateDisclosureValidator(CLOCK);

        LogEventDisclosureException asEvent = assertThrows(LogEventDisclosureException.class,
                () -> validator.requireSafe(candidate(unsafe)), marker);
        assertFalse(Objects.toString(asEvent.getMessage()).contains(unsafe.toString()));
    }

    @ParameterizedTest(name = "Local-Logger console suppresses without echo: {0}")
    @MethodSource("contextuallyUnsafeIdentifiers")
    void localLoggerConsoleSuppressesWithoutEchoingTheMarker(String marker, UUID unsafe) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        SafeConsoleWriter console = new SafeConsoleWriter(new PrintStream(output, true, StandardCharsets.UTF_8),
                new StructuredLogEventValidator(NODE));

        assertTrue(console.emit(restored(unsafe))
                == SafeConsoleWriter.EmissionResult.SUPPRESSED_UNSAFE, marker);
        assertFalse(output.toString(StandardCharsets.UTF_8).contains(unsafe.toString()));
    }

    @Test
    void randomOpaqueIdentifiersRemainAPassingPositiveControlAtEveryBoundary() {
        LogEvent restored = restored(SAFE_EVENT);

        assertTrue(new ContextualLogEventValidator(NODE, CLOCK).validate(restored).safe());
        assertTrue(new StructuredLogEventValidator(NODE).validate(restored).safe());
        assertTrue(new PermittedLogEventValidator(CLOCK).validate(restored).safe());
        assertDoesNotThrow(() -> new LogEventCandidateDisclosureValidator(CLOCK)
                .requireSafe(candidate(SAFE_EVENT)));
    }

    @Test
    void sourceFactoryOnlyConstructsIdentifiersAcceptedByEveryBoundary() {
        LogEventFactory factory = new LogEventFactory(NODE, CLOCK);
        ContextualLogEventValidator admission = new ContextualLogEventValidator(NODE, CLOCK);
        PermittedLogEventValidator disclosure = new PermittedLogEventValidator(CLOCK);

        for (int index = 0; index < 2_000; index++) {
            LogEvent event = factory.create(LogSeverity.INFO, LogComponent.APPLICATION,
                    LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
            assertTrue(admission.validate(event).safe());
            assertTrue(disclosure.validate(event).safe());
        }
    }

    @Test
    void essentialLossDiagnosticRejectsUnsafeReconciliationIdentityBeforeFormatting() {
        UUID unsafeReconciliationId = UUID.fromString("00000000-0000-4000-8000-009876543210");

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> new LossReport(
                OpaqueIdentifierPolicy.generate(), SAFE_EVENT, NODE, unsafeReconciliationId,
                LossBasis.VERIFIED_NO_RECOVERABLE_COPY, NOW, NOW, 1, 1, DeliveryOutcome.ROLLED_BACK,
                java.util.Set.of(DeliveryOutcome.ROLLED_BACK)));

        assertFalse(failure.getMessage().contains(unsafeReconciliationId.toString()));
    }

    private static LogEvent restored(UUID eventId) {
        return LogEventFactory.restoreTrusted(eventId, NODE, NOW, LogSeverity.INFO, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private static LogEventCandidateDisclosureValidator.Candidate candidate(UUID eventId) {
        return new LogEventCandidateDisclosureValidator.Candidate(eventId, NODE, NOW, "INFO", "APPLICATION",
                "APPLICATION_EVENT", "APPLICATION_EVENT");
    }
}
