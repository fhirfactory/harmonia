/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Fail-closed qualification of independent live probes for both configured PostgreSQL HA members. */
public final class PairLossQualifier {
    /**
     * Requires a complete pair and two independent, current observers for confirmed loss. Any responsive functional
     * member wins over a missing peer; unresolved or contradictory reports cannot be promoted to confirmed loss.
     *
     * @param expectedMemberIds exact configured HA pair
     * @param deploymentScope scope all evidence must match
     * @param evidence current direct and relayed member reports
     * @param now trusted evaluation time
     * @param maximumAge maximum accepted observation age
     * @return qualified condition with safe observer/member identities
     * @throws NullPointerException if an argument is null
     * @throws IllegalArgumentException if pair size, scope, or evidence age is invalid
     */
    public PairLossAssessment qualify(Set<String> expectedMemberIds, String deploymentScope,
                                      List<DatabaseMemberEvidence> evidence, Instant now, Duration maximumAge) {
        Set<String> expected = Set.copyOf(Objects.requireNonNull(expectedMemberIds, "expectedMemberIds"));
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(evidence, "evidence");
        Objects.requireNonNull(now, "now");
        Objects.requireNonNull(maximumAge, "maximumAge");
        if (expected.size() != 2 || maximumAge.isZero() || maximumAge.isNegative()
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || expected.stream().anyMatch(member -> member == null
                || !member.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))) {
            throw new IllegalArgumentException("pair membership, scope or evidence age is invalid");
        }

        List<DatabaseMemberEvidence> fresh = evidence.stream().filter(Objects::nonNull)
                .filter(row -> row.deploymentScope().equals(deploymentScope)
                        && expected.contains(row.memberId()) && row.isCurrentAt(now)
                        && !row.observedAt().isBefore(now.minus(maximumAge)))
                .toList();
        if (fresh.stream().anyMatch(row -> row.role() == DatabaseMemberRole.UNKNOWN && row.reachable())) {
            return result(PairLossCondition.INSUFFICIENT, fresh, Set.of(), "MEMBER_PROBE_UNRESOLVED");
        }
        Map<String, List<DatabaseMemberEvidence>> byMember = fresh.stream()
                .collect(Collectors.groupingBy(DatabaseMemberEvidence::memberId));
        if (fresh.stream().anyMatch(row -> hasConflictingMemberState(byMember.get(row.memberId())))) {
            return result(PairLossCondition.CONTRADICTORY, fresh, Set.of(), "MEMBER_PROBES_CONFLICT");
        }

        Set<String> functional = new HashSet<>();
        Set<String> unresponsive = new HashSet<>();
        for (String member : expected) {
            List<DatabaseMemberEvidence> memberEvidence = byMember.get(member);
            if (memberEvidence == null || memberEvidence.isEmpty()) {
                continue;
            }
            if (memberEvidence.getFirst().functional()) {
                functional.add(member);
            } else if (memberEvidence.getFirst().qualifiedUnavailable()) {
                unresponsive.add(member);
            }
        }
        if (!functional.isEmpty()) {
            return result(PairLossCondition.SURVIVOR_DEGRADED, fresh, unresponsive,
                    "FUNCTIONAL_DATABASE_MEMBER_REMAINS");
        }
        if (!unresponsive.equals(expected)) {
            return result(PairLossCondition.INSUFFICIENT, fresh, unresponsive, "MEMBER_PROBE_COVERAGE_INCOMPLETE");
        }

        Map<String, Set<String>> observerCoverage = new HashMap<>();
        for (DatabaseMemberEvidence row : fresh) {
            if (!row.functional()) {
                observerCoverage.computeIfAbsent(row.observerId(), ignored -> new HashSet<>()).add(row.memberId());
            }
        }
        long independentCompleteObservers = observerCoverage.values().stream()
                .filter(members -> members.containsAll(expected)).count();
        if (independentCompleteObservers < 2) {
            return result(PairLossCondition.INSUFFICIENT, fresh, unresponsive,
                    "PAIR_LOSS_NOT_INDEPENDENTLY_CORROBORATED");
        }
        return result(PairLossCondition.CONFIRMED, fresh, unresponsive, "POSTGRESQL_PAIR_LOSS_CONFIRMED");
    }

    /** Rejects disagreement across observers before selecting any member's current functional state. */
    private static boolean hasConflictingMemberState(List<DatabaseMemberEvidence> rows) {
        return rows.stream().map(DatabaseMemberEvidence::functional).distinct().count() > 1
                || rows.stream().map(DatabaseMemberEvidence::role).distinct().count() > 1
                || rows.stream().map(DatabaseMemberEvidence::timeline).distinct().count() > 1;
    }

    /** Produces a payload-free result whose observer set identifies corroboration without carrying probe diagnostics. */
    private static PairLossAssessment result(PairLossCondition condition, List<DatabaseMemberEvidence> evidence,
                                             Set<String> unresponsive, String reason) {
        Set<String> observers = evidence.stream().map(DatabaseMemberEvidence::observerId)
                .collect(Collectors.toUnmodifiableSet());
        return new PairLossAssessment(condition, observers, unresponsive, reason);
    }
}