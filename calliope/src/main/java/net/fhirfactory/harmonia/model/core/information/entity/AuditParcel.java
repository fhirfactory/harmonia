/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Immutable point-in-time information captured by an originating software component for Kleio.
 *
 * <p>The capture assertion is the identifier, original capture time, origin, optional classification and
 * immutable information. Routing and Kleio-assigned persistence time are establishment facts, not part of
 * assertion identity. A successful establishment returns a new parcel with the committing Kleio instance
 * appended as the final numeric route hop; it never mutates the submitted value.</p>
 */
public final class AuditParcel {
    /** Canonical required parcel compartment; this is never inferred from the source information's markings. */
    private static final Topic AUDIT_COMPARTMENT = Topic.builder()
            .addEntry("Domain", "Health")
            .addEntry("Owner", "Harmonia")
            .addEntry("Standard", "Calliope", "000.001")
            .addEntry("Information", "Compartment", "000.001")
            .addEntry("SecurityRequirement", "AuditCompartment", "000.001")
            .build();
    /** Canonical optional assurance compartment, carried only when assigned by the governed capture path. */
    private static final Topic ASSURANCE_COMPARTMENT = Topic.builder()
            .addEntry("Domain", "Health")
            .addEntry("Owner", "Harmonia")
            .addEntry("Standard", "Calliope", "000.001")
            .addEntry("Information", "Compartment", "000.001")
            .addEntry("SecurityRequirement", "AssuranceCompartment", "000.001")
            .build();

    /** Stable capture UUID supplied by the originating component. */
    private final UUID identifier;
    /** Source capture instant; it must not be replaced by receipt or persistence time. */
    private final Instant timeCaptured;
    /** Kleio persistence instant, absent until durable establishment has been confirmed. */
    private final Instant timePersisted;
    /** Component instance that originated the capture assertion. */
    private final SoftwareComponentInstanceReference origin;
    /** Immutable numeric route snapshot, excluding no established hops. */
    private final Map<Integer, SoftwareComponentInstanceReference> routing;
    /** Optional complete version-qualified classification Topic. */
    private final Topic classification;
    /** Required whole-parcel security requirements, separate from source-native labels. */
    private final SecurityMetadata securityMetadata;
    /** Captured representation metadata and the payload-only checksum. */
    private final AuditParcelContent information;

    /** Validates and snapshots all constituents; public construction remains limited to capture/establishment factories. */
    private AuditParcel(UUID identifier, Instant timeCaptured, Instant timePersisted,
                        SoftwareComponentInstanceReference origin,
                        Map<Integer, SoftwareComponentInstanceReference> routing,
                        Topic classification, SecurityMetadata securityMetadata, AuditParcelContent information) {
        this.identifier = ModelChecks.required(identifier, "auditParcel.identifier");
        this.timeCaptured = ModelChecks.required(timeCaptured, "auditParcel.timeCaptured");
        this.timePersisted = timePersisted;
        this.origin = ModelChecks.required(origin, "auditParcel.origin");
        this.routing = immutableRoute(routing);
        this.classification = classification;
        this.securityMetadata = requiredParcelSecurity(securityMetadata);
        this.information = ModelChecks.required(information, "auditParcel.information");
    }

    /**
     * Creates a captured assertion. Persistence time is absent until a Kleio store confirms establishment.
     *
     * @param identifier stable UUID allocated by the originating capture
     * @param timeCaptured original capture time, never substituted with receipt or persistence time
     * @param origin original component instance
     * @param routing ordered route hops already traversed, possibly empty
     * @param classification optional classification of the contained information
     * @param securityMetadata required parcel compartments, including exact AuditCompartment Topic
     * @param information captured content and payload checksum
     * @return immutable captured assertion
     * @throws InformationModelException when a required value, compartment or exact Topic version is invalid
     */
    public static AuditParcel captured(UUID identifier, Instant timeCaptured,
                                       SoftwareComponentInstanceReference origin,
                                       Map<Integer, SoftwareComponentInstanceReference> routing,
                                       Topic classification, SecurityMetadata securityMetadata,
                                       AuditParcelContent information) {
        return new AuditParcel(identifier, timeCaptured, null, origin, routing, classification,
                securityMetadata, information);
    }

    /**
     * Returns a new established parcel with the committing Kleio instance appended to its route.
     *
     * @param persistedAt Kleio-assigned time made visible only after durable commit is confirmed
     * @param kleioInstance component instance that actually established the event
     * @return immutable established parcel
     * @throws InformationModelException when this parcel is already established or an argument is missing
     */
    public AuditParcel established(Instant persistedAt, SoftwareComponentInstanceReference kleioInstance) {
        if (timePersisted != null) {
            throw InformationModelException.of(InformationFailureCategory.IMMUTABILITY_VIOLATION,
                    "auditParcel.timePersisted");
        }
        Instant establishedAt = ModelChecks.required(persistedAt, "auditParcel.timePersisted");
        SoftwareComponentInstanceReference establishingInstance =
                ModelChecks.required(kleioInstance, "auditParcel.kleioInstance");
        TreeMap<Integer, SoftwareComponentInstanceReference> establishedRoute = new TreeMap<>(routing);
        int nextSequence;
        try {
            nextSequence = establishedRoute.isEmpty() ? 0 : Math.addExact(establishedRoute.lastKey(), 1);
        } catch (ArithmeticException exhausted) {
            throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                    "auditParcel.routing.sequence");
        }
        establishedRoute.put(nextSequence, establishingInstance);
        return new AuditParcel(identifier, timeCaptured, establishedAt, origin, establishedRoute,
                classification, securityMetadata, information);
    }

    /** @return stable capture identity */
    public UUID getIdentifier() {
        return identifier;
    }

    /** @return original capture time */
    public Instant getTimeCaptured() {
        return timeCaptured;
    }

    /** @return Kleio persistence time only after establishment; otherwise empty */
    public Optional<Instant> getTimePersisted() {
        return Optional.ofNullable(timePersisted);
    }

    /** @return original capturing component instance */
    public SoftwareComponentInstanceReference getOrigin() {
        return origin;
    }

    /** @return immutable route snapshot in ascending numeric sequence order */
    public Map<Integer, SoftwareComponentInstanceReference> getRouting() {
        return routing;
    }

    /** @return optional versioned classification of the captured information */
    public Optional<Topic> getClassification() {
        return Optional.ofNullable(classification);
    }

    /** @return required immutable whole-parcel security requirements */
    public SecurityMetadata getSecurityMetadata() {
        return securityMetadata;
    }

    /** @return immutable captured information and payload checksum */
    public AuditParcelContent getInformation() {
        return information;
    }

    /** @return the exact version-qualified requirement Topic mandatory for every audit parcel */
    public static Topic auditCompartmentTopic() {
        return AUDIT_COMPARTMENT;
    }

    /** @return the exact version-qualified requirement Topic for authorised assurance use */
    public static Topic assuranceCompartmentTopic() {
        return ASSURANCE_COMPARTMENT;
    }

    /**
     * Compares immutable capture assertions while deliberately excluding delivery route and persistence facts.
     *
     * @param other candidate assertion
     * @return true only when every original assertion value is identical
     */
    public boolean sameAssertion(AuditParcel other) {
        return other != null && identifier.equals(other.identifier) && timeCaptured.equals(other.timeCaptured)
                && origin.equals(other.origin) && sameVersionedTopic(classification, other.classification)
                && securityMetadata.equals(other.securityMetadata) && information.equals(other.information);
    }

    /** Enforces exact versioned parcel-compartment membership without merging source-resource labels. */
    private static SecurityMetadata requiredParcelSecurity(SecurityMetadata security) {
        validateSecurityMetadata(security);
        return security;
    }

    /**
     * Validates mandatory, exact-version Audit membership and any represented Assurance Topic.
     *
     * <p>Other versioned requirements remain preserved in the value; a downstream projection must independently
     * prove that it has an approved faithful mapping before confirming disclosure or persistence.</p>
     *
     * @param security complete parcel security requirement set
     * @throws InformationModelException when the set is absent, omits AuditCompartment or uses a wrong known version
     */
    public static void validateSecurityMetadata(SecurityMetadata security) {
        SecurityMetadata required = ModelChecks.required(security, "auditParcel.securityMetadata");
        boolean hasAuditCompartment = false;
        for (Topic requirement : required.getRequirements()) {
            if (requirement.equals(AUDIT_COMPARTMENT)) {
                if (!AUDIT_COMPARTMENT.getCanonicalNameWithVersion()
                        .equals(requirement.getCanonicalNameWithVersion())) {
                    throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                            "auditParcel.securityMetadata");
                }
                hasAuditCompartment = true;
            }
            if (requirement.equals(ASSURANCE_COMPARTMENT)
                    && !ASSURANCE_COMPARTMENT.getCanonicalNameWithVersion()
                    .equals(requirement.getCanonicalNameWithVersion())) {
                throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                        "auditParcel.securityMetadata");
            }
        }
        if (!hasAuditCompartment) {
            throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                    "auditParcel.securityMetadata");
        }
    }

    /** Copies route facts into ascending numeric order and rejects missing or negative hop identities. */
    private static Map<Integer, SoftwareComponentInstanceReference> immutableRoute(
            Map<Integer, SoftwareComponentInstanceReference> route) {
        ModelChecks.required(route, "auditParcel.routing");
        TreeMap<Integer, SoftwareComponentInstanceReference> ordered = new TreeMap<>();
        for (Map.Entry<Integer, SoftwareComponentInstanceReference> entry : route.entrySet()) {
            Integer sequence = ModelChecks.required(entry.getKey(), "auditParcel.routing.sequence");
            SoftwareComponentInstanceReference component = ModelChecks.required(entry.getValue(),
                    "auditParcel.routing.component");
            if (sequence < 0) {
                throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                        "auditParcel.routing.sequence");
            }
            ordered.put(sequence, component);
        }
        return Collections.unmodifiableMap(ordered);
    }

    /** Compares optional Topics by their complete canonical identity, including the Topic version. */
    private static boolean sameVersionedTopic(Topic left, Topic right) {
        return left == null || right == null ? left == right
                : left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }

    /** Supplies a version-sensitive hash value consistent with {@link #sameVersionedTopic(Topic, Topic)}. */
    private static String versionedTopicValue(Topic topic) {
        return topic == null ? null : topic.getCanonicalNameWithVersion();
    }

    /** Equality includes establishment facts; use {@link #sameAssertion(AuditParcel)} for retry identity. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AuditParcel that)) {
            return false;
        }
        return identifier.equals(that.identifier) && timeCaptured.equals(that.timeCaptured)
                && Objects.equals(timePersisted, that.timePersisted) && origin.equals(that.origin)
                && routing.equals(that.routing) && sameVersionedTopic(classification, that.classification)
                && securityMetadata.equals(that.securityMetadata) && information.equals(that.information);
    }

    /** Hashes all value facts using the same version-sensitive Topic representation as {@link #equals(Object)}. */
    @Override
    public int hashCode() {
        return Objects.hash(identifier, timeCaptured, timePersisted, origin, routing,
                versionedTopicValue(classification), securityMetadata, information);
    }

    /** Omits captured payload and locator values from diagnostics. */
    @Override
    public String toString() {
        return "AuditParcel{identifier=" + identifier + ", established=" + (timePersisted != null)
                + ", routeHops=" + routing.size() + "}";
    }
}