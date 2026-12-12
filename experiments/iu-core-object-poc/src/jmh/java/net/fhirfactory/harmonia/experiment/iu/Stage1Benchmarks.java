/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.Warmup;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Shape;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Units;

/**
 * Measures named Java boundaries with seeded, pre-generated inputs.
 * Returned values escape to JMH's consumer. Setup and fixture generation are outside timing.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(3)
@Warmup(iterations = 5, time = 10)
@Measurement(iterations = 5, time = 10)
public class Stage1Benchmarks {
    /** Stable typed and encoded starting values used by the isolated codec probes. */
    @org.openjdk.jmh.annotations.State(Scope.Thread)
    public static class ObjectInput {
        @Param({"pragma", "pragmatosis", "parcel"})
        public String kind;

        @Param({"1024", "4096", "32768"})
        public int payloadBytes;

        CoreObject typed;
        UUID iuId;
        InformationUnit unit;
        byte[] typedBytes;
        byte[] unitBytes;

        /** Prepare the same logical object for the direct and enveloped cases. */
        @Setup
        public void prepare() {
            Fixtures fixtures = new Fixtures(Fixtures.SEED);
            typed = fixtures.object(kind, payloadBytes, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
            iuId = fixtures.id();
            typedBytes = ObjectCodec.encodeObject(typed);
            unit = IuRepresentations.whole(typed, iuId);
            unitBytes = IuCodec.encodeUnit(unit);
        }
    }

    /** One repeatable transition from a known typed and IU starting state. */
    @org.openjdk.jmh.annotations.State(Scope.Thread)
    public static class MutationInput {
        @Param({"TYPED", "WHOLE", "SPLIT", "FACTS"})
        public String representation;

        @Param({"0", "1", "4", "32"})
        public int edits;

        @Param({"1024", "4096", "32768"})
        public int payloadBytes;

        Pragmatosis before;
        Pragmatosis after;
        Change operation;
        UUID nextId;
        Units units;
        Units updated;

        /** Use equivalent values and IDs even when an arm does not allocate an IU. */
        @Setup
        public void prepare() {
            Fixtures fixtures = new Fixtures(Fixtures.SEED);
            before = fixtures.pragmatosis(payloadBytes, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
            operation = fixtures.change(before, edits);
            after = operation.apply(before);
            UUID first = fixtures.id();
            UUID second = fixtures.id();
            nextId = fixtures.id();
            if (!representation.equals("TYPED")) {
                units = IuRepresentations.initial(Shape.valueOf(representation), before, first, second);
                updated = IuRepresentations.change(units, before, operation, nextId);
            }
        }
    }

    /** History construction occurs once per trial. The timed operation reads the exact supplied state. */
    @org.openjdk.jmh.annotations.State(Scope.Thread)
    public static class HistoryInput {
        @Param({"TYPED", "WHOLE", "SPLIT", "FACTS"})
        public String representation;

        @Param({"0", "1", "10", "100"})
        public int depth;

        @Param({"4096"})
        public int payloadBytes;

        Units units;
        byte[] typedBytes;

        /** Build the same sequence of one-attribute changes for each representation. */
        @Setup
        public void prepare() {
            Fixtures fixtures = new Fixtures(Fixtures.SEED);
            Pragmatosis value = fixtures.pragmatosis(payloadBytes, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
            UUID first = fixtures.id();
            UUID second = fixtures.id();
            if (!representation.equals("TYPED")) {
                units = IuRepresentations.initial(Shape.valueOf(representation), value, first, second);
            }
            for (int i = 0; i < depth; i++) {
                Change step = fixtures.change(value, 1);
                UUID next = fixtures.id();
                if (units != null) {
                    units = IuRepresentations.change(units, value, step, next);
                }
                value = step.apply(value);
            }
            typedBytes = ObjectCodec.encodeObject(value);
        }
    }

    /** Builds the typed object from supplied immutable constructor inputs. */
    @Benchmark
    public Object constructTyped(ObjectInput input) {
        return Fixtures.construct(input.typed);
    }

    /** Includes typed encoding, source relationships and construction through Calliope. */
    @Benchmark
    public Object encapsulateWhole(ObjectInput input) {
        return IuRepresentations.whole(input.typed, input.iuId);
    }

    /** Builds through Calliope with typed bytes and relationships already present. */
    @Benchmark
    public Object buildEnvelope(ObjectInput input) {
        return IuCodec.unit(input.iuId, IuCodec.Kind.WHOLE, input.typedBytes,
                input.unit.getMetadata().getRelationships().getRelationships());
    }

    @Benchmark
    public Object encodeTyped(ObjectInput input) {
        return ObjectCodec.encodeObject(input.typed);
    }

    @Benchmark
    public Object decodeTyped(ObjectInput input) {
        return ObjectCodec.decodeObject(input.typedBytes);
    }

    @Benchmark
    public Object encodeEnvelope(ObjectInput input) {
        return IuCodec.encodeUnit(input.unit);
    }

    @Benchmark
    public Object decodeEnvelope(ObjectInput input) {
        return IuCodec.decodeUnit(input.unitBytes);
    }

    /** Starts at a Calliope IU that is already in memory. */
    @Benchmark
    public Object reconstructWhole(ObjectInput input) {
        return IuRepresentations.restoreWhole(input.unit);
    }

    /** Applies a typed change and builds whatever representation the selected arm needs. */
    @Benchmark
    public Object mutate(MutationInput input) {
        return input.units == null ? input.operation.apply(input.before)
                : IuRepresentations.change(input.units, input.before, input.operation, input.nextId);
    }

    /** Encodes only the newly produced value. A no-op writes no bytes. */
    @Benchmark
    public Object encodeMutation(MutationInput input) {
        if (input.after == input.before) {
            return input.before;
        }
        return input.updated == null ? ObjectCodec.encodeObject(input.after)
                : IuCodec.encodeUnit(input.updated.last());
    }

    /** Reconstructs from the current typed image or already materialised known IUs. */
    @Benchmark
    public Object reconstructHistory(HistoryInput input) {
        return input.units == null ? ObjectCodec.decodeObject(input.typedBytes)
                : IuRepresentations.restore(input.units);
    }
}
