/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.net.ServerSocket;
import java.util.Arrays;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridge;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridgeController;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshRepeater;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.GatewayDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.RepeaterDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.BridgePlant;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.RouterPort;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNode;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeController;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.configuration.EndpointDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshBootstrap;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import org.jboss.weld.environment.se.Weld;

/** Inject one interrupted release with a real live router still owned by the FAILED component. */
public final class CleanupProbe {
    private static final IllegalStateException interruption = new IllegalStateException("injected before stop");
    private static boolean released;

    @ApplicationScoped
    @Typed(RouterPort.class)
    @MeshDomain(MeshDomainEnum.AUDIT)
    public static class InterruptRelease extends MeshRepeater {
        @Inject
        InterruptRelease(ConfigurationServer<MeshConfiguration> server, MeshBootstrap bootstrap,
                ComponentRegistry registry) {
            super(server, registry, MeshDomainEnum.AUDIT,
                    bootstrap.names(MeshBridgeConfiguration.REPEATER).name(MeshDomainEnum.AUDIT));
        }

        @Override
        protected void stopComponent() {
            assert listening();
            throw interruption;
        }

        @Override
        protected void shutdownComponent() {
            assert listening();
            super.shutdownComponent();
            released = !listening();
        }
    }

    public static void main(String[] args) throws Exception {
        BridgeFixture.name = "b0";
        BridgeFixture.ports = Arrays.stream(args).mapToInt(Integer::parseInt).toArray();
        var weld = new Weld().disableDiscovery()
                .addBeanClasses(BridgeFixture.class, MeshBridge.class, MeshNode.class, MeshBridgeController.class,
                        MeshNodeController.class, InterruptRelease.class)
                .addBeanClasses(EndpointDomainBinding.class.getDeclaredClasses())
                .addBeanClasses(GatewayDomainBinding.class.getDeclaredClasses());
        for (var type : RepeaterDomainBinding.class.getDeclaredClasses())
            if (type != RepeaterDomainBinding.Audit.class) weld.addBeanClass(type);
        try (var host = weld.initialize()) {
            var plant = host.select(BridgePlant.class).get();
            plant.start();
            try {
                plant.shutdown();
                throw new AssertionError("False success");
            } catch (IllegalStateException expected) {
                assert expected == interruption && released;
                assert plant.getLifecycleState() == LifecycleStateEnum.FAILED;
                assert plant.getUnconfirmedShutdownSteps().contains(ShutdownStepEnum.MESH);
                assert host.select(BridgeFixture.class).get().registrations() == 0;
            }
            for (int i = 0; i < 12; i++) {
                try (var check = new ServerSocket()) {
                    check.setReuseAddress(true);
                    check.bind(new java.net.InetSocketAddress("127.0.0.1", BridgeFixture.ports[i]));
                }
            }
            System.out.println("PASS interrupted stop with live Audit router, FAILED cleanup released all 12 ports, plant preserves failure");
        }
    }
}
