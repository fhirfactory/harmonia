/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the empty extensible base and demonstrates subtype-owned immutable configuration. */
class ConfigurationObjectTest {

    @Test
    @DisplayName("CALLIOPE-CO-0001.01")
    void calliopeCO0001_01_baseInstancesAreIndependentAndHaveNoRequiredFields() {
        ConfigurationObject first = new ConfigurationObject();
        ConfigurationObject second = new ConfigurationObject();

        assertNotSame(first, second);
        assertEquals(ConfigurationObject.class, first.getClass());
        assertEquals(ConfigurationObject.class, second.getClass());
    }

    @Test
    @DisplayName("CALLIOPE-CO-0002.01")
    void calliopeCO0002_01_subtypeOwnsNestedDefensiveCopyAndImmutableExposure() {
        List<List<Integer>> input = new ArrayList<>();
        input.add(new ArrayList<>(List.of(3)));
        Limits limits = new Limits(input);
        input.get(0).set(0, 9);

        assertEquals(List.of(List.of(3)), limits.values());
        assertThrows(UnsupportedOperationException.class, () -> limits.values().get(0).add(4));
        assertThrows(UnsupportedOperationException.class, () -> limits.values().add(List.of(5)));
        assertEquals(List.of(List.of(3)), limits.values());
    }

    /** Test-owned configuration type demonstrates that immutability belongs to the subtype. */
    private static final class Limits extends ConfigurationObject {
        private final List<List<Integer>> values;

        private Limits(List<List<Integer>> values) {
            this.values = values.stream().map(List::copyOf).toList();
        }

        private List<List<Integer>> values() {
            return values;
        }
    }
}