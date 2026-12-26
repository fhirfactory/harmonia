/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Covers the supplied declaration hierarchy without changing effective configuration values. */
class ConfigurationDeclarationsTest {

    @Test
    @DisplayName("CALLIOPE-CF-0001.01")
    void cf0001_01_configurationFileHasOrdinaryNoArgMutableAccessors() {
        ConfigurationFile file = new ConfigurationFile();
        file.setConfigurationFileName("first.xml");
        assertEquals("first.xml", file.getConfigurationFileName());
        file.setConfigurationFileName("replacement.xml");
        assertEquals("replacement.xml", file.getConfigurationFileName());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0001.02")
    void cf0001_02_solutionOwnerFieldsRemainIndependentAndWritable() {
        SolutionOwner owner = new SolutionOwner();
        owner.setOrganisationName("Example Health");
        owner.setContactName("Ada Example");
        owner.setContactDetail("private-contact-marker");

        assertEquals("Example Health", owner.getOrganisationName());
        assertEquals("Ada Example", owner.getContactName());
        assertEquals("private-contact-marker", owner.getContactDetail());
        owner.setContactName("Grace Example");
        assertEquals("Example Health", owner.getOrganisationName());
        assertEquals("private-contact-marker", owner.getContactDetail());
        assertEquals("Grace Example", owner.getContactName());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0001.03")
    void cf0001_03_componentDeclarationCanBePopulatedAndOwnerReplaced() {
        SoftwareComponentConfigurationFile file = new SoftwareComponentConfigurationFile();
        SolutionOwner first = new SolutionOwner();
        first.setOrganisationName("First owner");
        SolutionOwner replacement = new SolutionOwner();
        replacement.setOrganisationName("Second owner");
        file.setSolutionOwner(first);
        file.setSolutionName("Example solution");
        file.setComponentDescription("Example component");

        assertSame(first, file.getSolutionOwner());
        file.setSolutionOwner(replacement);
        assertSame(replacement, file.getSolutionOwner());
        assertEquals("Example solution", file.getSolutionName());
        assertEquals("Example component", file.getComponentDescription());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0002.01")
    void cf0002_01_allDeclarationsAreExtensibleAndInheritedFileStateIsShared() {
        ConfigurationFileSubclass baseSubclass = new ConfigurationFileSubclass();
        SolutionOwnerSubclass ownerSubclass = new SolutionOwnerSubclass();
        ComponentFileSubclass componentSubclass = new ComponentFileSubclass();
        ConfigurationFile fileView = componentSubclass;

        fileView.setConfigurationFileName("shared.xml");
        fileView.setVersion("draft-A");
        fileView.setChecksum("Opaque:MiXeD");
        assertEquals("shared.xml", componentSubclass.getConfigurationFileName());
        assertEquals("draft-A", componentSubclass.getVersion());
        assertEquals("Opaque:MiXeD", componentSubclass.getChecksum());
        componentSubclass.setVersion("draft-B");
        assertEquals("draft-B", fileView.getVersion());
        assertTrue(baseSubclass instanceof ConfigurationFile);
        assertTrue(ownerSubclass instanceof SolutionOwner);
        assertTrue(componentSubclass instanceof SoftwareComponentConfigurationFile);
        assertEquals(ConfigurationFile.class, SoftwareComponentConfigurationFile.class.getSuperclass());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0002.02")
    void cf0002_02_declarationHierarchyIsSeparateFromEffectiveConfigurationBase() {
        assertFalse(ConfigurationObject.class.isAssignableFrom(ConfigurationFile.class));
        assertFalse(ConfigurationObject.class.isAssignableFrom(SolutionOwner.class));
        assertFalse(ConfigurationObject.class.isAssignableFrom(SoftwareComponentConfigurationFile.class));
        assertEquals(ConfigurationObject.class, new ConfigurationObject().getClass());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0003.01")
    void cf0003_01_declarationVersionChangesIndependently() {
        SoftwareComponentConfigurationFile file = new SoftwareComponentConfigurationFile();
        file.setVersion("draft-A");
        file.setSolutionName("software-4.2");
        file.setComponentConcept(topic("Concept", "Example", "1.7"));
        file.setVersion("draft-B");

        assertEquals("draft-B", file.getVersion());
        assertEquals("software-4.2", file.getSolutionName());
        assertEquals("1.7", file.getComponentConcept().getEntries().get(0).getVersion().orElseThrow());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0003.02")
    void cf0003_02_checksumTextIsOpaqueAndPreservedExactly() {
        ConfigurationFile file = new ConfigurationFile();
        String supplied = "Opaque-SHA256:MiXeD placeholder / not-verified";
        file.setChecksum(supplied);
        assertEquals(supplied, file.getChecksum());
        file.setChecksum("Replacement:0123456789ABCDEF");
        assertEquals("Replacement:0123456789ABCDEF", file.getChecksum());
    }

    @Test
    @DisplayName("CALLIOPE-CF-0004.01")
    void cf0004_01_conceptAndRoleTopicsRetainDistinctOrderedVersionedPaths() {
        Topic concept = Topic.builder().addEntry("Domain", "Example", "2")
                .addEntry("Concept", "Worker", "4.1").build();
        Topic role = Topic.builder().addEntry("Role", "Standalone", "9").build();
        SoftwareComponentConfigurationFile file = new SoftwareComponentConfigurationFile();
        file.setComponentConcept(concept);
        file.setComponentRole(role);

        assertSame(concept, file.getComponentConcept());
        assertSame(role, file.getComponentRole());
        assertEquals(2, file.getComponentConcept().getEntries().size());
        assertEquals("2", file.getComponentConcept().getEntries().get(0).getVersion().orElseThrow());
        assertEquals("4.1", file.getComponentConcept().getEntries().get(1).getVersion().orElseThrow());
        assertEquals(1, file.getComponentRole().getEntries().size());
        assertEquals("9", file.getComponentRole().getEntries().get(0).getVersion().orElseThrow());

        Topic replacementRole = Topic.builder().addEntry("Role", "Changed", "10").build();
        file.setComponentRole(replacementRole);
        assertSame(concept, file.getComponentConcept());
        assertSame(replacementRole, file.getComponentRole());
    }

    private static Topic topic(String qualifier, String value, String version) {
        return Topic.builder().addEntry(qualifier, value, version).build();
    }

    private static final class ConfigurationFileSubclass extends ConfigurationFile {
    }

    private static final class SolutionOwnerSubclass extends SolutionOwner {
    }

    private static final class ComponentFileSubclass extends SoftwareComponentConfigurationFile {
    }
}