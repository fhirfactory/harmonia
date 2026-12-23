/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.OffsetDateTime;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import org.junit.jupiter.api.Test;

class DatatypesTest {
    @Test
    void codingRequiresAUsableCodeAndRetainsOtherSuppliedFields() {
        Coding coding = new Coding("urn:example", "2026", "CAN_BE_FULFILLED", "Can be fulfilled");
        assertEquals("urn:example", coding.system());
        assertEquals("2026", coding.version());
        assertEquals("CAN_BE_FULFILLED", coding.code());
        assertEquals("Can be fulfilled", coding.display());
        assertThrows(IllegalArgumentException.class, () -> new Coding(null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new Coding(null, null, " ", null));
    }

    @Test
    void periodAllowsOpenBoundsAndRejectsReversedIntervals() {
        OffsetDateTime start = OffsetDateTime.parse("2026-12-13T08:00:00+11:00");
        OffsetDateTime end = OffsetDateTime.parse("2026-12-13T12:00:00+11:00");
        Period period = new Period(start, end);
        assertEquals(new net.fhirfactory.harmonia.model.cim.datatypes.FhirDateTime("2026-12-13T08:00:00+11:00"),
                period.start());
        assertEquals(new net.fhirfactory.harmonia.model.cim.datatypes.FhirDateTime("2026-12-13T12:00:00+11:00"),
                period.end());
        Period open = new Period(start, null);
        assertEquals(new net.fhirfactory.harmonia.model.cim.datatypes.FhirDateTime("2026-12-13T08:00:00+11:00"),
                open.start());
        assertNull(open.end());
        assertThrows(IllegalArgumentException.class, () -> new Period(end, start));
    }
}