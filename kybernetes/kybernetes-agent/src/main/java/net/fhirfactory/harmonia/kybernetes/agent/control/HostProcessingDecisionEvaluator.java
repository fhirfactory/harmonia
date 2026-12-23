/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;

/**
 * Pure host-side decision boundary for normal and bounded SYSTEM_HALT processing. It consumes an immutable-by-lock
 * view of the owning gate's current authority and preserves Themis as a separate, mandatory enforcement check.
 */
final class HostProcessingDecisionEvaluator {
    private HostProcessingDecisionEvaluator() {
    }

    /** Evaluates one work class immediately before admission, defaulting to denial on every missing prerequisite. */
    static ProcessingDecision evaluate(ProcessingWorkClass workClass, ControlState controlState,
                                       PermissionGrant grant, boolean authorityVerified, boolean rejoinPending,
                                       boolean themisRevoked, boolean integrityHold, boolean essentialDesignated,
                                       long targetRevision, long controlEpoch, Clock clock,
                                       Duration maximumGrantLifetime, LocalProcessingReadiness readiness,
                                       ProcessingAuthorizer authorizer, SystemHaltLatch haltLatch) {
        if (controlState == ControlState.SYSTEM_HALT || haltLatch.isLatched()) {
            return evaluateDuringHalt(workClass, grant, authorityVerified, rejoinPending, themisRevoked,
                    integrityHold, essentialDesignated, targetRevision, controlEpoch, clock,
                    maximumGrantLifetime, readiness, authorizer, haltLatch);
        }
        if (themisRevoked) {
            return deny("THEMIS_REVOKED");
        }
        if (integrityHold) {
            return deny("INTEGRITY_HOLD");
        }
        if (!authorityVerified) {
            return deny("NO_CURRENT_AUTHORITY");
        }
        if (rejoinPending) {
            return deny("REJOIN_NOT_VERIFIED");
        }
        if (grant == null) {
            return deny("NO_PERMISSION_GRANT");
        }
        Instant now = clock.instant();
        if (!grant.isCurrentAt(now, targetRevision, controlEpoch)) {
            return deny("PERMISSION_EXPIRED_OR_STALE");
        }
        if (controlState == ControlState.HOLD_GLOBAL && (workClass != ProcessingWorkClass.ESSENTIAL
                || grant.scope() != PermissionScope.ESSENTIAL)) {
            return deny("GLOBAL_HOLD");
        }
        if (!scopeAllows(grant.scope(), workClass)) {
            return deny("PERMISSION_SCOPE_DENIED");
        }
        return applyLocalPolicy(workClass, readiness, authorizer, "PERMITTED");
    }

    /** Admits only bounded ESSENTIAL work during SYSTEM_HALT; ordinary work cannot use the continuation. */
    private static ProcessingDecision evaluateDuringHalt(ProcessingWorkClass workClass, PermissionGrant grant,
                                                         boolean authorityVerified, boolean rejoinPending,
                                                         boolean themisRevoked, boolean integrityHold,
                                                         boolean essentialDesignated, long targetRevision,
                                                         long controlEpoch, Clock clock,
                                                         Duration maximumGrantLifetime,
                                                         LocalProcessingReadiness readiness,
                                                         ProcessingAuthorizer authorizer,
                                                         SystemHaltLatch haltLatch) {
        if (workClass != ProcessingWorkClass.ESSENTIAL) {
            return deny("SYSTEM_HALT");
        }
        if (themisRevoked) {
            return deny("THEMIS_REVOKED");
        }
        if (integrityHold) {
            return deny("INTEGRITY_HOLD");
        }
        Instant now = clock.instant();
        boolean currentEssentialGrant = authorityVerified && !rejoinPending && grant != null
                && grant.scope() == PermissionScope.ESSENTIAL && grant.isCurrentAt(now, targetRevision, controlEpoch);
        boolean confirmedContinuation = essentialDesignated && haltLatch.confirmedWithin(now, maximumGrantLifetime);
        if (!currentEssentialGrant && !confirmedContinuation) {
            return deny("SYSTEM_HALT");
        }
        return applyLocalPolicy(workClass, readiness, authorizer, "ESSENTIAL_DURING_SYSTEM_HALT");
    }

    /** Applies host readiness and Themis after Kybernetes scope checks. */
    private static ProcessingDecision applyLocalPolicy(ProcessingWorkClass workClass,
                                                       LocalProcessingReadiness readiness,
                                                       ProcessingAuthorizer authorizer, String permitReason) {
        try {
            if (!readiness.readyFor(workClass)) {
                return deny("LOCAL_NOT_READY");
            }
            if (!authorizer.permits(workClass)) {
                return deny("THEMIS_DENY");
            }
        } catch (RuntimeException unavailable) {
            return deny("LOCAL_POLICY_UNAVAILABLE");
        }
        return new ProcessingDecision(true, permitReason);
    }

    /** Maps grant scope to work class; policy evaluation remains a separate required gate after this bound. */
    private static boolean scopeAllows(PermissionScope scope, ProcessingWorkClass workClass) {
        return switch (scope) {
            case WITHHELD -> false;
            case INGRESS_ONLY -> workClass == ProcessingWorkClass.INGRESS;
            case ESSENTIAL -> workClass == ProcessingWorkClass.ESSENTIAL;
            case NORMAL -> true;
        };
    }

    /** Produces a safe denial without embedding identity, request data, or exception messages. */
    private static ProcessingDecision deny(String reason) {
        return new ProcessingDecision(false, reason);
    }
}