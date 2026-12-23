/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditContextMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement.Evidence;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Creates and verifies the versioned, payload-independent fingerprint of relational Context constituents.
 *
 * <p>Context is stored in normalized tables, not as a serialized AuditEvent. This fingerprint binds those rows,
 * their child collections, the selected Value identity, and source-security-label snapshots so accidental or
 * privileged changes are detected before reconstruction. Exact Value octets have a separate SHA-256 digest.</p>
 */
final class AuditContextIntegrity {
    /** Domain separator prevents this digest from being confused with payload or future Context fingerprints. */
    private static final String FORMAT_DOMAIN = "KleioContext.v1";

    /** Utility classes are not instantiated. */
    private AuditContextIntegrity() {
        throw new UnsupportedOperationException("AuditContextIntegrity is a static utility");
    }

    /**
     * Builds the exact Context value from an established parcel and explicit capture detector.
     *
     * @param parcel immutable captured assertion with its writer route and persisted time established
     * @param detector independently authenticated detecting component, verified independently of origin and writer
     * @param valueIdentifier identity of the separate BYTEA Value row
     * @return immutable relational Context projection without payload bytes
     */
    static AuditContextMetadata metadata(AuditParcel parcel, SoftwareComponentInstanceReference detector,
                                         UUID valueIdentifier) {
        Objects.requireNonNull(parcel, "parcel");
        return new AuditContextMetadata(parcel.getIdentifier(), java.util.Optional.ofNullable(valueIdentifier), parcel.getTimeCaptured(),
                parcel.getTimePersisted().orElseThrow(), parcel.getOrigin(), detector, parcel.getRouting(),
                parcel.getClassification(), parcel.getSecurityMetadata(),
                parcel.getInformation().getContainerMetadata(), parcel.getInformation().getContentMetadata(),
                parcel.getInformation().getAuditChecksum());
    }

    /**
     * Computes the stable fingerprint for Context columns and ordered child records.
     *
     * <p>Every string is UTF-8 length-prefixed; absent values use length {@code -1}, which differs from empty text.
     * Sequence numbers and collection counts make boundaries explicit. Topics and component references use their
     * complete version-qualified canonical forms.</p>
     *
     * @param metadata immutable relational Context projection
     * @param sourceSecurityLabelJson source-native Coding snapshots in original order
     * @return 32-byte SHA-256 digest
     */
    static byte[] digest(AuditContextMetadata metadata, List<String> sourceSecurityLabelJson, HistoricalEvidence.Binding history, AuditOperation operation, Evidence evidence) {
        Objects.requireNonNull(metadata, "metadata");
        List<String> labels = List.copyOf(sourceSecurityLabelJson);
        MessageDigest digest = newSha256();
        update(digest, FORMAT_DOMAIN);
        update(digest, metadata.identifier().toString());
        update(digest, metadata.valueIdentifier().map(UUID::toString).orElse(null));
        if (history != null) {
            history.fields().forEach(field -> update(digest, field));
        }
        if (evidence != null) {
            update(digest, "enforcement.v1");
            evidence.fields().forEach(field -> update(digest, field));
        }
        if (operation != null) {
            update(digest, "operation.v1");
            operation.fields().forEach(field -> update(digest, field));
        }
        update(digest, metadata.timeCaptured());
        update(digest, metadata.timePersisted());
        update(digest, metadata.origin().toCanonicalString());
        update(digest, metadata.detector().toCanonicalString());
        update(digest, metadata.classification().map(Topic::getCanonicalNameWithVersion).orElse(null));

        update(digest, "route");
        update(digest, Integer.toString(metadata.routing().size()));
        metadata.routing().forEach((sequence, component) -> {
            update(digest, Integer.toString(sequence));
            update(digest, component.toCanonicalString());
        });

        List<Topic> requirements = metadata.securityMetadata().getRequirements().stream()
                .sorted(Comparator.comparing(Topic::getCanonicalNameWithVersion)).toList();
        update(digest, "securityRequirements");
        update(digest, Integer.toString(requirements.size()));
        requirements.forEach(requirement -> update(digest, requirement.getCanonicalNameWithVersion()));

        update(digest, metadata.containerMetadata().getContainerConcept().getCanonicalNameWithVersion());
        update(digest, metadata.containerMetadata().getContainerSchema().getCanonicalNameWithVersion());
        update(digest, metadata.containerMetadata().getContainerMediaType());
        update(digest, metadata.contentMetadata().getContentConcept().getCanonicalNameWithVersion());
        update(digest, metadata.contentMetadata().getContentSchema().getCanonicalNameWithVersion());
        update(digest, metadata.contentMetadata().getContentMediaType());

        var detail = metadata.contentMetadata().getContentDetail();
        update(digest, detail.getSize().map(Object::toString).orElse(null));
        update(digest, detail.getLanguage().orElse(null));
        update(digest, detail.getHeight().map(Object::toString).orElse(null));
        update(digest, detail.getWidth().map(Object::toString).orElse(null));
        update(digest, detail.getFrames().map(Object::toString).orElse(null));
        update(digest, detail.getDuration().map(Object::toString).orElse(null));
        update(digest, detail.getPages().map(Object::toString).orElse(null));
        update(digest, detail.getChecksum().orElse(null));
        update(digest, detail.getChecksumAlgorithm().orElse(null));
        update(digest, metadata.auditChecksum());

        update(digest, "sourceSecurityLabels");
        update(digest, Integer.toString(labels.size()));
        labels.forEach(label -> update(digest, label));
        return digest.digest();
    }

    /**
     * Tests a stored digest without exposing the calculated digest or stored bytes to callers.
     *
     * @param metadata reconstructed Context fields
     * @param sourceSecurityLabelJson ordered source-label snapshots
     * @param expected stored fingerprint
     * @return true only when the complete canonical Context representation matches
     */
    static boolean matches(AuditContextMetadata metadata, List<String> sourceSecurityLabelJson, HistoricalEvidence.Binding history, AuditOperation operation, Evidence evidence, byte[] expected) {
        return expected != null && MessageDigest.isEqual(digest(metadata, sourceSecurityLabelJson, history, operation, evidence), expected);
    }

    /** Adds an Instant without losing sub-second precision to the canonical fingerprint stream. */
    private static void update(MessageDigest digest, java.time.Instant value) {
        update(digest, Long.toString(value.getEpochSecond()));
        update(digest, Integer.toString(value.getNano()));
    }

    /** Adds a null-aware, length-prefixed UTF-8 field so delimiters in labels cannot create collisions. */
    private static void update(MessageDigest digest, String value) {
        byte[] bytes = value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
        int length = value == null ? -1 : bytes.length;
        digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(length).array());
        digest.update(bytes);
    }

    /** Obtains the required digest implementation or fails explicitly if the Java runtime lacks it. */
    private static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("The Java runtime does not provide SHA-256", unavailable);
        }
    }
}