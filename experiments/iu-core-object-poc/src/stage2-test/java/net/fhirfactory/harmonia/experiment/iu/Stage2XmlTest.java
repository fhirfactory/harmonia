/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.nio.charset.StandardCharsets;
import java.util.List;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Fixtures.*;
import static org.junit.jupiter.api.Assertions.*;

/** The XML profile preserves the same typed fields, IU identity, exact inputs and links as the binary profile. */
class Stage2XmlTest {
    @ParameterizedTest
    @ValueSource(strings = {"pragma", "pragmatosis", "parcel"})
    void typedAndWholeWireRoundTrip(String name) {
        var rng = new Fixtures(Fixtures.SEED);
        var typed = rng.object(name, 1024, 32, 4);
        var unit = IuRepresentations.whole(typed, rng.id());
        assertEquals(typed, Stage2Xml.decodeTyped(Stage2Xml.encodeTyped(typed)));
        assertEquals(unit, Stage2Xml.decodeUnit(Stage2Xml.encodeUnit(unit)));
        assertArrayEquals(Stage2Xml.encodeUnit(unit), Stage2Xml.encodeUnit(unit));
    }

    @ParameterizedTest
    @EnumSource(Representation.class)
    void preservesTheSameHistoryAndReconstructionAcrossFormats(Representation representation) {
        var history = history(representation, 512, 4, 10, Fixtures.SEED);
        var material = new java.util.HashMap<java.util.UUID, Material>();
        history.initial().forEach(value -> material.put(value.id(), value));
        history.changes().forEach(step -> step.additions().forEach(value -> material.put(value.id(), value)));
        for (Format format : Format.values()) {
            var rows = history.current().references().stream().map(id -> material.get(id).encode(format)).toList();
            assertEquals(history.current().value(), restore(representation, format, rows));
        }
    }

    @Test
    void rejectsUnsupportedWireVersionAndDoctype() {
        assertThrows(IllegalArgumentException.class, () -> Stage2Xml.decodeTyped(
                "<stage2 version='99'/>".getBytes(StandardCharsets.UTF_8)));
        assertThrows(IllegalArgumentException.class, () -> Stage2Xml.decodeTyped(
                "<!DOCTYPE stage2 [<!ENTITY lab 'outside-profile'>]><stage2 version='1'>&lab;</stage2>"
                        .getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void establishedManagedRevisionCannotBeSilentlyDropped() {
        var rng = new Fixtures(Fixtures.SEED);
        var unit = IuRepresentations.whole(rng.object("pragma", 64, 32, 0), rng.id())
                .withPersistenceLifecycle(PersistenceLifecycleMetadata.notEstablished().withManagedRevision(8));
        assertThrows(IllegalArgumentException.class, () -> Stage2Xml.encodeUnit(unit));
    }

    @Test
    void rejectsAStoredIdentityThatDoesNotMatchTheWireIdentity() {
        var rng = new Fixtures(Fixtures.SEED);
        var history = history(Representation.WHOLE, 64, 1, 1, Fixtures.SEED);
        byte[] wire = history.current().additions().getFirst().encode(Format.XML).body();
        assertThrows(IllegalArgumentException.class, () -> restore(Representation.WHOLE, Format.XML,
                List.of(new Stage2Protocol.Row(rng.id(), wire))));
    }
}
