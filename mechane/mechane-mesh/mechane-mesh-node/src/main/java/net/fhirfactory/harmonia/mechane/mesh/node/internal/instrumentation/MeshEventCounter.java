/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.operations.HeartbeatStatusEnum;

/** Per-component observations. Fixed names cap cardinality and prevent payload disclosure. */
public final class MeshEventCounter {
    private final ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();

    private MeshEventCounter() {}

    /** Fixed transport observations prevent external adapters from logging arbitrary content. */
    public enum TransportEventEnum {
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
        /** Transport delivery failed. */
        RECEIVE_FAILED,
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

        /** Allocate independent counters for a standalone transport. */
        public Recorder() {
            this(new MeshEventCounter());
        }

        private Recorder(MeshEventCounter events) {
            this.events = events;
        }

        /** {@return read-only observations including earlier starts of this component} */
        public MeshEventCounter events() {
            return events;
        }

        /**
         * Count a transport outcome and warn only for routing and access anomalies.
         * @param event fixed observation from the owning transport
         */
        public void observe(TransportEventEnum event) {
            switch (event) {
                case UNROUTABLE, WSS_DENIED, CONFLICT, IDENTITY_DENIED, INVALID_PROBE,
                        RECEIVE_FAILED, TLS_DENIED -> events.anomaly(event.name());
                default -> events.record(event.name());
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

    private void record(String event) {
        counts.computeIfAbsent(event, k -> new LongAdder()).increment();
    }

    private void anomaly(String event) {
        record(event);
        System.getLogger("harmonia.mesh").log(System.Logger.Level.WARNING, event);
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
