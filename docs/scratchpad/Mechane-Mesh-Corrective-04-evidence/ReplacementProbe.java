/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import jakarta.enterprise.inject.Any;
import java.util.HashMap;
import java.util.Map;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshDiscovery;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import jakarta.enterprise.util.AnnotationLiteral;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridge;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridgeController;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.GatewayDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.RepeaterDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.BridgePlant;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.GatewayPort;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.RouterPort;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNode;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeController;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.configuration.EndpointDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshWellbeing;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Gateway;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jboss.weld.environment.se.Weld;

/** Disposable Weld host, with the existing synthetic authority and real transports. */
public final class ReplacementProbe {
    private static final class Slot extends AnnotationLiteral<MeshDomain> implements MeshDomain {
        private final MeshDomainEnum domain;

        Slot(MeshDomainEnum domain) {
            this.domain = domain;
        }

        public MeshDomainEnum value() {
            return domain;
        }
    }

    /** Test whether Undertow owns the exact loopback port without sending any request. */
    private static boolean available(int port) throws Exception {
        try (var socket = new ServerSocket()) {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress("127.0.0.1", port));
            return true;
        } catch (java.net.BindException occupied) {
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        BridgeFixture.name = "b0";
        BridgeFixture.ports = Arrays.stream(args).limit(36).mapToInt(Integer::parseInt).toArray();
        int replacementPort = Integer.parseInt(args[36]);
        try (var container = new Weld().disableDiscovery()
                .addBeanClasses(BridgeFixture.class, MeshNode.class, MeshBridge.class, MeshBridgeController.class,
                        MeshNodeController.class)
                .addBeanClasses(EndpointDomainBinding.class.getDeclaredClasses())
                .addBeanClasses(RepeaterDomainBinding.class.getDeclaredClasses())
                .addBeanClasses(GatewayDomainBinding.class.getDeclaredClasses()).initialize()) {
            var plant = container.select(BridgePlant.class).get();
            plant.start();
            var initial = plant.getComponentInstance();
            var node = container.select(MeshWellbeing.class).get();
            var workshop = node.getComponentInstance();
            assert node.getParentInstance().orElseThrow().equals(initial);
            var ids = new HashSet<Topic>();
            for (var domain : MeshDomainEnum.values()) {
                var slot = new Slot(domain);
                var endpoint = container.select(MeshPort.class, slot).get();
                var router = container.select(RouterPort.class, slot).get();
                var listener = container.select(GatewayPort.class, slot).get();
                assert ids.add(endpoint.getComponentInstance());
                assert ids.add(listener.getComponentInstance());
                assert listener.listening() && router.listening() && endpoint.ready();
                assert endpoint.getConfiguration().domain().equals(domain.getId());
                assert router.getConfiguration().domain().equals(domain.getId());
                assert listener.getConfiguration().domain().equals(domain.getId());
                var settings = (Endpoint) endpoint.getConfiguration().settings();
                assert settings.timeout().toSeconds() == 3;
                assert settings.limits().heartbeat().toSeconds() == 4;
                assert settings.lifetime().toSeconds() == 5;
                assert settings.lease().toSeconds() == 30;
                assert ((Gateway) listener.getConfiguration().settings()).limits().idleMillis() == 60000;
                try {
                    listener.updateConfiguration(listener.getConfiguration());
                    throw new AssertionError("Live listener update accepted");
                } catch (IllegalStateException expected) {
                    assert endpoint.connections() > 0;
                }
            }
            System.out.println("PASS six distinct native Instances, 18 qualified allocations and independent budgets");
            var slot = new Slot(MeshDomainEnum.AUDIT);
            var gateway = container.select(GatewayPort.class, slot).get();
            var router = container.select(RouterPort.class, slot).get();
            var web = gateway.getConfiguration();
            var previous = (Gateway) web.settings();
            assert !available(previous.port()) && available(replacementPort);
            plant.stop();
            assert node.getLifecycleState() == LifecycleStateEnum.STOPPED;
            var provider = container.select(BridgeFixture.class).get();
            var rebuilt = provider.load(Topic.fromCanonicalName("Concept=MeshBridge"), Optional.empty());
            plant.updateConfiguration(rebuilt);
            assert node.getConfiguration() != rebuilt.node();
            node.updateConfiguration(rebuilt.node());
            // A single required native Role is absent. A singleton view and live
            // local listeners alone must not produce a usable aggregate on restart.
            var controller = container.select(MeshDiscovery.class, Any.Literal.INSTANCE).get();
            var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
            for (var domain : MeshDomainEnum.values()) policies.put(domain.getId(), rebuilt.controller().policy(domain.getId()));
            var audit = MeshDomainEnum.AUDIT;
            var old = policies.get(audit.getId());
            var requirement = new MeshDiscoveryConfiguration.Requirements(1, Map.of(BridgeFixture.role("Java", audit), 1));
            policies.put(audit.getId(), new MeshDiscoveryConfiguration(old.getComponentRole(), old.owners(),
                    old.bridges(), old.delegated(), requirement));
            controller.updateConfiguration(new MeshControllerConfiguration(old.getComponentRole(), policies,
                    rebuilt.controller().assessment()));
            var resource = router.getConfiguration();
            var binding = (Repeater) resource.settings();
            router.updateConfiguration(new MeshConfiguration(resource.getComponentRole(), resource.domain(),
                    new Repeater(binding.identity(), binding.bind(), binding.port(), binding.connections() + 1)));
            gateway.updateConfiguration(new MeshConfiguration(web.getComponentRole(), web.domain(),
                    new Gateway(previous.identity(), previous.bind(), replacementPort,
                            previous.lease(), previous.limits())));
            plant.start();
            assert available(previous.port()) && !available(replacementPort);
            assert gateway.admitting() && plant.reassess().status() == OperationalStatusEnum.INITIALISING;
            assert node.getOperationalState().equals(controller.getOperationalState());
            System.out.println("PASS independent Workshop and controller updates, missing required Role inhibits readiness");
            assert initial.equals(plant.getComponentInstance());
            assert node.getComponentInstance().equals(workshop);
            assert node.getLifecycleState() == LifecycleStateEnum.STARTED;
            for (var domain : MeshDomainEnum.values()) {
                assert ids.remove(container.select(MeshPort.class, new Slot(domain)).get().getComponentInstance());
                assert ids.remove(container.select(GatewayPort.class, new Slot(domain)).get().getComponentInstance());
            }
            assert ids.isEmpty();
            plant.shutdown();
            assert node.getLifecycleState() == LifecycleStateEnum.SHUTDOWN;
            assert available(replacementPort) && plant.getUnconfirmedShutdownSteps().isEmpty();
            System.out.println("PASS STOPPED plant, router and listener updates, changed bound port, stable identities, release");
        }
    }
}
