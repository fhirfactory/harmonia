/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TemporalTest {
    @Test
    void dateRetainsYearMonthAndDayPrecision() {
        assertEquals(TemporalPrecision.YEAR, new FhirDate("2026").precision());
        assertEquals(TemporalPrecision.MONTH, new FhirDate("2026-03").precision());
        assertEquals(TemporalPrecision.DAY, new FhirDate("2026-03-31").precision());
        assertEquals(LocalDate.of(2026, 3, 31), new FhirDate("2026-03-31").toLocalDate().orElseThrow());
        assertTrue(new FhirDate("2026-03").toLocalDate().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new FhirDate("2026-02-30"));
        assertThrows(IllegalArgumentException.class, () -> new FhirDate("2026-13"));
        assertThrows(IllegalArgumentException.class, () -> new FhirDate("0000"));
        assertThrows(IllegalArgumentException.class, () -> new FhirDate("0000-01"));
        assertThrows(IllegalArgumentException.class, () -> new FhirDateTime("0000-01"));
    }

    @Test
    void dateTimeRetainsPartialDateFractionAndOffsetWithoutForcingInstant() {
        FhirDateTime month = new FhirDateTime("2026-03");
        FhirDateTime day = new FhirDateTime("2026-03-31");
        FhirDateTime precise = new FhirDateTime("2026-03-31T14:40:00.1200-05:30");

        assertEquals(TemporalPrecision.MONTH, month.precision());
        assertEquals(TemporalPrecision.DAY, day.precision());
        assertEquals("2026-03-31T14:40:00.1200-05:30", precise.value());
        assertEquals(TemporalPrecision.FRACTION, precise.precision());
        assertEquals(4, precise.fractionDigits());
        assertEquals(ZoneOffset.of("-05:30"), precise.offset().orElseThrow());
        assertEquals(OffsetDateTime.parse("2026-03-31T14:40:00.1200-05:30"),
                precise.toOffsetDateTime().orElseThrow());
        assertTrue(month.toOffsetDateTime().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new FhirDateTime("2026-02-30"));
        assertThrows(IllegalArgumentException.class, () -> new FhirDateTime("2026-03-31T14:40:00"));
        assertEquals("2026-03-31T14:40:60Z", new FhirDateTime("2026-03-31T14:40:60Z").value());
        assertTrue(new FhirDateTime("2026-03-31T14:40:60Z").toOffsetDateTime().isEmpty());
    }

    @Test
    void instantAndTimeKeepFractionAndLeapSecondLexicalDetails() {
        FhirInstant instant = new FhirInstant("2026-03-31T14:40:00.123456789-05:00");
        FhirTime time = new FhirTime("14:40:00.123456789");
        FhirTime overPreciseTime = new FhirTime("14:40:00.1234567890");
        FhirTime leapSecond = new FhirTime("23:59:60");

        assertEquals(TemporalPrecision.FRACTION, instant.precision());
        assertEquals(9, instant.fractionDigits());
        assertEquals(ZoneOffset.of("-05:00"), instant.offset());
        assertEquals(9, time.fractionDigits());
        assertEquals(LocalTime.of(14, 40, 0, 123456789), time.toLocalTime().orElseThrow());
        assertEquals(10, overPreciseTime.fractionDigits());
        assertTrue(overPreciseTime.toLocalTime().isEmpty());
        assertEquals("23:59:60", leapSecond.value());
        assertTrue(leapSecond.toLocalTime().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new FhirInstant("2026-03-31T14:40:00"));
        assertThrows(IllegalArgumentException.class, () -> new FhirTime("24:00:00"));
        assertThrows(IllegalArgumentException.class,
                () -> new FhirDateTime("2026-03-31T14:40:00+14:01"));
    }
}