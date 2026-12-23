/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.operation.datatypes.CentralStatusReport;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralServiceStatus;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;

/**
 * Central-local readiness gate bound to verified repository lifecycle and separately owned processing permission.
 * A reported OPERATIONAL state is local and never asserts that Kybernetes has cleared a system-wide hold.
 */
public final class CentralOperationalGate {
    private final BootstrapAuthority bootstrapAuthority;
    private final ProcessingPermissionSource processingPermission;
    private final boolean mandatoryAuditCaptureAvailable;
    private final Supplier<CentralRepositoryHealth> repositoryHealth;
    private final ControlSignalSink controlSignals;
    private final AtomicReference<CentralServiceStatus> status =
            new AtomicReference<>(CentralServiceStatus.STARTING);
    private final AtomicBoolean requestingHold = new AtomicBoolean();
    private final AtomicReference<java.util.UUID> pendingHold = new AtomicReference<>();
    private volatile boolean holdDelivered;
    private final AtomicBoolean repositoryHaltRequested = new AtomicBoolean();

    /**
     * Composes lifecycle authority with the external permission source; unavailable permission fails closed.
     *
     * @param bootstrapAuthority verified repository lifecycle owner
     * @param processingPermission separately governed permission source
     * @throws NullPointerException if either dependency is {@code null}
     */
    public CentralOperationalGate(BootstrapAuthority bootstrapAuthority,
                                  ProcessingPermissionSource processingPermission) {
        this(bootstrapAuthority, processingPermission, false);
    }

    /**
     * Composes lifecycle authority with external permission and confirmed audit-boundary installation.
     *
     * @param bootstrapAuthority verified repository lifecycle owner
     * @param processingPermission separately governed permission source
     * @param mandatoryAuditCaptureAvailable whether exactly one mandatory audit provider is installed
     * @throws NullPointerException if a required dependency is {@code null}
     */
    public CentralOperationalGate(BootstrapAuthority bootstrapAuthority,
                                  ProcessingPermissionSource processingPermission,
                                  boolean mandatoryAuditCaptureAvailable) {
        this(bootstrapAuthority, processingPermission, mandatoryAuditCaptureAvailable,
                () -> bootstrapAuthority.state() == BootstrapState.OPERATIONAL
                        ? CentralRepositoryHealth.AVAILABLE : CentralRepositoryHealth.UNAVAILABLE,
                (signal, reason) -> { });
    }

    /**
     * Adds a live bounded repository-availability observation so cached lifecycle state cannot mask database loss.
     *
     * @param bootstrapAuthority verified repository lifecycle owner
     * @param processingPermission separately governed permission source
     * @param mandatoryAuditCaptureAvailable whether the mandatory audit port is installed
     * @param authoritativeRepositoryAvailable non-blocking/timeout-bounded authoritative store health probe
     * @throws NullPointerException if a required dependency is {@code null}
     */
    public CentralOperationalGate(BootstrapAuthority bootstrapAuthority,
                                  ProcessingPermissionSource processingPermission,
                                  boolean mandatoryAuditCaptureAvailable,
                                  BooleanSupplier authoritativeRepositoryAvailable) {
        this(bootstrapAuthority, processingPermission, mandatoryAuditCaptureAvailable,
                () -> safeHealth(authoritativeRepositoryAvailable), (signal, reason) -> { });
    }

    /**
     * Adds the existing global-hold request port for confirmed authoritative repository integrity failure.
     *
     * @param bootstrapAuthority repository lifecycle state owner
     * @param processingPermission separately governed normal-operation permission
     * @param mandatoryAuditCaptureAvailable whether the mandatory audit port is installed
     * @param authoritativeRepositoryAvailable validated current repository health probe
     * @param controlSignals downstream control request boundary; delivery is not inferred
     */
    public CentralOperationalGate(BootstrapAuthority bootstrapAuthority,
                                  ProcessingPermissionSource processingPermission,
                                  boolean mandatoryAuditCaptureAvailable,
                                  BooleanSupplier authoritativeRepositoryAvailable,
                                  ControlSignalSink controlSignals) {
        this(bootstrapAuthority, processingPermission, mandatoryAuditCaptureAvailable,
                () -> safeHealth(authoritativeRepositoryAvailable), controlSignals);
    }

    /**
     * Configures differentiated source-loss and integrity-failure control handoffs.
     *
     * @param bootstrapAuthority repository lifecycle state owner
     * @param processingPermission separately governed normal-operation permission
     * @param mandatoryAuditCaptureAvailable whether the mandatory audit port is installed
     * @param repositoryHealth verified head/read health classification
     * @param controlSignals downstream control request boundary; delivery is not inferred
     */
    public CentralOperationalGate(BootstrapAuthority bootstrapAuthority,
                                  ProcessingPermissionSource processingPermission,
                                  boolean mandatoryAuditCaptureAvailable,
                                  Supplier<CentralRepositoryHealth> repositoryHealth,
                                  ControlSignalSink controlSignals) {
        this.bootstrapAuthority = Objects.requireNonNull(bootstrapAuthority, "bootstrapAuthority");
        this.processingPermission = Objects.requireNonNull(processingPermission, "processingPermission");
        this.mandatoryAuditCaptureAvailable = mandatoryAuditCaptureAvailable;
        this.repositoryHealth = Objects.requireNonNull(repositoryHealth, "repositoryHealth");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        controlSignals.pendingIntegrityProbe().ifPresent(pendingHold::set);
    }

    /**
     * Completes startup only when Bootstrap confirms the current authoritative repository and essential permission is
     * true. Normal management operations remain separately gated by {@link #permitsNormalOperation()}.
     *
     * @return true only when this Central may enter its locally operational state
     */
    public boolean completeStartup() {
        if (bootstrapAuthority.state() != BootstrapState.OPERATIONAL || !repositoryAvailable()
                || !essentialPermissionGranted()
                || !mandatoryAuditCaptureAvailable) {
            status.set(bootstrapAuthority.state() == BootstrapState.WITHHELD
                    ? CentralServiceStatus.FAILED : CentralServiceStatus.INDETERMINATE);
            return false;
        }
        status.set(CentralServiceStatus.OPERATIONAL);
        return true;
    }

    /**
     * Rechecks all local authority gates before an operation or signed currency publication.
     *
     * @return true only while repository lifecycle and external permission remain operational
     */
    public boolean permitsNormalOperation() {
        return status.get() == CentralServiceStatus.OPERATIONAL
                && bootstrapAuthority.state() == BootstrapState.OPERATIONAL && repositoryAvailable()
                && permissionGranted()
                && mandatoryAuditCaptureAvailable;
    }

    /**
     * Reports essential lifecycle availability only. Actual operations must also pass their scoped check. This never grants
     * ordinary processing, bypasses repository health, or removes the mandatory audit-capture boundary.
     *
     * @return true only while the local lifecycle and essential permission are current
     */
    public boolean permitsEssentialOperation() {
        return status.get() == CentralServiceStatus.OPERATIONAL
                && bootstrapAuthority.state() == BootstrapState.OPERATIONAL && repositoryAvailable()
                && essentialPermissionGranted() && mandatoryAuditCaptureAvailable;
    }

    /**
     * Check the actual operation after lifecycle and repository probes. A host
     * decision failure withholds the effect, even when service readiness is green.
     */
    public boolean permitsEssentialOperation(ProcessingPermissionSource.EssentialOperation operation) {
        try {
            return operation != null && permitsEssentialOperation() && processingPermission.permits(operation)
                    && status.get() == CentralServiceStatus.OPERATIONAL;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    /** Marks this process as stopping so it can no longer publish authority. */
    public void stop() {
        status.set(CentralServiceStatus.STOPPING);
    }

    /** Marks a startup/runtime integrity failure without exposing provider or secret details. */
    public void fail() {
        status.set(CentralServiceStatus.FAILED);
    }

    /**
     * Returns a fresh local readiness observation with no exception text or caller-controlled data.
     *
     * @return immutable local service status and prerequisite facts
     */
    public CentralStatusReport statusReport() {
        CentralRepositoryHealth repositoryState = repositoryHealth();
        boolean repositoryReady = bootstrapAuthority.state() == BootstrapState.OPERATIONAL
                && repositoryState == CentralRepositoryHealth.AVAILABLE;
        boolean permissionReady = permissionGranted();
        boolean auditReady = mandatoryAuditCaptureAvailable;
        CentralServiceStatus current = status.get();
        if (current == CentralServiceStatus.OPERATIONAL && (!repositoryReady || !permissionReady || !auditReady)) {
            current = CentralServiceStatus.INDETERMINATE;
        }
        return new CentralStatusReport(current, current != CentralServiceStatus.OPERATIONAL,
                Map.of("authoritativeRepositoryAvailable", repositoryReady,
                        "repositoryIntegrityVerified", repositoryState == CentralRepositoryHealth.AVAILABLE,
                        "revisionEligibilityVerified", repositoryState == CentralRepositoryHealth.AVAILABLE,
                        "haPairLossEstablished", repositoryState == CentralRepositoryHealth.HA_PAIR_LOST,
                        "processingPermissionConfirmed", permissionReady,
                        "mandatoryAuditCaptureAvailable", auditReady));
    }

    private boolean permissionGranted() {
        try {
            return processingPermission.mayProcess();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private boolean essentialPermissionGranted() {
        try {
            return processingPermission.mayProcessEssential();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private boolean repositoryAvailable() {
        return repositoryHealth() == CentralRepositoryHealth.AVAILABLE;
    }

    /** Rechecks durable eligible authority and requests global action only for confirmed corruption or pair loss. */
    private CentralRepositoryHealth repositoryHealth() {
        CentralRepositoryHealth health;
        try {
            health = repositoryHealth.get();
        } catch (RuntimeException unavailable) {
            health = CentralRepositoryHealth.UNAVAILABLE;
        }
        if (health == null) {
            health = CentralRepositoryHealth.UNAVAILABLE;
        }
        if (health == CentralRepositoryHealth.INTEGRITY_FAILURE && !holdDelivered) {
            pendingHold.compareAndSet(null, java.util.UUID.randomUUID());
        }
        // A healthy observation cannot erase an uncertain integrity handoff. Coalesce
        // concurrent probes and let the next bounded health observation retry it.
        if (pendingHold.get() != null && requestingHold.compareAndSet(false, true)) {
            try {
                var id = pendingHold.get();
                if (id != null) {
                    controlSignals.request(id, ControlSignal.HOLD_GLOBAL, "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE");
                    holdDelivered = true;
                    pendingHold.compareAndSet(id, null);
                }
            } catch (RuntimeException unavailable) {
                // No acknowledgement. Retain identity even if PostgreSQL committed.
            } finally {
                requestingHold.set(false);
            }
        }
        if (health == CentralRepositoryHealth.AVAILABLE) {
            if (requestingHold.get()) return CentralRepositoryHealth.UNAVAILABLE;
            try {
                if (!controlSignals.reconcileIntegrity() || pendingHold.get() != null)
                    return CentralRepositoryHealth.UNAVAILABLE;
            } catch (RuntimeException unresolved) {
                return CentralRepositoryHealth.UNAVAILABLE;
            }
            holdDelivered = false;
            repositoryHaltRequested.set(false);
            return health;
        }
        if (health == CentralRepositoryHealth.HA_PAIR_LOST
                && repositoryHaltRequested.compareAndSet(false, true)) {
            try {
                controlSignals.request(ControlSignal.SYSTEM_HALT, "THEMIS_POSTGRES_HA_PAIR_LOST");
            } catch (RuntimeException ignored) {
                // Kybernetes owns global distribution and clearance; this remains a request, not a local success.
            }
        }
        return health;
    }

    private static CentralRepositoryHealth safeHealth(BooleanSupplier available) {
        try {
            return available.getAsBoolean() ? CentralRepositoryHealth.AVAILABLE : CentralRepositoryHealth.UNAVAILABLE;
        } catch (RuntimeException unavailable) {
            return CentralRepositoryHealth.UNAVAILABLE;
        }
    }
}