/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fail-closed pair-loss vectors for survivor, observer independence and evidence freshness. */
class PairLossQualifierTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");
    private static final Set<String> MEMBERS = Set.of("pg-primary", "pg-standby");
    private final PairLossQualifier qualifier = new PairLossQualifier();

    @Test
    @DisplayName("KYBERNETES-HALT-0002.02 one observer cannot establish PostgreSQL pair loss")
    void oneObserverCannotEstablishPairLoss() {
        PairLossAssessment result = qualifier.qualify(MEMBERS, "prod", pair("observer-a", false), NOW,
                Duration.ofSeconds(5));

        assertEquals(PairLossCondition.INSUFFICIENT, result.condition());
        assertEquals("PAIR_LOSS_NOT_INDEPENDENTLY_CORROBORATED", result.reasonCode());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.03 two independent observers confirm both members lost")
    void twoCompleteObserversConfirmPairLoss() {
        List<DatabaseMemberEvidence> evidence = new ArrayList<>(pair("observer-a", false));
        evidence.addAll(pair("observer-b", false));

        PairLossAssessment result = qualifier.qualify(MEMBERS, "prod", evidence, NOW, Duration.ofSeconds(5));

        assertEquals(PairLossCondition.CONFIRMED, result.condition());
        assertEquals(MEMBERS, result.unresponsiveMemberIds());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.01 functional survivor prevents pair-loss halt")
    void availableSurvivorPreventsPairLossHalt() {
        List<DatabaseMemberEvidence> evidence = List.of(
                member("observer-a", "pg-primary", false),
                member("observer-a", "pg-standby", true),
                member("observer-b", "pg-primary", false),
                member("observer-b", "pg-standby", true));

        PairLossAssessment result = qualifier.qualify(MEMBERS, "prod", evidence, NOW, Duration.ofSeconds(5));

        assertEquals(PairLossCondition.SURVIVOR_DEGRADED, result.condition());
        assertEquals(Set.of("pg-primary"), result.unresponsiveMemberIds());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.02 stale and out-of-scope probes cannot establish pair loss")
    void staleAndOutOfScopeEvidenceRemainInsufficient() {
        List<DatabaseMemberEvidence> stale = pair("observer-a", false).stream()
                .map(row -> new DatabaseMemberEvidence(row.deploymentScope(), row.memberId(), row.observerId(),
                        false, false, false, DatabaseMemberRole.UNKNOWN, 0, false,
                        NOW.minusSeconds(10), NOW.minusSeconds(5), true)).toList();
        assertEquals(PairLossCondition.INSUFFICIENT,
                qualifier.qualify(MEMBERS, "prod", stale, NOW, Duration.ofSeconds(5)).condition());

        List<DatabaseMemberEvidence> wrongScope = pair("observer-a", false).stream()
                .map(row -> new DatabaseMemberEvidence("test", row.memberId(), row.observerId(), false,
                        false, false, DatabaseMemberRole.UNKNOWN, 0, false,
                        row.observedAt(), row.validUntil(), true)).toList();
        assertEquals(PairLossCondition.INSUFFICIENT,
                qualifier.qualify(MEMBERS, "prod", wrongScope, NOW, Duration.ofSeconds(5)).condition());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002.02 contradictory member reports remain unknown")
    void conflictingProbeStatesAreNotCombinedAsPairLoss() {
        List<DatabaseMemberEvidence> evidence = new ArrayList<>(pair("observer-a", false));
        evidence.add(member("observer-b", "pg-primary", true));

        assertEquals(PairLossCondition.CONTRADICTORY,
                qualifier.qualify(MEMBERS, "prod", evidence, NOW, Duration.ofSeconds(5)).condition());
    }

    private static List<DatabaseMemberEvidence> pair(String observer, boolean functional) {
        return List.of(member(observer, "pg-primary", functional),
                member(observer, "pg-standby", functional));
    }

    private static DatabaseMemberEvidence member(String observer, String member, boolean functional) {
        DatabaseMemberRole role = functional && member.equals("pg-primary")
                ? DatabaseMemberRole.PRIMARY : functional ? DatabaseMemberRole.STANDBY : DatabaseMemberRole.UNKNOWN;
        return new DatabaseMemberEvidence("prod", member, observer, functional, functional,
                functional && role == DatabaseMemberRole.PRIMARY, role, functional ? 8 : 0,
                false, NOW.minusSeconds(1), NOW.plusSeconds(5), true);
    }
}