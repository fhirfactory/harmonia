/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity.datatypes;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Logical identity of one software-component instance within a solution.
 * The reference preserves the full component Topic, including entry versions.
 * Runtime attribution and authority are established independently.
 *
 * @param solutionName case-sensitive solution namespace
 * @param concept complete component Topic
 * @param id instance UUID
 */
public record SoftwareComponentInstanceReference(String solutionName, Topic concept, UUID id) {
    /**
     * Checks the required fields and their canonical representation bounds.
     *
     * @throws InformationModelException when a required field is absent or invalid
     */
    public SoftwareComponentInstanceReference {
        OperationalCanonical.requireSolution(solutionName, "solutionName");
        OperationalCanonical.topicText(concept, "concept");
        ModelChecks.required(id, "id");
    }

    /** {@return the ordered concept values joined with periods for presentation.} */
    public String name() {
        return concept.getName();
    }

    /** {@return the complete canonical identity, suitable for round trips.} */
    public String toCanonicalString() {
        return solutionName + ":" + concept.getCanonicalNameWithVersion() + "." + id;
    }

    /**
     * Decodes one exact canonical reference. The namespace excludes colons
     * and the UUID excludes periods, so the Topic's separators remain intact.
     *
     * @param text canonical reference
     * @return structurally valid component-instance reference
     * @throws InformationModelException when text is absent, invalid or noncanonical
     */
    public static SoftwareComponentInstanceReference fromCanonicalString(String text) {
        OperationalCanonical.requireBounded(text, OperationalCanonical.COMPONENT_REFERENCE_LIMIT, "reference");
        int namespaceEnd = text.indexOf(':');
        int topicEnd = text.lastIndexOf('.');
        if (namespaceEnd < 1 || topicEnd <= namespaceEnd + 1) {
            throw OperationalCanonical.invalid("reference");
        }
        String solutionName = text.substring(0, namespaceEnd);
        Topic concept = OperationalCanonical.parseTopic(text.substring(namespaceEnd + 1, topicEnd), "concept");
        UUID id = OperationalCanonical.parseUuid(text.substring(topicEnd + 1), "id");
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference(solutionName, concept, id);
        OperationalCanonical.requireExact(text, reference.toCanonicalString(), "reference");
        return reference;
    }

    /** Compares all fields including the exact version data in the Topic entries. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof SoftwareComponentInstanceReference reference
                && solutionName.equals(reference.solutionName)
                && concept.getEntries().equals(reference.concept.getEntries())
                && id.equals(reference.id);
    }

    /** Hashes the same complete tuple used by equality. */
    @Override
    public int hashCode() {
        return Objects.hash(solutionName, concept.getEntries(), id);
    }

    /** Returns a label safe for diagnostics. The canonical text may be sensitive. */
    @Override
    public String toString() {
        return "SoftwareComponentInstanceReference";
    }
}
