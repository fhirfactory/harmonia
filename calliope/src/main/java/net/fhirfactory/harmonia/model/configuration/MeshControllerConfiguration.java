/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** All six entitlement views belong to one controller and change together. */
public final class MeshControllerConfiguration extends SoftwareComponentConfiguration {
    /**
     * Caller-managed assessment intervals. The controller owns reassessment policy
     * independently of socket liveness and individual challenge timeouts.
     * @param discovery maximum lifetime accepted for an announcement
     * @param wellbeing plant assessment period
     * @param reachability route assessment period
     * @param conflict conflict reassessment period
     */
    public record Assessment(Duration discovery, Duration wellbeing, Duration reachability,
                             Duration conflict) {
        /** Require positive, representable intervals. */
        public Assessment {
            for (var interval : List.of(discovery, wellbeing, reachability, conflict)) {
                if (interval.toNanos() <= 0) throw new IllegalArgumentException("Invalid interval");
            }
        }
    }

    private final Assessment assessment;
    private final Map<Topic, MeshDiscoveryConfiguration> policies;

    /** Require one complete policy for each domain at installation.
     * @param role controller function
     * @param assessment independent controller windows
     * @param policies explicit per-domain discovery and wellbeing policy
     */
    public MeshControllerConfiguration(Topic role, Map<Topic, MeshDiscoveryConfiguration> policies,
                                       Assessment assessment) {
        super(role);
        this.assessment = Objects.requireNonNull(assessment);
        this.policies = Map.copyOf(policies);
        if (this.policies.size() != MeshDomainEnum.values().length) {
            throw new IllegalArgumentException("Six policies required");
        }
        for (var domain : MeshDomainEnum.values()) {
            var policy = this.policies.get(domain.getId());
            if (policy == null || !role.toString().equals(policy.getComponentRole().toString())) {
                throw new IllegalArgumentException("Missing or inconsistent controller policy");
            }
        }
    }

    /** {@return controller timing policy} */
    public Assessment assessment() { return assessment; }

    /** Select the controller policy by domain identity.
     * @param id communications identity
     * @return policy for that domain only */
    public MeshDiscoveryConfiguration policy(Topic id) {
        return policies.get(MeshDomainEnum.fromId(id).getId());
    }
}
