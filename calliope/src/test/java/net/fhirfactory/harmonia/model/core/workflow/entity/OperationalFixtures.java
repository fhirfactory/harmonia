/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.workflow.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.operations.entity.Deltion;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.ActivityMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.OriginMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.junit.jupiter.api.function.Executable;

/** Independent expected values from the design's grammar and a fixture-only role. */
public final class OperationalFixtures {
    static final UUID PRAGMA_ID = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e");
    public static final UUID COMPONENT_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    public static final UUID IU_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    static final Topic ROLE = Topic.builder().addEntry("OperationalRole", "Pragma", "1").build();
    public static final Topic UNDERTAKING = Topic.builder().addEntry("Domain", "ICT")
            .addEntry("Scope", "Undertakings", "1.0").addEntry("Entity", "AdmissionReview").build();
    public static final Topic COMPONENT = Topic.builder().addEntry("Component", "Ponos")
            .addEntry("Group", "WorkflowGroup").addEntry("Service", "AdmissionServices")
            .addEntry("Component", "AdmissionParser", "2.4").build();
    public static final Topic IU = Topic.builder().addEntry("System", "Harmonia")
            .addEntry("Concept", "Observation", "2.1").build();
    static final Topic ORIGIN = Topic.builder().addEntry("System", "Harmonia", "1").build();
    static final Topic SECURITY = Topic.builder().addEntry("Policy", "Restricted", "1").build();
    static final Topic ACTOR = Topic.builder().addEntry("Component", "AdmissionParser", "2.4").build();
    static final Instant EVENT_INSTANT = Instant.parse("2026-11-01T10:15:30Z");
    static final String CONCEPT_TEXT = "Domain=ICT.Scope:1\\.0=Undertakings.Entity=AdmissionReview";
    public static final String COMPONENT_TEXT = "Harmonia:Component=Ponos.Group=WorkflowGroup.Service=AdmissionServices."
            + "Component:2\\.4=AdmissionParser.550e8400-e29b-41d4-a716-446655440000";
    public static final String IU_TEXT = "System=Harmonia.Concept:2\\.1=Observation.123e4567-e89b-12d3-a456-426614174000.42";
    static final Map<String, String> ATTRIBUTES = Map.of("concept", CONCEPT_TEXT, "whereFrom", COMPONENT_TEXT,
            "input", IU_TEXT);
    static final PragmaAssembly ASSEMBLY = new PragmaAssembly(ROLE);

    private OperationalFixtures() {
    }

    public static SoftwareComponentInstanceReference componentReference() {
        return new SoftwareComponentInstanceReference("Harmonia", COMPONENT, COMPONENT_ID);
    }

    public static InformationUnitReference iuReference() {
        return new InformationUnitReference(IU, IU_ID, 42);
    }

    static DeltionMetadata metadata() {
        return new DeltionMetadata(OriginMetadata.unknown().establishSourceSystem(ORIGIN),
                SecurityMetadata.of(Set.of(SECURITY)), InformationCoordinates.unplaced(),
                PersistenceLifecycleMetadata.notEstablished().withManagedRevision(3),
                CacheLifecycleMetadata.notCached().withActiveGeneration("generation-1"),
                new ActivityMetadata(Optional.of(EVENT_INSTANT), Optional.empty(), Optional.of(ACTOR)));
    }

    static Deltion assemble() {
        return ASSEMBLY.assemble(PRAGMA_ID, UNDERTAKING, componentReference(), iuReference(), metadata());
    }

    public static InformationModelException rejection(InformationFailureCategory category, String field, Executable action) {
        InformationModelException failure = assertThrows(InformationModelException.class, action);
        assertEquals(category, failure.getCategory());
        assertEquals(field, failure.getField());
        assertEquals("Information model " + category.name() + " at field " + field, failure.getMessage());
        assertNull(failure.getCause(), "the diagnostic must not retain an exception containing rejected data");
        return failure;
    }
}
