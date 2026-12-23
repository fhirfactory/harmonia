/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessActor;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import org.junit.jupiter.api.Test;

class ElementInspectionTest {
    @Test
    void traversesInDeclaredDepthFirstOccurrenceOrderAndFindsLocalKeys() {
        Fixture root = new Fixture();
        BusinessActor actor = new BusinessActor();
        Fixture sub = new Fixture();
        BusinessActor role = new BusinessActor();
        LocalIdentifier actorKey = key("actor");
        LocalIdentifier roleKey = key("role");
        actor.addLocalIdentifier(actorKey);
        role.addLocalIdentifier(roleKey);
        root.addChild(actor);
        root.addChild(sub);
        sub.addChild(role);
        sub.addChild(new BusinessActor());

        assertEquals(List.of(actor, sub, role, sub.children.get(1)), root.descendants());
        assertSame(actor, root.findLocal(actorKey).orElseThrow());
        assertSame(role, root.findLocal(roleKey).orElseThrow());
        assertFalse(sub.findLocal(actorKey).isPresent());
        assertEquals(List.of(actorKey), actor.localIdentifiers());
        assertEquals(List.of(actorKey), actor.identifiersIn("composite", "member"));
        assertTrue(actor.identifiersIn("other", "member").isEmpty());
        root.validate();
    }

    @Test
    void validatesRootWideUniquenessAndRejectsMissingOrOutOfScopeLocalReferences() {
        Fixture duplicateRoot = new Fixture();
        BusinessActor first = new BusinessActor();
        BusinessActor second = new BusinessActor();
        first.addLocalIdentifier(key("same"));
        second.addLocalIdentifier(key("same"));
        duplicateRoot.addChild(first);
        duplicateRoot.addChild(second);
        assertReason(ElementValidationException.Reason.DUPLICATE_LOCAL_IDENTIFIER,
                () -> duplicateRoot.validate());
        assertReason(ElementValidationException.Reason.DUPLICATE_LOCAL_IDENTIFIER,
                () -> duplicateRoot.findLocal(key("same")));

        Fixture missing = new Fixture();
        missing.addInternalReference(new Local(key("missing")));
        assertReason(ElementValidationException.Reason.UNRESOLVED_LOCAL_REFERENCE, missing::validate);

        Fixture root = new Fixture();
        Fixture nested = new Fixture();
        BusinessActor outside = new BusinessActor();
        outside.addLocalIdentifier(key("outside"));
        nested.addInternalReference(new Local(key("outside")));
        root.addChild(nested);
        assertFalse(nested.resolveLocal(new Local(key("outside"))).isPresent());
        assertReason(ElementValidationException.Reason.UNRESOLVED_LOCAL_REFERENCE, root::validate);
    }

    @Test
    void reportsContainmentCyclesAndSharedOccurrencesSafely() {
        Fixture first = new Fixture();
        Fixture second = new Fixture();
        first.addChild(second);
        second.addChild(first);
        assertReason(ElementValidationException.Reason.CONTAINMENT_CYCLE, first::descendants);

        Fixture root = new Fixture();
        BusinessActor shared = new BusinessActor();
        root.addChild(shared);
        root.addChild(shared);
        assertReason(ElementValidationException.Reason.SHARED_CONTAINMENT, root::validate);
    }

    @Test
    void referencesDoNotDriveTraversalAndDetachedElementsCanBeInspectedInMultipleRoots() {
        Fixture firstRoot = new Fixture();
        Fixture secondRoot = new Fixture();
        BusinessActor detached = new BusinessActor();
        LocalIdentifier detachedKey = key("detached");
        detached.addLocalIdentifier(detachedKey);
        Fixture target = new Fixture();
        target.addLocalIdentifier(key("target"));
        firstRoot.addChild(detached);
        firstRoot.addChild(target);
        secondRoot.addChild(detached);
        detached.addInternalReference(new Local(key("target")));
        target.addInternalReference(new Local(detachedKey));

        assertEquals(List.of(detached, target), firstRoot.descendants());
        assertEquals(2, firstRoot.referencesInSubtree().size());
        assertEquals(List.of(detached), secondRoot.descendants());
        firstRoot.validate();
        assertReason(ElementValidationException.Reason.UNRESOLVED_LOCAL_REFERENCE, secondRoot::validate);
    }

    @Test
    void exposesRelationshipsAsContainedElementsAndPreservesOrdinaryComposition() {
        Fixture root = new Fixture();
        BusinessActor actor = new BusinessActor();
        BusinessActor role = new BusinessActor();
        LocalIdentifier actorKey = key("actor");
        LocalIdentifier roleKey = key("role");
        actor.addLocalIdentifier(actorKey);
        role.addLocalIdentifier(roleKey);
        Assignment assignment = new Assignment(new Local(actorKey), new Local(roleKey));
        assignment.setMeaning(new Coding("urn:relationship", "1", "allocated", "Allocated"));
        root.addChild(actor);
        root.addChild(role);
        root.addChild(assignment);
        root.addInternalReference(new Local(roleKey));

        assertEquals(List.of(assignment), root.relationships());
        assertEquals(List.of(actor, role, assignment), root.children());
        assertEquals(List.of(new Local(roleKey)), root.internalReferences());
        assertEquals(List.of(new Local(roleKey), new Local(actorKey), new Local(roleKey)),
                root.referencesInSubtree());
        assertEquals("allocated", assignment.meaning().orElseThrow().code());
        assertSame(role, root.resolveLocal(new Local(roleKey)).orElseThrow());
        root.validate();
    }

    @Test
    void returnedListsAreReadOnlySnapshots() {
        Fixture root = new Fixture();
        BusinessActor actor = new BusinessActor();
        root.addChild(actor);
        List<Element> children = root.children();
        assertThrows(UnsupportedOperationException.class, () -> children.add(new BusinessActor()));
        assertThrows(UnsupportedOperationException.class, () -> actor.localIdentifiers().add(key("x")));
        assertThrows(UnsupportedOperationException.class, () -> root.aspects().add(
                new DataConceptAspect(new Coding(null, null, "x", null))));
    }

    private static LocalIdentifier key(String value) {
        return new LocalIdentifier("composite", "member", value);
    }

    private static void assertReason(ElementValidationException.Reason reason, Runnable action) {
        ElementValidationException exception = assertThrows(ElementValidationException.class, action::run);
        assertEquals(reason, exception.reason());
    }

    private static class Fixture extends CompositeBusinessElement {
        private final List<Element> children = new ArrayList<>();

        private void addChild(Element child) {
            children.add(child);
        }

        @Override
        protected void collectChildren(List<Element> children) {
            children.addAll(this.children);
        }
    }
}