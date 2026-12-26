/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.regex.Pattern;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.HeartbeatStatusEnum;

/**
 * Component-local evidence for later provider integration. Only the fixed counter names belong
 * in MetricsBroker. The latest sample per event is diagnostic context for Echo. Security
 * observations require separate policy adjudication for Kleio. None of these local observations
 * establishes provider delivery, audit durability or remote execution.
 *
 * Concurrent samples can overwrite one another. Counters and samples are independent observations,
 * never a transaction or a causal ordering. Correlation tokens are truncated fingerprints of
 * opaque Instance suffixes only. They confer no authority and never enter metric dimensions.
 */
public final class MeshEventCounter {
    private final ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<TransportEventEnum, Diagnostic> samples = new ConcurrentHashMap<>();
    private volatile String owner = "-";
    private static final Pattern INSTANCE = Pattern.compile("[a-zA-Z0-9_-]{21}[AQgw]");

    private MeshEventCounter() {}

    /** Immutable evidence. A dash means no safe identifier was available.
     * @param owner component instance fingerprint
     * @param domain closed domain name or aggregate scope
     * @param generation local start sequence, zero before startup
     * @param event phase or failure classification
     * @param operation interaction kind only
     * @param source asserted source fingerprint
     * @param target destination fingerprint
     * @param parcel envelope fingerprint
     * @param correlation original envelope fingerprint */
    public record Diagnostic(String owner, String domain, long generation, TransportEventEnum event,
            String operation, String source, String target, String parcel, String correlation) {}

    /** Read a replaceable local sample, never a delivery receipt.
     * @param event fixed observation
     * @return last sample or null before first observation */
    public Diagnostic latest(TransportEventEnum event) {
        return samples.get(event);
    }

    private static String token(Topic topic) {
        if (topic == null) return "-";
        var entry = topic.getEntries().getLast();
        if (!"Instance".equals(entry.getQualifier()) || !INSTANCE.matcher(entry.getValue()).matches()) return "-";
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(entry.getValue().getBytes(StandardCharsets.US_ASCII)), 0, 12);
        } catch (NoSuchAlgorithmException unavailable) {
            return "-";
        }
    }

    /** Fixed transport observations prevent external adapters from logging arbitrary content. */
    public enum TransportEventEnum {
        /** Native group admission raised a security rejection during connect. */
        GROUP_DENIED,
        /** The local view contains only this member. Normal during independent bootstrap. */
        SINGLETON_VIEW,
        /** A multi-member view arrived. Agreement with all other observers remains unknown. */
        SHARED_VIEW,
        /** Local native submission completed without a reported error. */
        ACCEPTED,
        /** WebSocket submission attempted. */
        WSS_ATTEMPT,
        /** Invalid frame or unsupported encoding. */
        MALFORMED,
        /** Valid frame reached a failing downstream handler. */
        DISPATCH_FAILED,
        /** Confirmed functional result, excluding heartbeat and notification. */
        REMOTE_SUCCESS,
        /** Confirmed remote functional rejection. */
        REMOTE_FAILURE,
        /** Local waiting stopped with remote effect unknown. */
        INTERRUPTED,
        /** No authenticated usable channel or listener could be established. */
        START_FAILED,
        /** Release could not be confirmed. */
        RELEASE_FAILED,
        /** A peer attempted to displace a live owner. */
        SESSION_CONFLICT,
        /** No eligible session or native destination. */
        UNROUTABLE,
        /** A callback belongs to a retired transport or claim. */
        STALE_CALLBACK,
        /** A retired generation cannot complete a current request. */
        STALE_RESPONSE,
        /** No outstanding exchange slot was available. */
        CAPACITY_REJECTED,
        /** A unique crossing passed its current Heartbeat challenge. */
        ELIGIBLE,
        /** Authenticated socket opened. */
        WSS_CONNECTED,
        /** Inbound frame rejected. */
        WSS_DENIED,
        /** Parcel deadline passed before forwarding. */
        EXPIRED,
        /** Submitted to the native channel. */
        WSS_TO_MESH,
        /** Socket send completed. */
        WSS_SENT,
        /** Socket send failed. */
        WSS_FAILED,
        /** Socket session ended. */
        WSS_DISCONNECTED,
        /** Withdrawal submission could not be established. */
        WITHDRAW_UNCONFIRMED,
        /** Workshop aggregate assessment sampled. */
        ASSESSED,
        /** Component initialisation completed. */
        INITIALISED,
        /** Router started accepting connections. */
        LISTENING,
        /** Router stopped. */
        CLOSED,
        /** Discovery accepted an announcement. */
        ANNOUNCED,
        /** A matching reply arrived in time. */
        COMPLETED,
        /** Competing endpoint claims exclude a route. */
        CONFLICT,
        /** A router connection became available. */
        CONNECTED,
        /** A failed interaction invalidated affinity. */
        CONTACT_FAILED,
        /** The current view lost members. */
        DEPARTED,
        /** The native channel closed. */
        DISCONNECTED,
        /** Peer identity failed validation. */
        IDENTITY_DENIED,
        /** Heartbeat contents were inconsistent. */
        INVALID_PROBE,
        /** A local callback failed. */
        INVOCATION_FAILED,
        /** A local callback was invoked. */
        INVOKED,
        /** The current view gained members. */
        JOINED,
        /** A reply missed its deadline. */
        LATE,
        /** The listener completed after expiry. */
        LATE_COMPLETION,
        /** A stale discovery claim was removed. */
        LEASE_EXPIRED,
        /** The connected router count declined. */
        LINK_LOST,
        /** No local target was registered. */
        NO_LISTENER,
        /** The endpoint received a parcel. */
        RECEIVED,
        /** Transport submission failed. */
        SEND_FAILED,
        /** Submission to JGroups was attempted. */
        SENT,
        /** A bounded exchange expired. */
        TIMEOUT,
        /** Adjacent TLS trust validation failed. */
        TLS_DENIED,
        /** The adjacent certificate and Role were verified. */
        TLS_VERIFIED,
        /** No matching exchange was found. */
        UNMATCHED,
        /** No live path to the target was available. */
        UNREACHABLE,
        /** No eligible peer was available. */
        UNRESOLVED,
        /** Membership was reassessed. */
        VIEW,
        /** A matching claim was withdrawn. */
        WITHDRAWN
    }

    /** Write access held only by the transport owner. Observers receive the counter view. */
    public static final class Recorder {
        private final MeshEventCounter events;

        private volatile String domain = "ALL";
        private volatile long generation;

        /** Allocate independent counters for one component. */
        public Recorder() {
            events = new MeshEventCounter();
        }

        private Recorder(Recorder parent) {
            events = parent.events;
            domain = parent.domain;
            generation = parent.generation;
        }

        /** Bind after registry allocation, before transport callbacks.
         * @param instance owning component
         * @param slot domain or null for an aggregate component */
        public void identify(Topic instance, Topic slot) {
            events.owner = token(instance);
            if (slot != null) domain = MeshDomainEnum.fromId(slot).name();
        }

        /** Scope a controller's aggregate counters to a single discovery view.
         * @param slot canonical communication domain
         * @return independent context sharing component counters */
        public Recorder domain(Topic slot) {
            var view = snapshot();
            view.domain = MeshDomainEnum.fromId(slot).name();
            return view;
        }

        /** Advance under the owning lifecycle lock before transport acquisition. */
        public void starting() { generation++; }

        /** {@return context pinned to this start for asynchronous callbacks} */
        public Recorder snapshot() { return new Recorder(this); }

        /** {@return read-only observations including earlier starts of this component} */
        public MeshEventCounter events() { return events; }

        /** Record a lifecycle or membership observation.
         * @param event fixed classification */
        public void observe(TransportEventEnum event) { observe(event, null); }

        /** Extract allowlisted context immediately. Do not retain the envelope or exception.
         * @param event fixed observation
         * @param parcel optional validated envelope */
        public void observe(TransportEventEnum event, MechaneMeshParcel parcel) {
            events.record(event.name());
            var sample = parcel == null
                    ? new Diagnostic(events.owner, domain, generation, event, "-", "-", "-", "-", "-")
                    : new Diagnostic(events.owner, domain, generation, event, parcel.interactionType().name(),
                            token(parcel.sourceId()), token(parcel.targetId()), token(parcel.parcelId()),
                            token(parcel.correlationId()));
            events.samples.put(event, sample);
            switch (event) {
                case UNROUTABLE, WSS_DENIED, CONFLICT, IDENTITY_DENIED, INVALID_PROBE,
                        MALFORMED, DISPATCH_FAILED, TLS_DENIED, GROUP_DENIED, SESSION_CONFLICT,
                        START_FAILED, RELEASE_FAILED -> events.warn(sample);
                default -> { /* Local sample only. */ }
            }
        }

        /** Record a bounded status without disclosing the challenge or response.
         * @param status completed assessment */
        public void heartbeat(HeartbeatStatusEnum status) {
            events.record("HEARTBEAT_" + status);
        }

        /** Count the aggregate outcome using just the interaction type.
         * @param kind dispatched operation
         * @param success whether every target succeeded */
        public void invocation(MechaneMeshInteractionTypeEnum kind, boolean success) {
            events.record(kind + (success ? "_SUCCESS" : "_FAILURE"));
        }
    }

    /** A failed local sink must never mask a transport error or prevent resource cleanup. */
    private void warn(Diagnostic sample) {
        try {
            System.getLogger("harmonia.mesh").log(System.Logger.Level.WARNING, sample.toString());
        } catch (RuntimeException unavailable) {
            record("LOCAL_DIAGNOSTIC_FAILURE");
        }
    }

    private void record(String event) {
        counts.computeIfAbsent(event, k -> new LongAdder()).increment();
    }

    /**
     * Read a local observation without resetting its counter.
     *
     * @param event fixed Mesh event name
     * @return cumulative observations including earlier starts
     */
    public long count(String event) {
        var counter = counts.get(event);
        return counter == null ? 0 : counter.sum();
    }
}
