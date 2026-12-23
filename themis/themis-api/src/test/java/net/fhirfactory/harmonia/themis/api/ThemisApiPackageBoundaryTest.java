/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Protects the conceptual, infrastructure-independent boundary of Themis API. */
class ThemisApiPackageBoundaryTest {
    private static final String API_PACKAGE = "net.fhirfactory.harmonia.themis.api";
    private static final Pattern PACKAGE = Pattern.compile("(?m)^package\\s+([\\w.]+)\\s*;");
    private static final Pattern IMPORT = Pattern.compile(
            "(?m)^\\s*import\\s+(?:static\\s+)?([\\w.]+)(?:\\.\\*)?\\s*;");
    private static final Set<String> CONTRACT_PACKAGES = Set.of(
            "authorisation", "context", "facts", "facts.valuesets", "identity", "passport", "repository",
            "vocabulary");
    private static final Set<String> FORBIDDEN_PACKAGE_NAMES = Set.of(
            "snapshot", "distribution", "journal", "heartbeat", "middleware", "transport");

    @Test
    void applicationContractsAreGroupedByConceptAndNotMiddlewareMechanism() throws IOException {
        Path sourceRoot = sourceRoot();
        List<Path> sources = javaSources(sourceRoot);

        assertFalse(sources.isEmpty(), "The API module must contain source contracts");
        for (Path source : sources) {
            if (source.getFileName().toString().equals("package-info.java")) {
                continue;
            }
            Matcher declaration = PACKAGE.matcher(Files.readString(source));
            assertTrue(declaration.find(), () -> source + " has no package declaration");
            String packageName = declaration.group(1);
            assertTrue(packageName.startsWith(API_PACKAGE + "."),
                    () -> source + " exposes a class in the API umbrella package");
            String concept = packageName.substring(API_PACKAGE.length() + 1);
            assertTrue(CONTRACT_PACKAGES.contains(concept),
                    () -> source + " is not in an established conceptual API package: " + concept);
            for (String forbidden : FORBIDDEN_PACKAGE_NAMES) {
                assertFalse(concept.equals(forbidden) || concept.startsWith(forbidden + "."),
                        () -> source + " exposes an internal middleware package " + concept);
            }
        }
    }

    @Test
    void applicationContractsDependOnlyOnJdkAndCalliopeValues() throws IOException {
        for (Path source : javaSources(sourceRoot())) {
            Matcher imports = IMPORT.matcher(Files.readString(source));
            while (imports.find()) {
                String imported = imports.group(1);
                assertTrue(imported.startsWith("java.") || imported.startsWith("javax.")
                                || imported.startsWith("net.fhirfactory.harmonia.model.")
                                || imported.startsWith(API_PACKAGE + "."),
                        () -> source + " imports infrastructure or another module: " + imported);
            }
        }
    }

    @Test
    void middlewareAndTechnologyContractsAreAbsentFromTheApiSourceTree() {
        Path apiRoot = sourceRoot().resolve("net/fhirfactory/harmonia/themis/api");
        for (String internalPackage : List.of("snapshot", "distribution", "journal", "heartbeat")) {
            assertFalse(Files.exists(apiRoot.resolve(internalPackage)),
                    () -> "internal package remains under Themis API: " + internalPackage);
        }
    }

    private static List<Path> javaSources(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        }
    }

    private static Path sourceRoot() {
        Path workingDirectory = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        Path moduleSources = workingDirectory.resolve("src/main/java");
        if (Files.isDirectory(moduleSources)) {
            return moduleSources;
        }
        Path reactorSources = workingDirectory.resolve("themis/themis-api/src/main/java");
        if (Files.isDirectory(reactorSources)) {
            return reactorSources;
        }
        throw new AssertionError("Cannot locate Themis API src/main/java from " + workingDirectory);
    }
}