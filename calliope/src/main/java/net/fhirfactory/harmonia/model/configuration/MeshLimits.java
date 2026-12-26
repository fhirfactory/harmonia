/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.time.Duration;
import java.util.List;

/** Transport policies validated before allocating threads or opening sockets. */
public final class MeshLimits {
    private MeshLimits() {}

    /**
     * Allow for two maximum Topic texts, CBOR field headers, chunking and
     * re-encoding by the other runtime. The base limit includes all metadata.
     * @param parcel maximum encoded unbridged map
     * @param frame maximum enriched map
     */
    public record Frames(int parcel, int frame) {
        /** Standard interoperable budget for standalone codecs. */
        public static final Frames STANDARD = new Frames(1048576, 1048576 + 69632);

        /** Reject allocations with insufficient enrichment headroom. */
        public Frames {
            if (parcel <= 0 || frame - (long) parcel < 69632) {
                throw new IllegalArgumentException("Insufficient provenance budget");
            }
        }
    }

    /** Native channel and exchange policy.
     * @param reconnectMillis router reconnect interval
     * @param discoveryRuns PING repetitions
     * @param joinMillis GMS join timeout
     * @param heartbeat challenge deadline
     * @param capacity maximum outstanding exchanges
     * @param frames encoded size limits
     */
    public record Native(int reconnectMillis, int discoveryRuns, int joinMillis,
                         Duration heartbeat, int capacity, Frames frames) {
        /** Validate independent budgets. */
        public Native {
            if (reconnectMillis <= 0 || discoveryRuns <= 0 || joinMillis <= 0
                    || heartbeat.toNanos() <= 0 || capacity <= 0 || frames == null) {
                throw new IllegalArgumentException("Invalid native policy");
            }
        }
    }

    /** Listener resource and admission budgets.
     * @param ioThreads Undertow I/O workers
     * @param workers dispatch workers
     * @param shutdownMillis shutdown budget
     * @param sessions maximum open sockets
     * @param admissionMillis idle budget before announcement
     * @param idleMillis idle budget after admission
     * @param frames encoded size limits
     */
    public record Web(int ioThreads, int workers, int shutdownMillis, int sessions,
                      int admissionMillis, int idleMillis, Frames frames) {
        /** Reject missing or nonpositive budgets before binding. */
        public Web {
            if (frames == null || List.of(ioThreads, workers, shutdownMillis, sessions,
                    admissionMillis, idleMillis).stream().anyMatch(value -> value <= 0)) {
                throw new IllegalArgumentException("Invalid listener policy");
            }
        }
    }
}
