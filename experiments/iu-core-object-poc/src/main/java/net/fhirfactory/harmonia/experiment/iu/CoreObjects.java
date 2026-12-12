/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Small immutable typed fixtures shared by every representation in the experiment. */
final class CoreObjects {
    private CoreObjects() {
    }

    /** A Core Object has an occurrence identity independent of any representing IU. */
    sealed interface CoreObject permits Pragma, Pragmatosis, PetasosParcel {
        UUID id();
    }

    /** The exact version of a governed input supplied by the fixture. */
    record ExactReference(UUID iuId, long version) {
        ExactReference {
            Objects.requireNonNull(iuId, "iuId");
            if (version < 1) {
                throw new IllegalArgumentException("An exact input reference requires a positive version");
            }
        }
    }

    /** Source provenance of the typed value, independent of the IU's capture context. */
    record Provenance(UUID source, Instant observedAt) {
        Provenance {
            Objects.requireNonNull(source, "source");
            Objects.requireNonNull(observedAt, "observedAt");
        }
    }

    /** Immutable byte value with content equality and defensive copies at both boundaries. */
    record Payload(byte[] bytes) {
        Payload {
            bytes = bytes.clone();
        }

        @Override
        public byte[] bytes() {
            return bytes.clone();
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Payload payload && Arrays.equals(bytes, payload.bytes);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(bytes);
        }
    }

    /** Immutable fixed-width state vector. Applying an equal edit reuses the old value. */
    static final class Attributes {
        private final int[] values;

        static Attributes copyOf(int[] values) {
            return new Attributes(values.clone());
        }

        private Attributes(int[] values) {
            if (values.length < 1 || values.length > Wire.MAX_ITEMS) {
                throw new IllegalArgumentException("Attribute count is outside the fixture bounds");
            }
            this.values = values;
        }

        int size() {
            return values.length;
        }

        int at(int index) {
            return values[index];
        }

        /** Validates indices before creating a copy so invalid changes leave both inputs intact. */
        Attributes apply(List<Edit> edits) {
            if (!edits.isEmpty() && edits.getLast().index() >= values.length) {
                throw new IllegalArgumentException("Change addresses an attribute outside the fixture");
            }
            int[] updated = null;
            for (Edit edit : edits) {
                if (values[edit.index()] != edit.value()) {
                    if (updated == null) {
                        updated = values.clone();
                    }
                    updated[edit.index()] = edit.value();
                }
            }
            return updated == null ? this : new Attributes(updated);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Attributes attributes && Arrays.equals(values, attributes.values);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(values);
        }
    }

    /** Predominantly immutable work origin with payload and exact inputs. */
    record Pragma(UUID id, Provenance provenance, List<ExactReference> inputs, Payload payload)
            implements CoreObject {
        Pragma {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(provenance, "provenance");
            Objects.requireNonNull(payload, "payload");
            inputs = List.copyOf(inputs);
        }
    }

    /** Stable identity and input context shared by all snapshots of one undertaking. */
    record Stable(UUID id, Provenance provenance, UUID originatingPragma, String receiver,
                  List<ExactReference> inputs, Payload payload) {
        Stable {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(provenance, "provenance");
            Objects.requireNonNull(originatingPragma, "originatingPragma");
            Objects.requireNonNull(receiver, "receiver");
            Objects.requireNonNull(payload, "payload");
            inputs = List.copyOf(inputs);
        }
    }

    /** Fixture operation sequence and attributes. The sequence is a typed payload field. */
    record State(long sequence, UUID operation, Attributes attributes) {
        State {
            if (sequence < 0) {
                throw new IllegalArgumentException("Negative typed state sequence");
            }
            Objects.requireNonNull(operation, "operation");
            Objects.requireNonNull(attributes, "attributes");
        }
    }

    /** Mixed stable context and frequently changing state for controlled mutation. */
    record Pragmatosis(Stable stable, State state) implements CoreObject {
        Pragmatosis {
            Objects.requireNonNull(stable, "stable");
            Objects.requireNonNull(state, "state");
        }

        @Override
        public UUID id() {
            return stable.id();
        }
    }

    /** By-value transport fixture with mutable delivery state represented as immutable copies. */
    record PetasosParcel(UUID id, UUID correlation, String destination, List<ExactReference> references,
                         Payload payload, Delivery delivery) implements CoreObject {
        PetasosParcel {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(correlation, "correlation");
            Objects.requireNonNull(destination, "destination");
            Objects.requireNonNull(payload, "payload");
            Objects.requireNonNull(delivery, "delivery");
            references = List.copyOf(references);
        }

        /** Creates a separate typed snapshot while retaining the envelope identity. */
        PetasosParcel withDelivery(Delivery next) {
            return new PetasosParcel(id, correlation, destination, references, payload, next);
        }
    }

    enum Delivery { QUEUED, DISPATCHED, ACKNOWLEDGED }

    /** One fixed-width attribute replacement. */
    record Edit(int index, int value) {
        Edit {
            if (index < 0) {
                throw new IllegalArgumentException("Attribute index must be non-negative");
            }
        }
    }

    /** Explicit operation with sorted unique edits and an optional non-attribute state transition. */
    record Change(UUID operation, List<Edit> edits, boolean recordTransition) {
        Change {
            Objects.requireNonNull(operation, "operation");
            edits = List.copyOf(edits);
            int previous = -1;
            for (Edit edit : edits) {
                if (edit.index() <= previous) {
                    throw new IllegalArgumentException("Edits must have strictly increasing indices");
                }
                previous = edit.index();
            }
        }

        /** Equal values with no separate transition leave the original typed state untouched. */
        Pragmatosis apply(Pragmatosis before) {
            Attributes updated = before.state().attributes().apply(edits);
            if (updated == before.state().attributes() && !recordTransition) {
                return before;
            }
            return new Pragmatosis(before.stable(),
                    new State(Math.incrementExact(before.state().sequence()), operation, updated));
        }
    }
}
