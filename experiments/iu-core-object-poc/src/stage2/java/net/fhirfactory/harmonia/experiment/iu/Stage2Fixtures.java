/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.Row;

/** Reuses the Stage 1 fixtures and known-reference shapes without creating current-IU authority. */
final class Stage2Fixtures {
    enum Representation { TYPED, WHOLE, SPLIT, FACTS }

    enum Format {
        BINARY, XML;

        byte[] typed(CoreObject value) {
            return this == BINARY ? ObjectCodec.encodeObject(value) : Stage2Xml.encodeTyped(value);
        }

        CoreObject typed(byte[] bytes) {
            return this == BINARY ? ObjectCodec.decodeObject(bytes) : Stage2Xml.decodeTyped(bytes);
        }

        byte[] unit(InformationUnit unit) {
            return this == BINARY ? IuCodec.encodeUnit(unit) : Stage2Xml.encodeUnit(unit);
        }

        InformationUnit unit(byte[] bytes) {
            return this == BINARY ? IuCodec.decodeUnit(bytes) : Stage2Xml.decodeUnit(bytes);
        }
    }

    /** Exactly one Stage 1 value stored under its known immutable reference. */
    record Material(UUID id, CoreObject typed, InformationUnit unit) {
        static Material typed(UUID id, CoreObject value) { return new Material(id, value, null); }
        static Material unit(InformationUnit unit) { return new Material(unit.getId(), null, unit); }

        Row encode(Format format) {
            return new Row(id, unit == null ? format.typed(typed) : format.unit(unit));
        }
    }

    record Step(List<Material> additions, List<UUID> references, Pragmatosis value) {}
    record History(List<Material> initial, List<Step> changes, Step current) {}

    private Stage2Fixtures() {}

    /** Applies ordered fixture changes, retaining all produced documents for exact lookup. */
    static History history(Representation representation, int payload, int edits, int depth, long seed) {
        Fixtures rng = new Fixtures(seed);
        Pragmatosis value = rng.pragmatosis(payload, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
        UUID initialId = rng.id();
        UUID splitId = rng.id();
        IuRepresentations.Units units = representation == Representation.TYPED ? null
                : IuRepresentations.initial(IuRepresentations.Shape.valueOf(representation.name()), value, initialId, splitId);
        List<Material> initial = units == null ? List.of(Material.typed(initialId, value))
                : units.values().stream().map(Material::unit).toList();
        Step current = new Step(initial, initial.stream().map(Material::id).toList(), value);
        List<Step> steps = new ArrayList<>(depth);
        for (int i = 0; i < depth; i++) {
            Change proposed = rng.change(value, edits);
            UUID nextId = rng.id();
            Pragmatosis next = proposed.apply(value);
            if (value == next) {
                steps.add(new Step(List.of(), current.references(), value));
                continue;
            }
            if (units == null) {
                current = new Step(List.of(Material.typed(nextId, next)), List.of(nextId), next);
            } else {
                units = IuRepresentations.change(units, value, proposed, nextId);
                current = new Step(List.of(Material.unit(units.last())),
                        units.values().stream().map(InformationUnit::getId).toList(), next);
            }
            value = next;
            steps.add(current);
        }
        return new History(initial, List.copyOf(steps), current);
    }

    /** Completes reconstruction inside the caller's measured window. */
    static Pragmatosis restore(Representation representation, Format format, List<Row> rows) {
        if (representation == Representation.TYPED) {
            if (rows.size() != 1 || !(format.typed(rows.getFirst().body()) instanceof Pragmatosis value)) {
                throw new IllegalArgumentException("Expected a single typed Pragmatosis");
            }
            return value;
        }
        List<InformationUnit> values = new ArrayList<>(rows.size());
        for (Row row : rows) {
            InformationUnit unit = format.unit(row.body());
            if (!unit.getId().equals(row.id())) { throw new IllegalArgumentException("Stored IU identity mismatch"); }
            values.add(unit);
        }
        return IuRepresentations.restore(new IuRepresentations.Units(
                IuRepresentations.Shape.valueOf(representation.name()), values));
    }
}
