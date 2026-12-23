/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.authorisation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves the representative application guard preserves every explicit non-permit and prevents side effects. */
class HostGuardPlanTest {
    /** Every non-permit stops the host effect and the checked exception retains the original safe reason. */
    @Test
    @DisplayName("THEMIS-HOST-0001 Every non-permit blocks before the host side effect")
    void deniesEveryNonPermitWithoutLosingItsReason() {
        AtomicInteger effects = new AtomicInteger();
        GovernedOperationEnforcer enforcer = new GovernedOperationEnforcer();
        List<DecisionOutcome> outcomes = List.of(DecisionOutcome.DENY, DecisionOutcome.INDETERMINATE,
                DecisionOutcome.INVALID_REQUEST, DecisionOutcome.UNSUPPORTED_POLICY, DecisionOutcome.NOT_REGISTERED);
        for (DecisionOutcome outcome : outcomes) {
            ReasonCode reason = reasonFor(outcome);
            GroupedAuthorisationDecision decision = new GroupedAuthorisationDecision(UUID.randomUUID(), outcome,
                    reason, List.of(), null, null, Instant.EPOCH);
            OperationNotPermittedException rejected = assertThrows(OperationNotPermittedException.class,
                    () -> enforcer.execute(decision, effects::incrementAndGet));
            assertEquals(outcome, rejected.decision().outcome());
            assertEquals(reason, rejected.decision().reason());
            assertEquals(0, effects.get(), "non-permit must not execute the host operation");
        }
    }

    /** A complete grouped permit is the sole result that reaches the host operation exactly once. */
    @Test
    @DisplayName("THEMIS-HOST-0001 PERMIT executes the host side effect once")
    void permitsOnlyTheCompletePermit() throws Exception {
        RepositoryRevision revision = new RepositoryRevision(8, "e".repeat(64));
        AuthorisationDecision itemPermit = new AuthorisationDecision(DecisionOutcome.PERMIT,
                ReasonCode.PERMITTED, revision, "role.patient-reader", Instant.EPOCH);
        GroupedAuthorisationDecision decision = new GroupedAuthorisationDecision(UUID.randomUUID(),
                DecisionOutcome.PERMIT, ReasonCode.PERMITTED, List.of(itemPermit), revision,
                "role.patient-reader", Instant.EPOCH);
        AtomicInteger effects = new AtomicInteger();

        int result = new GovernedOperationEnforcer().execute(decision, effects::incrementAndGet);

        assertEquals(1, result);
        assertEquals(1, effects.get());
    }

    private static ReasonCode reasonFor(DecisionOutcome outcome) {
        return switch (outcome) {
            case DENY -> ReasonCode.NO_COMPLETE_GRANT;
            case INDETERMINATE -> ReasonCode.AUTHORITY_UNAVAILABLE;
            case INVALID_REQUEST -> ReasonCode.INVALID_REQUEST;
            case UNSUPPORTED_POLICY -> ReasonCode.UNSUPPORTED_BOUNDARY;
            case NOT_REGISTERED -> ReasonCode.UNREGISTERED_CONTEXT;
            case PERMIT -> throw new IllegalArgumentException("PERMIT is not a non-permit reason");
        };
    }
}