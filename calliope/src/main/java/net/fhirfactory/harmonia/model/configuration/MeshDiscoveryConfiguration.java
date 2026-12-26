/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Per-domain entitlement policy. Each endpoint role has a permitted owning plant role. */
public final class MeshDiscoveryConfiguration extends SoftwareComponentConfiguration {
    private final Map<Topic, Topic> owners;
    private final Map<Topic, Topic> bridges;
    private final Set<Topic> delegated;
    private final Requirements requirements;

    /**
     * Independent domain requirements. Unlisted Roles are optional.
     * @param members minimum native view size including the local endpoint
     * @param remote required remote endpoint Roles and desired replica counts
     */
    public record Requirements(int members, Map<Topic, Integer> remote) {
        /** One eligible remote per required Role suffices for service. */
        public Requirements {
            remote = Map.copyOf(remote);
            if (members < 1 || remote.values().stream().anyMatch(count -> count < 1))
                throw new IllegalArgumentException("Invalid communications requirements");
        }
    }

    /** {@return configured convergence and remote redundancy targets} */
    public Requirements requirements() { return requirements; }

    /**
     * Capture a complete immutable selection.
     *
     * @param role controller role
     * @param owners nonempty endpoint to plant policy
     */
    public MeshDiscoveryConfiguration(Topic role, Map<Topic, Topic> owners) {
        this(role, owners, Map.of(), Set.of());
    }

    /**
     * Explicitly distinguish native, bridging and delegated endpoint roles.
     *
     * @param role controller function
     * @param owners endpoint role to owning plant role
     * @param bridges permitted native bridge role to its WebSocket endpoint role
     * @param delegated roles that require a Bridge association
     */
    public MeshDiscoveryConfiguration(
            Topic role, Map<Topic, Topic> owners, Map<Topic, Topic> bridges, Set<Topic> delegated) {
        this(role, owners, bridges, delegated, new Requirements(1, Map.of()));
    }

    /**
     * Configure reachability independently of admission.
     * @param role controller Role
     * @param owners endpoint to plant bindings
     * @param bridges permitted crossings
     * @param delegated permitted participant Roles
     * @param requirements subset needed for operation
     */
    public MeshDiscoveryConfiguration(Topic role, Map<Topic, Topic> owners, Map<Topic, Topic> bridges,
                                      Set<Topic> delegated, Requirements requirements) {
        super(role);
        this.requirements = Objects.requireNonNull(requirements);
        if (!owners.keySet().containsAll(requirements.remote().keySet()))
            throw new IllegalArgumentException("Unknown remote requirement");
        this.bridges = Map.copyOf(bridges);
        this.delegated = Set.copyOf(delegated);
        if (!owners.keySet().containsAll(this.bridges.keySet())
                || !owners.keySet().containsAll(this.delegated)
                || this.delegated.stream().anyMatch(this.bridges::containsKey)
                || this.bridges.isEmpty() != this.delegated.isEmpty())
            throw new IllegalArgumentException("Invalid bridge policy");
        owners.keySet().forEach(MeshDiscoveryConfiguration::requireEndpointRole);
        this.owners = Map.copyOf(owners);
        if (owners.isEmpty()) throw new IllegalArgumentException("Missing Mesh policy");
    }

    /** {@return immutable endpoint role assignments} */
    public Map<Topic, Topic> owners() {
        return owners;
    }

    /** {@return authorised native to WebSocket role bindings} */
    public Map<Topic, Topic> bridges() {
        return bridges;
    }

    /** {@return endpoint roles that may only be advertised by bridges} */
    public Set<Topic> delegated() {
        return delegated;
    }

    /**
     * The announced endpoint Role carries the Concept in its prefix. Plant
     * certificate Roles and other unrelated Topics retain their own grammar.
     * @param role configured endpoint function
     */
    public static void requireEndpointRole(Topic role) {
        if (!Topic.fromCanonicalName("Concept=MeshNodeEndpoint").isAncestorOf(role)
                || role.getEntries().stream().skip(1).anyMatch(entry ->
                        entry.getQualifier().equals("Concept") || entry.getQualifier().equals("Instance"))) {
            throw new IllegalArgumentException("Incorrect endpoint Concept or Role");
        }
    }

    /** Compare reconstructed policy snapshots, retaining Foundation Role versions. */
    @Override
    public boolean equals(Object other) {
        return other instanceof MeshDiscoveryConfiguration policy
                && getComponentRole().toString().equals(policy.getComponentRole().toString())
                && owners.equals(policy.owners) && bridges.equals(policy.bridges)
                && delegated.equals(policy.delegated) && requirements.equals(policy.requirements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getComponentRole().toString(), owners, bridges, delegated, requirements);
    }
}
