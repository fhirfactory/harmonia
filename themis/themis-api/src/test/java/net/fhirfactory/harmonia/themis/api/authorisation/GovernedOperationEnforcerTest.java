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
import org.junit.jupiter.api.Test;
/** Proves host-owned side effects execute only for a complete PERMIT outcome. */
class GovernedOperationEnforcerTest {
    @Test
    void deniesEveryNonPermitWithoutRunningTheHostAction() {
        AtomicInteger sideEffects = new AtomicInteger();
        GroupedAuthorisationDecision denial = new GroupedAuthorisationDecision(UUID.randomUUID(),
                DecisionOutcome.DENY, ReasonCode.NO_COMPLETE_GRANT, List.of(), null, null, Instant.EPOCH);
        GovernedOperationEnforcer enforcer = new GovernedOperationEnforcer();

        assertThrows(OperationNotPermittedException.class,
                () -> enforcer.execute(denial, sideEffects::incrementAndGet));

        assertEquals(0, sideEffects.get());
    }

    @Test
    void permitsTheHostActionOnlyAfterAllRequestMembersPermit() throws Exception {
        RepositoryRevision revision = new RepositoryRevision(2, "c".repeat(64));
        AuthorisationDecision itemPermit = new AuthorisationDecision(DecisionOutcome.PERMIT,
                ReasonCode.PERMITTED, revision, "patient-reader", Instant.EPOCH);
        GroupedAuthorisationDecision permit = new GroupedAuthorisationDecision(UUID.randomUUID(),
                DecisionOutcome.PERMIT, ReasonCode.PERMITTED, List.of(itemPermit), revision,
                "patient-reader", Instant.EPOCH);

        assertEquals("operation result", new GovernedOperationEnforcer().execute(permit, () -> "operation result"));
    }
}