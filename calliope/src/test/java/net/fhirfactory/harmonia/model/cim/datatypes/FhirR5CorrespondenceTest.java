/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class FhirR5CorrespondenceTest {
    private static final String RESOURCE = "/net/fhirfactory/harmonia/model/cim/datatypes/";
    private static final String SHA256 = "0665193eff0bc0b9e773c0422afb8d7831b9653ce75060902f7bca5e3e5ef97b";
    private static final Map<String, Class<?>> TYPES = Map.ofEntries(
            Map.entry("Coding", Coding.class),
            Map.entry("CodeableConcept", CodeableConcept.class),
            Map.entry("Identifier", Identifier.class),
            Map.entry("Reference", Reference.class),
            Map.entry("Quantity", Quantity.class),
            Map.entry("SimpleQuantity", SimpleQuantity.class),
            Map.entry("Period", Period.class),
            Map.entry("Range", Range.class),
            Map.entry("Ratio", Ratio.class),
            Map.entry("HumanName", HumanName.class),
            Map.entry("Address", Address.class),
            Map.entry("ContactPoint", ContactPoint.class),
            Map.entry("ExtendedContactDetail", ExtendedContactDetail.class),
            Map.entry("Availability", Availability.class),
            Map.entry("Availability.AvailableTime", Availability.AvailableTime.class),
            Map.entry("Availability.NotAvailableTime", Availability.NotAvailableTime.class),
            Map.entry("Extension", Extension.class),
            Map.entry("Canonical", Canonical.class),
            Map.entry("PrimitiveValue", PrimitiveValue.class),
            Map.entry("FhirDate", FhirDate.class),
            Map.entry("FhirDateTime", FhirDateTime.class),
            Map.entry("FhirInstant", FhirInstant.class),
            Map.entry("FhirTime", FhirTime.class));

    @Test
    void pinnedR5ElementCorrespondenceMatchesTheOfflineSnapshotExtract() throws IOException {
        List<String> lines = read("fhir-r5-datatypes.tsv");
        List<String> extractLines = read("fhir-r5-snapshot-extract.tsv");
        assertTrue(lines.contains("# fhir-release=5.0.0"));
        assertTrue(lines.contains("# source-sha256=" + SHA256));
        assertTrue(extractLines.contains("# fhir-release=5.0.0"));
        assertTrue(extractLines.contains("# source-sha256=" + SHA256));
        assertTrue(extractLines.contains("# source-size=3004087"));
        assertTrue(extractLines.contains("# source-structure-definitions=71"));

        Map<String, String[]> snapshot = new HashMap<>();
        for (String line : extractLines) {
            if (line.isBlank() || line.startsWith("#") || line.startsWith("structure-definition\t")) {
                continue;
            }
            String[] columns = line.split("\t", -1);
            assertEquals(9, columns.length, line);
            assertTrue(snapshot.put(columns[0] + "\t" + columns[1], columns) == null,
                    "Duplicate snapshot path: " + line);
        }

        int checked = 0;
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] columns = line.split("\t", -1);
            assertEquals(8, columns.length, line);
            Class<?> type = TYPES.get(columns[0]);
            assertNotNull(type, columns[0]);
            RecordComponent component = Arrays.stream(type.getRecordComponents())
                    .filter(candidate -> candidate.getName().equals(columns[4]))
                    .findFirst().orElseThrow(() -> new AssertionError("Missing Java mapping for " + line));
            if (columns[2].endsWith("*")) {
                assertTrue(List.class.isAssignableFrom(component.getType()), line);
            }
            assertTrue(List.of("native", "profiled", "local-projection").contains(columns[6]), line);
            if (columns[6].equals("local-projection")) {
                assertEquals("-", columns[5], line);
            } else {
                String definition = columns[0].split("\\.", 2)[0];
                String[] element = snapshot.get(definition + "\t" + columns[5]);
                assertNotNull(element, "Missing published R5 snapshot row for " + line);
                assertEquals(columns[2], element[2], line);
                if (columns[3].equals("choice")) {
                    assertTrue(element[3].contains(";"), "Expected a multi-type choice in " + line);
                } else {
                    boolean typeMatches = Arrays.asList(element[3].split(";", -1)).contains(columns[3])
                            || Arrays.stream(element[4].split(";", -1))
                                    .anyMatch(annotation -> annotation.endsWith("=" + columns[3]));
                    assertTrue(typeMatches, "FHIR type differs from pinned snapshot: " + line);
                }
                if (columns[6].equals("profiled")
                        && (columns[0].equals("Range") || columns[0].equals("Ratio"))) {
                    assertTrue(element[5].contains("http://hl7.org/fhir/StructureDefinition/SimpleQuantity"), line);
                }
            }
            checked++;
        }
        assertTrue(checked >= 81, "Expected the selected FHIR R5 datatype element inventory");

        String organization = "http://hl7.org/fhir/StructureDefinition/Organization";
        for (String key : List.of("ExtendedContactDetail\tExtendedContactDetail.organization",
                "Identifier\tIdentifier.assigner")) {
            String[] element = snapshot.get(key);
            assertNotNull(element, key);
            assertEquals("", element[5], key);
            assertEquals(organization, element[6], key);
        }
        assertTrue(snapshot.values().stream()
                .filter(element -> Arrays.asList(element[3].split(";", -1)).contains("Reference")
                        && !element[6].isBlank())
                .allMatch(element -> element[5].isBlank()));

        String[] canonicalUrl = lines.stream()
                .filter(line -> line.startsWith("Canonical\turl\t"))
                .map(line -> line.split("\t", -1))
                .findFirst().orElseThrow();
        assertEquals("0..1", canonicalUrl[2]);
        assertTrue(canonicalUrl[7].contains("fragment-only #id"));

        String[] simpleQuantityComparator = snapshot.get("SimpleQuantity\tQuantity.comparator");
        assertNotNull(simpleQuantityComparator);
        assertEquals("0..0", simpleQuantityComparator[2]);
        assertTrue(simpleQuantityComparator[8].contains("ele-1:error"));
        assertTrue(snapshot.get("SimpleQuantity\tQuantity")[8].contains("sqty-1:error"));
        assertEquals("required|http://hl7.org/fhir/ValueSet/quantity-comparator|5.0.0",
                snapshot.get("Quantity\tQuantity.comparator")[7]);
        assertTrue(snapshot.get("Coding\tCoding")[8].contains("cod-1:warning"));
        assertTrue(snapshot.get("Reference\tReference")[8].contains("ref-2:error"));
    }

    @Test
    void pinnedInvariantDispositionsNameImplementedAndDeferredRules() throws IOException {
        Map<String, List<String>> invariants = read("fhir-r5-invariants.tsv").stream()
                .filter(line -> !line.isBlank() && !line.startsWith("#"))
                .map(line -> line.split("\t", -1))
                .collect(Collectors.groupingBy(columns -> columns[0],
                        Collectors.mapping(columns -> columns[1] + ":" + columns[2], Collectors.toList())));

        assertEquals(List.of("per-1:PARTIAL"), invariants.get("Period"));
        assertEquals(List.of("qty-3:ENFORCED"), invariants.get("Quantity"));
        assertEquals(List.of("unit-match:ENFORCED", "rng-2:ENFORCED"), invariants.get("Range"));
        assertEquals(List.of("sqty-1:ENFORCED"), invariants.get("SimpleQuantity"));
        assertEquals(List.of("rat-1:ENFORCED"), invariants.get("Ratio"));
        assertEquals(List.of("ref-2:ENFORCED", "ref-1:DEFERRED"), invariants.get("Reference"));
        assertEquals(List.of("cod-1:WARNING"), invariants.get("Coding"));
    }

    @Test
    void pinnedTerminologyEnumsRetainFHIRBindingCodes() {
        assertEquals(List.of("usual", "official", "temp", "secondary", "old"),
                Arrays.stream(IdentifierUse.values()).map(IdentifierUse::code).toList());
        assertEquals(List.of("usual", "official", "temp", "nickname", "anonymous", "old", "maiden"),
                Arrays.stream(NameUse.values()).map(NameUse::code).toList());
        assertEquals(List.of("home", "work", "temp", "old", "billing"),
                Arrays.stream(AddressUse.values()).map(AddressUse::code).toList());
        assertEquals(List.of("postal", "physical", "both"),
                Arrays.stream(AddressType.values()).map(AddressType::code).toList());
        assertEquals(List.of("phone", "fax", "email", "pager", "url", "sms", "other"),
                Arrays.stream(ContactPointSystem.values()).map(ContactPointSystem::code).toList());
        assertEquals(List.of("home", "work", "temp", "old", "mobile"),
                Arrays.stream(ContactPointUse.values()).map(ContactPointUse::code).toList());
        assertEquals(List.of("<", "<=", ">=", ">", "ad"),
                Arrays.stream(QuantityComparator.values()).map(QuantityComparator::code).toList());
        assertTrue(QuantityComparator.AD.isDefinedIn(FhirRelease.R5));
        assertFalse(QuantityComparator.AD.isDefinedIn(FhirRelease.R4));
    }

    private static List<String> read(String name) throws IOException {
        InputStream input = FhirR5CorrespondenceTest.class.getResourceAsStream(RESOURCE + name);
        assertNotNull(input, name);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        }
    }
}