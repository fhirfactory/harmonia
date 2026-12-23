/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CorrectiveI2_06LeapPrecisionTest {
    @Test
    void leapAndOrdinarySecondsUseTheirFullEndPrecision() {
        Period leapOverlap = assertDoesNotThrow(() -> interval(
                "2016-12-31T23:59:60.550Z", "2016-12-31T23:59:60.5Z"));
        assertEquals("2016-12-31T23:59:60.550Z", leapOverlap.start().value());
        assertEquals("2016-12-31T23:59:60.5Z", leapOverlap.end().value());

        assertDoesNotThrow(() -> interval("2016-12-31T23:59:59.550Z", "2016-12-31T23:59:59.5Z"));
        assertDoesNotThrow(() -> interval("2016-12-31T23:59:59.950Z", "2016-12-31T23:59:60.0Z"));
        assertDoesNotThrow(() -> interval("2016-12-31T23:59:60.550Z", "2017-01-01T00:00:00.000Z"));
        assertDoesNotThrow(() -> interval("2016-12-31T23:59:60.550Z", "2017-01-01T10:59:60.5+11:00"));
    }

    @Test
    void leapSecondCannotBeOrderedInsideThePrecedingSecondOrAfterMidnight() {
        assertThrows(IllegalArgumentException.class,
                () -> interval("2016-12-31T23:59:60.550Z", "2016-12-31T23:59:59.999999999Z"));
        assertThrows(IllegalArgumentException.class,
                () -> interval("2016-12-31T23:59:60Z", "2016-12-31T23:59:59Z"));
        assertThrows(IllegalArgumentException.class,
                () -> interval("2017-01-01T00:00:00Z", "2016-12-31T23:59:60.999Z"));
        assertThrows(IllegalArgumentException.class,
                () -> interval("2016-12-31T23:59:60.600Z", "2016-12-31T23:59:60.5Z"));
        assertThrows(IllegalArgumentException.class,
                () -> interval("2016-12-31T23:59:60Z", "2016-12-31T23:59:59.999999999Z"));
    }

    @Test
    void dateOnlyAndMixedPrecisionBoundariesRetainTheirPolicies() {
        assertDoesNotThrow(() -> interval("2024-02-29", "2024-02"));
        assertThrows(IllegalArgumentException.class, () -> interval("2026-12-14", "2026-12-13"));

        Period mixed = assertDoesNotThrow(() -> interval("2026-12-14T11:59:59.999Z", "2026-12-13"));
        assertEquals("2026-12-14T11:59:59.999Z", mixed.start().value());
        assertThrows(IllegalArgumentException.class,
                () -> interval("2026-12-14T12:00:00Z", "2026-12-13"));

        Period partial = assertDoesNotThrow(() -> interval("2024", "2024-01-01T00:00:00.1200+11:00"));
        assertEquals("2024", partial.start().value());
        assertEquals("2024-01-01T00:00:00.1200+11:00", partial.end().value());
    }

    @Test
    void fractionalBoundariesRemainExactBeyondNanosecondPrecision() {
        assertDoesNotThrow(() -> interval("2024-01-01T00:00:00.123456789012Z",
                "2024-01-01T00:00:00.12345678902Z"));
        assertThrows(IllegalArgumentException.class,
                () -> interval("2024-01-01T00:00:00.12345678903Z",
                        "2024-01-01T00:00:00.12345678902Z"));
    }

    private static Period interval(String start, String end) {
        return Period.of(new FhirDateTime(start), new FhirDateTime(end));
    }
}