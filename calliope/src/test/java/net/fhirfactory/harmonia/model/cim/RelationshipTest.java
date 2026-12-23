/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Access;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Aggregation;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Composition;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Flow;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Influence;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Realization;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Relationship;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Serving;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Specialization;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Triggering;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import org.junit.jupiter.api.Test;

class RelationshipTest {
    @Test
    void everyAcceptedSpecialisationIsAFirstClassRelationshipWithExplicitEndpoints() {
        LocalIdentifier sourceKey = key("source");
        LocalIdentifier targetKey = key("target");
        List<Relationship> relationships = List.of(
                new Composition(new Local(sourceKey), new Local(targetKey)),
                new Aggregation(new Local(sourceKey), new Local(targetKey)),
                new Assignment(new Local(sourceKey), new Local(targetKey)),
                new Realization(new Local(sourceKey), new Local(targetKey)),
                new Serving(new Local(sourceKey), new Local(targetKey)),
                new Access(new Local(sourceKey), new Local(targetKey)),
                new Influence(new Local(sourceKey), new Local(targetKey)),
                new Association(new Local(sourceKey), new Local(targetKey)),
                new Triggering(new Local(sourceKey), new Local(targetKey)),
                new Flow(new Local(sourceKey), new Local(targetKey)),
                new Specialization(new Local(sourceKey), new Local(targetKey)));

        assertEquals(List.of(Composition.class, Aggregation.class, Assignment.class, Realization.class,
                        Serving.class, Access.class, Influence.class, Association.class,
                        Triggering.class, Flow.class, Specialization.class),
                relationships.stream().map(Object::getClass).toList());
        for (Relationship relationship : relationships) {
            assertTrue(relationship.source() instanceof Local);
            assertTrue(relationship.target() instanceof Local);
            assertEquals(2, relationship.internalReferences().size());
        }
        assertFalse(((Association) relationships.get(7)).directed());
        assertTrue(new Association(new Local(sourceKey), new Local(targetKey), true).directed());
    }

    @Test
    void qualificationsNavigationAndMechanicalReferencesRemainDistinct() {
        Fixture root = new Fixture();
        BusinessFixture source = new BusinessFixture();
        BusinessFixture target = new BusinessFixture();
        LocalIdentifier sourceKey = key("source");
        LocalIdentifier targetKey = key("target");
        source.addLocalIdentifier(sourceKey);
        target.addLocalIdentifier(targetKey);
        Assignment assignment = new Assignment(new Local(sourceKey), new Local(targetKey));
        Coding sourceRole = coding("performer");
        Coding targetRole = coding("role");
        Coding meaning = coding("allocated-to");
        Period period = new Period(OffsetDateTime.parse("2026-12-13T08:00:00+11:00"),
                OffsetDateTime.parse("2026-12-13T12:00:00+11:00"));
        assignment.setSourceRole(sourceRole);
        assignment.setTargetRole(targetRole);
        assignment.setMeaning(meaning);
        assignment.setEffective(period);
        root.addChild(source);
        root.addChild(target);
        root.addChild(assignment);
        root.addInternalReference(new Local(targetKey));

        assertEquals(List.of(assignment), root.relationships());
        assertEquals(sourceRole, assignment.sourceRole().orElseThrow());
        assertEquals(targetRole, assignment.targetRole().orElseThrow());
        assertEquals(meaning, assignment.meaning().orElseThrow());
        assertEquals(period, assignment.effective().orElseThrow());
        assertSame(source, root.resolveLocal(assignment.source()).orElseThrow());
        assertSame(target, root.resolveLocal(assignment.target()).orElseThrow());
        assertEquals(List.of(new Local(targetKey)), root.internalReferences());
        assertEquals(List.of(new Local(targetKey), new Local(sourceKey), new Local(targetKey)),
                root.referencesInSubtree());
        root.validate();
    }

    @Test
    void multipleRelationshipsRemainSeparateOccurrencesWithSeparateScopes() {
        Fixture root = new Fixture();
        LocalIdentifier service = key("service");
        LocalIdentifier siteOne = key("site-one");
        LocalIdentifier siteTwo = key("site-two");
        root.addLocalIdentifier(service);
        root.addLocalIdentifier(siteOne);
        root.addLocalIdentifier(siteTwo);
        Association e5 = new Association(new Local(service), new Local(siteOne));
        Association e6 = new Association(new Local(service), new Local(siteTwo));
        e5.setMeaning(coding("hosted-tuesday"));
        e6.setMeaning(coding("hosted-friday"));
        root.addChild(e5);
        root.addChild(e6);

        assertEquals(List.of(e5, e6), root.relationships());
        assertEquals("hosted-tuesday", root.relationships().get(0).meaning().orElseThrow().code());
        assertEquals("hosted-friday", root.relationships().get(1).meaning().orElseThrow().code());
        assertEquals(List.of(new Local(service), new Local(siteOne), new Local(service), new Local(siteTwo)),
                root.referencesInSubtree());
        root.validate();
    }

    private static Coding coding(String code) {
        return new Coding("urn:relationship", "1", code, code);
    }

    private static LocalIdentifier key(String value) {
        return new LocalIdentifier("arrangement", "element", value);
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

    private static class BusinessFixture extends CompositeBusinessElement {
    }
}