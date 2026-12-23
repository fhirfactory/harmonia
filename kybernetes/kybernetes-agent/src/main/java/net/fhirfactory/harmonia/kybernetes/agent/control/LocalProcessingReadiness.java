/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

/** Host-local readiness boundary evaluated separately for ingress, essential and normal work. */
@FunctionalInterface
public interface LocalProcessingReadiness {
    /**
     * Determines whether this host's local admission and durability conditions allow the work class.
     *
     * @param workClass category of host operation
     * @return true only when the local prerequisites for this operation are established
     */
    boolean readyFor(ProcessingWorkClass workClass);
}