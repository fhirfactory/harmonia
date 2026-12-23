/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.provenance;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import org.junit.jupiter.api.Test;

/** Pins the historical v2 signature representation captured from the verified Candidate 004 codec. */
class LegacyLogEventSignedContentTest {
    private static final byte[] CANDIDATE_004_V2_EVENT = HexFormat.of().parseHex(
            "4543484f0201223e4567e89b42d3a456426614174001123e4567e89b42d3a456"
                    + "426614174001000000006b19b520075bcd150004494e464f000b4150504c4943"
                    + "4154494f4e00114150504c49434154494f4e5f4556454e5400114150504c4943"
                    + "4154494f4e5f4556454e54323e4567e89b42d3a456426614174001");

    @Test
    void preservesTheExactCandidate004V2SignedEventBytes() {
        LogEvent event = LogEventFactory.restoreTrusted(
                UUID.fromString("223e4567-e89b-42d3-a456-426614174001"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174001"),
                Instant.parse("2026-12-09T20:08:00.123456789Z"), LogSeverity.INFO, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertArrayEquals(CANDIDATE_004_V2_EVENT, LegacyLogEventSignedContent.encode(event,
                UUID.fromString("323e4567-e89b-42d3-a456-426614174001")));
    }
}