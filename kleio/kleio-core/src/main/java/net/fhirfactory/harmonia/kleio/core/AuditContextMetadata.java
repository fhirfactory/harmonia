/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Immutable selected Context metadata without a Value carrier or any captured payload bytes.
 *
 * @param identifier stable event identity
 * @param valueIdentifier local Value identity, absent for a historical binding
 * @param timeCaptured original capture Instant
 * @param timePersisted database-confirmed persistence Instant
 * @param origin originating software component instance
 * @param detector independently authenticated component that detected capture
 * @param routing non-empty numeric route hops including the establishing Kleio instance
 * @param classification optional complete version-qualified classification Topic
 * @param securityMetadata complete immutable parcel requirements, not only their FHIR projection
 * @param containerMetadata captured container concept, schema and media type
 * @param contentMetadata captured content concept, schema, media type and typed details
 * @param auditChecksum SHA-256 checksum of Value bytes only
 */
public record AuditContextMetadata(UUID identifier, Optional<UUID> valueIdentifier, Instant timeCaptured, Instant timePersisted,
                                   SoftwareComponentInstanceReference origin,
                                   SoftwareComponentInstanceReference detector,
                                   Map<Integer, SoftwareComponentInstanceReference> routing,
                                   Optional<Topic> classification, SecurityMetadata securityMetadata,
                                   ContainerMetadata containerMetadata, ContentMetadata contentMetadata,
                                   String auditChecksum) {
    /**
     * Validates required facts, mandatory security marking and a non-empty route; routing is copied into numeric
     * order for deterministic comparison and hashing.
     *
     * @throws IllegalArgumentException when the Context has no established route or a negative route key
     * @throws InformationModelException when the security requirements omit mandatory AuditCompartment
     */
    public AuditContextMetadata {
        Objects.requireNonNull(identifier, "identifier");
        Objects.requireNonNull(valueIdentifier, "valueIdentifier");
        Objects.requireNonNull(timeCaptured, "timeCaptured");
        Objects.requireNonNull(timePersisted, "timePersisted");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(detector, "detector");
        routing = Collections.unmodifiableMap(new TreeMap<>(Objects.requireNonNull(routing, "routing")));
        if (routing.isEmpty() || routing.entrySet().stream()
                .anyMatch(hop -> hop.getKey() < 0 || hop.getValue() == null)) {
            throw new IllegalArgumentException("Established Context requires a complete non-negative route");
        }
        Objects.requireNonNull(classification, "classification");
        Objects.requireNonNull(securityMetadata, "securityMetadata");
        AuditParcel.validateSecurityMetadata(securityMetadata);
        Objects.requireNonNull(containerMetadata, "containerMetadata");
        Objects.requireNonNull(contentMetadata, "contentMetadata");
        Objects.requireNonNull(auditChecksum, "auditChecksum");
    }

    /** Omits classification labels and payload-related details from diagnostics. */
    @Override
    public String toString() {
        return "AuditContextMetadata{identifier=" + identifier + ", valueIdentifier=" + valueIdentifier
                + ", routeHops=" + routing.size() + ", securityRequirements="
                + securityMetadata.getRequirements().size() + "}";
    }
}