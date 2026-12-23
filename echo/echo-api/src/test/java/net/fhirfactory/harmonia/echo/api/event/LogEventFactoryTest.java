/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.event;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import org.junit.jupiter.api.Test;

/** Verifies that source event construction uses fixed host identity/time and a locally generated event identity. */
class LogEventFactoryTest {
    @Test
    void ordinarySourceApiCannotSupplyIdentifiersOrFreeText() throws Exception {
        assertEquals(0, LogEvent.class.getConstructors().length);
        var sourceMethod = LogEventFactory.class.getMethod("create", LogSeverity.class, LogComponent.class,
                LogOperation.class, LogClassification.class);

        assertArrayEquals(new Class<?>[]{LogSeverity.class, LogComponent.class, LogOperation.class,
                        LogClassification.class}, sourceMethod.getParameterTypes());
        assertTrue(Arrays.stream(LogEvent.class.getDeclaredFields())
                .noneMatch(field -> field.getType() == String.class || Throwable.class.isAssignableFrom(field.getType())));
    }

    @Test
    void createsTypedEventWithHostIdentityAndFreshEventIdentity() {
        UUID nodeId = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
        Instant occurredAt = Instant.parse("2026-12-09T20:08:00.123456789Z");
        LogEventFactory factory = new LogEventFactory(nodeId, Clock.fixed(occurredAt, ZoneOffset.UTC));

        LogEvent first = factory.create(LogSeverity.ERROR, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                LogClassification.APPLICATION_EVENT);
        LogEvent second = factory.create(LogSeverity.ERROR, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                LogClassification.APPLICATION_EVENT);

        assertEquals(nodeId, first.originatingNodeId());
        assertEquals(occurredAt.truncatedTo(java.time.temporal.ChronoUnit.MICROS), first.occurredAt());
        assertTrue(first.sourceCreated());
        assertNotEquals(first.eventId(), second.eventId());
        assertTrue(Arrays.stream(LogEvent.class.getDeclaredFields())
                .noneMatch(field -> field.getName().equals("correlationId")));
    }
}