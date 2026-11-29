/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationQuality;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationUnitRelationship;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Relationships;
import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.QualityGrade;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipRole;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.RelationshipType;
import net.fhirfactory.harmonia.model.core.naming.Topic;

import static net.fhirfactory.harmonia.experiment.iu.Wire.*;

/**
 * Versioned experiment wire profile for inline fixture IUs. A kind tag implies the
 * fixed schema, quality and authority; only instance metadata is written per value.
 * Values outside this profile are rejected so metadata is never silently discarded.
 */
final class IuCodec {
    private static final int VERSION = 1;
    private static final int MAX_CONTENT = MAX_PAYLOAD + 32_768;
    private static final int MAX_RELATIONSHIPS = MAX_ITEMS + 1;
    private static final String MEDIA_TYPE = "application/octet-stream";
    private static final String DESCRIPTION = "Synthetic Stage 1 fixture";
    private static final InformationMetadata DEFAULTS = InformationMetadata.initial(topic("Authority", "Synthetic"));
    private static final InformationQuality QUALITY = InformationQuality.of("Stage1", QualityGrade.INFORMATIONAL,
            Map.of());
    private static final ContainerMetadata CONTAINER =
            InformationVocabulary.rawContainer(topic("Container", "Stage1"), MEDIA_TYPE);

    private IuCodec() {
    }

    /** Independent representation kinds for the lab codec. Ordinals are part of version 1. */
    enum Kind {
        WHOLE, STABLE, STATE, FACT;

        final Topic concept = topic("Fixture", name());
        final ContentMetadata contentMetadata = ContentMetadata.of(concept, InformationVocabulary.rawContentSchema(),
                MEDIA_TYPE, ContentDetail.empty());
    }

    /** Builds a Calliope IU with an independent UUID and unestablished persistence lifecycle. */
    static InformationUnit unit(UUID id, Kind kind, byte[] body, List<InformationUnitRelationship> links) {
        return InformationUnit.builder().id(id).informationConcept(kind.concept).description(DESCRIPTION)
                .quality(QUALITY).metadata(links.isEmpty() ? DEFAULTS
                        : DEFAULTS.withRelationships(Relationships.of(links)))
                .representation(InformationRepresentation.of(CONTAINER, kind.contentMetadata, Content.inline(body)))
                .build();
    }

    /** Encodes one IU within the fixed profile. The input Content is already in typed wire form. */
    static byte[] encodeUnit(InformationUnit unit) {
        Kind kind = kindOf(unit);
        InformationMetadata metadata = unit.getMetadata();
        if (!supported(unit, kind, metadata)) {
            throw new IllegalArgumentException("IU metadata is outside the Stage 1 wire profile");
        }
        List<InformationUnitRelationship> links = metadata.getRelationships().getRelationships();
        if (links.size() > MAX_RELATIONSHIPS) {
            throw new IllegalArgumentException("Too many IU relationships");
        }
        return encode(output -> {
            output.writeByte(VERSION);
            output.writeByte(kind.ordinal());
            writeUuid(output, unit.getId());
            output.writeInt(links.size());
            for (InformationUnitRelationship link : links) {
                if (link.getType() != RelationshipType.INTERNAL_IU) {
                    throw new IllegalArgumentException("Stage 1 encodes only internal IU relationship targets");
                }
                output.writeByte(roleTag(link.getRole()));
                writeUuid(output, link.getTargetInformationUnitId().orElseThrow());
            }
            writeBytes(output, body(unit, kind), MAX_CONTENT);
        });
    }

    /** Rebuilds the exact profile IU through Calliope's validated builders. */
    static InformationUnit decodeUnit(byte[] bytes) {
        return decode(bytes, input -> {
            requireHeader(input, VERSION);
            int tag = input.readUnsignedByte();
            Kind[] kinds = Kind.values();
            if (tag >= kinds.length) {
                throw new IllegalArgumentException("Unsupported IU fixture kind");
            }
            UUID id = readUuid(input);
            int size = count(input, MAX_RELATIONSHIPS);
            List<InformationUnitRelationship> links = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                RelationshipRole role = switch (input.readUnsignedByte()) {
                    case 1 -> RelationshipRole.BASED_ON;
                    case 2 -> RelationshipRole.DERIVED_FROM;
                    default -> throw new IllegalArgumentException("Unsupported IU relationship role");
                };
                links.add(InformationUnitRelationship.toInformationUnit(role, readUuid(input)));
            }
            return unit(id, kinds[tag], readBytes(input, MAX_CONTENT), links);
        });
    }

    /** Reads inline Content, preserving Calliope's defensive-copy cost in the measurements. */
    static byte[] body(InformationUnit unit, Kind expected) {
        if (!sameConcept(unit, expected)) {
            throw new IllegalArgumentException("Unexpected IU fixture kind");
        }
        return unit.getRepresentation().getContent().getData()
                .orElseThrow(() -> new IllegalArgumentException("Stage 1 requires inline Content"));
    }

    static int linkCount(InformationUnit unit) {
        return unit.getMetadata().getRelationships().getRelationships().size();
    }

    private static boolean supported(InformationUnit unit, Kind kind, InformationMetadata metadata) {
        return DESCRIPTION.equals(unit.getDescription())
                && QUALITY.equals(unit.getQuality())
                && CONTAINER.equals(unit.getRepresentation().getContainerMetadata())
                && kind.contentMetadata.equals(unit.getRepresentation().getContentMetadata())
                && metadata.getInformationAuthority().getCanonicalNameWithVersion()
                        .equals(DEFAULTS.getInformationAuthority().getCanonicalNameWithVersion())
                && DEFAULTS.getPersistenceLifecycle().equals(metadata.getPersistenceLifecycle())
                && DEFAULTS.getCacheLifecycle().equals(metadata.getCacheLifecycle())
                && DEFAULTS.getOrigin().equals(metadata.getOrigin())
                && DEFAULTS.getCoordinates().equals(metadata.getCoordinates())
                && DEFAULTS.getSecurity().equals(metadata.getSecurity());
    }

    private static Kind kindOf(InformationUnit unit) {
        for (Kind kind : Kind.values()) {
            if (sameConcept(unit, kind)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("Unknown IU fixture kind");
    }

    private static boolean sameConcept(InformationUnit unit, Kind kind) {
        return unit.getInformationConcept() == kind.concept
                || kind.concept.getCanonicalNameWithVersion().equals(
                        unit.getInformationConcept().getCanonicalNameWithVersion());
    }

    private static int roleTag(RelationshipRole role) {
        return switch (role) {
            case BASED_ON -> 1;
            case DERIVED_FROM -> 2;
            default -> throw new IllegalArgumentException("Unsupported IU relationship role");
        };
    }

    private static Topic topic(String qualifier, String value) {
        return Topic.builder().addEntry("System", "Stage1").addEntry(qualifier, value).build();
    }
}
