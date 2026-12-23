/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Guards the Calliope model package split and its one-way workflow dependency. */
class CalliopePackageBoundaryTest {
    private static final String OLD_OPERATIONAL_PACKAGE = "net.fhirfactory.harmonia.model.core.operational";
    private static final Pattern IMPORT = Pattern.compile(
            "(?m)^\\s*import\\s+(?:static\\s+)?([\\w.]+)(?:\\.\\*)?\\s*;");

    @Test
    void operationalModelDoesNotImportWorkflowImplementation() throws IOException {
        Path modelRoot = sourceRoot().resolve("net/fhirfactory/harmonia/model/core");
        List<Path> operationSources = javaSources(modelRoot.resolve("operations"));

        assertFalse(operationSources.isEmpty(), "the operations package must contain model sources");
        for (Path source : operationSources) {
            Matcher imports = IMPORT.matcher(Files.readString(source));
            while (imports.find()) {
                String imported = imports.group(1);
                assertFalse(imported.startsWith("net.fhirfactory.harmonia.model.core.workflow."),
                        () -> source + " imports workflow implementation " + imported);
            }
        }
    }

    @Test
    void movedModelPackagesUseOnlyJdkAndCalliopeDependencies() throws IOException {
        Path modelRoot = sourceRoot().resolve("net/fhirfactory/harmonia/model/core");
        List<Path> modelSources = Stream.concat(javaSources(modelRoot.resolve("operations")).stream(),
                javaSources(modelRoot.resolve("workflow")).stream()).toList();

        assertFalse(modelSources.isEmpty(), "the moved model packages must contain source files");
        for (Path source : modelSources) {
            Matcher imports = IMPORT.matcher(Files.readString(source));
            while (imports.find()) {
                String imported = imports.group(1);
                assertTrue(imported.startsWith("java.") || imported.startsWith("javax.")
                                || imported.startsWith("net.fhirfactory.harmonia."),
                        () -> source + " imports an external model dependency " + imported);
            }
        }
    }

    @Test
    void securityModelsUseOnlyJdkAndCalliopeDependencies() throws IOException {
        Path securityRoot = sourceRoot().resolve("net/fhirfactory/harmonia/model/core/security");
        List<Path> securitySources = javaSources(securityRoot);

        assertFalse(securitySources.isEmpty(), "Themis security values must remain in Calliope");
        for (Path source : securitySources) {
            Matcher imports = IMPORT.matcher(Files.readString(source));
            while (imports.find()) {
                String imported = imports.group(1);
                assertTrue(imported.startsWith("java.") || imported.startsWith("javax.")
                                || imported.startsWith("net.fhirfactory.harmonia.model."),
                        () -> source + " imports a non-Calliope security dependency " + imported);
            }
        }
    }

    @Test
    void oldOperationalPackageIsAbsentFromCalliopeMainSources() throws IOException {
        Path mainSources = sourceRoot();
        Path modelRoot = mainSources.resolve("net/fhirfactory/harmonia/model/core");

        assertFalse(Files.exists(modelRoot.resolve("operational")), "the superseded package directory remains");
        for (Path source : javaSources(mainSources)) {
            assertFalse(Files.readString(source).contains(OLD_OPERATIONAL_PACKAGE),
                    () -> "legacy operational package reference remains in " + source);
        }
    }

    private static List<Path> javaSources(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".java")).toList();
        }
    }

    private static Path sourceRoot() {
        Path workingDirectory = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        Path moduleSources = workingDirectory.resolve("src/main/java");
        if (Files.isDirectory(moduleSources)) {
            return moduleSources;
        }
        Path reactorSources = workingDirectory.resolve("calliope/src/main/java");
        if (Files.isDirectory(reactorSources)) {
            return reactorSources;
        }
        throw new AssertionError("Cannot locate Calliope src/main/java from " + workingDirectory);
    }
}