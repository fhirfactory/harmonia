/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;

/**
 * Production {@link ControlRecoveryVerifier}: decides from current, qualified evidence whether the accepted
 * Kybernetes recovery contract is satisfied for one authoritative snapshot.
 *
 * <p><b>Conditions, all of which must hold.</b></p>
 * <ol>
 *   <li><b>Fresh authority.</b> The snapshot was read from the current PostgreSQL writer, its registry state is still
 *       current and its authority lease has not expired. A stale or reconstructed snapshot proves nothing.</li>
 *   <li><b>No database-independent halt.</b> The in-memory PostgreSQL pair-loss halt coordinator reports no active
 *       halt. A SYSTEM_HALT caused by pair loss is cleared only through its own qualified recovery evidence.</li>
 *   <li><b>Essential services functioning.</b> Every required essential service (Echo synchronous, asynchronous and
 *       persistence paths, and Kybernetes) has a current assessment of AVAILABLE or DEGRADED. DEGRADED means
 *       "functioning with a failed member" and is sufficient for restoration; UNAVAILABLE, INDETERMINATE, stale or
 *       missing evidence is not. The Echo viewer is advisory and never blocks.</li>
 *   <li><b>Cause-specific resolution (DR-8.3).</b> For a restrictive state, every active, attributed
 *       {@link ControlCause} must have current evidence that its own condition has resolved, as decided by
 *       {@link ThemisCauseResolutionVerifier}. A fresh Themis heartbeat is required but is never sufficient on its
 *       own. A HOLD_GLOBAL with no attributed cause is never cleared automatically. A SYSTEM_HALT with no attributed
 *       cause (the PostgreSQL pair-loss path) needs the fresh-heartbeat evidence in addition to conditions 1-3. For an
 *       unrestricted state (used by the Agent rejoin check) the host-local Satellite must simply be OPERATIONAL now.</li>
 * </ol>
 *
 * <p><b>What this class does not do.</b> It never clears state itself; the caller ({@link ControlStateRecoveryMonitor})
 * clears only at the exact epoch of the verified snapshot. It does not consider target satisfaction: restoring the
 * control state to NONE is distinct from Harmonia being OPERATIONAL, which the permission authority still derives
 * from Synkrisis and service evidence before any NORMAL grant is issued.</p>
 *
 * <p><b>Failure behaviour.</b> Any supplier that throws, returns {@code null} or returns malformed evidence yields
 * {@code false}. The method is thread-safe; the Themis evidence it consults is internally synchronised.</p>
 */
public final class CompositeRecoveryVerifier implements ControlRecoveryVerifier {
    private final EssentialServiceEvidenceSource serviceEvidence;
    private final BooleanSupplier databaseIndependentHaltActive;
    private final ThemisIntegrityRestorationEvidence themisRestoration;
    private final Supplier<AuthorityState> themisSatelliteState;
    private final ActiveCauses activeCauses;
    private final ThemisCauseResolutionVerifier causeResolution;
    private final Clock clock;

    /**
     * Binds the independent, cause-specific evidence sources used for one recovery decision.
     *
     * @param serviceEvidence current essential-service assessments
     * @param databaseIndependentHaltActive whether a PostgreSQL pair-loss halt is currently active
     * @param themisRestoration epoch-bound Themis integrity-restoration evidence
     * @param themisSatelliteState current host-local Satellite state for unrestricted checks
     * @param activeCauses reader of the active attributed causes on the current writer
     * @param causeResolution cause-specific resolution evidence
     * @param clock trusted host clock
     * @throws NullPointerException if a dependency is null
     */
    public CompositeRecoveryVerifier(EssentialServiceEvidenceSource serviceEvidence,
                                     BooleanSupplier databaseIndependentHaltActive,
                                     ThemisIntegrityRestorationEvidence themisRestoration,
                                     Supplier<AuthorityState> themisSatelliteState, ActiveCauses activeCauses,
                                     ThemisCauseResolutionVerifier causeResolution, Clock clock) {
        this.serviceEvidence = Objects.requireNonNull(serviceEvidence, "serviceEvidence");
        this.databaseIndependentHaltActive = Objects.requireNonNull(databaseIndependentHaltActive,
                "databaseIndependentHaltActive");
        this.themisRestoration = Objects.requireNonNull(themisRestoration, "themisRestoration");
        this.themisSatelliteState = Objects.requireNonNull(themisSatelliteState, "themisSatelliteState");
        this.activeCauses = Objects.requireNonNull(activeCauses, "activeCauses");
        this.causeResolution = Objects.requireNonNull(causeResolution, "causeResolution");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Applies the production recovery decision as a boolean for store/monitor integration.
     *
     * @param snapshot coherent candidate authority snapshot
     * @return true only when {@link #assess(ControlPlaneStateSnapshot)} verifies the complete contract
     */
    @Override
    public boolean isVerified(ControlPlaneStateSnapshot snapshot) {
        return assess(snapshot).verified();
    }

    /**
     * Evaluates every condition and reports the first unmet one, for diagnostics, metrics and operator feedback.
     *
     * @param snapshot coherent current-writer snapshot
     * @return verification outcome with a non-sensitive reason code
     * Evidence-source exceptions are represented as an unmet outcome rather than propagated.
     */
    public Outcome assess(ControlPlaneStateSnapshot snapshot) {
        if (snapshot == null) {
            return Outcome.unmet("SNAPSHOT_ABSENT");
        }
        try {
            Instant now = clock.instant();
            if (!snapshot.currentState().isCurrentAt(now) || !snapshot.authority().validUntil().isAfter(now)) {
                return Outcome.unmet("AUTHORITY_NOT_CURRENT");
            }
            if (databaseIndependentHaltActive.getAsBoolean()) {
                return Outcome.unmet("POSTGRESQL_PAIR_LOSS_HALT_ACTIVE");
            }
            String services = essentialServicesUnmet(serviceEvidence.currentAssessments(now), now);
            if (services != null) {
                return Outcome.unmet(services);
            }
            ControlState state = snapshot.authority().controlState();
            long epoch = snapshot.authority().controlEpoch();
            if (state == ControlState.NONE) {
                return themisSatelliteState.get() == AuthorityState.OPERATIONAL
                        ? Outcome.met() : Outcome.unmet("THEMIS_INTEGRITY_NOT_EVIDENCED");
            }
            List<ControlCause> causes = activeCauses.read();
            if (causes == null) {
                return Outcome.unmet("CONTROL_CAUSE_EVIDENCE_UNAVAILABLE");
            }
            if (causes.isEmpty() && state == ControlState.SYSTEM_HALT) {
                return themisRestoration.restoredSince(epoch)
                        ? Outcome.met() : Outcome.unmet("THEMIS_INTEGRITY_NOT_EVIDENCED");
            }
            return causeResolution.assess(causes, epoch);
        } catch (Exception unavailable) {
            return Outcome.unmet("RECOVERY_EVIDENCE_UNAVAILABLE");
        }
    }

    /** Reads active attributed causes from the current PostgreSQL writer, for example {@code store::activeCauses}. */
    @FunctionalInterface
    public interface ActiveCauses {
        /**
         * Reads all active restriction causes from the durable current-writer store.
         *
         * @return every active cause; an exception means the causes are unknown and recovery is not verified
         * @throws Exception when the writer cannot be read
         */
        List<ControlCause> read() throws Exception;
    }

    /**
     * Requires every mandatory service assessment to be current and functioning; advisory Echo viewing is excluded.
     *
     * @param assessments current source-qualified service evidence
     * @param now trusted evaluation time
     * @return {@code null} if all required paths are current and functioning, otherwise a safe unmet reason code
     */
    private static String essentialServicesUnmet(List<ServiceAssessment> assessments, Instant now) {
        if (assessments == null) {
            return "ESSENTIAL_SERVICE_EVIDENCE_ABSENT";
        }
        Map<String, ServiceAssessment> byId = new HashMap<>();
        for (ServiceAssessment assessment : assessments) {
            if (assessment == null || byId.putIfAbsent(assessment.serviceId(), assessment) != null) {
                return "ESSENTIAL_SERVICE_EVIDENCE_CONFLICTING";
            }
        }
        for (String required : EssentialServiceAssessor.REQUIRED_SERVICE_IDS.stream().sorted().toList()) {
            ServiceAssessment assessment = byId.get(required);
            if (assessment == null || !assessment.isCurrentAt(now)) {
                return "ESSENTIAL_SERVICE_EVIDENCE_NOT_CURRENT";
            }
            if (assessment.condition() != ServiceCondition.AVAILABLE
                    && assessment.condition() != ServiceCondition.DEGRADED) {
                return "ESSENTIAL_SERVICE_NOT_FUNCTIONING";
            }
        }
        return null;
    }

    /**
     * Verification outcome.
     *
     * @param verified whether every recovery condition is met
     * @param reasonCode {@code VERIFIED} or the first unmet condition
     */
    public record Outcome(boolean verified, String reasonCode) {
        static Outcome met() {
            return new Outcome(true, "VERIFIED");
        }

        static Outcome unmet(String reason) {
            return new Outcome(false, reason);
        }
    }
}
