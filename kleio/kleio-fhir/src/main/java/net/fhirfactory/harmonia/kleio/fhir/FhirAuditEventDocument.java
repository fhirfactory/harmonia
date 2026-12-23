/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.fhir;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable transient native R5 projection produced from a verified AuditParcel and explicit detector attribution.
 *
 * <p>The event JSON contains the base64-encoded Value for native reconstruction and is therefore sensitive transient
 * data; persistence stores the decoded octets once in the Value table instead of retaining this JSON snapshot.</p>
 */
public final class FhirAuditEventDocument {
    /** Stable source parcel identity copied into the native AuditEvent id. */
    private final UUID identifier;
    /** Compact complete R5 event for immediate validation or reconstruction, never a second persisted Value. */
    private final String auditEventJson;
    /** Source-native Coding wrappers retained independently from whole-parcel compartment requirements. */
    private final List<String> sourceSecurityLabelJson;

    /**
     * Builds a defensive immutable projection after mapper validation of the source and parcel facts.
     *
     * @param identifier stable source parcel UUID
     * @param auditEventJson compact transient native R5 event, including base64 payload representation
     * @param sourceSecurityLabelJson ordered standalone Coding wrappers for independent Context storage
     */
    FhirAuditEventDocument(UUID identifier, String auditEventJson, List<String> sourceSecurityLabelJson) {
        this.identifier = Objects.requireNonNull(identifier, "identifier");
        this.auditEventJson = Objects.requireNonNull(auditEventJson, "auditEventJson");
        this.sourceSecurityLabelJson = List.copyOf(sourceSecurityLabelJson);
    }

    /** @return stable AuditParcel identity used in the native resource id */
    public UUID getIdentifier() {
        return identifier;
    }

    /** @return transient compact R5 JSON; it includes the payload in base64 and must not be logged or persisted */
    public String getAuditEventJson() {
        return auditEventJson;
    }

    /** @return immutable source Coding wrappers, separate from parcel compartments and payload bytes */
    public List<String> getSourceSecurityLabelJson() {
        return sourceSecurityLabelJson;
    }

    /** Omits payload, source markings and serialized FHIR content from diagnostics. */
    @Override
    public String toString() {
        return "FhirAuditEventDocument{identifier=" + identifier
                + ", sourceSecurityLabelCount=" + sourceSecurityLabelJson.size() + "}";
    }
}