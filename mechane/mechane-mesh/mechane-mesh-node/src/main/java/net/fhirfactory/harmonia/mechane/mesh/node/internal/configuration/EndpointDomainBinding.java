/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.configuration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeEndpoint;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.EndpointRouting;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.LocalController;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshBootstrap;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Static CDI bindings. Bootstrap Names select settings independently of bean qualifiers. */
public final class EndpointDomainBinding {
    private EndpointDomainBinding() {}

    private static final Topic CONCEPT = Topic.fromCanonicalName("Concept=MeshNodeEndpoint");

    /** ControlPlaneMetrics binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS)
    public static class ControlPlaneMetrics extends MeshNodeEndpoint {
        @Inject
        ControlPlaneMetrics(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.CONTROL_PLANE_METRICS,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_METRICS));
        }
    }

    /** ControlPlaneConfiguration binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION)
    public static class ControlPlaneConfiguration extends MeshNodeEndpoint {
        @Inject
        ControlPlaneConfiguration(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.CONTROL_PLANE_CONFIGURATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION));
        }
    }

    /** Logging binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.LOGGING)
    public static class Logging extends MeshNodeEndpoint {
        @Inject
        Logging(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.LOGGING,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.LOGGING));
        }
    }

    /** Authorisation binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.AUTHORISATION)
    public static class Authorisation extends MeshNodeEndpoint {
        @Inject
        Authorisation(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.AUTHORISATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUTHORISATION));
        }
    }

    /** Audit binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.AUDIT)
    public static class Audit extends MeshNodeEndpoint {
        @Inject
        Audit(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.AUDIT,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUDIT));
        }
    }

    /** UserSpaceRMI binding. */
    @ApplicationScoped
    @Typed(MeshPort.class)
    @MeshDomain(MeshDomainEnum.USER_SPACE_RMI)
    public static class UserSpaceRMI extends MeshNodeEndpoint {
        @Inject
        UserSpaceRMI(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry, @LocalController EndpointRouting controller) {
            super(server, registry, controller, MeshDomainEnum.USER_SPACE_RMI,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.USER_SPACE_RMI));
        }
    }
}
