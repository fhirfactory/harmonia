/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationComponent;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Verifies structural compatibility, identity publication and the optional naming convention. */
@Timeout(5)
class SoftwareComponentTest {
    private static final Topic CONCEPT = Topic.builder().addEntry("Concept", "Processor").build();
    private static final Topic ROLE = Topic.builder().addEntry("Role", "Receiver", "v1").build();
    private static final Topic INSTANCE = ComponentInstanceTopics.create(ROLE);

    @Test
    void directConstructionPreservesStructuralSemantics() {
        var first = new SoftwareComponent(CONCEPT, ROLE, INSTANCE);
        var second = new SoftwareComponent(CONCEPT, ROLE, ComponentInstanceTopics.create(ROLE));
        ApplicationComponent structure = first;
        assertTrue(structure.children().isEmpty());
        assertTrue(structure.localIdentifiers().isEmpty());
        structure.validate();
        assertSame(CONCEPT, first.getComponentConcept());
        assertSame(ROLE, first.getComponentRole());
        assertSame(INSTANCE, first.getComponentInstance());
        assertNotEquals(INSTANCE, second.getComponentInstance());
        assertThrows(NullPointerException.class, () -> new SoftwareComponent(null, ROLE, INSTANCE));
        assertThrows(NullPointerException.class, () -> new SoftwareComponent(CONCEPT, null, INSTANCE));
        assertThrows(NullPointerException.class, () -> new SoftwareComponent(CONCEPT, ROLE, null));
        assertThrows(NullPointerException.class, () -> new SoftwareComponentConfiguration(null));
        assertSame(ROLE, new SoftwareComponentConfiguration(ROLE).getComponentRole());
    }

    private static final class Deferred extends SoftwareComponent {
        boolean attempt(CyclicBarrier start, Topic concept, Topic role, Topic instance) throws Exception {
            start.await(2, TimeUnit.SECONDS);
            try {
                establishIdentity(concept, role, instance);
                return true;
            } catch (IllegalStateException lost) {
                return false;
            }
        }
    }

    @Test
    void concurrentEstablishmentPublishesExactlyOneCompleteTuple() throws Exception {
        var value = new Deferred();
        assertThrows(NullPointerException.class, () -> value.establishIdentity(CONCEPT, ROLE, null));
        assertThrows(IllegalStateException.class, value::getComponentConcept);
        assertThrows(IllegalStateException.class, value::getComponentRole);
        assertThrows(IllegalStateException.class, value::getComponentInstance);
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> value.attempt(start, CONCEPT, ROLE, INSTANCE));
            var second = pool.submit(() -> value.attempt(start, ROLE, INSTANCE, CONCEPT));
            boolean won = first.get(3, TimeUnit.SECONDS);
            assertNotEquals(won, second.get(3, TimeUnit.SECONDS));
            assertThrows(IllegalStateException.class, () -> value.establishIdentity(ROLE, ROLE, ROLE));
            assertSame(won ? CONCEPT : ROLE, value.getComponentConcept());
            assertSame(won ? ROLE : INSTANCE, value.getComponentRole());
            assertSame(won ? INSTANCE : CONCEPT, value.getComponentInstance());
        }
    }

    @Test
    void everyContextSubsetPreservesVersionsAndEndsInLocalUuid() {
        assertEquals(ROLE.getCanonicalNameWithVersion(), INSTANCE.getParent().getCanonicalNameWithVersion());
        assertUuid(INSTANCE);
        String[] keys = {"Site", "Node", "Platform", "Pod"};
        for (int mask = 0; mask < 16; mask++) {
            String[] values = new String[4];
            var expected = Topic.builder().addEntry("Role", "Receiver", "v1");
            for (int i = 0; i < 4; i++) {
                if ((mask & (1 << i)) != 0) {
                    values[i] = "location" + i;
                    expected.addEntry(keys[i], values[i]);
                }
            }
            Topic instance = ComponentInstanceTopics.create(ROLE, values[0], values[1], values[2], values[3]);
            assertEquals(expected.build().getCanonicalNameWithVersion(), instance.getParent().getCanonicalNameWithVersion());
            assertUuid(instance);
        }
    }

    private static void assertUuid(Topic instance) {
        assertTrue(instance.getRelativeName().matches("Instance=[A-Za-z0-9_-]{22}"));
        var bytes = ByteBuffer.wrap(Base64.getUrlDecoder().decode(instance.getFriendlyName()));
        assertEquals(16, bytes.remaining());
        var uuid = new UUID(bytes.getLong(), bytes.getLong());
        assertEquals(4, uuid.version());
        assertEquals(2, uuid.variant());
    }
}
