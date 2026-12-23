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
 * An assertion about an exact authoritative IU representation. The UUID
 * and Managed Revision identify the referent. The complete IU Topic
 * corroborates it when the governing runtime resolves the reference.
 *
 * @param concept complete IU Topic
 * @param id IU UUID
 * @param managedRevision exact established positive Managed Revision
 */
public record InformationUnitReference(Topic concept, UUID id, long managedRevision) {
    /**
     * Checks reference structure. Evidence of the authoritative revision is
     * supplied and assessed by the governing runtime.
     *
     * @throws InformationModelException when a required field is absent or invalid
     */
    public InformationUnitReference {
        OperationalCanonical.topicText(concept, "concept");
        ModelChecks.required(id, "id");
        if (managedRevision <= 0) {
            throw OperationalCanonical.invalid("managedRevision");
        }
    }

    /** {@return the ordered IU concept values joined with periods for presentation.} */
    public String name() {
        return concept.getName();
    }

    /** {@return the complete canonical reference, including the exact revision.} */
    public String toCanonicalString() {
        return concept.getCanonicalNameWithVersion() + "." + id + "." + managedRevision;
    }

    /**
     * Decodes one exact canonical IU reference. The last two periods
     * delimit the UUID and decimal revision from the complete Topic.
     *
     * @param text canonical reference
     * @return structurally valid exact IU reference
     * @throws InformationModelException when text is absent, invalid or noncanonical
     */
    public static InformationUnitReference fromCanonicalString(String text) {
        OperationalCanonical.requireBounded(text, OperationalCanonical.IU_REFERENCE_LIMIT, "reference");
        int uuidEnd = text.lastIndexOf('.');
        int topicEnd = text.lastIndexOf('.', uuidEnd - 1);
        if (topicEnd < 1) {
            throw OperationalCanonical.invalid("reference");
        }
        Topic concept = OperationalCanonical.parseTopic(text.substring(0, topicEnd), "concept");
        UUID id = OperationalCanonical.parseUuid(text.substring(topicEnd + 1, uuidEnd), "id");
        long revision = OperationalCanonical.parseRevision(text.substring(uuidEnd + 1), "managedRevision");
        InformationUnitReference reference = new InformationUnitReference(concept, id, revision);
        OperationalCanonical.requireExact(text, reference.toCanonicalString(), "reference");
        return reference;
    }

    /** Compares the entire assertion, including the versions in the IU Topic. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof InformationUnitReference reference
                && managedRevision == reference.managedRevision
                && id.equals(reference.id)
                && concept.getEntries().equals(reference.concept.getEntries());
    }

    /** Hashes the same complete tuple used by equality. */
    @Override
    public int hashCode() {
        return Objects.hash(concept.getEntries(), id, managedRevision);
    }

    /** Returns a label safe for diagnostics. The canonical text may be sensitive. */
    @Override
    public String toString() {
        return "InformationUnitReference";
    }
}
