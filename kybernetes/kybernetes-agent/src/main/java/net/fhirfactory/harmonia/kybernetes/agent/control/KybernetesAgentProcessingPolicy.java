/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.time.Instant;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;

/**
 * Host-owned adapter for operation-level Themis requests made immediately before work admission.
 *
 * <p>Implementations may register only contexts already defined by the host application's governed Themis vocabulary;
 * this SPI creates no Role, privilege, Passport, or authorization grant. When no provider is installed, the launcher
 * starts the control-plane Agent but denies all hosted work.</p>
 */
public interface KybernetesAgentProcessingPolicy {
    /** Registers the host application's pre-governed contexts before the local Satellite starts. */
    void registerContexts(AuthorisationContextRegistry registry);

    /**
     * Supplies host-owned time/location facts for the already-registered application contexts.
     *
     * <p>The provider must compare request claims with independently established host facts. A caller-supplied
     * location, timestamp, InformationUnit, or Passport must never be treated as its own trusted source. The default
     * has no additional application contexts and remains fail-closed.</p>
     *
     * @return the host's additional trusted fact source, or {@code null} when no application context is used
     */
    default AuthorisationContextFactsSource additionalRequestFacts() {
        return null;
    }

    /** Builds a fresh request from the host-owned context for one work class and evaluation instant. */
    AuthorisationRequest request(ProcessingWorkClass workClass, Instant evaluatedAt);
}