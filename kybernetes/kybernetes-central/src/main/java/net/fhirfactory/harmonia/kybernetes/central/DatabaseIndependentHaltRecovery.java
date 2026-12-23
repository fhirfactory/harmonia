/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseIndependentHaltCoordinator;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.halt.HaltPropagationState;
import net.fhirfactory.harmonia.kybernetes.central.halt.PairLossAssessment;
import net.fhirfactory.harmonia.kybernetes.central.halt.PairLossCondition;
import net.fhirfactory.harmonia.kybernetes.central.halt.PairLossQualifier;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresProbeEvidenceRegistry;
import net.fhirfactory.harmonia.kybernetes.central.halt.RecoveryEvidence;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlStateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;

/**
 * Coordinates the existing Kybernetes independent-halt recovery contract within one CentralEngine process.
 * PostgreSQL remains the durable control authority; this class advances its epoch without clearing durable
 * restrictions, then asks the existing halt coordinator to publish only evidence-qualified clearance.
 *
 * <p>Every attempt requires a current writable PostgreSQL snapshot, a non-confirmed pair-loss assessment, the existing
 * Themis/service recovery verifier, and fresh probe evidence from two CentralEngine observers. An unavailable or
 * contradictory input leaves the process-local halt in force. The halt itself is not reconstructed across restart.</p>
 */
final class DatabaseIndependentHaltRecovery {
    interface ControlStateOperations {
        /** Reads the current durable control state. */
        JdbcControlStateStore.ControlStateValue current() throws Exception;

        /** Reads unresolved durable causes. */
        List<ControlCause> activeCauses() throws Exception;

        /** Performs the existing idempotent independent-halt epoch compare-and-set. */
        ControlStateResult advance(UUID operationId, long expectedEpoch, String actorId, boolean verified);
    }

    @FunctionalInterface
    interface AuthoritativeSnapshotSource {
        /** Reads one coherent current authoritative snapshot. */
        ControlPlaneStateSnapshot read() throws Exception;
    }

    @FunctionalInterface
    interface ProbeEvidenceSource {
        /** Returns the current direct and authenticated peer probe evidence. */
        List<DatabaseMemberEvidence> currentEvidence();
    }

    @FunctionalInterface
    interface ProjectionUpdater {
        /** Updates local disposable projections from the supplied authoritative snapshot. */
        StateCacheSnapshot update(ControlPlaneStateSnapshot source) throws Exception;
    }

    private final CentralEngineSettings settings;
    private final ControlStateOperations controlStates;
    private final AuthoritativeSnapshotSource snapshotReader;
    private final DatabaseIndependentHaltCoordinator haltCoordinator;
    private final ProbeEvidenceSource postgresProbeEvidence;
    private final EssentialServiceEvidenceSource serviceEvidenceSource;
    private final ControlRecoveryVerifier recoveryVerifier;
    private final Clock clock;
    private final ProjectionUpdater projectionUpdater;
    private final PairLossQualifier pairLossQualifier = new PairLossQualifier();

    /** Binds the existing Central-owned stores, evidence and verifier used by the recovery sequence. */
    DatabaseIndependentHaltRecovery(CentralEngineSettings settings, JdbcControlStateStore controlStates,
                                    ControlPlaneSnapshotReader snapshotReader,
                                    DatabaseIndependentHaltCoordinator haltCoordinator,
                                    PostgresProbeEvidenceRegistry postgresProbeEvidence,
                                    EssentialServiceEvidenceSource serviceEvidenceSource,
                                    ControlRecoveryVerifier recoveryVerifier, Clock clock,
                                    ProjectionUpdater projectionUpdater) {
        this(settings, productionControlOperations(controlStates), snapshotReader::read, haltCoordinator,
                postgresProbeEvidence::currentEvidence, serviceEvidenceSource, recoveryVerifier, clock,
                projectionUpdater);
    }

    /** Binds narrow collaborators so the orchestration can be verified without replacing production authority. */
    DatabaseIndependentHaltRecovery(CentralEngineSettings settings, ControlStateOperations controlStates,
                                    AuthoritativeSnapshotSource snapshotReader,
                                    DatabaseIndependentHaltCoordinator haltCoordinator,
                                    ProbeEvidenceSource postgresProbeEvidence,
                                    EssentialServiceEvidenceSource serviceEvidenceSource,
                                    ControlRecoveryVerifier recoveryVerifier, Clock clock,
                                    ProjectionUpdater projectionUpdater) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.controlStates = Objects.requireNonNull(controlStates, "controlStates");
        this.snapshotReader = Objects.requireNonNull(snapshotReader, "snapshotReader");
        this.haltCoordinator = Objects.requireNonNull(haltCoordinator, "haltCoordinator");
        this.postgresProbeEvidence = Objects.requireNonNull(postgresProbeEvidence, "postgresProbeEvidence");
        this.serviceEvidenceSource = Objects.requireNonNull(serviceEvidenceSource, "serviceEvidenceSource");
        this.recoveryVerifier = Objects.requireNonNull(recoveryVerifier, "recoveryVerifier");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.projectionUpdater = Objects.requireNonNull(projectionUpdater, "projectionUpdater");
    }

    private static ControlStateOperations productionControlOperations(JdbcControlStateStore controlStates) {
        Objects.requireNonNull(controlStates, "controlStates");
        return new ControlStateOperations() {
            @Override
            public JdbcControlStateStore.ControlStateValue current() throws Exception {
                return controlStates.current();
            }

            @Override
            public List<ControlCause> activeCauses() throws Exception {
                return controlStates.activeCauses();
            }

            @Override
            public ControlStateResult advance(UUID operationId, long expectedEpoch, String actorId,
                                              boolean verified) {
                return controlStates.recordIndependentHaltRecovery(operationId, expectedEpoch, actorId, verified);
            }
        };
    }

    /**
     * Attempts one verify → epoch advance/reuse → authoritative refresh → evidence → clear cycle.
     *
     * @return the coordinator's current halt/clear propagation status; unsuccessful verification remains halted
     */
    HaltPropagationState attempt() {
        if (!haltCoordinator.isHalted()) {
            return haltCoordinator.currentState();
        }
        try {
            Instant now = clock.instant();
            List<DatabaseMemberEvidence> probes = postgresProbeEvidence.currentEvidence();
            PairLossAssessment pair = pairLossQualifier.qualify(settings.postgresMemberIds(), settings.solutionName(),
                    probes, now, settings.postgresProbeLifetime());
            if (!qualifiedSurvivor(pair)) {
                return haltCoordinator.currentState();
            }

            ControlPlaneStateSnapshot source = snapshotReader.read();
            JdbcControlStateStore.ControlStateValue durable = controlStates.current();
            long haltControlEpoch = haltCoordinator.haltControlEpoch();
            if (!eligibleSource(source, durable, haltControlEpoch)) {
                return haltCoordinator.currentState();
            }

            if (durable.controlEpoch() == haltControlEpoch) {
                String key = "independent-halt:" + settings.nodeId() + ":"
                        + haltCoordinator.currentState().haltEpoch() + ":" + durable.controlEpoch();
                UUID operationId = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
                ControlStateResult advance = controlStates.advance(operationId, durable.controlEpoch(),
                        settings.nodeId(), true);
                if (advance.status() == ControlStateResult.Status.REJECTED
                        && !advance.reasonCode().equals("STALE_CONTROL_EPOCH")) {
                    return haltCoordinator.currentState();
                }
            }

            durable = controlStates.current();
            if (durable.state() != ControlState.NONE || durable.controlEpoch() <= haltControlEpoch) {
                return haltCoordinator.currentState();
            }
            source = snapshotReader.read();
            if (!eligibleSource(source, durable, haltControlEpoch)) {
                return haltCoordinator.currentState();
            }
            StateCacheSnapshot projection = projectionUpdater.update(source);
            RecoveryEvidence recovery = recoveryEvidence(projection);
            return haltCoordinator.clearAfterVerifiedRecovery(recovery);
        } catch (Exception unavailable) {
            return haltCoordinator.currentState();
        }
    }

    /** A pair with a positively functioning authoritative survivor and two current observers can enter recovery. */
    private static boolean qualifiedSurvivor(PairLossAssessment pair) {
        return pair.condition() == PairLossCondition.SURVIVOR_DEGRADED && pair.observerIds().size() >= 2;
    }

    /** Keeps transient halt recovery from changing or discharging any durable restriction or active cause. */
    private boolean eligibleSource(ControlPlaneStateSnapshot source, JdbcControlStateStore.ControlStateValue durable,
                                   long haltControlEpoch) throws Exception {
        return durable.state() == ControlState.NONE && durable.controlEpoch() >= haltControlEpoch
                && source.authority().controlState() == ControlState.NONE
                && source.authority().controlEpoch() == durable.controlEpoch()
                && controlStates.activeCauses().isEmpty() && recoveryVerifier.isVerified(source);
    }

    /** Builds expiring clearance evidence from fresh primary, observer, service, authority and Themis evidence. */
    private RecoveryEvidence recoveryEvidence(StateCacheSnapshot projection) throws Exception {
        Instant verifiedAt = clock.instant();
        List<DatabaseMemberEvidence> probes = postgresProbeEvidence.currentEvidence();
        PairLossAssessment pair = pairLossQualifier.qualify(settings.postgresMemberIds(), settings.solutionName(),
                probes, verifiedAt, settings.postgresProbeLifetime());
        if (!qualifiedSurvivor(pair)) {
            throw new IllegalStateException("POSTGRES_RECOVERY_EVIDENCE_INSUFFICIENT");
        }
        DatabaseMemberEvidence writer = probes.stream()
                .filter(DatabaseMemberEvidence::authoritativeWriter)
                .filter(evidence -> evidence.isCurrentAt(verifiedAt))
                .max(Comparator.comparing(DatabaseMemberEvidence::observedAt)).orElseThrow(
                        () -> new IllegalStateException("POSTGRES_AUTHORITATIVE_WRITER_UNVERIFIED"));
        Instant serviceExpiry = requiredServiceExpiry(serviceEvidenceSource.currentAssessments(verifiedAt), verifiedAt);
        ControlPlaneStateSnapshot source = projection.source();
        if (serviceExpiry == null || !source.authority().validUntil().isAfter(verifiedAt)
                || !source.currentState().isCurrentAt(verifiedAt)) {
            throw new IllegalStateException("RECOVERY_EVIDENCE_NOT_CURRENT");
        }
        Instant probeExpiry = probes.stream().filter(evidence -> evidence.isCurrentAt(verifiedAt))
                .map(DatabaseMemberEvidence::validUntil).min(Instant::compareTo).orElseThrow();
        Instant validUntil = minimum(writer.validUntil(), probeExpiry, source.authority().validUntil(),
                source.currentState().validUntil(), serviceExpiry);
        return new RecoveryEvidence(writer, true, true, true, ControlState.NONE,
                source.authority().controlEpoch(), source.currentState().stateEpoch(), verifiedAt, validUntil,
                pair.observerIds());
    }

    /** Returns the earliest expiry across fresh, functioning assessments for every required service. */
    private static Instant requiredServiceExpiry(List<ServiceAssessment> assessments, Instant now) {
        if (assessments == null) {
            return null;
        }
        Map<String, ServiceAssessment> required = new HashMap<>();
        for (ServiceAssessment assessment : assessments) {
            if (assessment == null) {
                return null;
            }
            if (EssentialServiceAssessor.REQUIRED_SERVICE_IDS.contains(assessment.serviceId())
                    && required.putIfAbsent(assessment.serviceId(), assessment) != null) {
                return null;
            }
        }
        if (!required.keySet().containsAll(EssentialServiceAssessor.REQUIRED_SERVICE_IDS)
                || required.values().stream().anyMatch(assessment -> !assessment.isCurrentAt(now)
                        || assessment.condition() != ServiceCondition.AVAILABLE
                        && assessment.condition() != ServiceCondition.DEGRADED)) {
            return null;
        }
        return required.values().stream().map(ServiceAssessment::validUntil).min(Instant::compareTo).orElse(null);
    }

    /** Clamps recovery evidence to its earliest constituent evidence expiry. */
    private static Instant minimum(Instant... instants) {
        Instant earliest = instants[0];
        for (int index = 1; index < instants.length; index++) {
            if (instants[index].isBefore(earliest)) {
                earliest = instants[index];
            }
        }
        return earliest;
    }
}