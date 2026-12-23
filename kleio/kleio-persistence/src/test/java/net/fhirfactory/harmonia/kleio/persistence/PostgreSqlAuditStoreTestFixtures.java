/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Creates deterministic synthetic parcels and component identities for PostgreSQL boundary tests.
 *
 * <p>These fixtures contain no patient data. Component references use explicit versioned Topics so database tests
 * can distinguish complete identity from a runtime path that happens to compare equal.</p>
 */
final class PostgreSqlAuditStoreTestFixtures {
    /** Capture time includes sub-second precision to exercise exact timestamp columns. */
    static final Instant CAPTURED_AT = Instant.parse("2026-12-19T02:00:00.123456789Z");

    /** Binary test value includes invalid UTF-8 bytes to detect accidental text conversion. */
    static final byte[] PAYLOAD = {(byte) 0x41, (byte) 0xC3, (byte) 0xA9, (byte) 0x0A, 0, (byte) 0xFF};

    /** Store identity is intentionally distinct from the explicit detector. */
    static final SoftwareComponentInstanceReference KLEIO_INSTANCE = component("kleio-central", 5);

    /** Capture detector remains distinct from origin and the establishing Kleio writer. */
    static final SoftwareComponentInstanceReference DETECTOR = component("capture-detector", 7);

    /** Utility fixture has no mutable state. */
    private PostgreSqlAuditStoreTestFixtures() {
        throw new UnsupportedOperationException("PostgreSqlAuditStoreTestFixtures is a test fixture");
    }

    /** Creates the production persistence adapter with the tested store and explicit writer identity. */
    static PostgreSqlAuditEventStore store(DataSource source) {
        return new PostgreSqlAuditEventStore(source, KLEIO_INSTANCE, new AuditEventMapper());
    }

    /**
     * Builds an inline synthetic parcel with the supplied route and stable required security marking.
     *
     * @param identifier stable event identity for replay tests
     * @param bytes exact synthetic payload
     * @param route ordered route facts before establishment
     * @return immutable unestablished parcel
     */
    static AuditParcel parcel(UUID identifier, byte[] bytes,
                              Map<Integer, SoftwareComponentInstanceReference> route) {
        return parcel(identifier, bytes, route, component("capture-origin", 1), parcelSecurity());
    }

    /** Builds a parcel with explicit origin and markings for one-constituent conflict scenarios. */
    static AuditParcel parcel(UUID identifier, byte[] bytes, Map<Integer, SoftwareComponentInstanceReference> route,
                              SoftwareComponentInstanceReference origin, SecurityMetadata security) {
        Topic contentTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Content", "Raw").build();
        Topic containerTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Container", "Raw").build();
        ContentMetadata contentMetadata = ContentMetadata.of(contentTopic, contentTopic,
                "application/octet-stream", ContentDetail.empty());
        ContainerMetadata container = ContainerMetadata.of(containerTopic, containerTopic,
                "application/octet-stream");
        AuditParcelContent information = AuditParcelContent.of(container, contentMetadata, Content.inline(bytes),
                AuditParcelContent.checksum(bytes));
        return AuditParcel.captured(identifier, CAPTURED_AT, origin, route, classification(), security, information);
    }

    /** Builds a valid synthetic FHIR resource parcel so source-native `meta.security` has a real source. */
    static AuditParcel parcelWithSourceSecurity(UUID identifier) {
        byte[] sourceBytes = ("{\"resourceType\":\"Patient\",\"meta\":{\"security\":["
                + "{\"system\":\"urn:test:source\",\"version\":\"1\",\"code\":\"restricted\","
                + "\"extension\":[{\"url\":\"urn:test:source:handling\",\"valueCode\":\"local-only\"}]}]}}")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Topic contentTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Content", "Fhir").build();
        Topic containerTopic = Topic.builder().addEntry("Domain", "Test").addEntry("Container", "Fhir").build();
        ContentMetadata contentMetadata = ContentMetadata.of(contentTopic, contentTopic,
                "application/fhir+json", ContentDetail.empty());
        ContainerMetadata container = ContainerMetadata.of(containerTopic, containerTopic, "application/fhir+json");
        AuditParcelContent information = AuditParcelContent.of(container, contentMetadata, Content.inline(sourceBytes),
                AuditParcelContent.checksum(sourceBytes));
        return AuditParcel.captured(identifier, CAPTURED_AT, component("capture-origin", 1), Map.of(),
                classification(), parcelSecurity(), information);
    }

    /** Changes only compartment membership while preserving all other assertion constituents. */
    static AuditParcel withSecurity(AuditParcel source, SecurityMetadata security) {
        return AuditParcel.captured(source.getIdentifier(), source.getTimeCaptured(), source.getOrigin(),
                source.getRouting(), source.getClassification().orElse(null), security,
                source.getInformation());
    }

    /** Changes only the version-qualified origin component for a conflict test. */
    static AuditParcel withOrigin(AuditParcel source, SoftwareComponentInstanceReference origin) {
        return AuditParcel.captured(source.getIdentifier(), source.getTimeCaptured(), origin,
                source.getRouting(), source.getClassification().orElse(null), source.getSecurityMetadata(),
                source.getInformation());
    }

    /** Changes only Container metadata while retaining exact payload bytes and Content metadata. */
    static AuditParcel withContainer(AuditParcel source, ContainerMetadata container) {
        AuditParcelContent original = source.getInformation();
        AuditParcelContent changed = AuditParcelContent.of(container, original.getContentMetadata(),
                original.getContent(), original.getAuditChecksum());
        return AuditParcel.captured(source.getIdentifier(), source.getTimeCaptured(), source.getOrigin(),
                source.getRouting(), source.getClassification().orElse(null), source.getSecurityMetadata(), changed);
    }

    /** Supplies only the mandatory Audit compartment for ordinary synthetic captures. */
    static SecurityMetadata parcelSecurity() {
        return SecurityMetadata.of(List.of(AuditParcel.auditCompartmentTopic()));
    }

    /** Supplies the accepted test classification as a complete version-qualified Topic. */
    static Topic classification() {
        return Topic.builder().addEntry("Domain", "Test")
                .addEntry("Classification", "Capture", "1").build();
    }

    /** Creates a component reference whose Topic version is part of the persisted logical identity. */
    static SoftwareComponentInstanceReference component(String name, int id) {
        return componentWithVersion(name, id, "000.001");
    }

    /** Creates a component identity with a caller-selected Topic version for conflict tests. */
    static SoftwareComponentInstanceReference componentWithVersion(String name, int id, String version) {
        Topic concept = Topic.builder().addEntry("System", "Harmonia")
                .addEntry("Component", name, version).build();
        return new SoftwareComponentInstanceReference("Harmonia",
                concept, UUID.nameUUIDFromBytes((name + id).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
}