/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Verify the release settings and fail activation before any dispatcher starts. */
class AuditTimingTest {
    @Test void explicitProfileAndInvalidOverrides() throws Exception {
        var profile = AuditTiming.supplied();
        assertEquals(63, profile.values().size());
        assertEquals(250, profile.dispatch().lowDelay().toMillis());
        assertEquals(128L << 20, profile.dispatch().queueBytes());
        assertThrows(UnsupportedOperationException.class, () -> profile.values().clear());
        try (var in = getClass().getResourceAsStream("/kleio-timing.xml")) {
            String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String first = xml.lines().skip(1).findFirst().orElseThrow();
            for (String invalid : new String[]{"", first + first, first.replace("ms", "s"),
                    first.replace("submission", "unknown"), first.replace("5000", "4500"),
                    first.replace("5000", "2147483648"), first.replace("5000", "-1")}) {
                var bytes = xml.replace(first, invalid).getBytes(StandardCharsets.UTF_8);
                assertThrows(IllegalArgumentException.class, () -> AuditTiming.read(new ByteArrayInputStream(bytes)));
            }
        }
    }
}
