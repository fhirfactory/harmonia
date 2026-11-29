/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitRelationship;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.IuCodec.Kind;
import static net.fhirfactory.harmonia.experiment.iu.ObjectCodec.Fact;
import static net.fhirfactory.harmonia.experiment.iu.ObjectCodec.StatePart;

/**
 * Maps known typed values to independent Calliope IUs and reconstructs an explicitly
 * supplied set of immutable references. Selection of an authoritative current state
 * is outside this representation experiment.
 */
final class IuRepresentations {
    private IuRepresentations() {
    }

    enum Shape { WHOLE, SPLIT, FACTS }

    /**
     * Whole uses one full IU. Split orders the stable then state part. Facts orders
     * the full base then its deltas. The order is an experiment input to replay.
     */
    record Units(Shape shape, List<InformationUnit> values) {
        Units {
            values = List.copyOf(values);
            boolean valid = switch (shape) {
                case WHOLE -> values.size() == 1;
                case SPLIT -> values.size() == 2;
                case FACTS -> !values.isEmpty();
            };
            if (!valid) {
                throw new IllegalArgumentException("Unexpected number of IUs for " + shape);
            }
        }

        InformationUnit last() {
            return values.getLast();
        }
    }

    /** Encapsulates a complete typed image. Inputs cited as the source are linked by UUID. */
    static InformationUnit whole(CoreObject object, UUID iuId) {
        return whole(object, iuId, null);
    }

    /** Reads the exact inline typed representation from one full IU. */
    static CoreObject restoreWhole(InformationUnit unit) {
        CoreObject object = ObjectCodec.decodeObject(IuCodec.body(unit, Kind.WHOLE));
        requireDifferentIds(unit.getId(), object.id());
        return object;
    }

    /** Constructs the starting IUs, with a distinct identity for each new representation. */
    static Units initial(Shape shape, Pragmatosis value, UUID firstId, UUID stateId) {
        return switch (shape) {
            case WHOLE, FACTS -> new Units(shape, List.of(whole(value, firstId)));
            case SPLIT -> new Units(shape, List.of(
                    create(firstId, value.id(), Kind.STABLE, ObjectCodec.encodeStable(value.stable()),
                            originLinks(value.stable().inputs(), null)),
                    statePart(value, stateId, firstId, null)));
        };
    }

    /**
     * Encodes one operation using the supplied, already materialised predecessor.
     * The caller supplies matching typed state and IUs, as in a known-reference
     * benchmark. An ordinary no-op reuses the current set and consumes no IU ID.
     */
    static Units change(Units before, Pragmatosis typedBefore, Change change, UUID newId) {
        Pragmatosis after = change.apply(typedBefore);
        if (after == typedBefore) {
            return before;
        }
        for (InformationUnit unit : before.values()) {
            requireDifferentIds(newId, unit.getId());
        }
        UUID previousId = before.last().getId();
        return switch (before.shape()) {
            case WHOLE -> new Units(Shape.WHOLE, List.of(whole(after, newId, previousId)));
            case SPLIT -> new Units(Shape.SPLIT, List.of(before.values().getFirst(),
                    statePart(after, newId, before.values().getFirst().getId(), previousId)));
            case FACTS -> {
                Fact fact = new Fact(typedBefore.id(), previousId, typedBefore.state().sequence(), change);
                List<InformationUnit> values = new ArrayList<>(before.values());
                values.add(create(newId, after.id(), Kind.FACT, ObjectCodec.encodeFact(fact), List.of()));
                yield new Units(Shape.FACTS, values);
            }
        };
    }

    /** Restores the complete typed value and checks the identity binding of related parts. */
    static Pragmatosis restore(Units units) {
        return switch (units.shape()) {
            case WHOLE -> restorePragmatosis(units.last());
            case SPLIT -> restoreSplit(units.values().getFirst(), units.last());
            case FACTS -> replay(units.values());
        };
    }

    private static InformationUnit whole(CoreObject object, UUID iuId, UUID predecessor) {
        List<ExactReference> inputs = switch (object) {
            case Pragma p -> p.inputs();
            case Pragmatosis p -> p.stable().inputs();
            case PetasosParcel ignored -> List.of();
        };
        return create(iuId, object.id(), Kind.WHOLE, ObjectCodec.encodeObject(object),
                originLinks(inputs, predecessor));
    }

    private static InformationUnit statePart(Pragmatosis value, UUID id, UUID stableId, UUID predecessor) {
        requireDifferentIds(id, stableId);
        return create(id, value.id(), Kind.STATE,
                ObjectCodec.encodeStatePart(new StatePart(value.id(), stableId, value.state())),
                originLinks(List.of(), predecessor));
    }

    private static InformationUnit create(UUID id, UUID objectId, Kind kind, byte[] body,
                                          List<InformationUnitRelationship> links) {
        requireDifferentIds(id, objectId);
        return IuCodec.unit(id, kind, body, links);
    }

    private static List<InformationUnitRelationship> originLinks(List<ExactReference> inputs, UUID predecessor) {
        // A relationship carries a target identity. The typed Content retains the exact input versions.
        if (inputs.isEmpty() && predecessor == null) {
            return List.of();
        }
        LinkedHashSet<InformationUnitRelationship> links = new LinkedHashSet<>();
        for (ExactReference input : inputs) {
            links.add(InformationUnitRelationship.toInformationUnit(RelationshipRole.BASED_ON, input.iuId()));
        }
        if (predecessor != null) {
            links.add(InformationUnitRelationship.toInformationUnit(RelationshipRole.DERIVED_FROM, predecessor));
        }
        return List.copyOf(links);
    }

    private static Pragmatosis restorePragmatosis(InformationUnit unit) {
        if (restoreWhole(unit) instanceof Pragmatosis value) {
            return value;
        }
        throw new IllegalArgumentException("Expected a Pragmatosis IU");
    }

    private static Pragmatosis restoreSplit(InformationUnit stableUnit, InformationUnit stateUnit) {
        Stable stable = ObjectCodec.decodeStable(IuCodec.body(stableUnit, Kind.STABLE));
        StatePart part = ObjectCodec.decodeStatePart(IuCodec.body(stateUnit, Kind.STATE));
        requireDifferentIds(stableUnit.getId(), stable.id());
        requireDifferentIds(stateUnit.getId(), stable.id());
        if (!stable.id().equals(part.objectId()) || !stableUnit.getId().equals(part.stableUnitId())) {
            throw new IllegalArgumentException("State part refers to different stable information");
        }
        return new Pragmatosis(stable, part.state());
    }

    /** Replay checks each preceding IU identity and typed sequence before applying a fact. */
    private static Pragmatosis replay(List<InformationUnit> units) {
        InformationUnit base = units.getFirst();
        Pragmatosis result = restorePragmatosis(base);
        UUID expectedId = base.getId();
        for (int i = 1; i < units.size(); i++) {
            InformationUnit unit = units.get(i);
            requireDifferentIds(unit.getId(), result.id());
            requireDifferentIds(unit.getId(), expectedId);
            Fact fact = ObjectCodec.decodeFact(IuCodec.body(unit, Kind.FACT));
            if (!result.id().equals(fact.objectId()) || !expectedId.equals(fact.predecessor())
                    || result.state().sequence() != fact.expectedSequence()) {
                throw new IllegalArgumentException("State fact does not follow the supplied history");
            }
            Pragmatosis applied = fact.change().apply(result);
            if (applied == result) {
                throw new IllegalArgumentException("State fact contains no transition");
            }
            result = applied;
            expectedId = unit.getId();
        }
        return result;
    }

    private static void requireDifferentIds(UUID one, UUID other) {
        if (one.equals(other)) {
            throw new IllegalArgumentException("IU identity must be distinct from the object and its other IUs");
        }
    }
}
