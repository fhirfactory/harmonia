/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.datatypes;

import java.util.Objects;

/**
 * Reusable immutable representation of validated container, content metadata and Content.
 *
 * <p>Each IU has exactly one representation (Draft 002.005 §1.6). The same
 * validated value may be reused by an explicitly governed non-IU information
 * model without creating an IU or changing IU cardinality. Governed
 * revisions preserve it, and this class deliberately offers no "with" methods:
 * a transformation that produces a new representation - even a semantically
 * equivalent one - must create a new IU with a new UUID and provenance
 * linking it to its source. Establishing a persistence locator later does not
 * replace this value either; Mnemosyne records that locator in the single
 * authoritative association for the IU revision (§2).</p>
 *
 * <p>The only authorised non-IU subtype is {@link AuditParcelContent}; sealing prevents an unchecked representation
 * from bypassing the same constituent validation and equality boundary.</p>
 *
 * <p>Immutable and safe for concurrent use.</p>
 */
public sealed class InformationRepresentation permits AuditParcelContent {
    /** Validated transport/container concept, schema and media type. */
    private final ContainerMetadata containerMetadata;
    /** Validated content concept, schema, media type and optional descriptive details. */
    private final ContentMetadata contentMetadata;
    /** Immutable exact inline bytes or opaque external locator. */
    private final Content content;

    /**
     * Validates inherited constituents for both the ordinary representation and its authorised audit subtype.
     *
     * @param containerMetadata required container description
     * @param contentMetadata required content description
     * @param content exactly one inline or reference carrier
     * @throws InformationModelException when a required constituent is absent or invalid
     */
    InformationRepresentation(ContainerMetadata containerMetadata, ContentMetadata contentMetadata, Content content) {
        this.containerMetadata = ModelChecks.required(containerMetadata, "representation.containerMetadata");
        this.contentMetadata = ModelChecks.required(contentMetadata, "representation.contentMetadata");
        this.content = ModelChecks.required(content, "representation.content");
    }

    /**
     * Creates the governed representation.
     *
     * @param containerMetadata container concept and schema
     * @param contentMetadata content concept, schema and detail
     * @param content exactly one inline or reference carrier
     * @return an immutable representation
     * @throws InformationModelException {@code MISSING_INPUT} when any argument is null
     */
    public static InformationRepresentation of(ContainerMetadata containerMetadata,
                                               ContentMetadata contentMetadata, Content content) {
        return new InformationRepresentation(containerMetadata, contentMetadata, content);
    }

    /**
     * Returns the container description.
     *
     * @return the container description
     */
    public final ContainerMetadata getContainerMetadata() {
        return containerMetadata;
    }

    /**
     * Returns the Content description.
     *
     * @return the Content description
     */
    public final ContentMetadata getContentMetadata() {
        return contentMetadata;
    }

    /**
     * Returns the Content carrier, which defensively copies inline bytes.
     *
     * @return the Content carrier, which defensively copies inline bytes
     */
    public final Content getContent() {
        return content;
    }

    /** Compares inherited constituents symmetrically and isolates subtype-specific facts from base values. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        InformationRepresentation that = (InformationRepresentation) other;
        return containerMetadata.equals(that.containerMetadata) && contentMetadata.equals(that.contentMetadata)
                && content.equals(that.content);
    }

    /** Hashes exactly the constituents participating in {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(containerMetadata, contentMetadata, content);
    }

    /** Delegates to constituents that already omit payload and locator values. */
    @Override
    public String toString() {
        return "InformationRepresentation{" + containerMetadata + ", " + contentMetadata + ", " + content + "}";
    }
}
