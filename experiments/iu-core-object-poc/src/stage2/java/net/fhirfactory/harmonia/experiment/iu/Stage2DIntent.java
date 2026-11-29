/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.List;
import java.util.UUID;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** A fixed logical operation on the existing transactional Pragmatosis record comparator. */
record Stage2DIntent(UUID operation, Position original, int attribute, boolean predecessorBound) {
    /** A comparator head whose SQL version agrees with the complete typed image. */
    record Position(long version, Pragmatosis value) {
        Position {
            if (version != value.state().sequence()) {
                throw new IllegalArgumentException("SQL version and typed sequence differ");
            }
        }

        static Position decode(UUID key, long version, byte[] body) {
            if (!(ObjectCodec.decodeObject(body) instanceof Pragmatosis value) || !key.equals(value.id())) {
                throw new IllegalArgumentException("Comparator returned a different typed identity");
            }
            return new Position(version, value);
        }
    }

    UUID key() { return original.value().id(); }

    /** The rebasable intent toggles a bit. A predecessor-bound intent requires the original version. */
    Pragmatosis applyTo(Position current) {
        if (!current.value().stable().equals(original.value().stable()) || current.version() < original.version()
                || (predecessorBound && current.version() != original.version())) {
            throw new IllegalArgumentException("Intent is invalid at the supplied predecessor");
        }
        int before = current.value().state().attributes().at(attribute);
        return new Change(operation, List.of(new Edit(attribute, before ^ 1)), false).apply(current.value());
    }

    Request request(Position current) {
        Row proposed = new Row(key(), ObjectCodec.encodeObject(applyTo(current)));
        return new Request(Op.ADVANCE_RECORD, key(), current.version(), List.of(proposed), List.of());
    }
}
