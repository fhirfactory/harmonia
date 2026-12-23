/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import net.fhirfactory.harmonia.kybernetes.api.domain.AuditRecoveryPath;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentUpdateResponse;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesHttpStateClient;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;

/**
 * Observes only the payload-free functional result of a mandatory capture interaction. Each report is bound to the
 * fixed {@code mandatory-audit-capture} capability path and the host's current control decision epoch. It never
 * interprets or stores the occurrence being captured and never substitutes this observation for Kleio's durable
 * AuditEvent.
 *
 * <p>Hosts compose this wrapper around the existing capture port with a lambda. A successful capture remains
 * successful if reporting its separate Kybernetes observation fails; that reporting outcome is available through
 * {@link #lastObservationAccepted()}.</p>
 */
public final class AuditCaptureOutcomeObserver {
    /** Reports one bounded service observation through the existing Kybernetes service-observation route. */
    @FunctionalInterface
    public interface ObservationReporter {
        /**
         * Submits an observation for the exact registered host identity.
         *
         * @param identity registered Agent incarnation
         * @param componentId bound Central-side component identifier
         * @param observation payload-free functional result
         * @return true only when the existing service-observation route accepted the report
         * @throws Exception when transport or observation reporting fails
         */
        boolean report(ComponentIdentity identity, String componentId, ServiceMemberObservation observation)
                throws Exception;
    }

    private final ComponentIdentity identity;
    private final String componentId;
    private final String deploymentScope;
    private final String memberId;
    private final Clock clock;
    private final Duration evidenceLifetime;
    private final LongSupplier decisionEpochSupplier;
    private final ObservationReporter reporter;
    private final AtomicBoolean lastObservationAccepted = new AtomicBoolean();

    /**
     * Binds one configured Themis Central member to a registered Agent and bounded observation route.
     *
     * @param identity registered Agent incarnation
     * @param componentId deployment-bound component identifier accepted by the existing route
     * @param deploymentScope configured deployment scope for service qualification
     * @param memberId configured Themis Central member identity
     * @param clock trusted host observation clock
     * @param evidenceLifetime maximum validity interval for the outcome
     * @param decisionEpochSupplier current authoritative host control epoch; zero or failure suppresses the report
     * @param reporter existing Kybernetes service-observation route adapter
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if the bounded observation lifetime or identifiers are invalid
     */
    public AuditCaptureOutcomeObserver(ComponentIdentity identity, String componentId, String deploymentScope,
                                       String memberId, Clock clock, Duration evidenceLifetime,
                                       LongSupplier decisionEpochSupplier, ObservationReporter reporter) {
        this.identity = Objects.requireNonNull(identity, "identity");
        this.componentId = requireIdentifier(componentId, "componentId");
        this.deploymentScope = requireIdentifier(deploymentScope, "deploymentScope");
        this.memberId = requireIdentifier(memberId, "memberId");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.evidenceLifetime = Objects.requireNonNull(evidenceLifetime, "evidenceLifetime");
        this.decisionEpochSupplier = Objects.requireNonNull(decisionEpochSupplier, "decisionEpochSupplier");
        this.reporter = Objects.requireNonNull(reporter, "reporter");
        if (evidenceLifetime.isZero() || evidenceLifetime.isNegative()) {
            throw new IllegalArgumentException("evidenceLifetime must be positive");
        }
    }

    /**
     * Creates the standard reporter adapter for the existing HTTP `reportServiceObservation` route.
     *
     * @param client configured HTTPS CP-Mesh client
     * @return adapter that reports only accepted service observations
     */
    public static ObservationReporter httpReporter(KybernetesHttpStateClient client) {
        Objects.requireNonNull(client, "client");
        return (identity, componentId, observation) -> {
            AgentUpdateResponse response = client.reportServiceObservation(identity, componentId, observation);
            return response.status() == AgentUpdateResponse.Status.ACCEPTED;
        };
    }

    /**
     * Wraps one mandatory capture call, reports its boolean outcome, and returns or rethrows the capture result
     * unchanged. A reporting failure does not alter the authoritative capture decision.
     *
     * @param capture the existing mandatory capture operation
     * @return the capture operation's confirmed outcome
     * @throws NullPointerException if {@code capture} is null
     */
    public boolean capture(BooleanSupplier capture) {
        return observe(ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH, capture);
    }

    /**
     * Only a trusted host that knows the original cause and the actual function
     * may supply a recovery path. Ordinary calls remain general health evidence.
     */
    public boolean capture(AuditRecoveryPath path, BooleanSupplier capture) {
        return observe(Objects.requireNonNull(path).path(), capture);
    }

    private boolean observe(String path, BooleanSupplier capture) {
        Objects.requireNonNull(capture, "capture");
        long start = System.nanoTime();
        Instant startedAt;
        try {
            startedAt = clock.instant();
        } catch (RuntimeException unavailable) {
            lastObservationAccepted.set(false);
            return capture.getAsBoolean();
        }
        long startingDecisionEpoch = currentDecisionEpoch();
        boolean functional = false;
        try {
            functional = capture.getAsBoolean();
            return functional;
        } finally {
            if (Duration.ofNanos(System.nanoTime() - start).compareTo(evidenceLifetime) < 0) {
                reportOutcome(path, functional, startingDecisionEpoch, startedAt);
            } else {
                lastObservationAccepted.set(false);
            }
        }
    }

    /** Reports whether the most recent service-outcome submission was accepted by Kybernetes. */
    public boolean lastObservationAccepted() {
        return lastObservationAccepted.get();
    }

    private void reportOutcome(String path, boolean functional, long startingDecisionEpoch, Instant startedAt) {
        try {
            long completedDecisionEpoch = currentDecisionEpoch();
            if (startingDecisionEpoch < 1 || completedDecisionEpoch != startingDecisionEpoch) {
                lastObservationAccepted.set(false);
                return;
            }
            Instant observedAt = clock.instant();
            if (observedAt.isBefore(startedAt) || !observedAt.isBefore(startedAt.plus(evidenceLifetime))) {
                lastObservationAccepted.set(false);
                return;
            }
            ServiceMemberObservation observation = new ServiceMemberObservation(
                    "audit-capture", deploymentScope, memberId, ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME,
                    // A long-running call begun before the cause cannot appear to prove recovery.
                    functional, startedAt, startedAt.plus(evidenceLifetime),
                    path, startingDecisionEpoch);
            lastObservationAccepted.set(reporter.report(identity, componentId, observation));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            lastObservationAccepted.set(false);
        } catch (IOException | RuntimeException unavailable) {
            lastObservationAccepted.set(false);
        } catch (Exception unavailable) {
            lastObservationAccepted.set(false);
        }
    }

    /** Reads one safe positive control epoch; failures suppress outcome evidence rather than inventing a label. */
    private long currentDecisionEpoch() {
        try {
            long decisionEpoch = decisionEpochSupplier.getAsLong();
            return decisionEpoch > 0 ? decisionEpoch : -1;
        } catch (RuntimeException unavailable) {
            return -1;
        }
    }

    private static String requireIdentifier(String value, String name) {
        Objects.requireNonNull(value, name);
        if (!value.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) {
            throw new IllegalArgumentException(name + " is invalid");
        }
        return value;
    }
}