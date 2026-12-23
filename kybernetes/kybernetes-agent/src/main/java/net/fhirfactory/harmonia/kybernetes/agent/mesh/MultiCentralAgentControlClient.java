/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Bounded HTTPS failover over configured active Central members. Each retry preserves the original operation identity
 * where the CP-Mesh contract provides one; unresolved writes remain unresolved unless another member confirms them.
 */
public final class MultiCentralAgentControlClient implements AgentControlClient, AgentServiceObservationClient {
    private final List<AgentControlClient> clients;
    private final AtomicInteger next = new AtomicInteger();

    /**
     * Configures at least two independently addressed Central HTTPS clients.
     *
     * @param clients clients in deployment preference order
     * @throws NullPointerException if a client list or member is null
     * @throws IllegalArgumentException if fewer than two Central clients are configured
     */
    public MultiCentralAgentControlClient(List<? extends AgentControlClient> clients) {
        Objects.requireNonNull(clients, "clients");
        this.clients = List.copyOf(clients);
        if (this.clients.size() < 2) {
            throw new IllegalArgumentException("at least two Central HTTPS clients are required");
        }
    }

    /** Registers the same idempotency key and participant reference at each active Central until one confirms it. */
    @Override
    public AgentRegistrationResponse register(UUID operationId, SoftwareComponentInstanceReference reference,
                                              String componentId) throws IOException, InterruptedException {
        AgentRegistrationResponse unresolved = null;
        boolean transportFailed = false;
        for (AgentControlClient client : orderedClients()) {
            try {
                AgentRegistrationResponse response = client.register(operationId, reference, componentId);
                if (response.status() != AgentRegistrationResponse.Status.UNRESOLVED) {
                    return response;
                }
                unresolved = response;
            } catch (IOException unavailable) {
                transportFailed = true;
            }
        }
        if (unresolved != null) {
            return unresolved;
        }
        throw endpointFailure(transportFailed);
    }

    /** Renews the registered incarnation, returning an unresolved result only when no Central confirms it. */
    @Override
    public AgentUpdateResponse heartbeat(ComponentIdentity identity) throws IOException, InterruptedException {
        return update(client -> client.heartbeat(identity));
    }

    /** Reports the same bounded component observation to active Centrals for their process-local evidence registries. */
    @Override
    public AgentUpdateResponse observe(ComponentIdentity identity, ComponentObservation observation)
            throws IOException, InterruptedException {
        return update(client -> client.observe(identity, observation));
    }

    /** Deregisters one exact incarnation using the original idempotency key across Central retries. */
    @Override
    public AgentRegistrationResponse deregister(UUID operationId, ComponentIdentity identity, String componentId)
            throws IOException, InterruptedException {
        AgentRegistrationResponse unresolved = null;
        boolean transportFailed = false;
        for (AgentControlClient client : orderedClients()) {
            try {
                AgentRegistrationResponse response = client.deregister(operationId, identity, componentId);
                if (response.status() != AgentRegistrationResponse.Status.UNRESOLVED) {
                    return response;
                }
                unresolved = response;
            } catch (IOException unavailable) {
                transportFailed = true;
            }
        }
        if (unresolved != null) {
            return unresolved;
        }
        throw endpointFailure(transportFailed);
    }

    /** Polls active Centrals until a verified authority read or explicit denial reaches the local gate. */
    @Override
    public AgentStatePollResult pollAndApply(ComponentIdentity identity, HostProcessingGate gate) {
        AgentStatePollResult fallback = null;
        for (AgentControlClient client : orderedClients()) {
            AgentStatePollResult result = client.pollAndApply(identity, gate);
            if (result.authoritative() || result.status() == AgentStatePollResult.Status.DENIED) {
                return result;
            }
            if (fallback == null || result.status() == AgentStatePollResult.Status.UNVERIFIED) {
                fallback = result;
            }
        }
        return Objects.requireNonNull(fallback, "at least one Central poll result");
    }

    /** Fans service evidence out to each configured Central and preserves incomplete fan-out as unresolved. */
    @Override
    public AgentUpdateResponse reportServiceObservation(ComponentIdentity identity, String componentId,
                                                        ServiceMemberObservation observation)
            throws IOException, InterruptedException {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(componentId, "componentId");
        Objects.requireNonNull(observation, "observation");
        AgentUpdateResponse accepted = null;
        AgentUpdateResponse rejected = null;
        int configuredReporters = 0;
        int acceptedReporters = 0;
        boolean transportFailed = false;
        for (AgentControlClient client : orderedClients()) {
            if (!(client instanceof AgentServiceObservationClient serviceClient)) {
                continue;
            }
            configuredReporters++;
            try {
                AgentUpdateResponse response = serviceClient.reportServiceObservation(identity, componentId,
                        observation);
                if (response.status() == AgentUpdateResponse.Status.ACCEPTED) {
                    accepted = response;
                    acceptedReporters++;
                } else if (response.status() == AgentUpdateResponse.Status.REJECTED) {
                    rejected = response;
                }
            } catch (IOException unavailable) {
                transportFailed = true;
            }
        }
        if (rejected != null) {
            return rejected;
        }
        if (configuredReporters == 0) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED, "SERVICE_OBSERVATION_UNSUPPORTED");
        }
        if (acceptedReporters == configuredReporters) {
            return Objects.requireNonNull(accepted, "accepted service report");
        }
        if (acceptedReporters == 0 && transportFailed) {
            throw endpointFailure(true);
        }
        return new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED,
                "SERVICE_EVIDENCE_FANOUT_INCOMPLETE");
    }

    private AgentUpdateResponse update(Update operation) throws IOException, InterruptedException {
        AgentUpdateResponse unresolved = null;
        boolean transportFailed = false;
        for (AgentControlClient client : orderedClients()) {
            try {
                AgentUpdateResponse response = operation.call(client);
                if (response.status() != AgentUpdateResponse.Status.UNRESOLVED) {
                    return response;
                }
                unresolved = response;
            } catch (IOException unavailable) {
                transportFailed = true;
            }
        }
        if (unresolved != null) {
            return unresolved;
        }
        throw endpointFailure(transportFailed);
    }

    private List<AgentControlClient> orderedClients() {
        int start = Math.floorMod(next.getAndIncrement(), clients.size());
        java.util.ArrayList<AgentControlClient> ordered = new java.util.ArrayList<>(clients.size());
        for (int offset = 0; offset < clients.size(); offset++) {
            ordered.add(clients.get((start + offset) % clients.size()));
        }
        return ordered;
    }

    private static IOException endpointFailure(boolean transportFailed) {
        return new IOException(transportFailed
                ? "all configured Central HTTPS endpoints were unavailable"
                : "no configured Central HTTPS endpoint completed the operation");
    }

    @FunctionalInterface
    private interface Update {
        AgentUpdateResponse call(AgentControlClient client) throws IOException, InterruptedException;
    }
}