/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Closed-wire contract checks for protected database-independent control directives. */
class ControlDirectiveTest {
    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 protected halt directive round trips with exact authority epochs")
    void haltDirectiveRoundTrips() {
        ControlDirective original = new ControlDirective(UUID.randomUUID(), "Harmonia", "central-a",
                ControlDirective.Action.SYSTEM_HALT, 12, 8, 41,
                Instant.parse("2026-12-13T12:00:00Z"), "POSTGRESQL_PAIR_LOSS_CONFIRMED");

        assertEquals(original, ControlDirective.fromWireMap(original.toWireMap()));
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 unknown control directive fields fail closed")
    void unknownDirectiveFieldsAreRejected() {
        ControlDirective directive = new ControlDirective(UUID.randomUUID(), "Harmonia", "central-a",
                ControlDirective.Action.SYSTEM_HALT_CLEAR, 12, 9, 42,
                Instant.parse("2026-12-13T12:00:00Z"), "RECOVERY_VERIFIED");
        Map<String, Object> altered = new LinkedHashMap<>(directive.toWireMap());
        altered.put("permit", true);

        assertThrows(IllegalArgumentException.class, () -> ControlDirective.fromWireMap(altered));
    }
}