/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused startup-policy tests for explicit byte units, default behavior, and fail-closed XML validation. */
class KleioPersistenceStartupConfigurationTest {
    /** The assigned module resource sets no extra inline-byte bound. */
    @Test
    @DisplayName("Startup default is no additional application Content limit")
    void defaultConfigurationImposesNoAdditionalLimit() {
        KleioPersistenceStartupConfiguration configuration = KleioPersistenceStartupConfiguration.loadDefault();

        assertEquals(0, configuration.maximumInlineContentBytes());
        assertTrue(configuration.allowsInlineContentBytes(Integer.MAX_VALUE));
    }

    /** A positive configured byte count accepts the complete boundary and rejects the next byte. */
    @Test
    @DisplayName("A positive configured byte limit rejects whole values beyond the boundary")
    void positiveLimitIsInclusiveAndNeverTruncates() {
        KleioPersistenceStartupConfiguration configuration = configuration(
                "<maximumInlineContentBytes>6</maximumInlineContentBytes>");

        assertTrue(configuration.allowsInlineContentBytes(6));
        assertFalse(configuration.allowsInlineContentBytes(7));
        assertThrows(IllegalArgumentException.class, () -> configuration.allowsInlineContentBytes(-1));
    }

    /** Invalid, duplicate or unknown settings must not silently revert to the unbounded default. */
    @Test
    @DisplayName("Startup parser fails closed for invalid and ambiguous limit settings")
    void invalidConfigurationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> configuration(
                "<maximumInlineContentBytes>-1</maximumInlineContentBytes>"));
        assertThrows(IllegalArgumentException.class, () -> configuration(
                "<maximumInlineContentBytes>six</maximumInlineContentBytes>"));
        assertThrows(IllegalArgumentException.class, () -> configuration(
                "<maximumInlineContentBytes>1</maximumInlineContentBytes>"
                        + "<maximumInlineContentBytes>2</maximumInlineContentBytes>"));
        assertThrows(IllegalArgumentException.class, () -> configuration("<unknownOption>1</unknownOption>"));
    }

    /** DTD and external entity processing are prohibited even for operator-supplied startup XML. */
    @Test
    @DisplayName("Startup parser prohibits DTD and external-entity processing")
    void externalEntitiesAreRejected() {
        String xxe = "<?xml version=\"1.0\"?><!DOCTYPE kleio-persistence-startup "
                + "[<!ENTITY x SYSTEM 'file:///etc/passwd'>]>"
                + "<kleio-persistence-startup version=\"1\"><maximumInlineContentBytes>&x;</maximumInlineContentBytes>"
                + "</kleio-persistence-startup>";

        assertThrows(IllegalArgumentException.class, () -> KleioPersistenceStartupConfiguration.fromXml(
                new ByteArrayInputStream(xxe.getBytes(StandardCharsets.UTF_8))));
    }

    /** Parses one supplied XML body under the same root/version envelope as the module resource. */
    private static KleioPersistenceStartupConfiguration configuration(String body) {
        String document = "<kleio-persistence-startup version=\"1\">" + body
                + "</kleio-persistence-startup>";
        return KleioPersistenceStartupConfiguration.fromXml(
                new ByteArrayInputStream(document.getBytes(StandardCharsets.UTF_8)));
    }
}