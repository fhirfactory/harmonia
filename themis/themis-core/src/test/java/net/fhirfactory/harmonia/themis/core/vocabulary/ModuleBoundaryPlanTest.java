/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Checks Themis source descriptors against the accepted acyclic module and infrastructure ownership boundaries. */
class ModuleBoundaryPlanTest {
    /** Central alone owns PostgreSQL; Core/API stay below Central and Satellite receives only JGroups infrastructure. */
    @Test
    @DisplayName("THEMIS-MODULE-0001 Acyclic Maven and infrastructure ownership boundaries")
    void productionDescriptorsPreserveTheAgreedModuleDirection() throws IOException {
        Path root = repositoryRoot();
        String aggregator = read(root.resolve("themis/pom.xml"));
        String api = read(root.resolve("themis/themis-api/pom.xml"));
        String core = read(root.resolve("themis/themis-core/pom.xml"));
        String central = read(root.resolve("themis/themis-central/pom.xml"));
        String satellite = read(root.resolve("themis/themis-satellite/pom.xml"));

        assertTrue(aggregator.contains("<module>themis-api</module>"));
        assertTrue(aggregator.contains("<module>themis-core</module>"));
        assertTrue(aggregator.contains("<module>themis-central</module>"));
        assertTrue(aggregator.contains("<module>themis-satellite</module>"));
        assertTrue(api.contains("<artifactid>harmonia-calliope</artifactId>"));
        assertFalse(api.contains("<artifactId>themis-core</artifactId>"));
        assertFalse(api.contains("<artifactId>themis-central</artifactId>"));
        assertFalse(api.contains("org.jgroups"));
        assertFalse(api.contains("org.postgresql"));
        assertTrue(core.contains("<artifactId>themis-api</artifactId>"));
        assertFalse(core.contains("<artifactId>themis-central</artifactId>"));
        assertFalse(core.contains("<artifactId>themis-satellite</artifactId>"));
        assertFalse(core.contains("org.jgroups"));
        assertFalse(core.contains("org.postgresql"));
        assertTrue(central.contains("org.postgresql"));
        assertTrue(central.contains("org.jgroups"));
        assertTrue(central.contains("<artifactId>themis-core</artifactId>"));
        assertTrue(satellite.contains("org.jgroups"));
        assertFalse(satellite.contains("org.postgresql"));
        assertTrue(satellite.contains("<artifactId>themis-core</artifactId>"));
    }

    private static Path repositoryRoot() {
        Path candidate = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (candidate != null && !Files.isRegularFile(candidate.resolve("themis/pom.xml"))) {
            candidate = candidate.getParent();
        }
        if (candidate == null) {
            throw new AssertionError("Cannot locate the repository Themis aggregator from the test working directory");
        }
        return candidate;
    }

    private static String read(Path path) throws IOException {
        return Files.readString(path);
    }
}