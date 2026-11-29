/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.Wire.*;

/** Shared versioned binary codec for typed payloads, independent of the enclosing IU. */
final class ObjectCodec {
    private static final int VERSION = 1;
    private static final int PRAGMA = 1;
    private static final int PRAGMATOSIS = 2;
    private static final int PARCEL = 3;
    private static final int STABLE = 4;
    private static final int STATE = 5;
    private static final int FACT = 6;

    private ObjectCodec() {
    }

    /** Known-reference state part. The referenced IU is supplied separately by the caller. */
    record StatePart(UUID objectId, UUID stableUnitId, State state) {
        StatePart {
            Objects.requireNonNull(objectId, "objectId");
            Objects.requireNonNull(stableUnitId, "stableUnitId");
            Objects.requireNonNull(state, "state");
        }
    }

    /** An immutable ordered change, referring to an exact immutable fixture IU by ID. */
    record Fact(UUID objectId, UUID predecessor, long expectedSequence, Change change) {
        Fact {
            Objects.requireNonNull(objectId, "objectId");
            Objects.requireNonNull(predecessor, "predecessor");
            Objects.requireNonNull(change, "change");
            if (expectedSequence < 0) {
                throw new IllegalArgumentException("Negative predecessor sequence");
            }
        }
    }

    /** Writes the same complete typed image for the Java baseline and whole-object IU. */
    static byte[] encodeObject(CoreObject object) {
        return encode(output -> {
            output.writeByte(VERSION);
            switch (object) {
                case Pragma pragma -> {
                    output.writeByte(PRAGMA);
                    writeUuid(output, pragma.id());
                    writeProvenance(output, pragma.provenance());
                    writeReferences(output, pragma.inputs());
                    writeBytes(output, pragma.payload().bytes(), MAX_PAYLOAD);
                }
                case Pragmatosis pragmatosis -> {
                    output.writeByte(PRAGMATOSIS);
                    writeStable(output, pragmatosis.stable());
                    writeState(output, pragmatosis.state());
                }
                case PetasosParcel parcel -> {
                    output.writeByte(PARCEL);
                    writeUuid(output, parcel.id());
                    writeUuid(output, parcel.correlation());
                    output.writeUTF(parcel.destination());
                    writeReferences(output, parcel.references());
                    writeBytes(output, parcel.payload().bytes(), MAX_PAYLOAD);
                    output.writeByte(parcel.delivery().ordinal());
                }
            }
        });
    }

    /** Interprets a complete typed image, rejecting unsupported kinds and versions. */
    static CoreObject decodeObject(byte[] bytes) {
        return decode(bytes, input -> {
            requireHeader(input, VERSION);
            return switch (input.readUnsignedByte()) {
                case PRAGMA -> new Pragma(readUuid(input), readProvenance(input), readReferences(input),
                        new Payload(readBytes(input, MAX_PAYLOAD)));
                case PRAGMATOSIS -> new Pragmatosis(readStable(input), readState(input));
                case PARCEL -> readParcel(input);
                default -> throw new IllegalArgumentException("Unsupported complete typed object");
            };
        });
    }

    static byte[] encodeStable(Stable stable) {
        return encodePart(STABLE, output -> writeStable(output, stable));
    }

    static Stable decodeStable(byte[] bytes) {
        return decodePart(bytes, STABLE, ObjectCodec::readStable);
    }

    static byte[] encodeStatePart(StatePart state) {
        return encodePart(STATE, output -> {
            writeUuid(output, state.objectId());
            writeUuid(output, state.stableUnitId());
            writeState(output, state.state());
        });
    }

    static StatePart decodeStatePart(byte[] bytes) {
        return decodePart(bytes, STATE, input -> new StatePart(readUuid(input), readUuid(input), readState(input)));
    }

    static byte[] encodeFact(Fact fact) {
        return encodePart(FACT, output -> {
            writeUuid(output, fact.objectId());
            writeUuid(output, fact.predecessor());
            output.writeLong(fact.expectedSequence());
            writeUuid(output, fact.change().operation());
            output.writeBoolean(fact.change().recordTransition());
            output.writeInt(fact.change().edits().size());
            for (Edit edit : fact.change().edits()) {
                output.writeInt(edit.index());
                output.writeInt(edit.value());
            }
        });
    }

    static Fact decodeFact(byte[] bytes) {
        return decodePart(bytes, FACT, input -> {
            UUID objectId = readUuid(input);
            UUID predecessor = readUuid(input);
            long sequence = input.readLong();
            UUID operation = readUuid(input);
            boolean recordTransition = input.readBoolean();
            int count = count(input, MAX_ITEMS);
            List<Edit> edits = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                edits.add(new Edit(input.readInt(), input.readInt()));
            }
            return new Fact(objectId, predecessor, sequence, new Change(operation, edits, recordTransition));
        });
    }

    private static byte[] encodePart(int tag, Write write) {
        return encode(output -> {
            output.writeByte(VERSION);
            output.writeByte(tag);
            write.accept(output);
        });
    }

    private static <T> T decodePart(byte[] bytes, int tag, Read<T> read) {
        return decode(bytes, input -> {
            requireHeader(input, VERSION);
            requireHeader(input, tag);
            return read.apply(input);
        });
    }

    private static PetasosParcel readParcel(DataInputStream input) throws IOException {
        UUID id = readUuid(input);
        UUID correlation = readUuid(input);
        String destination = input.readUTF();
        List<ExactReference> references = readReferences(input);
        Payload payload = new Payload(readBytes(input, MAX_PAYLOAD));
        int delivery = input.readUnsignedByte();
        if (delivery >= Delivery.values().length) {
            throw new IllegalArgumentException("Unsupported Parcel delivery state");
        }
        return new PetasosParcel(id, correlation, destination, references, payload, Delivery.values()[delivery]);
    }

    private static void writeStable(DataOutputStream output, Stable stable) throws IOException {
        writeUuid(output, stable.id());
        writeProvenance(output, stable.provenance());
        writeUuid(output, stable.originatingPragma());
        output.writeUTF(stable.receiver());
        writeReferences(output, stable.inputs());
        writeBytes(output, stable.payload().bytes(), MAX_PAYLOAD);
    }

    private static Stable readStable(DataInputStream input) throws IOException {
        return new Stable(readUuid(input), readProvenance(input), readUuid(input), input.readUTF(),
                readReferences(input), new Payload(readBytes(input, MAX_PAYLOAD)));
    }

    private static void writeState(DataOutputStream output, State state) throws IOException {
        output.writeLong(state.sequence());
        writeUuid(output, state.operation());
        output.writeInt(state.attributes().size());
        for (int i = 0; i < state.attributes().size(); i++) {
            output.writeInt(state.attributes().at(i));
        }
    }

    private static State readState(DataInputStream input) throws IOException {
        long sequence = input.readLong();
        UUID operation = readUuid(input);
        int[] values = new int[count(input, MAX_ITEMS)];
        for (int i = 0; i < values.length; i++) {
            values[i] = input.readInt();
        }
        return new State(sequence, operation, Attributes.copyOf(values));
    }

    private static void writeProvenance(DataOutputStream output, Provenance value) throws IOException {
        writeUuid(output, value.source());
        output.writeLong(value.observedAt().getEpochSecond());
        output.writeInt(value.observedAt().getNano());
    }

    private static Provenance readProvenance(DataInputStream input) throws IOException {
        UUID source = readUuid(input);
        long seconds = input.readLong();
        int nanos = input.readInt();
        if (nanos < 0 || nanos >= 1_000_000_000) {
            throw new IllegalArgumentException("Invalid nanosecond field");
        }
        return new Provenance(source, Instant.ofEpochSecond(seconds, nanos));
    }

    private static void writeReferences(DataOutputStream output, List<ExactReference> references) throws IOException {
        if (references.size() > MAX_ITEMS) {
            throw new IllegalArgumentException("Too many exact references");
        }
        output.writeInt(references.size());
        for (ExactReference reference : references) {
            writeUuid(output, reference.iuId());
            output.writeLong(reference.version());
        }
    }

    private static List<ExactReference> readReferences(DataInputStream input) throws IOException {
        int size = count(input, MAX_ITEMS);
        List<ExactReference> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new ExactReference(readUuid(input), input.readLong()));
        }
        return values;
    }
}
