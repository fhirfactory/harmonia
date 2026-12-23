/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * In-memory writer guard based on trusted direct member probes. It rejects rollback to a lower timeline and refuses
 * both writers when two members claim the same writable timeline. The high-water mark never decreases when evidence
 * expires, favoring safety over automatic availability after timeline disagreement.
 */
public final class PostgresTimelineFence {
    private final String deploymentScope;
    private final Set<String> expectedMemberIds;
    private final Set<String> trustedObserverIds;
    private final Duration maximumEvidenceAge;
    private final Clock clock;
    private final Map<String, Map<String, DatabaseMemberEvidence>> observations = new HashMap<>();
    private long highestTimelineObserved;

    /**
     * Binds the exact HA pair, trusted Central observers and bounded observation lifetime.
     *
     * @param deploymentScope configured deployment
     * @param expectedMemberIds exact PostgreSQL HA pair
     * @param trustedObserverIds Central processes permitted to contribute signed/authenticated reports
     * @param maximumEvidenceAge maximum age accepted at evaluation
     * @param clock trusted evaluation clock
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if pair, observer set, scope, or evidence age is invalid
     */
    public PostgresTimelineFence(String deploymentScope, Set<String> expectedMemberIds,
                                 Set<String> trustedObserverIds, Duration maximumEvidenceAge, Clock clock) {
        this.deploymentScope = Objects.requireNonNull(deploymentScope, "deploymentScope");
        this.expectedMemberIds = Set.copyOf(Objects.requireNonNull(expectedMemberIds, "expectedMemberIds"));
        this.trustedObserverIds = Set.copyOf(Objects.requireNonNull(trustedObserverIds, "trustedObserverIds"));
        this.maximumEvidenceAge = Objects.requireNonNull(maximumEvidenceAge, "maximumEvidenceAge");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || this.expectedMemberIds.size() != 2 || this.trustedObserverIds.size() < 2
                || maximumEvidenceAge.isZero() || maximumEvidenceAge.isNegative()) {
            throw new IllegalArgumentException("PostgreSQL timeline fence configuration is invalid");
        }
    }

    /**
     * Replaces each trusted observer's current member observations and preserves the high-water timeline. Unknown,
     * stale, out-of-scope and untrusted rows are ignored rather than erasing established safety history.
     *
     * @param evidence candidate direct/relayed member evidence
     * @throws NullPointerException if {@code evidence} is null
     */
    public synchronized void observe(List<DatabaseMemberEvidence> evidence) {
        Objects.requireNonNull(evidence, "evidence");
        var now = clock.instant();
        observations.values().forEach(byObserver -> byObserver.values().removeIf(row -> !row.isCurrentAt(now)
                || row.observedAt().isBefore(now.minus(maximumEvidenceAge))));
        observations.values().removeIf(Map::isEmpty);
        for (DatabaseMemberEvidence row : evidence) {
            if (row == null || !row.deploymentScope().equals(deploymentScope)
                    || !expectedMemberIds.contains(row.memberId())
                    || !trustedObserverIds.contains(row.observerId()) || !row.authoritative() || !row.isCurrentAt(now)
                    || row.observedAt().isBefore(now.minus(maximumEvidenceAge))
                    || row.role() == DatabaseMemberRole.UNKNOWN) {
                continue;
            }
            observations.computeIfAbsent(row.memberId(), ignored -> new HashMap<>())
                    .put(row.observerId(), row);
            highestTimelineObserved = Math.max(highestTimelineObserved, row.timeline());
        }
    }

    /**
     * Allows a writer only when its latest qualified member state is unique and on the timeline high-water mark.
     *
     * @param memberId configured member identity selected by the connected writer endpoint
     * @param timeline timeline reported by that endpoint
     * @return safe deny/permit reason; multiple apparent writers are denied
     */
    public synchronized WriterFenceDecision authorizeWriter(String memberId, long timeline) {
        pruneExpiredEvidence(clock.instant());
        if (!expectedMemberIds.contains(memberId) || timeline < 1) {
            return new WriterFenceDecision(false, "WRITER_IDENTITY_INVALID");
        }
        if (timeline < highestTimelineObserved) {
            return new WriterFenceDecision(false, "WRITER_TIMELINE_FENCED");
        }
        MemberState candidate = memberState(memberId);
        if (candidate == null || candidate.conflicting()) {
            return new WriterFenceDecision(false, "WRITER_EVIDENCE_UNRESOLVED");
        }
        if (candidate.evidence().timeline() != timeline || !candidate.evidence().authoritativeWriter()) {
            return new WriterFenceDecision(false, "WRITER_ROLE_NOT_QUALIFIED");
        }
        long matchingWriters = expectedMemberIds.stream().map(this::memberState)
                .filter(Objects::nonNull).filter(state -> !state.conflicting())
                .map(MemberState::evidence).filter(DatabaseMemberEvidence::authoritativeWriter)
                .filter(writer -> writer.timeline() == timeline).count();
        if (matchingWriters > 1) {
            return new WriterFenceDecision(false, "MULTIPLE_WRITERS_ON_TIMELINE");
        }
        return new WriterFenceDecision(true, "WRITER_FENCE_CLEARED");
    }

    /**
     * Returns the monotonic highest timeline observed from a trusted current member probe.
     *
     * @return process-lifetime timeline high-water mark
     */
    public synchronized long highestTimelineObserved() {
        return highestTimelineObserved;
    }

    /** Removes evidence that expired after its initial acceptance before the current write is authorized. */
    private void pruneExpiredEvidence(java.time.Instant now) {
        observations.values().forEach(byObserver -> byObserver.values().removeIf(row -> !row.isCurrentAt(now)
                || row.observedAt().isBefore(now.minus(maximumEvidenceAge))));
        observations.values().removeIf(Map::isEmpty);
    }

    /** Aggregates current observer views, marking any role/timeline/write disagreement as conflicting. */
    private MemberState memberState(String memberId) {
        Map<String, DatabaseMemberEvidence> reports = observations.get(memberId);
        if (reports == null || reports.isEmpty()) {
            return null;
        }
        List<DatabaseMemberEvidence> current = reports.values().stream().toList();
        DatabaseMemberEvidence first = current.getFirst();
        boolean conflict = current.stream().anyMatch(row -> row.role() != first.role()
                || row.timeline() != first.timeline() || row.writeFunctional() != first.writeFunctional()
                || row.fenced() != first.fenced());
        DatabaseMemberEvidence newest = current.stream()
                .max(java.util.Comparator.comparing(DatabaseMemberEvidence::observedAt)).orElseThrow();
        return new MemberState(newest, conflict);
    }

    /**
     * Aggregated current reports for one member; conflict blocks writer admission even if one row appears functional.
     *
     * @param evidence newest evidence used as the member projection
     * @param conflicting whether observers disagree on role, timeline, write function, or fencing
     */
    private record MemberState(DatabaseMemberEvidence evidence, boolean conflicting) {
    }
}