/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;

/** Seeded fixture generator. Benchmarks create data and operation identities before timing. */
final class Fixtures {
    static final long SEED = 20261128L;
    static final int ATTRIBUTES = 32;
    static final int REFERENCES = 4;
    private static final Instant ORIGIN = Instant.parse("2026-01-01T00:00:00Z");
    private final Random random;

    Fixtures(long seed) {
        random = new Random(seed);
    }

    UUID id() {
        return new UUID(random.nextLong(), random.nextLong());
    }

    CoreObject object(String kind, int payloadBytes, int attributes, int references) {
        return switch (kind) {
            case "pragma" -> new Pragma(id(), origin(), references(references), payload(payloadBytes));
            case "pragmatosis" -> pragmatosis(payloadBytes, attributes, references);
            case "parcel" -> new PetasosParcel(id(), id(), "destination-1", references(references),
                    payload(payloadBytes), Delivery.QUEUED);
            default -> throw new IllegalArgumentException("Unsupported fixture kind: " + kind);
        };
    }

    Pragmatosis pragmatosis(int payloadBytes, int attributes, int references) {
        Stable stable = new Stable(id(), origin(), id(), "receiver-1", references(references), payload(payloadBytes));
        int[] values = random.ints(attributes).toArray();
        return new Pragmatosis(stable, new State(0, id(), Attributes.copyOf(values)));
    }

    /** Changes the first N values without changing the complete logical object width. */
    Change change(Pragmatosis before, int count) {
        if (count < 0 || count > before.state().attributes().size()) {
            throw new IllegalArgumentException("Change count is outside the fixture");
        }
        List<Edit> edits = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            edits.add(new Edit(i, before.state().attributes().at(i) ^ 1));
        }
        return new Change(id(), edits, false);
    }

    /** Reconstructs a typed shell from already supplied immutable constructor inputs. */
    static CoreObject construct(CoreObject sample) {
        return switch (sample) {
            case Pragma p -> new Pragma(p.id(), p.provenance(), p.inputs(), p.payload());
            case Pragmatosis p -> new Pragmatosis(p.stable(), p.state());
            case PetasosParcel p -> new PetasosParcel(p.id(), p.correlation(), p.destination(), p.references(),
                    p.payload(), p.delivery());
        };
    }

    private Provenance origin() {
        return new Provenance(id(), ORIGIN);
    }

    private Payload payload(int length) {
        if (length < 0 || length > Wire.MAX_PAYLOAD) {
            throw new IllegalArgumentException("Payload size is outside the fixture bounds");
        }
        byte[] bytes = new byte[length];
        random.nextBytes(bytes);
        return new Payload(bytes);
    }

    private List<ExactReference> references(int count) {
        if (count < 0 || count > Wire.MAX_ITEMS) {
            throw new IllegalArgumentException("Reference count is outside the fixture bounds");
        }
        List<ExactReference> references = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            references.add(new ExactReference(id(), i + 1L));
        }
        return references;
    }
}
