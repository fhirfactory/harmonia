/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshRepeater;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.RouterPort;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshBootstrap;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Static CDI bindings. Bootstrap Names select settings independently of bean qualifiers. */
public final class RepeaterDomainBinding {
    private RepeaterDomainBinding() {}

    private static final Topic CONCEPT = Topic.fromCanonicalName("Concept=MeshRepeater");

    /** ControlPlaneMetrics binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS)
    public static class ControlPlaneMetrics extends MeshRepeater {
        @Inject
        ControlPlaneMetrics(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.CONTROL_PLANE_METRICS,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_METRICS));
        }
    }

    /** ControlPlaneConfiguration binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION)
    public static class ControlPlaneConfiguration extends MeshRepeater {
        @Inject
        ControlPlaneConfiguration(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.CONTROL_PLANE_CONFIGURATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION));
        }
    }

    /** Logging binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.LOGGING)
    public static class Logging extends MeshRepeater {
        @Inject
        Logging(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.LOGGING,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.LOGGING));
        }
    }

    /** Authorisation binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.AUTHORISATION)
    public static class Authorisation extends MeshRepeater {
        @Inject
        Authorisation(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.AUTHORISATION,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUTHORISATION));
        }
    }

    /** Audit binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.AUDIT)
    public static class Audit extends MeshRepeater {
        @Inject
        Audit(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.AUDIT,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.AUDIT));
        }
    }

    /** UserSpaceRMI binding. */
    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.USER_SPACE_RMI)
    public static class UserSpaceRMI extends MeshRepeater {
        @Inject
        UserSpaceRMI(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.USER_SPACE_RMI,
                    bootstrap.names(CONCEPT).name(MeshDomainEnum.USER_SPACE_RMI));
        }
    }
}
