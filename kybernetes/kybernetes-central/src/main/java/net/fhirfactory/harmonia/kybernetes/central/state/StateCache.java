/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.state;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;

/**
 * Per-Central, disposable state projection. Cache state is never authority: only
 * a fresh current-writer read can refresh it or support an operational result.
 */
public final class StateCache {
    private final SynkrisisReconciler reconciler;
    private final EssentialServiceAssessor serviceAssessor = new EssentialServiceAssessor();
    private final EssentialServiceEvidenceSource serviceEvidenceSource;
    private final Clock clock;
    private final AtomicReference<StateCacheSnapshot> current = new AtomicReference<>();

    /**
     * Binds the pure reconciler and trusted local clock. This compatibility constructor has no essential-service
     * evidence source, so overall service status remains fail-closed when that evidence is required.
     *
     * @param reconciler target/current-state reconciliation logic
     * @param clock trusted evaluation clock
     * @throws NullPointerException if either argument is null
     */
    public StateCache(SynkrisisReconciler reconciler, Clock clock) {
        this(reconciler, clock, now -> List.of());
    }

    /**
     * Binds qualified essential-service observations without promoting missing evidence to health.
     *
     * @param reconciler target/current-state reconciliation logic
     * @param clock trusted evaluation clock
     * @param serviceEvidenceSource current transient essential-service evidence source
     * @throws NullPointerException if a dependency is null
     */
    public StateCache(SynkrisisReconciler reconciler, Clock clock,
                      EssentialServiceEvidenceSource serviceEvidenceSource) {
        this.reconciler = Objects.requireNonNull(reconciler, "reconciler");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.serviceEvidenceSource = Objects.requireNonNull(serviceEvidenceSource, "serviceEvidenceSource");
    }

    /**
     * Reconciles and publishes one fresh PostgreSQL snapshot; older epochs never replace newer cached state.
     *
     * @param source coherent current-writer target and registry read
     * @param startup whether Central is in its governed startup phase
     * @return true only if the projection was accepted and published
     * @throws NullPointerException if {@code source} is null
     * @throws RuntimeException if the service evidence source cannot provide a sample
     */
    public synchronized boolean refresh(ControlPlaneStateSnapshot source, boolean startup) {
        return refresh(source, startup, serviceEvidenceSource.currentAssessments(clock.instant()));
    }

    /**
     * Reconciles target and essential service evidence as one disposable operational projection. Source leases are
     * rechecked before publication; an older target/control/state epoch cannot replace a newer cache entry.
     *
     * @param source coherent committed PostgreSQL snapshot
     * @param startup whether startup grace is still active
     * @param serviceAssessments current service evidence evaluated with the target result
     * @return true if the projection became current; false if source authority is expired or older than cache state
     * @throws NullPointerException if any required argument or service item is null
     */
    public synchronized boolean refresh(ControlPlaneStateSnapshot source, boolean startup,
                                        List<ServiceAssessment> serviceAssessments) {
        Objects.requireNonNull(source, "source");
        List<ServiceAssessment> services = List.copyOf(
                Objects.requireNonNull(serviceAssessments, "serviceAssessments"));
        var now = clock.instant();
        if (!source.currentState().isCurrentAt(now) || !source.authority().validUntil().isAfter(now)) {
            return false;
        }
        var authority = source.authority();
        var assessment = reconciler.reconcile(authority.targetRevision(), authority.target(),
                source.currentState(), authority.controlState(), startup, now);
        OperationalStatus operationalStatus = serviceAssessor.overallStatus(assessment, services, now);
        StateCacheSnapshot next = new StateCacheSnapshot(source, assessment, now, startup, services,
                operationalStatus);
        StateCacheSnapshot previous = current.get();
        if (previous != null && isOlder(next, previous)) {
            return false;
        }
        current.set(next);
        return true;
    }

    /**
     * Returns the current projection only while its authoritative source lease remains valid. The method recomputes
     * reconciliation/status at read time rather than returning an expired cached answer.
     *
     * @return fresh disposable projection, or empty for missing/expired/invalidated source
     */
    public Optional<StateCacheSnapshot> current() {
        StateCacheSnapshot snapshot = current.get();
        if (snapshot == null) {
            return Optional.empty();
        }
        var now = clock.instant();
        if (!snapshot.source().currentState().isCurrentAt(now)
                || !snapshot.source().authority().validUntil().isAfter(now)) {
            return Optional.empty();
        }
        var authority = snapshot.source().authority();
        var assessment = reconciler.reconcile(authority.targetRevision(), authority.target(),
                snapshot.source().currentState(), authority.controlState(), snapshot.startup(), now);
        OperationalStatus operationalStatus = serviceAssessor.overallStatus(assessment,
                snapshot.serviceAssessments(), now);
        return Optional.of(new StateCacheSnapshot(snapshot.source(), assessment, now, snapshot.startup(),
                snapshot.serviceAssessments(), operationalStatus));
    }

    /** Discards local cache material; it cannot be used to reconstruct authority. */
    public void invalidate() {
        current.set(null);
    }

    /** Compares each monotonic authority dimension independently before replacing the local projection. */
    private static boolean isOlder(StateCacheSnapshot candidate, StateCacheSnapshot previous) {
        var newAuthority = candidate.source().authority();
        var oldAuthority = previous.source().authority();
        long newRevision = newAuthority.targetRevision() == null ? 0 : newAuthority.targetRevision();
        long oldRevision = oldAuthority.targetRevision() == null ? 0 : oldAuthority.targetRevision();
        return newRevision < oldRevision || newAuthority.controlEpoch() < oldAuthority.controlEpoch()
                || candidate.source().currentState().stateEpoch() < previous.source().currentState().stateEpoch();
    }
}