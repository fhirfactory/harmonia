/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.IOException;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * CP-Mesh operations consumed by a deployment-local Kybernetes Agent. The production
 * {@link KybernetesHttpStateClient} uses HTTPS for authoritative state and updates; transient mesh notices do not
 * replace these request/response operations.
 */
public interface AgentControlClient {
    /**
     * Registers the local component and returns the Central-assigned incarnation.
     *
     * @param operationId idempotency key reused for retries of this registration operation
     * @param reference canonical Calliope component-instance reference
     * @param componentId administrator-facing target identifier
     * @return accepted identity, explicit rejection, or unresolved remote outcome
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    AgentRegistrationResponse register(UUID operationId, SoftwareComponentInstanceReference reference,
                                      String componentId) throws IOException, InterruptedException;

    /**
     * Renews an exact active registration; Central rejects stale or superseded incarnations.
     *
     * @param identity exact registered process incarnation
     * @return safe heartbeat result
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    AgentUpdateResponse heartbeat(ComponentIdentity identity) throws IOException, InterruptedException;

    /**
     * Sends fresh local state for Central-side evidence qualification.
     *
     * @param identity exact registered process incarnation
     * @param observation bounded local component evidence
     * @return safe update result
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    AgentUpdateResponse observe(ComponentIdentity identity, ComponentObservation observation)
            throws IOException, InterruptedException;

    /**
     * Marks a component incarnation deregistered; an unresolved response does not prove that Central applied it.
     *
     * @param operationId idempotency key for this deregistration attempt
     * @param identity exact process incarnation to remove
     * @param componentId registered component identifier
     * @return accepted, rejected, or unresolved result
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    AgentRegistrationResponse deregister(UUID operationId, ComponentIdentity identity, String componentId)
            throws IOException, InterruptedException;

    /**
     * Polls current authority and applies a bounded host permission through the supplied gate.
     *
     * @param identity exact local process incarnation
     * @param gate host enforcement boundary that must validate the returned authority and grant
     * @return safe poll outcome, including freshness, authority and recovery qualification
     */
    AgentStatePollResult pollAndApply(ComponentIdentity identity, HostProcessingGate gate);
}