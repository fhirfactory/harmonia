/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

/** Host-local policy evaluation boundary; absent, failed, or non-permit decisions must deny work. */
@FunctionalInterface
public interface ProcessingAuthorizer {
    /**
     * Evaluates the requested work against the host's current Themis authority.
     *
     * @param workClass category of host operation
     * @return true only for an affirmative current permit
     * @throws RuntimeException if the backing policy service cannot answer; the gate treats this as denial
     */
    boolean permits(ProcessingWorkClass workClass);
}