/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationElement;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessElement;
import net.fhirfactory.harmonia.model.cim.archimate.implementation.ImplementationElement;
import net.fhirfactory.harmonia.model.cim.archimate.motivation.MotivationElement;
import net.fhirfactory.harmonia.model.cim.archimate.physical.PhysicalElement;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Relationship;
import net.fhirfactory.harmonia.model.cim.archimate.strategy.StrategyElement;
import net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyElement;
import org.junit.jupiter.api.Test;

class HierarchyTest {
    private static final String ARCHIMATE_PACKAGE = "net.fhirfactory.harmonia.model.cim.archimate";

    private static final Set<String> ARCHIMATE_TYPES = Set.of(
            "Grouping", "Location",
            "strategy.StrategyElement", "strategy.Resource", "strategy.Capability",
            "strategy.CourseOfAction", "strategy.ValueStream",
            "motivation.MotivationElement", "motivation.Stakeholder", "motivation.Driver",
            "motivation.Assessment", "motivation.Goal", "motivation.Outcome",
            "motivation.Principle", "motivation.Requirement", "motivation.Constraint",
            "motivation.Meaning", "motivation.Value",
            "business.BusinessElement", "business.BusinessActor", "business.BusinessRole",
            "business.BusinessCollaboration", "business.BusinessInterface", "business.BusinessProcess",
            "business.BusinessFunction", "business.BusinessInteraction", "business.BusinessEvent",
            "business.BusinessService", "business.BusinessObject", "business.Contract",
            "business.Representation", "business.Product",
            "application.ApplicationElement", "application.ApplicationComponent",
            "application.ApplicationCollaboration", "application.ApplicationInterface",
            "application.ApplicationFunction", "application.ApplicationInteraction",
            "application.ApplicationProcess", "application.ApplicationEvent", "application.ApplicationService",
            "application.DataObject",
            "technology.TechnologyElement", "technology.Node", "technology.Device",
            "technology.SystemSoftware", "technology.TechnologyCollaboration",
            "technology.TechnologyInterface", "technology.Path", "technology.CommunicationNetwork",
            "technology.TechnologyFunction", "technology.TechnologyProcess",
            "technology.TechnologyInteraction", "technology.TechnologyEvent",
            "technology.TechnologyService", "technology.Artifact",
            "physical.PhysicalElement", "physical.Equipment", "physical.Facility",
            "physical.DistributionNetwork", "physical.Material",
            "implementation.ImplementationElement", "implementation.WorkPackage",
            "implementation.Deliverable", "implementation.ImplementationEvent",
            "implementation.Plateau", "implementation.Gap",
            "relationship.Relationship", "relationship.Composition", "relationship.Aggregation",
            "relationship.Assignment", "relationship.Realization", "relationship.Serving",
            "relationship.Access", "relationship.Influence", "relationship.Association",
            "relationship.Triggering", "relationship.Flow", "relationship.Specialization");

    @Test
    void layerBasesAndCompositeBusinessElementHaveAcceptedParentsAndAbstractness() {
        assertTrue(java.lang.reflect.Modifier.isAbstract(Element.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(StrategyElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(MotivationElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(BusinessElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(ApplicationElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(TechnologyElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(PhysicalElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(ImplementationElement.class.getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isAbstract(Relationship.class.getModifiers()));
        assertEquals(Element.class, StrategyElement.class.getSuperclass());
        assertEquals(Element.class, MotivationElement.class.getSuperclass());
        assertEquals(Element.class, BusinessElement.class.getSuperclass());
        assertEquals(Element.class, ApplicationElement.class.getSuperclass());
        assertEquals(Element.class, TechnologyElement.class.getSuperclass());
        assertEquals(Element.class, PhysicalElement.class.getSuperclass());
        assertEquals(Element.class, ImplementationElement.class.getSuperclass());
        assertEquals(Element.class, Relationship.class.getSuperclass());
        assertEquals(BusinessElement.class, CompositeBusinessElement.class.getSuperclass());
        assertTrue(java.lang.reflect.Modifier.isAbstract(CompositeBusinessElement.class.getModifiers()));
        assertEquals(0, CompositeBusinessElement.class.getDeclaredFields().length);
    }

    @Test
    void concreteLayerTypesHaveExpectedMembership() {
        assertLayer(StrategyElement.class, net.fhirfactory.harmonia.model.cim.archimate.strategy.Resource.class,
                net.fhirfactory.harmonia.model.cim.archimate.strategy.Capability.class,
                net.fhirfactory.harmonia.model.cim.archimate.strategy.CourseOfAction.class,
                net.fhirfactory.harmonia.model.cim.archimate.strategy.ValueStream.class);
        assertLayer(MotivationElement.class, net.fhirfactory.harmonia.model.cim.archimate.motivation.Stakeholder.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Driver.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Assessment.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Goal.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Outcome.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Principle.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Requirement.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Constraint.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Meaning.class,
                net.fhirfactory.harmonia.model.cim.archimate.motivation.Value.class);
        assertLayer(BusinessElement.class, net.fhirfactory.harmonia.model.cim.archimate.business.BusinessActor.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessRole.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessCollaboration.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessInterface.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessProcess.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessFunction.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessInteraction.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessEvent.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessService.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.BusinessObject.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.Contract.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.Representation.class,
                net.fhirfactory.harmonia.model.cim.archimate.business.Product.class);
        assertLayer(ApplicationElement.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationComponent.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationCollaboration.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationInterface.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationFunction.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationInteraction.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationProcess.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationEvent.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.ApplicationService.class,
                net.fhirfactory.harmonia.model.cim.archimate.application.DataObject.class);
        assertLayer(TechnologyElement.class, net.fhirfactory.harmonia.model.cim.archimate.technology.Node.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.Device.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.SystemSoftware.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyCollaboration.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyInterface.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.Path.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.CommunicationNetwork.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyFunction.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyProcess.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyInteraction.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyEvent.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.TechnologyService.class,
                net.fhirfactory.harmonia.model.cim.archimate.technology.Artifact.class);
        assertLayer(PhysicalElement.class, net.fhirfactory.harmonia.model.cim.archimate.physical.Equipment.class,
                net.fhirfactory.harmonia.model.cim.archimate.physical.Facility.class,
                net.fhirfactory.harmonia.model.cim.archimate.physical.DistributionNetwork.class,
                net.fhirfactory.harmonia.model.cim.archimate.physical.Material.class);
        assertLayer(ImplementationElement.class,
                net.fhirfactory.harmonia.model.cim.archimate.implementation.WorkPackage.class,
                net.fhirfactory.harmonia.model.cim.archimate.implementation.Deliverable.class,
                net.fhirfactory.harmonia.model.cim.archimate.implementation.ImplementationEvent.class,
                net.fhirfactory.harmonia.model.cim.archimate.implementation.Plateau.class,
                net.fhirfactory.harmonia.model.cim.archimate.implementation.Gap.class);
        assertLayer(Relationship.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Composition.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Aggregation.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Realization.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Serving.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Access.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Influence.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Association.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Triggering.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Flow.class,
                net.fhirfactory.harmonia.model.cim.archimate.relationship.Specialization.class);
        assertFalse(java.lang.reflect.Modifier.isAbstract(
                net.fhirfactory.harmonia.model.cim.archimate.Grouping.class.getModifiers()));
        assertFalse(java.lang.reflect.Modifier.isAbstract(
                net.fhirfactory.harmonia.model.cim.archimate.Location.class.getModifiers()));
        assertEquals(Element.class, net.fhirfactory.harmonia.model.cim.archimate.Grouping.class.getSuperclass());
        assertEquals(Element.class, net.fhirfactory.harmonia.model.cim.archimate.Location.class.getSuperclass());
    }

    @Test
    void archimateClasspathMatchesAcceptedTypesAndExcludesJunction() throws IOException, URISyntaxException {
        Path classes = Path.of(Element.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path packageDirectory = classes.resolve(ARCHIMATE_PACKAGE.replace('.', '/'));
        Set<String> actual;
        try (var classFiles = Files.walk(packageDirectory)) {
            actual = classFiles.filter(path -> path.toString().endsWith(".class"))
                    .map(packageDirectory::relativize)
                    .map(Path::toString)
                    .map(path -> path.substring(0, path.length() - ".class".length())
                            .replace('/', '.').replace('\\', '.'))
                    .collect(Collectors.toSet());
        }
        assertEquals(ARCHIMATE_TYPES, actual);
        assertFalse(actual.stream().anyMatch(type -> type.endsWith("Junction")));
    }

    @Test
    void modelCoreBytecodeHasNoDependencyOnCim() throws IOException, URISyntaxException {
        Path classes = Path.of(Element.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path coreDirectory = classes.resolve("net/fhirfactory/harmonia/model/core");
        try (var classFiles = Files.walk(coreDirectory)) {
            assertTrue(classFiles.filter(path -> path.toString().endsWith(".class"))
                    .allMatch(path -> {
                        try {
                            String constantPoolText = new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1);
                            return !constantPoolText.contains("net/fhirfactory/harmonia/model/cim");
                        } catch (IOException exception) {
                            throw new java.io.UncheckedIOException(exception);
                        }
                    }));
        }
    }

    private static void assertLayer(Class<?> layer, Class<?>... concreteTypes) {
        for (Class<?> concreteType : concreteTypes) {
            assertEquals(layer, concreteType.getSuperclass(), concreteType.getName());
            assertFalse(java.lang.reflect.Modifier.isAbstract(concreteType.getModifiers()), concreteType.getName());
        }
    }

    static String archimatePackageName() {
        return ARCHIMATE_PACKAGE;
    }

    static Set<String> archimateTypeNames() {
        return ARCHIMATE_TYPES;
    }
}