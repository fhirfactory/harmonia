/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.components;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Specializes;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.util.List;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.GatewayPort;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.RouterPort;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeController;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.EndpointRouting;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshDiscovery;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;

import static net.fhirfactory.harmonia.model.operations.OperationalStatusEnum.OPERATIONAL;

/**
 * In a Bridge deployment CDI specialisation inherits the local controller
 * qualifiers and disables the ordinary bean. All six routing views still
 * belong to the single controller consumed by sibling endpoints and the MeshNode Workshop. The plant calls MeshManagement.
 */
@ApplicationScoped
@Specializes
@Typed({MeshDiscovery.class, EndpointRouting.class})
public class MeshBridgeController extends MeshNodeController {
    private final List<RouterPort> routers;
    private final List<GatewayPort> gateways;

    /** Capture the domain-qualified proxies without resolving them during construction. */
    @Inject
    MeshBridgeController(ConfigurationServer<MeshControllerConfiguration> server, ComponentRegistry registry,
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS) RouterPort routerControlPlaneMetrics,
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS) GatewayPort gatewayControlPlaneMetrics,
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION) RouterPort routerControlPlaneConfiguration,
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION) GatewayPort gatewayControlPlaneConfiguration,
            @MeshDomain(MeshDomainEnum.LOGGING) RouterPort routerLogging,
            @MeshDomain(MeshDomainEnum.LOGGING) GatewayPort gatewayLogging,
            @MeshDomain(MeshDomainEnum.AUTHORISATION) RouterPort routerAuthorisation,
            @MeshDomain(MeshDomainEnum.AUTHORISATION) GatewayPort gatewayAuthorisation,
            @MeshDomain(MeshDomainEnum.AUDIT) RouterPort routerAudit,
            @MeshDomain(MeshDomainEnum.AUDIT) GatewayPort gatewayAudit,
            @MeshDomain(MeshDomainEnum.USER_SPACE_RMI) RouterPort routerUserSpaceRMI,
            @MeshDomain(MeshDomainEnum.USER_SPACE_RMI) GatewayPort gatewayUserSpaceRMI) {
        super(server, registry);
        routers = List.of(
                routerControlPlaneMetrics,
                routerControlPlaneConfiguration,
                routerLogging,
                routerAuthorisation,
                routerAudit,
                routerUserSpaceRMI);
        gateways = List.of(
                gatewayControlPlaneMetrics,
                gatewayControlPlaneConfiguration,
                gatewayLogging,
                gatewayAuthorisation,
                gatewayAudit,
                gatewayUserSpaceRMI);
    }

    @Override
    protected void initialiseRouters() { routers.forEach(this::acquire); }

    @Override
    protected void initialiseGateways() { gateways.forEach(this::acquire); }

    @Override
    protected void startRouters() { routers.forEach(RouterPort::start); }

    @Override
    protected void startGateways() { gateways.forEach(GatewayPort::start); }

    @Override
    protected boolean bridgeReady() {
        boolean ready = true;
        for (var router : routers) ready &= router.reassess().status() == OPERATIONAL;
        for (var gateway : gateways) ready &= gateway.reassess().status() == OPERATIONAL;
        return ready;
    }
}
