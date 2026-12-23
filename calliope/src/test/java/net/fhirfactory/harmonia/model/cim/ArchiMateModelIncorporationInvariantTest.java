/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fhirfactory.harmonia.model.cim.datatypes.DataValue;
import org.junit.jupiter.api.Test;

/** Guards the authorised Increment 1 source boundary and its sealed datatype vocabulary. */
class ArchiMateModelIncorporationInvariantTest {
    private static final Set<String> CIM_SUPPORT_TYPES = Set.of(
            "CompositeBusinessElement", "Current", "DataConceptAspect", "Element", "ElementDigest",
            "ElementDigestEntry", "ElementValidationException", "InternalReference", "Local",
            "LocalIdentifier", "Snapshot");

    private static final Set<String> DATATYPE_TYPES = Set.of(
            "Address", "AddressType", "AddressUse", "Availability", "Canonical", "Checks", "CodeableConcept",
            "Coding", "ContactPoint", "ContactPointSystem", "ContactPointUse", "DataValue", "ElementMetadata",
            "ExtendedContactDetail", "Extension", "FhirDate", "FhirDateTime", "FhirInstant", "FhirRelease",
            "FhirTime", "HumanName", "Identifier", "IdentifierUse", "NameUse", "Period", "PositiveInt",
            "PrimitiveMetadata", "PrimitiveType", "PrimitiveValue", "Quantity", "QuantityComparator", "Range",
            "Ratio", "Reference", "SimpleQuantity", "TemporalPrecision", "UnsignedInt");

    private static final Set<String> DATA_VALUE_TYPES = Set.of(
            "PrimitiveValue", "FhirDate", "FhirDateTime", "FhirInstant", "FhirTime", "Canonical", "PositiveInt",
            "UnsignedInt", "Coding", "CodeableConcept", "Identifier", "Reference", "Quantity", "SimpleQuantity",
            "Range", "Ratio", "Period", "HumanName", "Address", "ContactPoint", "ExtendedContactDetail",
            "Availability");

    /** Verifies that only the authorised ArchiMate, datatype and generic support packages are present. */
    @Test
    void cimSourceContainsOnlyTheAuthorisedFoundationAndPackages() throws IOException {
        Path cimRoot = sourceRoot().resolve("net/fhirfactory/harmonia/model/cim");
        Set<String> packages;
        try (Stream<Path> entries = Files.list(cimRoot)) {
            packages = entries.filter(Files::isDirectory)
                    .map(path -> path.getFileName().toString())
                    .collect(Collectors.toSet());
        }

        assertEquals(Set.of("archimate", "datatypes"), packages);
        assertEquals(CIM_SUPPORT_TYPES, directJavaFileNames(cimRoot));
        assertEquals(DATATYPE_TYPES, directJavaFileNames(cimRoot.resolve("datatypes")));
    }

    /** Verifies that the sealed FHIR-shaped value family has exactly its authorised direct members. */
    @Test
    void dataValueIsSealedToTheAuthorisedDatatypeFamily() {
        assertTrue(DataValue.class.isSealed());
        Set<String> permittedTypes = Arrays.stream(DataValue.class.getPermittedSubclasses())
                .map(Class::getSimpleName)
                .collect(Collectors.toSet());

        assertEquals(DATA_VALUE_TYPES, permittedTypes);
    }

    /** Returns the direct Java source filenames under one governed package directory. */
    private static Set<String> directJavaFileNames(Path root) throws IOException {
        try (Stream<Path> entries = Files.list(root)) {
            return entries.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(path -> path.getFileName().toString().replaceFirst("\\.java$", ""))
                    .collect(Collectors.toSet());
        }
    }

    /** Locates Calliope source from either a module-scoped or reactor-scoped Maven test run. */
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