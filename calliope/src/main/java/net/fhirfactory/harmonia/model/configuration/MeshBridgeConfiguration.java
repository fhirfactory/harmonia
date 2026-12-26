/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Admission;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Gateway;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Identity;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Local plant snapshot. Each named domain has a distinct router, cluster and WSS listener. The
 * runtime binds the plant Instance after Foundation establishes identity.
 */
public final class MeshBridgeConfiguration extends ProcessingPlantConfiguration {
    /** Local bootstrap selectors, independent of CDI and Role.
     * @param endpoint endpoint Name
     * @param repeater router Name
     * @param gateway listener Name */
    public record Names(Topic endpoint, Topic repeater, Topic gateway) {}

    /**
     * Per-domain transport and permission settings.
     *
     * @param cluster JGroups domain name
     * @param routers affinity-independent router addresses
     * @param admission group credential references
     * @param endpointRole native bridge role
     * @param repeaterRole local GossipRouter role
     * @param router independent listener
     * @param webPort WebSocket listener on the same host
     * @param clients permitted WSS plant roles
     * @param discovery domain-specific endpoint entitlement
     * @param names local selectors
     * @param timeout request budget
     * @param lifetime notification budget
     * @param nativeLimits endpoint policy
     * @param web listener policy
     * @param lease maximum announcement lifetime
     */
    public record Binding(
            String cluster,
            List<String> routers,
            Admission admission,
            Topic endpointRole,
            Topic repeaterRole,
            Repeater router,
            int webPort,
            Set<Topic> clients,
            MeshDiscoveryConfiguration discovery,
            Duration lease,
            Names names,
            Duration timeout,
            Duration lifetime,
            MeshLimits.Native nativeLimits,
            MeshLimits.Web web) {
        /** Reject missing trust boundaries and overlapping local ports. */
        public Binding {
            routers = List.copyOf(routers);
            clients = Set.copyOf(clients);
            Objects.requireNonNull(admission);
            Objects.requireNonNull(repeaterRole);
            if (!nativeLimits.frames().equals(web.frames())
                    || timeout.toNanos() <= 0 || lifetime.toNanos() <= 0
                    || cluster.isBlank()
                    || routers.size() < 3
                    || new HashSet<>(routers).size() != routers.size()
                    || clients.isEmpty()
                    || webPort < 1
                    || webPort > 65535
                    || webPort == router.port()
                    || !lease.isPositive()
                    || !discovery.bridges().containsKey(endpointRole))
                throw new IllegalArgumentException("Incomplete bridge domain");
        }
    }

    private final MeshNodeConfiguration node;
    private final Topic controllerRole;
    private final MeshControllerConfiguration.Assessment assessment;
    private final Identity identity;
    private final Map<Topic, Binding> domains;

    /**
     * Capture all six domains without embedding secrets.
     *
     * @param identity shared plant key and allowed router roles
     * @param domains complete independent resource assignments
     * @param nodeRole configured MeshNode Workshop Role
     * @param controllerRole controller function
     * @param assessment controller policy from local bootstrap
     * @param execution local Moirai settings
     */
    public MeshBridgeConfiguration(
            Identity identity,
            Map<Topic, Binding> domains,
            Topic nodeRole,
            Topic controllerRole,
            MeshControllerConfiguration.Assessment assessment,
            Optional<MoiraiConfiguration> execution) {
        super(
                identity.plantRole(),
                List.of(),
                new Participation(false, false, false, false),
                execution);
        this.controllerRole = Objects.requireNonNull(controllerRole);
        this.assessment = Objects.requireNonNull(assessment);
        this.identity = identity;
        this.domains = Map.copyOf(domains);
        this.domains.keySet().forEach(MeshDomainEnum::fromId);
        if (this.domains.size() != MeshDomainEnum.values().length)
            throw new IllegalArgumentException("Six domains required");
        for (var concept : List.of(ENDPOINT, REPEATER, GATEWAY)) names(concept);
        var endpoints = new HashMap<Topic, Topic>();
        var repeaters = new HashMap<Topic, Topic>();
        var gateways = new HashMap<Topic, Topic>();
        this.domains.forEach((id, binding) -> {
            endpoints.put(id, binding.endpointRole());
            repeaters.put(id, binding.repeaterRole());
            gateways.put(id, binding.discovery().bridges().get(binding.endpointRole()));
        });
        node = new MeshNodeConfiguration(nodeRole, identity.plantRole(), controllerRole, endpoints, repeaters, gateways);
        var clusters = new HashSet<String>();
        var ports = new HashSet<String>();
        for (var b : this.domains.values()) {
            var server = b.router().identity();
            if (!controllerRole.toString().equals(b.discovery().getComponentRole().toString())
                    || b.lease().compareTo(assessment.discovery()) > 0
                    || !clusters.add(b.cluster())
                    || !ports.add(b.router().bind() + ":" + b.webPort())
                    || !ports.add(b.router().bind() + ":" + b.router().port())
                    || !identity.plantRole().equals(b.discovery().owners().get(b.endpointRole()))
                    || !server.equals(withPeers(server.peers())))
                throw new IllegalArgumentException("Inconsistent bridge resources");
        }
    }

    /** {@return independent Workshop declaration for registration and selection} */
    public MeshNodeConfiguration node() { return node; }

    /** {@return the complete controller snapshot for local ConfigurationServer resolution} */
    public MeshControllerConfiguration controller() {
        var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
        domains.forEach((domain, binding) -> policies.put(domain, binding.discovery()));
        return new MeshControllerConfiguration(controllerRole,
                policies, assessment);
    }

    /** {@return validated per-domain settings} */
    public Map<Topic, Binding> domains() {
        return domains;
    }

    /** {@return shared identity for connections to routers} */
    public Identity identity() {
        return identity;
    }

    /**
     * Use the same key with a listener-specific peer allowlist.
     *
     * @param peers allowed plant roles
     * @return scoped local trust configuration
     */
    public Identity withPeers(Set<Topic> peers) {
        return new Identity(
                identity.plantRole(),
                identity.store(),
                identity.password(),
                identity.authority(),
                peers);
    }

    /** Endpoint configuration key. */
    public static final Topic ENDPOINT = Topic.fromCanonicalName("Concept=MeshNodeEndpoint");
    /** Repeater configuration key. */
    public static final Topic REPEATER = Topic.fromCanonicalName("Concept=MeshRepeater");
    /** Listener configuration key. */
    public static final Topic GATEWAY = Topic.fromCanonicalName("Concept=MeshWebSocketGateway");

    /** Read the bootstrap allocation for one component kind.
     * @param concept repeated component kind
     * @return unique bootstrap names within this Concept */
    public MeshNames names(Topic concept) {
        var result = new HashMap<Topic, Topic>();
        domains.forEach((id, binding) -> {
            var names = binding.names();
            if (ENDPOINT.equals(concept)) result.put(id, names.endpoint());
            else if (REPEATER.equals(concept)) result.put(id, names.repeater());
            else if (GATEWAY.equals(concept)) result.put(id, names.gateway());
            else throw new IllegalArgumentException("Unknown component kind");
        });
        return new MeshNames(result);
    }

    /** Resolve an unambiguous local declaration after plant registration.
     * @param concept repeated kind
     * @param name mandatory local discriminator
     * @param plant established plant Instance
     * @return immutable resource snapshot */
    public MeshConfiguration resolve(Topic concept, Topic name, Topic plant) {
        var id = names(concept).domain(name);
        var binding = domains.get(id);
        if (REPEATER.equals(concept)) {
            return new MeshConfiguration(binding.repeaterRole(), id, binding.router());
        }
        if (GATEWAY.equals(concept)) {
            return new MeshConfiguration(binding.discovery().bridges().get(binding.endpointRole()), id,
                    new Gateway(withPeers(binding.clients()), binding.router().bind(), binding.webPort(),
                            binding.lease(), binding.web()));
        }
        return new MeshConfiguration(binding.endpointRole(), id,
                new Endpoint(identity, binding.admission(), binding.router().bind(), binding.cluster(),
                        binding.routers(), plant, binding.timeout(), binding.lifetime(),
                        binding.lease(), binding.nativeLimits()));
    }

    /** Compare the bootstrapped declaration by value. Individual component
     * updates use their own STOPPED replacement operations.
     * @param other candidate plant declaration
     * @return whether the same local resources remain selected */
    public boolean sameAllocation(MeshBridgeConfiguration other) {
        return node.sameAllocation(other.node) && assessment.equals(other.assessment) && identity.equals(other.identity) && domains.equals(other.domains);
    }
}
