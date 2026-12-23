/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Retains bounded in-process loss evidence without event payloads. Eviction permits a later report for the same
 * event only after a new responsibility is admitted; it cannot start an autonomous reporting loop. Automatic
 * channel dispatch remains capped per retained report, and duplicate reports across restart/replay are permitted.
 */
public final class BoundedLossReportRegister {
    private final int capacity;
    private final Map<UUID, RetainedReport> reportsByEvent = new LinkedHashMap<>(16, 0.75f, true);
    private long evictedEmittedReports;

    /** Creates a bounded register with the supported maximum number of retained reports. */
    public BoundedLossReportRegister(int capacity) {
        if (capacity < 1 || capacity > 4_096) {
            throw new IllegalArgumentException("loss report register capacity is outside the supported bound");
        }
        this.capacity = capacity;
    }

    /** Returns the existing per-event report so retries cannot allocate a new logical report identity. */
    public synchronized Optional<LossReport> find(UUID eventId) {
        RetainedReport retained = reportsByEvent.get(Objects.requireNonNull(eventId, "eventId"));
        return retained == null ? Optional.empty() : Optional.of(retained.report);
    }

    /** Retains one event report; repeated event IDs reuse the original report and full capacity fails closed. */
    public synchronized Optional<LossReport> retainOrGet(LossReport report) {
        Objects.requireNonNull(report, "report");
        RetainedReport existing = reportsByEvent.get(report.eventId());
        if (existing != null) {
            return existing.report.originatingNodeId().equals(report.originatingNodeId())
                    ? Optional.of(existing.report) : Optional.empty();
        }
        if (reportsByEvent.size() == capacity && !evictOldestEmitted()) {
            return Optional.empty();
        }
        reportsByEvent.put(report.eventId(), new RetainedReport(report));
        return Optional.of(report);
    }

    /** Refreshes evidence for an unemitted report while preserving its logical report and reconciliation identities. */
    public synchronized Optional<LossReport> refreshUnemitted(LossReport refreshed) {
        Objects.requireNonNull(refreshed, "refreshed");
        RetainedReport retained = reportsByEvent.get(refreshed.eventId());
        if (retained == null || retained.emitted
                || !retained.report.reportId().equals(refreshed.reportId())
                || !retained.report.reconciliationId().equals(refreshed.reconciliationId())
                || !retained.report.originatingNodeId().equals(refreshed.originatingNodeId())
                || refreshed.attemptNumber() < retained.report.attemptNumber()
                || refreshed.reconciledThroughAttemptNumber() < retained.report.reconciledThroughAttemptNumber()) {
            return Optional.empty();
        }
        retained.report = refreshed;
        return Optional.of(refreshed);
    }

    /** Reserves one bounded automatic report emission attempt for a retained, not-yet-emitted event. */
    public synchronized boolean tryBeginAutomaticEmissionAttempt(UUID eventId, int maximumAttempts) {
        Objects.requireNonNull(eventId, "eventId");
        if (maximumAttempts < 1) {
            throw new IllegalArgumentException("automatic report attempt limit must be positive");
        }
        RetainedReport retained = reportsByEvent.get(eventId);
        if (retained == null || retained.emitted || retained.automaticEmissionAttempts >= maximumAttempts) {
            return false;
        }
        retained.automaticEmissionAttempts++;
        return true;
    }

    /** Returns the number of automatic channel-dispatch rounds reserved for this retained report. */
    public synchronized int automaticEmissionAttempts(UUID eventId) {
        RetainedReport retained = reportsByEvent.get(Objects.requireNonNull(eventId, "eventId"));
        return retained == null ? 0 : retained.automaticEmissionAttempts;
    }

    /** Marks a logical per-event report as emitted after a primary or essential alternate accepted it. */
    public synchronized boolean markEmitted(UUID eventId) {
        RetainedReport retained = reportsByEvent.get(Objects.requireNonNull(eventId, "eventId"));
        if (retained == null) {
            return false;
        }
        retained.emitted = true;
        return true;
    }

    /** Whether the retained per-event report has been accepted by an output channel. */
    public synchronized boolean emitted(UUID eventId) {
        RetainedReport retained = reportsByEvent.get(Objects.requireNonNull(eventId, "eventId"));
        return retained != null && retained.emitted;
    }

    /** Removes only a never-emitted candidate after a later durable commit disproves the pending loss condition. */
    public synchronized void removeUnemitted(UUID eventId) {
        Objects.requireNonNull(eventId, "eventId");
        RetainedReport retained = reportsByEvent.get(eventId);
        if (retained != null && !retained.emitted) {
            reportsByEvent.remove(eventId);
        }
    }

    /** Returns the number of oldest emitted reports evicted to preserve capacity for new qualified reports. */
    public synchronized long evictedEmittedReports() {
        return evictedEmittedReports;
    }

    /** Returns an immutable snapshot for independent operational inspection. */
    public synchronized List<LossReport> snapshot() {
        return reportsByEvent.values().stream().map(retained -> retained.report).toList();
    }

    private boolean evictOldestEmitted() {
        var iterator = reportsByEvent.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (entry.getValue().emitted) {
                iterator.remove();
                evictedEmittedReports++;
                return true;
            }
        }
        return false;
    }

    private static final class RetainedReport {
        private LossReport report;
        private boolean emitted;
        private int automaticEmissionAttempts;

        private RetainedReport(LossReport report) {
            this.report = report;
        }
    }
}
