/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Adapts a host gate's ESSENTIAL decision to the boolean
 * {@code ProcessingPermissionSource} shape for HCRL software-0.0.2 DR-8.2.
 *
 * <p><b>Current integration status.</b> The method-reference example below is a possible composition only; this class
 * is not installed by the production Themis Central assembly. That assembly discovers a permission provider and
 * uses a deny fallback, so the presence of this adapter does not establish that Central's processing permission is
 * connected to a host gate.</p>
 *
 * <p><b>Scope limitation.</b> {@link #getAsBoolean()} exposes one Boolean from
 * {@link HostProcessingGate#evaluate(ProcessingWorkClass)}. If wired to Themis Central's common processing gate,
 * that result cannot distinguish essential operations from routine management operations. The same gate covers
 * repository load/read, Passport issue/renew/Role change/revoke, and Role grant/withdrawal. Readiness has a separate
 * operational Passport/policy or withheld deployment-identity path. The common gate also depends on repository
 * authority, so a true Boolean does not by itself sustain database-independent recovery. This adapter does not
 * demonstrate operation-specific restricted authority or a production recovery path.</p>
 *
 * <p>Illustrative composition only:</p>
 * <pre>{@code ProcessingPermissionSource source = new EssentialProcessingPermission(gate)::getAsBoolean;}</pre>
 *
 * <p>The host gate still applies local readiness and Themis authorization when evaluating ESSENTIAL work. Any
 * exception from that evaluation returns {@code false}.</p>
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
     * Returns whether the current host gate admits ESSENTIAL work. Exceptions from the local gate are converted to
     * false because a missing permission source must not allow Themis Central to continue unrestricted.
     *
     * @return true only while the host gate currently admits ESSENTIAL work
     */
    @Override
    public boolean getAsBoolean() {
        try {
            return gate.evaluate(ProcessingWorkClass.ESSENTIAL).permitted();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
