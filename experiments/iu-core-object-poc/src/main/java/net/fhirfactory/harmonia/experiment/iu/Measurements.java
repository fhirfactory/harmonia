/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.ref.Reference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Shape;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Units;

/** Non-timed wire-size census and isolated JVM retained-heap probes. */
public final class Measurements {
    private static final List<String> REPRESENTATIONS = List.of("TYPED", "WHOLE", "SPLIT", "FACTS");

    private Measurements() {
    }

    /** Emits CSV. Each heap probe runs in its own JVM with a single retained population. */
    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("sizes")) {
            sizes();
        } else if (args.length == 6 && args[0].equals("heap")) {
            heap(args[1], Integer.parseInt(args[2]), Integer.parseInt(args[3]),
                    Integer.parseInt(args[4]), Integer.parseInt(args[5]));
        } else {
            throw new IllegalArgumentException("Use sizes or heap <representation> <population> <history> <payload> <trial>");
        }
    }

    private static void sizes() {
        System.out.println("case,object,representation,payload_bytes,edits,typed_current_bytes,new_iu_count,"
                + "current_iu_count,new_content_bytes,new_envelope_bytes,new_wire_bytes,current_wire_bytes,"
                + "new_iu_relationships,new_content_references,reconstruction_steps");
        for (int payload : new int[] {1024, 4096, 32768}) {
            for (String kind : List.of("pragma", "pragmatosis", "parcel")) {
                Fixtures fixtures = new Fixtures(Fixtures.SEED);
                CoreObject value = fixtures.object(kind, payload, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
                int typed = ObjectCodec.encodeObject(value).length;
                InformationUnit unit = IuRepresentations.whole(value, fixtures.id());
                int packed = IuCodec.encodeUnit(unit).length;
                csv("initial", kind, "TYPED", payload, 0, typed, 0, 0, typed, typed, typed, 0,
                        Fixtures.REFERENCES, 1);
                csv("initial", kind, "WHOLE", payload, 0, typed, 1, 1, typed, packed, packed,
                        IuCodec.linkCount(unit), Fixtures.REFERENCES, 1);
            }
            for (int edits : new int[] {0, 1, 4, 32}) {
                mutationSizes(payload, edits);
            }
        }
    }

    private static void mutationSizes(int payload, int edits) {
        Fixtures fixtures = new Fixtures(Fixtures.SEED);
        Pragmatosis before = fixtures.pragmatosis(payload, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
        Change operation = fixtures.change(before, edits);
        Pragmatosis after = operation.apply(before);
        UUID first = fixtures.id();
        UUID second = fixtures.id();
        UUID next = fixtures.id();
        int typed = ObjectCodec.encodeObject(after).length;
        int typedWrite = after == before ? 0 : typed;
        csv("mutation", "pragmatosis", "TYPED", payload, edits, typed, 0, 0,
                typedWrite, typedWrite, typed, 0, after == before ? 0 : Fixtures.REFERENCES, 1);
        for (Shape shape : Shape.values()) {
            Units prior = IuRepresentations.initial(shape, before, first, second);
            Units current = IuRepresentations.change(prior, before, operation, next);
            if (!IuRepresentations.restore(current).equals(after)) {
                throw new IllegalStateException("Size probe reconstructed different typed content");
            }
            int currentBytes = current.values().stream().mapToInt(iu -> IuCodec.encodeUnit(iu).length).sum();
            boolean changed = current != prior;
            InformationUnit head = current.last();
            int content = changed ? head.getRepresentation().getContent().getData().orElseThrow().length : 0;
            int wire = changed ? IuCodec.encodeUnit(head).length : 0;
            int contentReferences = shape == Shape.WHOLE ? Fixtures.REFERENCES : 1;
            csv("mutation", "pragmatosis", shape.name(), payload, edits, typed, changed ? 1 : 0,
                    current.values().size(), content, wire, currentBytes, changed ? IuCodec.linkCount(head) : 0,
                    changed ? contentReferences : 0, current.values().size());
        }
    }

    private static void csv(String kind, String object, String representation, int payload, int edits,
                            int typed, int newCount, int currentCount, int content, int wire, int currentWire,
                            int relationships, int contentReferences, int reconstructionSteps) {
        System.out.printf(Locale.ROOT, "%s,%s,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
                kind, object, representation, payload, edits, typed, newCount, currentCount, content,
                wire - content, wire, currentWire, relationships, contentReferences, reconstructionSteps);
    }

    /** Difference between post-GC heap with and without one strongly reachable population. */
    private static void heap(String representation, int populationSize, int depth, int payload, int trial) {
        if (!REPRESENTATIONS.contains(representation) || populationSize < 1 || depth < 0 || trial < 1) {
            throw new IllegalArgumentException("Invalid population or representation");
        }
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        for (String value : REPRESENTATIONS) {
            population(value, 3, 2, 64);
        }
        long baseline = liveHeap(memory);
        Object[] retained = population(representation, populationSize, depth, payload);
        long occupied = liveHeap(memory);
        Reference.reachabilityFence(retained);
        System.out.printf(Locale.ROOT, "%s,%d,%d,%d,%d,%d,%d,%d,%.2f%n", representation,
                populationSize, depth, payload, trial, baseline, occupied, occupied - baseline,
                (double) (occupied - baseline) / populationSize);
    }

    private static long liveHeap(MemoryMXBean memory) {
        long minimum = Long.MAX_VALUE;
        for (int i = 0; i < 3; i++) {
            System.gc();
            minimum = Math.min(minimum, memory.getHeapMemoryUsage().getUsed());
        }
        return minimum;
    }

    private static Object[] population(String representation, int size, int depth, int payload) {
        Fixtures fixtures = new Fixtures(Fixtures.SEED);
        Object[] rows = new Object[size];
        for (int i = 0; i < rows.length; i++) {
            rows[i] = retainedObject(representation, depth, payload, fixtures);
        }
        return rows;
    }

    /** Retains equivalent histories. Fact histories keep the base and one copy of each fact. */
    private static Object retainedObject(String representation, int depth, int payload, Fixtures fixtures) {
        Pragmatosis value = fixtures.pragmatosis(payload, Fixtures.ATTRIBUTES, Fixtures.REFERENCES);
        UUID first = fixtures.id();
        UUID second = fixtures.id();
        boolean typed = representation.equals("TYPED");
        Units units = typed ? null : IuRepresentations.initial(Shape.valueOf(representation), value, first, second);
        List<Object> snapshots = new ArrayList<>(depth + 1);
        snapshots.add(typed ? value : units);
        for (int i = 0; i < depth; i++) {
            Change change = fixtures.change(value, 1);
            UUID next = fixtures.id();
            if (!typed) {
                units = IuRepresentations.change(units, value, change, next);
            }
            value = change.apply(value);
            snapshots.add(typed ? value : units);
        }
        return representation.equals("FACTS") ? units : List.copyOf(snapshots);
    }
}
