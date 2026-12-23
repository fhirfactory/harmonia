/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;

/**
 * Provides transient pair-loss halt and verified-clear transitions over the existing protected control mesh. It does
 * not use PostgreSQL to persist or propagate the pair-loss decision; its current halt epoch and frame remain process
 * local and are exposed only for fencing and recovery orchestration.
 */
public final class DatabaseIndependentHaltCoordinator {
    private final String centralId;
    private final String deploymentScope;
    private final Set<String> expectedMemberIds;
    private final Duration maximumProbeAge;
    private final PairLossQualifier qualifier;
    private final ControlDirectivePublisher publisher;
    private final Clock clock;
    private final Set<String> knownRecipients = new HashSet<>();
    private final Set<String> unconfirmedRecipients = new HashSet<>();
    private PairLossCondition lastPairCondition = PairLossCondition.INSUFFICIENT;
    private long haltEpoch;
    private long haltControlEpoch;
    private long haltStateEpoch;
    private Instant haltIssuedAt;
    private ControlDirective pendingDirective;
    private boolean halted;

    /**
     * Binds the exact database pair, deployment scope, trusted clock and protected publisher.
     *
     * @param centralId identity of the Central publishing directives
     * @param deploymentScope solution scope named by each directive
     * @param expectedMemberIds exact two PostgreSQL HA member identities
     * @param maximumProbeAge latest acceptable age of pair evidence
     * @param qualifier independent evidence classifier
     * @param publisher protected control-mesh publisher
     * @param clock trusted Central clock
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if scope, pair size, or evidence age is invalid
     */
    public DatabaseIndependentHaltCoordinator(String centralId, String deploymentScope,
                                              Set<String> expectedMemberIds, Duration maximumProbeAge,
                                              PairLossQualifier qualifier, ControlDirectivePublisher publisher,
                                              Clock clock) {
        this.centralId = Objects.requireNonNull(centralId, "centralId");
        this.deploymentScope = Objects.requireNonNull(deploymentScope, "deploymentScope");
        this.expectedMemberIds = Set.copyOf(Objects.requireNonNull(expectedMemberIds, "expectedMemberIds"));
        this.maximumProbeAge = Objects.requireNonNull(maximumProbeAge, "maximumProbeAge");
        this.qualifier = Objects.requireNonNull(qualifier, "qualifier");
        this.publisher = Objects.requireNonNull(publisher, "publisher");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!centralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || this.expectedMemberIds.size() != 2 || maximumProbeAge.isZero() || maximumProbeAge.isNegative()) {
            throw new IllegalArgumentException("halt coordinator configuration is invalid");
        }
    }

    /**
     * Replaces the in-memory set of possible Agent recipients; while halted, all current recipients become
     * unconfirmed because the mesh provides no per-Agent acknowledgement.
     *
     * @param recipientIds exact known recipient identities
     * @throws NullPointerException if the set is null
     * @throws IllegalArgumentException if an identity is malformed
     */
    public synchronized void updateKnownRecipients(Set<String> recipientIds) {
        Set<String> validated = Set.copyOf(Objects.requireNonNull(recipientIds, "recipientIds"));
        if (validated.stream().anyMatch(id -> id == null
                || !id.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))) {
            throw new IllegalArgumentException("recipient identity is invalid");
        }
        knownRecipients.clear();
        knownRecipients.addAll(validated);
        if (halted) {
            unconfirmedRecipients.clear();
            unconfirmedRecipients.addAll(knownRecipients);
        }
    }

    /**
     * Qualifies live probes and publishes a new HALT directive without database access. Pair loss is confirmed only
     * after both configured members are unavailable and at least two independent Central observers corroborate the
     * complete pair; incomplete or conflicting probes do not create a halt.
     *
     * @param evidence current direct and authenticated peer probe evidence
     * @param controlEpoch source authoritative control epoch
     * @param stateEpoch source authoritative state epoch
     * @return transient propagation status; it never confirms per-recipient delivery
     */
    public synchronized HaltPropagationState evaluatePairLoss(List<DatabaseMemberEvidence> evidence,
                                                               long controlEpoch, long stateEpoch) {
        Instant now = clock.instant();
        PairLossAssessment assessment = qualifier.qualify(expectedMemberIds, deploymentScope, evidence,
                now, maximumProbeAge);
        lastPairCondition = assessment.condition();
        if (assessment.condition() != PairLossCondition.CONFIRMED) {
            if (halted && pendingDirective != null
                    && pendingDirective.action() == ControlDirective.Action.SYSTEM_HALT) {
                // The halt stays in force until verified recovery clears it. Keep confirming it so that hosts'
                // bounded essential continuation (DR-8.2) does not lapse while recovery is being established.
                pendingDirective = refreshedHaltConfirmation(now);
                try {
                    publisher.publish(pendingDirective);
                } catch (Exception unavailable) {
                    return state("SYSTEM_HALT_PROPAGATION_UNRESOLVED");
                }
            } else if (!halted && pendingDirective != null
                    && pendingDirective.action() == ControlDirective.Action.SYSTEM_HALT_CLEAR) {
                try {
                    publisher.publish(pendingDirective);
                } catch (Exception unavailable) {
                    return state("SYSTEM_HALT_CLEAR_PROPAGATION_UNRESOLVED");
                }
            }
            return state(assessment.reasonCode());
        }
        if (controlEpoch < 1 || stateEpoch < 0) {
            return state("HALT_SOURCE_EPOCH_INVALID");
        }
        if (!halted || pendingDirective == null
                || pendingDirective.action() != ControlDirective.Action.SYSTEM_HALT) {
            long nextEpoch;
            try {
                nextEpoch = Math.incrementExact(Math.max(haltEpoch, Math.max(controlEpoch, stateEpoch)));
            } catch (ArithmeticException exhausted) {
                return state("HALT_EPOCH_EXHAUSTED");
            }
            haltEpoch = nextEpoch;
            haltControlEpoch = controlEpoch;
            haltStateEpoch = stateEpoch;
            haltIssuedAt = now;
            halted = true;
            unconfirmedRecipients.clear();
            unconfirmedRecipients.addAll(knownRecipients);
            pendingDirective = directive(ControlDirective.Action.SYSTEM_HALT, controlEpoch, stateEpoch, now,
                    "POSTGRESQL_PAIR_LOSS_CONFIRMED");
        } else {
            pendingDirective = refreshedHaltConfirmation(now);
        }
        try {
            publisher.publish(pendingDirective);
            return state("SYSTEM_HALT_PUBLISHED_RECIPIENTS_UNCONFIRMED");
        } catch (Exception unavailable) {
            return state("SYSTEM_HALT_PROPAGATION_UNRESOLVED");
        }
    }

    /**
     * Clears only after a newer verified writer/control/service/Themis recovery snapshot and publishes a protected
     * clear directive. A failed publication restores the last HALT frame so the next verified cycle can retry.
     *
     * @param recovery complete bounded recovery evidence
     * @return transient clear publication status
     * @throws NullPointerException if {@code recovery} is null
     */
    public synchronized HaltPropagationState clearAfterVerifiedRecovery(RecoveryEvidence recovery) {
        Objects.requireNonNull(recovery, "recovery");
        Instant now = clock.instant();
        if (!halted) {
            return state("NO_ACTIVE_SYSTEM_HALT");
        }
        if (lastPairCondition == PairLossCondition.CONFIRMED || !recovery.isQualifiedAt(now)
                || recovery.controlEpoch() <= haltControlEpoch || recovery.stateEpoch() < haltStateEpoch
                || haltIssuedAt == null || !recovery.verifiedAt().isAfter(haltIssuedAt)) {
            return state("RECOVERY_EVIDENCE_UNQUALIFIED");
        }
        ControlDirective haltFrame = pendingDirective;
        ControlDirective clearFrame = directive(ControlDirective.Action.SYSTEM_HALT_CLEAR,
                recovery.controlEpoch(), recovery.stateEpoch(), now, "RECOVERY_VERIFIED");
        pendingDirective = clearFrame;
        unconfirmedRecipients.clear();
        unconfirmedRecipients.addAll(knownRecipients);
        try {
            publisher.publish(clearFrame);
            halted = false;
            return state("SYSTEM_HALT_CLEAR_PUBLISHED_RECIPIENTS_UNCONFIRMED");
        } catch (Exception unavailable) {
            pendingDirective = haltFrame;
            return state("SYSTEM_HALT_CLEAR_PROPAGATION_UNRESOLVED");
        }
    }

    /** Reports whether this process currently enforces an uncleared pair-loss halt. */
    public synchronized boolean isHalted() {
        return halted;
    }

    /** Returns the durable control epoch from which the current transient halt frame was issued. */
    public synchronized long haltControlEpoch() {
        return haltControlEpoch;
    }

    /**
     * Returns the current transient propagation state without claiming unacknowledged delivery.
     *
     * @return immutable snapshot of halt, qualification and recipient uncertainty
     */
    public synchronized HaltPropagationState currentState() {
        return state(halted ? "SYSTEM_HALT_ACTIVE" : "NO_ACTIVE_SYSTEM_HALT");
    }

    /** Creates the typed protected frame while preserving the original halt epoch across refresh confirmations. */
    private ControlDirective directive(ControlDirective.Action action, long controlEpoch, long stateEpoch,
                                       Instant now, String reason) {
        return new ControlDirective(UUID.randomUUID(), deploymentScope, centralId, action,
                haltEpoch, controlEpoch, stateEpoch, now, reason);
    }

    /** Issues a new bounded host confirmation without changing the original halt epoch or recovery baseline. */
    private ControlDirective refreshedHaltConfirmation(Instant now) {
        if (pendingDirective == null || !now.isAfter(pendingDirective.issuedAt())) {
            return pendingDirective;
        }
        return directive(ControlDirective.Action.SYSTEM_HALT, pendingDirective.controlEpoch(),
                pendingDirective.stateEpoch(), now, pendingDirective.reasonCode());
    }

    /** Projects only safe bounded status and recipient identities for operations/metrics. */
    private HaltPropagationState state(String reason) {
        String action = pendingDirective == null ? "NONE" : pendingDirective.action().name();
        return new HaltPropagationState(halted, haltEpoch, lastPairCondition, action,
                Set.copyOf(knownRecipients), Set.copyOf(unconfirmedRecipients), reason);
    }
}