/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CorrectiveI2_06TemporalTest {
    @Test
    void leapSecondIntervalBeforeMidnightRemainsValidAndLexical() {
        FhirDateTime leap = new FhirDateTime("2016-12-31T23:59:60.500Z");
        Period interval = assertDoesNotThrow(() -> Period.of(leap,
                new FhirDateTime("2017-01-01T00:00:00.000Z")));

        assertEquals("2016-12-31T23:59:60.500Z", interval.start().value());
    }

    @Test
    void calendarPrecisionBoundsRejectReversedDatesAndLeapFractionsAreOrdered() {
        assertThrows(IllegalArgumentException.class,
                () -> Period.of(new FhirDateTime("2026-12-14"), new FhirDateTime("2026-12-13")));
        assertThrows(IllegalArgumentException.class,
                () -> Period.of(new FhirDateTime("2016-12-31T23:59:60.800Z"),
                        new FhirDateTime("2016-12-31T23:59:60.200Z")));
    }
}