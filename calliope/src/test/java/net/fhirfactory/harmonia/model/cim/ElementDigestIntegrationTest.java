/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessActor;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Relationship;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitDigest;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.Test;

class ElementDigestIntegrationTest {
    @Test
    void allConcreteNonRelationshipTypesKeepPublicNoArgumentConstruction() throws Exception {
        int concreteTypes = 0;
        for (String typeName : HierarchyTest.archimateTypeNames()) {
            Class<?> type = hierarchyType(typeName);
            if (Modifier.isAbstract(type.getModifiers()) || Relationship.class.isAssignableFrom(type)) {
                continue;
            }
            Element element = (Element) type.getConstructor().newInstance();
            assertSame(ElementDigest.empty(), element.digest(), type.getName());
            concreteTypes++;
        }
        assertEquals(60, concreteTypes);
        assertNotNull(Element.class.getConstructor());
        assertNotNull(CompositeBusinessElement.class.getConstructor());
    }

    @Test
    void explicitDigestConstructorsForwardOwnershipAcrossEveryConcreteType() throws Exception {
        ElementDigest digest = ElementDigest.of(entry(1, "fixture"));
        LocalIdentifier sourceKey = new LocalIdentifier("fixture", "element", "source");
        LocalIdentifier targetKey = new LocalIdentifier("fixture", "element", "target");
        InternalReference source = new Local(sourceKey);
        InternalReference target = new Local(targetKey);
        int concreteTypes = 0;
        int relationshipTypes = 0;

        for (String typeName : HierarchyTest.archimateTypeNames()) {
            Class<?> type = hierarchyType(typeName);
            if (Modifier.isAbstract(type.getModifiers())) {
                if (!Relationship.class.isAssignableFrom(type)) {
                    assertNotNull(type.getConstructor(), type.getName());
                }
                continue;
            }
            Element element;
            if (Relationship.class.isAssignableFrom(type)) {
                element = (Element) type.getConstructor(InternalReference.class, InternalReference.class,
                                ElementDigest.class)
                        .newInstance(source, target, digest);
                Relationship relationship = (Relationship) element;
                assertSame(source, relationship.source());
                assertSame(target, relationship.target());
                relationshipTypes++;
            } else {
                element = (Element) type.getConstructor(ElementDigest.class).newInstance(digest);
            }
            assertSame(digest, element.digest(), type.getName());
            concreteTypes++;
        }

        assertEquals(71, concreteTypes);
        assertEquals(11, relationshipTypes);
    }

    @Test
    void associationDigestOverloadsPreserveEndpointAndDirectionConstructors() {
        InternalReference source = new Local(new LocalIdentifier("fixture", "element", "source"));
        InternalReference target = new Local(new LocalIdentifier("fixture", "element", "target"));
        ElementDigest digest = ElementDigest.of(entry(5, "association"));

        Association undirected = new Association(source, target, digest);
        Association directed = new Association(source, target, true, digest);

        assertSame(digest, undirected.digest());
        assertFalse(undirected.directed());
        assertSame(digest, directed.digest());
        assertTrue(directed.directed());
    }

    @Test
    void digestOwnershipIsFinalAndDoesNotChangeInspectionOrAggregateChildren() throws Exception {
        Field digestField = Element.class.getDeclaredField("digest");
        assertTrue(Modifier.isPrivate(digestField.getModifiers()));
        assertTrue(Modifier.isFinal(digestField.getModifiers()));
        assertTrue(Modifier.isFinal(Element.class.getMethod("digest").getModifiers()));
        assertFalse(List.of(Element.class.getMethods()).stream().anyMatch(method -> method.getName().equals("setDigest")));
        assertEquals(0, CompositeBusinessElement.class.getDeclaredFields().length);

        ElementDigest childDigest = ElementDigest.of(entry(9, "child"));
        BusinessActor child = new BusinessActor(childDigest);
        Fixture parent = new Fixture(ElementDigest.empty(), child);

        assertTrue(parent.digest().isEmpty());
        assertSame(childDigest, child.digest());
        assertEquals(List.of(child), parent.children());
        assertTrue(child.internalReferences().isEmpty());
        assertTrue(InformationUnitDigest.empty().isEmpty());
    }

    @Test
    void successorCanRetainElementIdentityWhileReplacingItsDigest() {
        LocalIdentifier identity = new LocalIdentifier("fixture", "element", "same-subject");
        BusinessActor predecessor = new BusinessActor(ElementDigest.of(entry(1, "before")));
        predecessor.addLocalIdentifier(identity);
        BusinessActor successor = new BusinessActor(ElementDigest.of(entry(2, "after")));
        successor.addLocalIdentifier(identity);

        assertNotSame(predecessor, successor);
        assertEquals(predecessor.localIdentifiers(), successor.localIdentifiers());
        assertEquals(List.of(identity), successor.localIdentifiers());
        assertEquals(2, successor.digest().entries().getFirst().sequence());
    }

    private static Class<?> hierarchyType(String typeName) throws ClassNotFoundException {
        return Class.forName(HierarchyTest.archimatePackageName() + "." + typeName);
    }

    private static ElementDigestEntry entry(int sequence, String value) {
        Topic qualifier = Topic.builder().addEntry("FixtureQualifier", "Example").build();
        Topic structure = Topic.builder().addEntry("FixtureStructure", "Example").build();
        return new ElementDigestEntry(sequence, qualifier, structure, value);
    }

    private static final class Fixture extends CompositeBusinessElement {
        private final Element child;

        private Fixture(ElementDigest digest, Element child) {
            super(digest);
            this.child = child;
        }

        @Override
        protected void collectChildren(List<Element> children) {
            children.add(child);
        }
    }
}