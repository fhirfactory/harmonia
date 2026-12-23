/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import org.junit.jupiter.api.Test;

/** Exercises the closed, bounded and free-text-free Logging protocol representation. */
class LogWireCodecTest {
    private final LogWireCodec codec = new LogWireCodec();

    @Test
    void eventRoundTripsOnlyTypedPermittedFields() {
        LogEvent event = event();
        byte[] encoded = codec.encode(new LogEventMessage(event));

        LogWireMessage decoded = codec.decode(encoded);

        assertEquals(3, Byte.toUnsignedInt(encoded[4]));
        assertEquals(new LogEventMessage(event), decoded);
    }

    @Test
    void currentWireRepresentationDoesNotExposeTheRemovedCorrelationIdentity() {
        byte[] encoded = codec.encode(new LogEventMessage(event()));

        assertEquals(3, Byte.toUnsignedInt(encoded[4]));
        assertTrue(Arrays.stream(LogEvent.class.getDeclaredFields())
                .noneMatch(field -> field.getName().equals("correlationId")));
        assertTrue(Arrays.stream(LogEvent.class.getDeclaredMethods())
                .noneMatch(method -> method.getName().equals("correlationId")));
    }

    @Test
    void acknowledgementRoundTripsWithAcceptanceSemantics() {
        ApplicationAcknowledgement acknowledgement = new ApplicationAcknowledgement(
                UUID.randomUUID(), DeliveryDomain.SYNCHRONOUS, UUID.randomUUID(),
                Instant.parse("2026-12-09T20:08:00Z"), DeliveryOutcome.ACCEPTED);

        LogWireMessage decoded = codec.decode(codec.encode(new ApplicationAcknowledgementMessage(acknowledgement)));

        assertEquals(new ApplicationAcknowledgementMessage(acknowledgement), decoded);
    }

    @Test
    void signedEventAndAcknowledgementEnvelopesRoundTripBoundedProvenance() {
        LogEvent event = event();
        byte[] eventDigest = new byte[32];
        byte[] eventSignature = new byte[64];
        SignedLogEventMessage signedEvent = new SignedLogEventMessage(event.originatingNodeId(),
                DeliveryDomain.SYNCHRONOUS, event, eventDigest, eventSignature);
        SignedLogEventMessage decodedEvent = assertInstanceOf(SignedLogEventMessage.class,
                codec.decode(codec.encode(signedEvent)));
        assertEquals(signedEvent.signerNodeId(), decodedEvent.signerNodeId());
        assertEquals(signedEvent.domain(), decodedEvent.domain());
        assertEquals(signedEvent.event(), decodedEvent.event());
        assertArrayEquals(eventDigest, decodedEvent.contentDigest());
        assertArrayEquals(eventSignature, decodedEvent.signature());

        UUID centralNodeId = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
        ApplicationAcknowledgement acknowledgement = new ApplicationAcknowledgement(event.eventId(),
                DeliveryDomain.SYNCHRONOUS, centralNodeId, Instant.parse("2026-12-09T20:08:00Z"),
                DeliveryOutcome.ACCEPTED);
        byte[] ackDigest = new byte[32];
        byte[] ackSignature = new byte[64];
        SignedApplicationAcknowledgementMessage signedAcknowledgement =
                new SignedApplicationAcknowledgementMessage(centralNodeId, acknowledgement, ackDigest, ackSignature);
        SignedApplicationAcknowledgementMessage decodedAcknowledgement = assertInstanceOf(
                SignedApplicationAcknowledgementMessage.class, codec.decode(codec.encode(signedAcknowledgement)));
        assertEquals(acknowledgement, decodedAcknowledgement.acknowledgement());
        assertArrayEquals(ackDigest, decodedAcknowledgement.contentDigest());
        assertArrayEquals(ackSignature, decodedAcknowledgement.signature());
    }

    @Test
    void rejectsMissingOversizedAndTrailingPayloads() {
        assertThrows(IllegalArgumentException.class, () -> codec.decode(null));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(new byte[LogWireCodec.MAX_MESSAGE_BYTES + 1]));
        byte[] trailing = codec.encode(new LogEventMessage(event()));
        byte[] withTrailing = Arrays.copyOf(trailing, trailing.length + 1);
        assertThrows(IllegalArgumentException.class, () -> codec.decode(withTrailing));
    }

    @Test
    void rejectsUnsupportedWireVersionAndInvalidAcknowledgementOutcome() {
        byte[] unsupportedVersion = codec.encode(new LogEventMessage(event()));
        unsupportedVersion[4]++;
        assertThrows(IllegalArgumentException.class, () -> codec.decode(unsupportedVersion));

        assertThrows(IllegalArgumentException.class, () -> new ApplicationAcknowledgement(
                UUID.randomUUID(), DeliveryDomain.ASYNCHRONOUS, UUID.randomUUID(),
                Instant.parse("2026-12-09T20:08:00Z"),
                DeliveryOutcome.COMMITTED));
    }

    @Test
    void encodedMessageDoesNotCarryArbitraryMessageOrExceptionText() {
        LogWireMessage decoded = codec.decode(codec.encode(new LogEventMessage(event())));

        LogEvent restored = assertInstanceOf(LogEventMessage.class, decoded).event();
        assertFalse(restored.sourceCreated());
        assertEquals(List.of("eventId", "originatingNodeId", "occurredAt", "severity", "component", "operation",
                        "classification", "sourceCreated"),
                Arrays.stream(restored.getClass().getDeclaredFields()).filter(field -> !field.isSynthetic())
                        .map(field -> field.getName()).toList());
        assertTrue(Arrays.stream(restored.getClass().getDeclaredFields()).filter(field -> !field.isSynthetic())
                .noneMatch(component -> component.getType() == String.class
                        || Throwable.class.isAssignableFrom(component.getType())));
        assertEquals(LogClassification.APPLICATION_EVENT, restored.classification());
    }

    private static LogEvent event() {
        return new LogEventFactory(UUID.fromString("123e4567-e89b-42d3-a456-426614174001"),
                Clock.fixed(Instant.parse("2026-12-09T20:08:00Z"), ZoneOffset.UTC))
                .create(LogSeverity.ERROR, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                        LogClassification.APPLICATION_EVENT);
    }
}