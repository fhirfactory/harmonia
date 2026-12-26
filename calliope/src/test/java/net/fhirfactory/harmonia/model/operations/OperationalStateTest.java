/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the immutable actual-condition value and its exact status vocabulary. */
class OperationalStateTest {

    @Test
    @DisplayName("CALLIOPE-OS-0001.01")
    void calliopeOS0001_01_statusVocabularyAndValuesAreExact() {
        Set<String> expected = Set.of("UNKNOWN", "INITIALISING", "OPERATIONAL", "DEGRADED",
                "FAILED", "STOPPING", "STOPPED");
        Set<String> actual = Arrays.stream(OperationalStatusEnum.values())
                .map(Enum::name).collect(Collectors.toSet());

        assertEquals(expected, actual);
        for (OperationalStatusEnum status : OperationalStatusEnum.values()) {
            assertEquals(status, new OperationalState(status).status());
        }
    }

    @Test
    @DisplayName("CALLIOPE-OS-0002.01")
    void calliopeOS0002_01_recordEqualityHashAndTupleAreValueBased() throws Exception {
        OperationalState first = new OperationalState(OperationalStatusEnum.DEGRADED, "D1", "slow");
        OperationalState equal = new OperationalState(OperationalStatusEnum.DEGRADED, "D1", "slow");
        OperationalState changed = new OperationalState(OperationalStatusEnum.DEGRADED, "D1", "ready");

        assertEquals(first, equal);
        assertEquals(first.hashCode(), equal.hashCode());
        assertNotEquals(first, changed);
        assertEquals("D1", first.operationalStatusReason());
        assertEquals("slow", first.operationalStatusDescription());
        for (String component : Set.of("status", "operationalStatusReason", "operationalStatusDescription")) {
            int modifiers = OperationalState.class.getDeclaredField(component).getModifiers();
            assertTrue(Modifier.isPrivate(modifiers));
            assertTrue(Modifier.isFinal(modifiers));
        }
        assertEquals("slow", first.operationalStatusDescription());
    }

    @Test
    @DisplayName("CALLIOPE-OS-0003.01")
    void calliopeOS0003_01_bothConstructorsRejectMissingStatus() {
        assertThrows(NullPointerException.class, () -> new OperationalState(null));
        assertThrows(NullPointerException.class, () -> new OperationalState(null, "reason", "description"));
    }

    @Test
    @DisplayName("CALLIOPE-OS-0004.01")
    void calliopeOS0004_01_optionalStringsRemainIndependent() {
        OperationalState statusOnly = new OperationalState(OperationalStatusEnum.UNKNOWN);
        OperationalState reasonOnly = new OperationalState(OperationalStatusEnum.DEGRADED, "D1", null);
        OperationalState descriptionOnly = new OperationalState(OperationalStatusEnum.DEGRADED, null, "slow");

        assertNull(statusOnly.operationalStatusReason());
        assertNull(statusOnly.operationalStatusDescription());
        assertEquals("D1", reasonOnly.operationalStatusReason());
        assertNull(reasonOnly.operationalStatusDescription());
        assertNull(descriptionOnly.operationalStatusReason());
        assertEquals("slow", descriptionOnly.operationalStatusDescription());
    }
}