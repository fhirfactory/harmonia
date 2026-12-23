/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import static net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome.Status.*;

import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Component-local Kleio capture boundary. Only the trusted host composes the
 * Agent and binds operations to authenticated producers. Never use a caller's
 * component reference, urgency or classification as an authorisation decision.
 * Each invocation owns its instructions, even when a single Agent is shared.
 */
public final class AuditAgent {
    /** Configuration is fixed for the life of one component instance. */
    public record Configuration(AuditPriority defaultPriority, AuditLevelAssignment granularityThreshold) {
        /** Missing settings cannot be inherited from another component. */
        public Configuration {
            Objects.requireNonNull(defaultPriority);
            Objects.requireNonNull(granularityThreshold);
        }
    }

    /** The host must explicitly distinguish uncertain adjudication from an optional permit. */
    public enum Obligation { DENIED, UNKNOWN, OPTIONAL, MANDATORY }

    /**
     * Trusted result for this operation and exact source. Keep raw entries until
     * duplicate checks. A missing extracted classification is permitted only
     * where the operation allows it or independently verifies the supplied one.
     */
    public record Decision(Obligation obligation, Topic classification, boolean classificationRequired,
                           List<Topic> compartments) {
        /** Snapshot policy evidence before the caller can mutate a backing collection. */
        public Decision {
            Objects.requireNonNull(obligation);
            compartments = List.copyOf(compartments);
        }
    }

    /** Trusted host integration. The host must withhold permission on missing facts or stale grants. */
    public interface Host {
        /**
         * Return the exact bytes of this permitted IU revision from its owner.
         * Do not dereference a caller locator. Absence withholds submission.
         */
        default java.util.Optional<byte[]> historicalBytes(InformationUnit unit) {
            return java.util.Optional.empty();
        }

        /** Resolve configuration by authenticated component at construction. */
        Configuration configuration(SoftwareComponentInstanceReference component);

        /**
         * Recheck actual operation, host permission, Themis and exact revision or
         * raw source facts. The IU is absent for raw calls. Verify supplied Topics
         * independently before permitting the corresponding capture.
         */
        Decision decide(SoftwareComponentInstanceReference component, InformationUnit unit,
                        InformationRepresentation source, Topic supplied, AuditPriority requested);
    }

    /**
     * Local protected delivery boundary. Retain the IU for exact revision binding.
     * Only a verified, correlated Central response may supply a positive result.
     */
    @FunctionalInterface
    public interface Satellite {
        /** Submit once. Mandatory delivery must wait within the configured deadline. */
        AuditPersistenceResult submit(AuditParcel parcel, InformationUnit unit, AuditPriority priority);
        /** Production adapters include encoding and host evaluation in the caller's original budget. */
        default AuditPersistenceResult submitFrom(AuditParcel parcel, InformationUnit unit, AuditPriority priority,
                                                  boolean required, long started) {
            return required ? mandatory(parcel, unit) : submit(parcel, unit, priority);
        }

        /** Distinguish an independently established obligation from caller-selected priority. */
        default AuditPersistenceResult mandatory(AuditParcel parcel, InformationUnit unit) {
            return submit(parcel, unit, AuditPriority.MANDATORY);
        }
    }

    private final SoftwareComponentInstanceReference component;
    private final Host host;
    private final Configuration configuration;
    private final Satellite satellite;
    private final Clock clock;

    /** Bind the component and its own immutable configuration, rejecting incomplete host assembly. */
    public AuditAgent(SoftwareComponentInstanceReference component, Host host, Satellite satellite, Clock clock) {
        this.component = Objects.requireNonNull(component);
        this.host = Objects.requireNonNull(host);
        this.configuration = Objects.requireNonNull(host.configuration(component));
        this.satellite = Objects.requireNonNull(satellite);
        this.clock = Objects.requireNonNull(clock);
    }

    /** Capture an exact IU snapshot with explicit per-call priority. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, InformationUnit unit,
                                             AuditGranularity granularity, AuditPriority priority) {
        if (unit == null) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        return capture(System.nanoTime(), me, unit, unit.getRepresentation(), null, granularity, priority);
    }

    /** Capture an IU at the configured component priority. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, InformationUnit unit,
                                             AuditGranularity granularity) {
        return auditContent(me, unit, granularity, configuration.defaultPriority());
    }

    /** Capture text without supplying a classification. The host can still extract one. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, ContainerMetadata container,
                                             ContentMetadata content, String data, AuditGranularity granularity,
                                             AuditPriority priority) {
        return raw(me, container, content, data, null, granularity, priority);
    }

    /** Use the component priority for text without a supplied classification. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, ContainerMetadata container,
                                             ContentMetadata content, String data, AuditGranularity granularity) {
        return auditContent(me, container, content, data, granularity, configuration.defaultPriority());
    }

    /** Capture classified text. A missing explicit Topic cannot select the unclassified overload. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, ContainerMetadata container,
                                             ContentMetadata content, String data, Topic classification,
                                             AuditGranularity granularity, AuditPriority priority) {
        if (classification == null) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        return raw(me, container, content, data, classification, granularity, priority);
    }

    /** Capture classified text using the component priority. */
    public AuditCaptureOutcome auditContent(SoftwareComponentInstanceReference me, ContainerMetadata container,
                                             ContentMetadata content, String data, Topic classification,
                                             AuditGranularity granularity) {
        return auditContent(me, container, content, data, classification, granularity, configuration.defaultPriority());
    }

    /** Encode without replacement characters or normalisation. Reject malformed UTF-16 before submission. */
    private AuditCaptureOutcome raw(SoftwareComponentInstanceReference me, ContainerMetadata container,
                                    ContentMetadata content, String data, Topic supplied,
                                    AuditGranularity resolution, AuditPriority priority) {
        long started = System.nanoTime();
        InformationRepresentation source;
        try {
            var encoded = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(data));
            byte[] bytes = new byte[encoded.remaining()];
            encoded.get(bytes);
            source = InformationRepresentation.of(container, content, Content.inline(bytes));
        } catch (java.nio.charset.CharacterCodingException | RuntimeException malformed) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        return capture(started, me, null, source, supplied, resolution, priority);
    }

    /** Authorise before optional filtering. Never turn a missing decision or ambiguous marking into a no-op. */
    private AuditCaptureOutcome capture(long started, SoftwareComponentInstanceReference me, InformationUnit unit,
                                        InformationRepresentation source, Topic supplied,
                                        AuditGranularity resolution, AuditPriority requested) {
        if (resolution == null || requested == null || me == null) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        if (!component.toCanonicalString().equals(me.toCanonicalString())) {
            return new AuditCaptureOutcome(DENIED, null);
        }
        Decision decision;
        try {
            decision = Objects.requireNonNull(host.decide(component, unit, source, supplied, requested));
        } catch (RuntimeException unavailable) {
            return new AuditCaptureOutcome(INDETERMINATE, null);
        }
        if (decision.obligation() == Obligation.UNKNOWN) {
            return new AuditCaptureOutcome(INDETERMINATE, null);
        }
        if (decision.obligation() == Obligation.DENIED) {
            return new AuditCaptureOutcome(DENIED, null);
        }
        Topic classification = decision.classification() == null ? supplied : decision.classification();
        if (classification == null && decision.classificationRequired()
                || supplied != null && !supplied.getCanonicalNameWithVersion()
                        .equals(classification.getCanonicalNameWithVersion())) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        AuditPriority effective = decision.obligation() == Obligation.MANDATORY ? AuditPriority.MANDATORY : requested;
        AuditParcel parcel;
        try {
            SecurityMetadata security = AuditMembership.checked(decision.compartments());
            if (effective != AuditPriority.MANDATORY && resolution.compareTo(
                    AuditGranularity.valueOf(configuration.granularityThreshold().name())) < 0) {
                return new AuditCaptureOutcome(FILTERED, null);
            }
            var bytes = source.getContent().getData();
            if (bytes.isEmpty() && unit != null) {
                try {
                    bytes = host.historicalBytes(unit).map(byte[]::clone);
                } catch (RuntimeException unavailable) {
                    return new AuditCaptureOutcome(INDETERMINATE, null);
                }
            }
            if (bytes.isEmpty()) {
                return new AuditCaptureOutcome(INDETERMINATE, null);
            }
            var information = AuditParcelContent.of(source.getContainerMetadata(), source.getContentMetadata(),
                    source.getContent(), AuditParcelContent.checksum(bytes.orElseThrow()));
            parcel = AuditParcel.captured(UUID.randomUUID(), clock.instant(), component, Map.of(),
                    classification, security, information);
        } catch (RuntimeException invalid) {
            return new AuditCaptureOutcome(FAILED, null);
        }
        return deliver(started, parcel, unit, effective, decision.obligation() == Obligation.MANDATORY);
    }

    /** A lost reply or mismatched success cannot settle the submitted occurrence. */
    private AuditCaptureOutcome deliver(long started, AuditParcel parcel, InformationUnit unit, AuditPriority effective, boolean mandatory) {
        UUID id = parcel.getIdentifier();
        try {
            AuditPersistenceResult reply = satellite.submitFrom(parcel, unit, effective, mandatory, started);
            if (id.equals(reply.identifier())) {
                if (reply.status() == AuditPersistenceResult.Status.DEFINITIVE_FAILURE) {
                    return new AuditCaptureOutcome(FAILED, id);
                }
                if (reply.confirms(parcel)) {
                    return new AuditCaptureOutcome(CONFIRMED, id);
                }
            }
        } catch (RuntimeException unavailable) {
            // The Satellite may already have sent this occurrence. Retain its identity.
        }
        return new AuditCaptureOutcome(INDETERMINATE, id);
    }
}
