/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Exposes a host gate's NORMAL and ESSENTIAL decisions as separate boolean suppliers for HCRL software-0.0.2 DR-8.2.
 *
 * <p>The host supplies {@link #normal()} to normal management and {@link #essential()} to essential diagnostic,
 * control and recovery operations. A host that assembles Themis Central must bind both suppliers through
 * {@code ProcessingPermissionSource.of(normal, essential)}; this adapter does not create a dependency from Themis
 * Central to the Kybernetes host module.</p>
 *
 * <p>Both suppliers preserve host readiness, permission lease, local restriction and operation-level Themis checks.
 * Any exception from evaluation returns {@code false}; a true essential decision never implies normal permission.
 * {@link #getAsBoolean()} remains a compatibility alias for {@link #essential()}.</p>
 */
public final class EssentialProcessingPermission implements BooleanSupplier {
    private final HostProcessingGate gate;

    /**
     * Binds the Themis Central host's existing local enforcement gate.
     *
     * @param gate the Themis Central host's own processing gate
     * @throws NullPointerException if {@code gate} is null
     */
    public EssentialProcessingPermission(HostProcessingGate gate) {
        this.gate = Objects.requireNonNull(gate, "gate");
    }

    /**
     * Supplies normal host processing permission for ordinary management operations.
     *
     * @return supplier that is true only while the host gate admits NORMAL work
     */
    public BooleanSupplier normal() {
        return () -> permits(ProcessingWorkClass.NORMAL);
    }

    /**
     * Supplies essential permission for bounded diagnostic, control and recovery operations.
     *
     * @return supplier that is true only while the host gate admits ESSENTIAL work
     */
    public BooleanSupplier essential() {
        return () -> permits(ProcessingWorkClass.ESSENTIAL);
    }

    /**
     * Returns the essential decision, preserving the original adapter contract.
     *
     * @return true only while the host gate currently admits ESSENTIAL work
     */
    @Override
    public boolean getAsBoolean() {
        return permits(ProcessingWorkClass.ESSENTIAL);
    }

    /** Converts local gate failure to denial so an unavailable source never grants work. */
    private boolean permits(ProcessingWorkClass workClass) {
        try {
            return gate.evaluate(workClass).permitted();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
