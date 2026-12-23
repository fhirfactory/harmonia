/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome;
import net.fhirfactory.harmonia.kleio.core.AuditMembership;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditSatellite;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.transport.AuditProducerHost;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.launch.CentralHostBindings;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.SourceJournal;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Host composition of the Themis mandatory port with protected local Kleio delivery.
 * Themis retains ownership of journal custody and eligibility. A successful call
 * neither changes repository state nor clears a Kybernetes restriction.
 */
public final class ThemisAuditCapture implements MandatoryAuditCapture {
    /** Trusted durable host facts. On retry the original assignment must still be recoverable. */
    public record Assignment(AuditOperation operation, SoftwareComponentInstanceReference origin,
                             Instant captured, ContainerMetadata container, ContentMetadata metadata,
                             Topic classification, List<Topic> compartments) {
        /** Preserve the original verified operation, source, time and compartment order across retries. */
        public Assignment {
            Objects.requireNonNull(operation);
            Objects.requireNonNull(origin);
            Objects.requireNonNull(captured);
            compartments = List.copyOf(compartments);
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected mandatory assignment"; }
    }

    /** Host checks deployment identity, journal access, processing authority and local Themis decisions. */
    public interface Host {
        /** Only a current, explicit import grant may expose the protected local source. */
        SourceJournal authorisedJournal(UUID occurrence);

        /**
         * Verify the exact producer, purpose, operation and applicable revision,
         * reserving stable original facts before first dispatch. Throw on ambiguity.
         */
        Assignment authorise(Occurrence occurrence, boolean importing);
    }

    /**
     * The trusted host establishes both the source identity and current invocation facts.
     * Themis retains the journal handle. The host grants access per requested occurrence.
     */
    public interface Deployment extends SourceJournal.Identity {
        /** Re-evaluate current import authority before reading protected custody. */
        boolean mayReadForImport(UUID occurrence);

        /** Establish the immutable assignment and current permission for the selected purpose. */
        Assignment authorise(Occurrence occurrence, boolean importing);
    }

    /**
     * Supply these bindings to CentralAssembly.startHosted. Start the host Satellite first and close
     * it after Themis stops. No general journal handle is published in the host or service registry.
     */
    public static CentralHostBindings bindings(Deployment deployment, AuditSatellite satellite,
                                                ProcessingPermissionSource permission, ControlSignalSink signals) {
        return compose(deployment, direct(satellite), permission, signals);
    }

    /** Bind a hosted producer with encrypted restart custody and authenticated late reconciliation. */
    public static CentralHostBindings hosted(Deployment deployment, AuditProducerHost producer,
                                              ProcessingPermissionSource permission, ControlSignalSink signals) {
        return compose(deployment, producer.custody()::captureFrom, permission, signals);
    }

    /** Keep journal selection in Themis, independent of the chosen local dispatch lifecycle. */
    private static CentralHostBindings compose(Deployment deployment, Delivery delivery,
                                                ProcessingPermissionSource permission, ControlSignalSink signals) {
        return new CentralHostBindings(deployment, permission, signals, journal -> new ThemisAuditCapture(new Host() {
            /** Verify permission for the requested occurrence before exposing the protected source. */
            @Override public SourceJournal authorisedJournal(UUID occurrence) {
                if (!deployment.mayReadForImport(occurrence)) {
                    throw new SecurityException("Journal access withheld");
                }
                return journal;
            }

            /** Resolve the trusted assignment for this attempt and its independently governed purpose. */
            @Override public Assignment authorise(Occurrence occurrence, boolean importing) {
                return deployment.authorise(occurrence, importing);
            }
        }, delivery));
    }

    private final Host host;
    /** A trusted local port conveys only a complete assertion with its independently selected purpose. */
    @FunctionalInterface
    private interface Delivery {
        /** Convey the exact assigned assertion using only the selected submission or import purpose. */
        AuditPersistenceResult submit(AuditParcel parcel, AuditOperation operation, boolean importing, long started);
    }

    private final Delivery delivery;
    private final CanonicalJsonCodec json = new CanonicalJsonCodec();

    /** Compose only after the host has a current authority and a protected exchange. */
    public ThemisAuditCapture(Host host, AuditSatellite satellite) {
        this(host, direct(satellite));
    }

    /** Compatibility composition for callers retaining their own recovery custody. */
    private static Delivery direct(AuditSatellite satellite) {
        Objects.requireNonNull(satellite);
        return satellite::captureFrom;
    }

    /** The same caller validation and receipt rules apply to both delivery lifecycles. */
    private ThemisAuditCapture(Host host, Delivery delivery) {
        this.host = Objects.requireNonNull(host);
        this.delivery = Objects.requireNonNull(delivery);
    }

    /** A missing, late or mismatched receipt cannot promote eligibility. */
    @Override
    public boolean captureConfirmed(Occurrence occurrence) {
        return capture(occurrence, false, System.nanoTime()).status() == AuditCaptureOutcome.Status.CONFIRMED;
    }

    /** A Bootstrap retry must confirm the exact record independently selected by Themis. */
    @Override
    public boolean importConfirmed(Occurrence original) {
        return original != null && original.origin() != null
                && importOccurrence(original.occurrenceId(), original).status() == AuditCaptureOutcome.Status.CONFIRMED;
    }

    /** Verify custody before selection. Reject conflicting duplicates and incomplete legacy attribution. */
    public AuditCaptureOutcome importOccurrence(UUID id) {
        return importOccurrence(id, null);
    }

    /** Select from verified custody only after obtaining permission to read this occurrence. */
    private AuditCaptureOutcome importOccurrence(UUID id, Occurrence expected) {
        try {
            long started = System.nanoTime();
            var entries = host.authorisedJournal(Objects.requireNonNull(id)).replay().stream()
                    .filter(entry -> entry.occurrenceId().equals(id)).distinct().toList();
            if (entries.size() == 1 && entries.getFirst().origin() != null
                    && (expected == null || expected.equals(entries.getFirst()))) {
                return capture(entries.getFirst(), true, started);
            }
        } catch (Exception unavailable) {
            // Leave source custody untouched for a later authorised reconciliation.
        }
        return new AuditCaptureOutcome(AuditCaptureOutcome.Status.INDETERMINATE, id);
    }

    /** Preserve the subject time and recorded outcome separately from capture and receipt. */
    private AuditCaptureOutcome capture(Occurrence source, boolean importing, long started) {
        UUID id = Objects.requireNonNull(source).occurrenceId();
        try {
            var assignment = host.authorise(source, importing);
            var operation = assignment.operation();
            if (!matchesRelease(source, operation) || !source.actorIdentity().equals(operation.actor())
                    || !source.originalTime().equals(operation.subjectTime())
                    || !source.outcomeCode().equals(operation.outcome())
                    || source.origin() != null && (!source.origin().equals(assignment.origin())
                    || !source.capturedAt().equals(assignment.captured()))) {
                return new AuditCaptureOutcome(AuditCaptureOutcome.Status.FAILED, id);
            }
            byte[] bytes = json.encode(Map.of("occurrenceId", id.toString(),
                    "originalTime", source.originalTime().toString(), "actorIdentity", source.actorIdentity(),
                    "context", source.context(), "outcomeCode", source.outcomeCode()));
            var info = AuditParcelContent.of(assignment.container(), assignment.metadata(), Content.inline(bytes),
                    AuditParcelContent.checksum(bytes));
            var parcel = AuditParcel.captured(id, assignment.captured(), assignment.origin(), Map.of(),
                    assignment.classification(), AuditMembership.checked(assignment.compartments()), info);
            var result = delivery.submit(parcel, operation, importing, started);
            if (result.identifier().equals(id) && result.confirms(parcel)
                    && result.receipt().filter(r -> r.matchesOperation(operation.binding(), importing)).isPresent()) {
                return new AuditCaptureOutcome(AuditCaptureOutcome.Status.CONFIRMED, id);
            }
        } catch (RuntimeException unavailable) {
            // Do not echo protected journal data or fail open on transport or policy exceptions.
        }
        return new AuditCaptureOutcome(AuditCaptureOutcome.Status.INDETERMINATE, id);
    }

    /**
     * Cross-check the trusted assignment against the producer's committed release facts.
     * Normal releases have a distinct occurrence UUID. Bootstrap uses the operation UUID.
     * Matching these fields never grants authority to a caller.
     */
    private static boolean matchesRelease(Occurrence source, AuditOperation operation) {
        String outcome = source.outcomeCode();
        if ("POLICY_REPOSITORY_LOAD_COMMITTED".equals(outcome)) {
            return operation.revision() != null && operation.revision() > 1
                    && source.context().equals(operation.operation() + ":" + operation.revision());
        }
        if (outcome.startsWith("INITIAL_REPOSITORY_LOAD_")) {
            return source.occurrenceId().equals(operation.operation()) && Long.valueOf(1).equals(operation.revision())
                    && ("INITIAL_REPOSITORY_LOAD_COMMITTED_1".equals(outcome)
                    || "INITIAL_REPOSITORY_LOAD_RECONCILED_1".equals(outcome));
        }
        return true;
    }
}
