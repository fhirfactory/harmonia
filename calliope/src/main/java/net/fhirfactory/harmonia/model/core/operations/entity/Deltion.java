/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
/**
 * Immutable representation of a logically mutable operational CoreObject.
 * A role-specific assembly path validates role data separately. An authorised
 * successor is a complete new representation under the same UUID. This model
 * validates structure and preservation rules for detached values.
 */
public final class Deltion {
    private final UUID id;
    private final Topic role;
    private final DeltionMetadata metadata;
    private final Map<String, String> roleAttributeData;

    private Deltion(UUID id, Topic role, DeltionMetadata metadata, Map<String, String> roleAttributeData) {
        this.id = ModelChecks.required(id, "id");
        this.role = ModelChecks.required(role, "role");
        this.metadata = ModelChecks.required(metadata, "metadata");
        this.roleAttributeData = copyAttributes(roleAttributeData);
    }

    /**
     * Builds a complete detached operational representation after common structural validation.
     * The caller must pass the value through its role-specific validating assembly path before use.
     *
     * @param id stable operational occurrence UUID
     * @param role complete operational classification Topic
     * @param metadata immutable common metadata
     * @param roleAttributeData role-owned canonical attributes, copied on input
     * @return an immutable common representation
     * @throws InformationModelException when a required value or attribute is invalid
     */
    public static Deltion of(UUID id, Topic role, DeltionMetadata metadata, Map<String, String> roleAttributeData) {
        return new Deltion(id, role, metadata, roleAttributeData);
    }

    /** {@return the stable occurrence UUID.} */
    public UUID id() {
        return id;
    }

    /** {@return the complete operational classification Topic.} */
    public Topic role() {
        return role;
    }

    /** {@return immutable metadata for this representation.} */
    public DeltionMetadata metadata() {
        return metadata;
    }

    /** {@return the read-only attribute snapshot for adapter-controlled interchange.} */
    public Map<String, String> roleAttributeData() {
        return roleAttributeData;
    }

    /**
     * Checks the common lifetime rules before the role checks its own data.
     * The predecessor remains valid even when the successor is rejected.
     * Role-specific rules must still be applied by the validating role assembler.
     *
     * @param proposed complete candidate representation
     * @throws InformationModelException when the common identity or lifecycle rules reject the candidate
     */
    public void requireSuccessor(Deltion proposed) {
        ModelChecks.required(proposed, "proposed");
        ModelChecks.unchanged(id, proposed.id, "id");
        if (!ModelChecks.sameVersionedTopic(role, proposed.role)) {
            throw InformationModelException.of(InformationFailureCategory.IMMUTABILITY_VIOLATION, "role");
        }
        metadata.origin().requirePreservedBy(proposed.metadata.origin());
        metadata.persistenceLifecycle().requireNoRegressionBy(proposed.metadata.persistenceLifecycle());
    }

    /** Copies the entries while checking that even unchecked adapter inputs carry strings. */
    private static Map<String, String> copyAttributes(Map<String, String> attributes) {
        ModelChecks.required(attributes, "roleAttributeData");
        Map<String, String> snapshot = new HashMap<>();
        for (Map.Entry<?, ?> entry : attributes.entrySet()) {
            Object key = ModelChecks.required(entry.getKey(), "roleAttributeData.key");
            if (!(key instanceof String name) || name.isBlank()) {
                throw invalid("roleAttributeData.key");
            }
            Object value = ModelChecks.required(entry.getValue(), "roleAttributeData.value");
            if (!(value instanceof String text)) {
                throw invalid("roleAttributeData.value");
            }
            snapshot.put(name, text);
        }
        return Map.copyOf(snapshot);
    }

    private static InformationModelException invalid(String field) {
        return InformationModelException.of(InformationFailureCategory.INVALID_INPUT, field);
    }
}
