/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshWebSocketGateway;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.GatewayPort;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshBootstrap;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Static CDI bindings. Bootstrap Names select settings independently of bean qualifiers. */
public final class GatewayDomainBinding {
    private GatewayDomainBinding() {}

    private static final Topic CONCEPT = Topic.fromCanonicalName("Concept=MeshWebSocketGateway");

    /** ControlPlaneMetrics binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS)
    public static class ControlPlaneMetrics extends MeshWebSocketGateway {
        @Inject
        ControlPlaneMetrics(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.CONTROL_PLANE_METRICS,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_METRICS));
        }
    }

    /** ControlPlaneConfiguration binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION)
    public static class ControlPlaneConfiguration extends MeshWebSocketGateway {
        @Inject
        ControlPlaneConfiguration(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.CONTROL_PLANE_CONFIGURATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION));
        }
    }

    /** Logging binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.LOGGING)
    public static class Logging extends MeshWebSocketGateway {
        @Inject
        Logging(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.LOGGING) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.LOGGING,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.LOGGING));
        }
    }

    /** Authorisation binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.AUTHORISATION)
    public static class Authorisation extends MeshWebSocketGateway {
        @Inject
        Authorisation(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.AUTHORISATION) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.AUTHORISATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUTHORISATION));
        }
    }

    /** Audit binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.AUDIT)
    public static class Audit extends MeshWebSocketGateway {
        @Inject
        Audit(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.AUDIT) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.AUDIT,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUDIT));
        }
    }

    /** UserSpaceRMI binding. */
    @ApplicationScoped
    @Typed(GatewayPort.class)
    @MeshDomain(MeshDomainEnum.USER_SPACE_RMI)
    public static class UserSpaceRMI extends MeshWebSocketGateway {
        @Inject
        UserSpaceRMI(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry,
                @MeshDomain(MeshDomainEnum.USER_SPACE_RMI) MeshPort endpoint) {
            super(endpoint, server, registry, MeshDomainEnum.USER_SPACE_RMI,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.USER_SPACE_RMI));
        }
    }
}
