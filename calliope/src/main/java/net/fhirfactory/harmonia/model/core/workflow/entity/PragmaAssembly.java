/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.workflow.entity;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.fhirfactory.harmonia.model.core.operations.entity.Deltion;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.DeltionMetadata;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.OperationalCanonical;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Validating Calliope entry point for detached Pragma representations.
 * Its expected operational role comes from the adapter's binding and is
 * independent of the undertaking concept in each representation. Managed
 * registration, reference resolution and authoritative persistence require
 * their own runtime operations.
 */
public final class PragmaAssembly {
    private static final String CONCEPT = "concept";
    private static final String WHERE_FROM = "whereFrom";
    private static final String INPUT = "input";
    private static final String ATTRIBUTES = "roleAttributeData";
    private static final int ATTRIBUTE_COUNT = 3;

    private final Topic role;

    /**
     * Binds assembly and projection to one complete operational role Topic.
     *
     * @param role expected role supplied by the integration configuration
     * @throws InformationModelException when the role is missing
     */
    public PragmaAssembly(Topic role) {
        this.role = ModelChecks.required(role, "role");
    }

    /**
     * Assembles a complete detached representation using the supplied UUID.
     *
     * @param id stable occurrence identifier
     * @param concept undertaking concept
     * @param whereFrom producing software-component instance reference
     * @param input exact input IU reference
     * @param metadata complete metadata supplied by the governing caller
     * @return an immutable Deltion with the bound role and canonical attributes
     * @throws InformationModelException when a required value is missing or invalid
     */
    public Deltion assemble(UUID id, Topic concept, SoftwareComponentInstanceReference whereFrom,
                            InformationUnitReference input, DeltionMetadata metadata) {
        Map<String, String> attributes = Map.of(
                CONCEPT, OperationalCanonical.topicText(concept, CONCEPT),
                WHERE_FROM, ModelChecks.required(whereFrom, WHERE_FROM).toCanonicalString(),
                INPUT, ModelChecks.required(input, INPUT).toCanonicalString());
        return Deltion.of(id, role, metadata, attributes);
    }

    /**
     * Checks stored data and restores its original identity and metadata.
     * The adapter must reject duplicate entries before building the map.
     *
     * @param expectedId UUID requested by the adapter
     * @param storedId UUID from the stored representation
     * @param storedRole complete stored operational role
     * @param attributes canonical attributes from the representation
     * @param metadata complete model metadata supplied by the adapter
     * @return a detached representation only after the whole record validates
     * @throws InformationModelException with a restore-qualified field when the record is rejected
     */
    public Deltion restore(UUID expectedId, UUID storedId, Topic storedRole, Map<String, String> attributes,
                           DeltionMetadata metadata) {
        try {
            ModelChecks.required(expectedId, "expectedId");
            ModelChecks.required(storedId, "id");
            if (!expectedId.equals(storedId)) {
                throw inconsistent("id");
            }
            requireAttributeBound(ModelChecks.required(attributes, ATTRIBUTES));
            Deltion restored = Deltion.of(storedId, storedRole, metadata, attributes);
            read(restored);
            return restored;
        } catch (InformationModelException rejected) {
            throw InformationModelException.of(rejected.getCategory(), "restore." + rejected.getField());
        }
    }

    /**
     * Validates the role and attributes and exposes their typed projection.
     *
     * @param value detached candidate
     * @return the four read-only work properties
     * @throws InformationModelException when the role or data is invalid for this binding
     */
    public Pragma project(Deltion value) {
        Attributes decoded = read(value);
        return Pragma.fromValidated(value, decoded.concept(), decoded.whereFrom(), decoded.input());
    }

    /**
     * Produces a complete successor with the same Pragma properties.
     * The governing operation supplies the proposed metadata and its authority.
     *
     * @param current predecessor representation
     * @param metadata proposed complete metadata
     * @return a detached successor passing the same transition checks as other candidates
     * @throws InformationModelException when metadata or a lifetime rule is invalid
     */
    public Deltion replaceMetadata(Deltion current, DeltionMetadata metadata) {
        ModelChecks.required(current, "current");
        Deltion proposed = Deltion.of(current.id(), current.role(), metadata, current.roleAttributeData());
        validateTransition(current, proposed);
        return proposed;
    }

    /**
     * Checks a proposed same-identity transition including separately assembled
     * candidates. A failed check leaves both snapshots untouched.
     *
     * @param current predecessor representation
     * @param proposed proposed successor representation
     * @throws InformationModelException when either representation or the transition is invalid
     */
    public void validateTransition(Deltion current, Deltion proposed) {
        ModelChecks.required(current, "current").requireSuccessor(proposed);
        read(current);
        read(proposed);
        ModelChecks.unchanged(current.roleAttributeData(), proposed.roleAttributeData(), ATTRIBUTES);
        // SecurityMetadata equality compares each complete requirement Topic.
        ModelChecks.unchanged(current.metadata().security(), proposed.metadata().security(), "security.requirements");
    }

    /** Checks the complete binding before returning any of the decoded fields. */
    private Attributes read(Deltion value) {
        ModelChecks.required(value, "deltion");
        if (!ModelChecks.sameVersionedTopic(role, value.role())) {
            throw inconsistent("role");
        }
        Map<String, String> attributes = value.roleAttributeData();
        requireAttributeBound(attributes);
        Topic concept = OperationalCanonical.parseTopic(attributes.get(CONCEPT), ATTRIBUTES + "." + CONCEPT);
        return new Attributes(concept,
                readReference(attributes, WHERE_FROM, SoftwareComponentInstanceReference::fromCanonicalString),
                readReference(attributes, INPUT, InformationUnitReference::fromCanonicalString));
    }

    /** Rejects extra keys without examining or disclosing their names. */
    private static void requireAttributeBound(Map<String, String> attributes) {
        if (attributes.size() > ATTRIBUTE_COUNT) {
            throw invalid(ATTRIBUTES);
        }
    }

    /** Rebases a reference diagnostic to the relevant Pragma attribute. */
    private static <T> T readReference(Map<String, String> attributes, String key, Function<String, T> decode) {
        String field = ATTRIBUTES + "." + key;
        String value = ModelChecks.required(attributes.get(key), field);
        try {
            return decode.apply(value);
        } catch (InformationModelException rejected) {
            String child = rejected.getField();
            String qualified = child.equals("reference") ? field : field + "." + child;
            throw InformationModelException.of(rejected.getCategory(), qualified);
        }
    }

    private static InformationModelException inconsistent(String field) {
        return InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT, field);
    }

    private static InformationModelException invalid(String field) {
        return InformationModelException.of(InformationFailureCategory.INVALID_INPUT, field);
    }

    private record Attributes(Topic concept, SoftwareComponentInstanceReference whereFrom,
                              InformationUnitReference input) {
    }
}
