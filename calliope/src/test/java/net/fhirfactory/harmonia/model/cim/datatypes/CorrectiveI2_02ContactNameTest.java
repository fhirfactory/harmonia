/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class CorrectiveI2_02ContactNameTest {
    @Test
    void contactNameComponentHasRepeatedListCardinality() {
        RecordComponent name = Arrays.stream(ExtendedContactDetail.class.getRecordComponents())
                .filter(component -> component.getName().equals("name"))
                .findFirst().orElseThrow();
        assertTrue(List.class.isAssignableFrom(name.getType()));
    }

    @Test
    void oneContactDetailRetainsMultipleNamesAndRejectsAnEmptyDetail() {
        HumanName official = new HumanName(NameUse.OFFICIAL, null, "Nguyen", List.of("Mai"),
                List.of(), List.of(), null);
        HumanName usual = new HumanName(NameUse.USUAL, "Mai N.", null, List.of(), List.of(), List.of(), null);
        ExtendedContactDetail detail = new ExtendedContactDetail(null,
                List.of(official, usual, official), List.of(), null, null, null);

        assertEquals(List.of(official, usual, official), detail.name());
        assertThrows(UnsupportedOperationException.class, () -> detail.name().add(usual));
        assertThrows(IllegalArgumentException.class,
                () -> new ExtendedContactDetail(null, List.of(), List.of(), null, null, null));
    }
}