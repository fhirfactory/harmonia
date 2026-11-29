/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static net.fhirfactory.harmonia.experiment.iu.CoreObjects.*;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Shape;
import static net.fhirfactory.harmonia.experiment.iu.IuRepresentations.Units;
import static org.junit.jupiter.api.Assertions.*;

/** Checks representation equality and rejection paths against the real Calliope API. */
class RepresentationTest {
    private final Fixtures fixtures = new Fixtures(Fixtures.SEED);

    @ParameterizedTest
    @ValueSource(strings = {"pragma", "pragmatosis", "parcel"})
    void typedAndWholeIuWireRoundTripPreservesTheSameContent(String kind) {
        CoreObject expected = fixtures.object(kind, 4096, 32, 4);
        byte[] typed = ObjectCodec.encodeObject(expected);
        InformationUnit unit = IuRepresentations.whole(expected, fixtures.id());
        InformationUnit decoded = IuCodec.decodeUnit(IuCodec.encodeUnit(unit));

        assertEquals(expected, ObjectCodec.decodeObject(typed));
        assertEquals(unit, decoded);
        assertArrayEquals(typed, IuCodec.body(decoded, IuCodec.Kind.WHOLE));
        assertEquals(expected, IuRepresentations.restoreWhole(decoded));
        assertNotEquals(expected.id(), decoded.getId());
        assertTrue(decoded.getMetadata().getPersistenceLifecycle().getManagedRevision().isEmpty());
    }

    @Test
    void exactInputVersionsStayInTypedContentAndIuRelationshipsCarryIdentity() {
        Pragma source = (Pragma) fixtures.object("pragma", 32, 32, 1);
        UUID referent = source.inputs().getFirst().iuId();
        Pragma pragma = new Pragma(source.id(), source.provenance(),
                List.of(new ExactReference(referent, 2), new ExactReference(referent, 19)), source.payload());
        InformationUnit unit = IuRepresentations.whole(pragma, fixtures.id());

        var links = unit.getMetadata().getRelationships().getRelationships();
        assertEquals(1, links.size());
        assertEquals(RelationshipRole.BASED_ON, links.getFirst().getRole());
        assertEquals(referent, links.getFirst().getTargetInformationUnitId().orElseThrow());
        assertEquals(pragma, IuRepresentations.restoreWhole(IuCodec.decodeUnit(IuCodec.encodeUnit(unit))));
    }

    @ParameterizedTest
    @EnumSource(Shape.class)
    void partialChangesMatchTheTypedBaselineAndKeepOldContent(Shape shape) {
        Pragmatosis before = fixtures.pragmatosis(4096, 32, 4);
        Units original = initial(shape, before);
        for (int count : new int[] {0, 1, 4, 32}) {
            Change change = fixtures.change(before, count);
            Pragmatosis expected = change.apply(before);
            UUID successorId = fixtures.id();
            Units actual = IuRepresentations.change(original, before, change, successorId);
            Units decoded = new Units(shape, actual.values().stream()
                    .map(unit -> IuCodec.decodeUnit(IuCodec.encodeUnit(unit))).toList());

            assertEquals(expected, IuRepresentations.restore(decoded));
            assertEquals(before, IuRepresentations.restore(original));
            assertSame(before.stable(), expected.stable());
            assertEquals(ObjectCodec.encodeObject(before).length, ObjectCodec.encodeObject(expected).length);
            if (count == 0) {
                assertSame(original, actual);
            } else {
                assertEquals(successorId, actual.last().getId());
                assertNotEquals(original.last().getId(), actual.last().getId());
                assertNotEquals(before.id(), actual.last().getId());
            }
            if (shape == Shape.SPLIT) {
                assertSame(original.values().getFirst(), actual.values().getFirst());
            }
        }
    }

    @Test
    void aSeparateZeroEditOperationStillProducesAnImmutableStateFact() {
        Pragmatosis before = fixtures.pragmatosis(64, 32, 1);
        Change change = new Change(fixtures.id(), List.of(), true);
        Units updated = IuRepresentations.change(initial(Shape.FACTS, before), before, change, fixtures.id());
        Pragmatosis after = IuRepresentations.restore(updated);

        assertEquals(before.state().attributes(), after.state().attributes());
        assertEquals(1, after.state().sequence());
        assertEquals(change.operation(), after.state().operation());
        assertEquals(2, updated.values().size());
    }

    @Test
    void factReplayRejectsMissingAndOutOfOrderPredecessors() {
        Pragmatosis current = fixtures.pragmatosis(64, 32, 4);
        Units history = initial(Shape.FACTS, current);
        for (int count : new int[] {1, 4, 32}) {
            Change change = fixtures.change(current, count);
            history = IuRepresentations.change(history, current, change, fixtures.id());
            current = change.apply(current);
        }
        assertEquals(current, IuRepresentations.restore(history));
        List<InformationUnit> wrongOrder = new ArrayList<>(history.values());
        Collections.swap(wrongOrder, 1, 2);
        Units reordered = new Units(Shape.FACTS, wrongOrder);
        Units shortened = new Units(Shape.FACTS, List.of(history.values().getFirst(), history.values().getLast()));
        assertThrows(IllegalArgumentException.class, () -> IuRepresentations.restore(reordered));
        assertThrows(IllegalArgumentException.class, () -> IuRepresentations.restore(shortened));
    }

    @Test
    void splitReconstructionRejectsADifferentStableIuEvenForTheSameObject() {
        Pragmatosis value = fixtures.pragmatosis(64, 32, 4);
        Units first = initial(Shape.SPLIT, value);
        Units second = initial(Shape.SPLIT, value);
        Units mixed = new Units(Shape.SPLIT, List.of(first.values().getFirst(), second.last()));
        assertThrows(IllegalArgumentException.class, () -> IuRepresentations.restore(mixed));
    }

    @Test
    void newRepresentationsCannotReuseAnExistingIuOrTheCoreObjectIdentity() {
        Pragmatosis before = fixtures.pragmatosis(64, 32, 1);
        Units source = initial(Shape.WHOLE, before);
        Change edit = fixtures.change(before, 1);
        assertThrows(IllegalArgumentException.class, () -> IuRepresentations.whole(before, before.id()));
        assertThrows(IllegalArgumentException.class,
                () -> IuRepresentations.change(source, before, edit, source.last().getId()));
    }

    @Test
    void aSupportedSameIdentityRevisionKeepsTheOriginatingManagedRevisionAndRepresentation() {
        InformationUnit sample = IuRepresentations.whole(fixtures.object("pragma", 64, 32, 1), fixtures.id());
        InformationUnit seeded = sample.withPersistenceLifecycle(
                PersistenceLifecycleMetadata.notEstablished().withManagedRevision(7));
        InformationCoordinates moved = InformationCoordinates.of(null, null,
                Topic.builder().addEntry("Location", "Stage1").build(), null);
        InformationUnit candidate = seeded.reviseCoordinates(moved);

        assertEquals(seeded.getId(), candidate.getId());
        assertSame(seeded.getRepresentation(), candidate.getRepresentation());
        assertEquals(7, candidate.getMetadata().getPersistenceLifecycle().getManagedRevision().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> IuCodec.encodeUnit(candidate));
    }

    @Test
    void bothCodecsRejectUnsupportedVersionsTruncationAndTrailingData() {
        CoreObject typed = fixtures.object("parcel", 64, 32, 4);
        byte[] body = ObjectCodec.encodeObject(typed);
        byte[] packed = IuCodec.encodeUnit(IuRepresentations.whole(typed, fixtures.id()));
        assertThrows(IllegalArgumentException.class, () -> ObjectCodec.decodeObject(Arrays.copyOf(body, body.length - 1)));
        assertThrows(IllegalArgumentException.class, () -> IuCodec.decodeUnit(Arrays.copyOf(packed, packed.length + 1)));
        byte[] invalidTyped = body.clone();
        invalidTyped[0] = 99;
        byte[] invalidIu = packed.clone();
        invalidIu[0] = 99;
        assertThrows(IllegalArgumentException.class, () -> ObjectCodec.decodeObject(invalidTyped));
        assertThrows(IllegalArgumentException.class, () -> IuCodec.decodeUnit(invalidIu));
    }

    @Test
    void outOfBoundsDuplicateAndSameValueEditsHavePredictableOutcomes() {
        Pragmatosis value = fixtures.pragmatosis(64, 8, 0);
        UUID operation = fixtures.id();
        assertThrows(IllegalArgumentException.class,
                () -> new Change(operation, List.of(new Edit(0, 1), new Edit(0, 2)), false));
        assertThrows(IllegalArgumentException.class, () -> new Change(operation, List.of(new Edit(8, 1)), false).apply(value));
        assertSame(value, new Change(operation, List.of(new Edit(0, value.state().attributes().at(0))), false).apply(value));
    }

    @Test
    void parcelDeliveryChangeRetainsTheByValueEnvelopeAndGovernedReferences() {
        PetasosParcel before = (PetasosParcel) fixtures.object("parcel", 64, 32, 4);
        PetasosParcel after = before.withDelivery(Delivery.DISPATCHED);
        assertEquals(before.id(), after.id());
        assertEquals(before.references(), after.references());
        assertEquals(before.payload(), after.payload());
        assertEquals(Delivery.QUEUED, before.delivery());
        assertEquals(after, ObjectCodec.decodeObject(ObjectCodec.encodeObject(after)));
    }

    private Units initial(Shape shape, Pragmatosis value) {
        return IuRepresentations.initial(shape, value, fixtures.id(), fixtures.id());
    }
}
