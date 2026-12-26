/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fhirfactory.harmonia.mechane.foundation.components.ProcessingPlant;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.MeshManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.ProcessingPlantConfigurationLoader;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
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
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshDiscovery;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshWellbeing;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Gateway;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;

/** Bounded live CDI lifecycle and release checks run by the engineering evidence driver. */
public final class LifecycleProbe {
    private static final MeshDomainEnum AUDIT = MeshDomainEnum.AUDIT;
    private static final BridgeFixture.Slot SLOT = new BridgeFixture.Slot(AUDIT);

    /** Ordinary plant using the same local fixture file but only the Node deployment. */
    @ApplicationScoped
    @Typed(Plant.class)
    public static class OrdinaryPlant extends ProcessingPlant<MeshBridgeConfiguration> implements Plant {
        @Inject
        OrdinaryPlant(ProcessingPlantConfigurationLoader<MeshBridgeConfiguration> loader,
                ConfigurationServer.Plant<MeshBridgeConfiguration> server, ComponentRegistry.Plant registry) {
            super(loader, server, registry);
        }
        protected Topic specifyComponentConcept() { return Topic.fromCanonicalName("Concept=Ordinary"); }
        protected Optional<Topic> specifyComponentName() { return Optional.empty(); }
        protected void applyConfiguration(MeshBridgeConfiguration settings) {}
        protected void initialiseProcessingPlantInheritor() {}
        protected void startProcessingPlantInheritor() {}
        protected void stopProcessingPlantInheritor() {}
        protected void shutdownProcessingPlantInheritor() {}
    }

    public interface Plant {
        void start();
        void shutdown();
    }

    private static WeldContainer launch(boolean bridge) {
        var weld = new Weld().disableDiscovery().addBeanClasses(BridgeFixture.class, MeshNode.class, MeshNodeController.class)
                .addBeanClasses(EndpointDomainBinding.class.getDeclaredClasses());
        if (bridge) {
            weld.addBeanClasses(MeshBridge.class, MeshBridgeController.class)
                    .addBeanClasses(RepeaterDomainBinding.class.getDeclaredClasses())
                    .addBeanClasses(GatewayDomainBinding.class.getDeclaredClasses());
        } else weld.addBeanClass(OrdinaryPlant.class);
        var container = weld.initialize();
        var selected = container.getBeanManager().getBeans(MeshManagement.class);
        assert selected.size() == 1;
        assert selected.iterator().next().getBeanClass() == MeshNode.class;
        assert container.select(MeshNode.class).isUnsatisfied();
        container.select(BridgeFixture.class).get().ordinary = !bridge;
        selected = container.getBeanManager().getBeans(MeshDiscovery.class, Any.Literal.INSTANCE);
        assert selected.size() == 1;
        assert selected.iterator().next().getBeanClass()
                == (bridge ? MeshBridgeController.class : MeshNodeController.class);
        System.out.println("PASS selected " + selected.iterator().next().getBeanClass().getSimpleName());
        return container;
    }

    /** Follow the fixture registry, independent of Java references and start order. */
    private static void topology(WeldContainer host, int siblings) {
        var registry = host.select(BridgeFixture.class).get();
        var node = host.select(MeshWellbeing.class).get();
        var controller = host.select(MeshDiscovery.class, Any.Literal.INSTANCE).get();
        var id = node.getComponentInstance();
        assert registry.concepts.get(id).toString().equals("Concept=MeshNode");
        assert node.getParentInstance().orElseThrow().equals(registry.parents.get(id));
        assert registry.parents.values().stream().filter(id::equals).count() == siblings;
        assert registry.registrations() == siblings + 2;
        assert node.getLifecycleState() == LifecycleStateEnum.STARTED;
        assert node.getOperationalState().equals(controller.getOperationalState());
        assert node.events().count("ASSESSED") > 0;
        System.out.println("PASS MeshNode " + id + " parent " + node.getParentInstance().orElseThrow()
                + " siblings " + siblings + " assessment " + node.getOperationalState().status());
    }

    /** Configure the Bridge to require another native participant on Audit only. */
    private static MeshControllerConfiguration required(MeshControllerConfiguration original) {
        var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
        for (var d : MeshDomainEnum.values()) policies.put(d.getId(), original.policy(d.getId()));
        var audit = policies.get(AUDIT.getId());
        var requirements = new MeshDiscoveryConfiguration.Requirements(2, Map.of(BridgeFixture.role("Bridge", AUDIT), 2));
        policies.put(AUDIT.getId(), new MeshDiscoveryConfiguration(audit.getComponentRole(), audit.owners(),
                audit.bridges(), audit.delegated(), requirements));
        return new MeshControllerConfiguration(original.getComponentRole(), policies, original.assessment());
    }

    private static void await(BridgePlant plant, OperationalStatusEnum expected) throws Exception {
        long end = System.nanoTime() + 8_000_000_000L;
        while (plant.reassess().status() != expected) {
            if (System.nanoTime() >= end) throw new AssertionError("Missing " + expected);
            Thread.sleep(50);
        }
        System.out.println("PASS Bridge " + plant.getLifecycleState() + " assessed " + expected);
    }

    /** Both containers use real mTLS channels. The ordinary plant owns no local routers. */
    private static void remote(BridgePlant bridge) throws Exception {
        await(bridge, OperationalStatusEnum.INITIALISING);
        BridgeFixture.name = "b1";
        try (var ordinary = launch(false)) {
            var plant = ordinary.select(Plant.class).get();
            plant.start();
            topology(ordinary, 7);
            for (var domain : MeshDomainEnum.values()) {
                var endpoint = ordinary.select(MeshPort.class, new BridgeFixture.Slot(domain)).get();
                assert endpoint.ready() && endpoint.members() >= 2;
                endpoint.announce();
            }
            await(bridge, OperationalStatusEnum.DEGRADED);
            var audit = ordinary.select(MeshPort.class, SLOT).get();
            audit.stop();
            await(bridge, OperationalStatusEnum.FAILED);
            audit.start();
            audit.announce();
            await(bridge, OperationalStatusEnum.DEGRADED);
            plant.shutdown();
            assert ordinary.select(BridgeFixture.class).get().registrations() == 0;
        }
    }

    /** Retain references to actual transport workers before release and check for late workers too. */
    private static Set<Thread> workers() {
        var result = new HashSet<Thread>();
        Thread.getAllStackTraces().forEach((thread, stack) -> {
            if (thread == Thread.currentThread()) return;
            if (thread.getName().startsWith("XNIO-") || Arrays.stream(stack).anyMatch(frame ->
                    frame.getClassName().startsWith("org.jgroups.")
                    || frame.getClassName().startsWith("org.xnio."))) result.add(thread);
        });
        return result;
    }

    private static void terminated(Set<Thread> before) throws Exception {
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (before.stream().anyMatch(Thread::isAlive) || !workers().isEmpty()) {
            if (System.nanoTime() > deadline) throw new AssertionError("Remaining workers " + workers());
            Thread.sleep(25);
        }
        System.out.println("PASS terminated " + before.size() + " captured workers, zero live transport stacks");
    }

    public static void main(String[] args) throws Exception {
        BridgeFixture.name = "b0";
        BridgeFixture.ports = Arrays.stream(args).skip(1).mapToInt(Integer::parseInt).toArray();
        var mode = args[0];
        System.out.println("CASE " + mode);
        try (var host = launch(true); var collision = new ServerSocket()) {
            var fixture = host.select(BridgeFixture.class).get();
            var plant = host.select(BridgePlant.class).get();
            var endpoint = host.select(MeshPort.class, SLOT).get();
            var gateway = host.select(GatewayPort.class, SLOT).get();
            var router = host.select(RouterPort.class, SLOT).get();
            if (mode.equals("remote")) fixture.policy = LifecycleProbe::required;
            if (mode.equals("bind"))
                collision.bind(new InetSocketAddress("127.0.0.1", BridgeFixture.ports[10]));
            fixture.selection = cfg -> {
                if (cfg.domain().equals(AUDIT.getId())) {
                    if (mode.equals("init") && cfg.settings() instanceof Gateway)
                        throw new IllegalArgumentException("injected selection failure");
                    if (mode.equals("join") && cfg.settings() instanceof Endpoint e)
                        return new MeshConfiguration(cfg.getComponentRole(), cfg.domain(),
                                new Endpoint(e.identity(), e.admission(), e.bind(), e.cluster(),
                                        List.of("127.0.0.1[" + BridgeFixture.ports[36] + "]"),
                                        e.plantInstance(), e.timeout(), e.lifetime(), e.lease(), e.limits()));
                }
                return cfg;
            };
            fixture.beforePlantStarted = () -> {
                assert gateway.listening() && !gateway.admitting();
                System.out.println("PASS bound listener denies admission while plant starting");
            };
            var trace = new ArrayList<String>();
            fixture.observation = (id, state) -> {
                if (state.status() == OperationalStatusEnum.OPERATIONAL || state.status() == OperationalStatusEnum.DEGRADED)
                    trace.add(id.toString());
            };
            try {
                plant.start();
                if (!mode.equals("remote") && !mode.equals("release")) throw new AssertionError("False start");
            } catch (RuntimeException failure) {
                Throwable root = failure;
                while (root.getCause() != null) root = root.getCause();
                System.out.println("Failure " + root.getClass().getName() + " " + root.getMessage());
                switch (mode) {
                    case "init" -> { assert root.getMessage().equals("injected selection failure"); }
                    case "join" -> { assert root.getMessage().equals("No authenticated router"); }
                    case "bind" -> { assert root instanceof java.net.BindException; }
                    default -> throw failure;
                }
                if (!mode.equals("init")) {
                    assert plant.getLifecycleState() == LifecycleStateEnum.FAILED;
                    plant.shutdown();
                    assert plant.getLifecycleState() == LifecycleStateEnum.SHUTDOWN;
                }
                assert fixture.registrations() == 0 : fixture.registrations();
                terminated(Set.of());
                System.out.println("PASS partial failure, no residual registrations");
                return;
            }
            topology(host, 19);
            assert gateway.admitting();
            assert trace.size() >= 18;
            for (int index = 0; index < 6; index++) {
                assert trace.get(index).startsWith("Role=Repeater");
                assert trace.get(6 + index).startsWith("Concept=MeshNodeEndpoint.");
                assert trace.get(12 + index).startsWith("Concept=MeshWebSocketGateway.");
            }
            assert trace.get(10).equals(endpoint.getComponentInstance().toString());
            assert trace.get(16).equals(gateway.getComponentInstance().toString());
            System.out.println("START " + trace);
            if (mode.equals("remote")) remote(plant);
            else await(plant, OperationalStatusEnum.DEGRADED);
            var node = host.select(MeshWellbeing.class).get();
            assert node.getOperationalState().equals(host.select(MeshDiscovery.class, Any.Literal.INSTANCE)
                    .get().getOperationalState());
            var workers = workers();
            assert !workers.isEmpty();
            fixture.beforeMoiraiRelease = () -> {
                assert endpoint.ready() && gateway.listening() && router.listening() && !gateway.admitting();
                assert node.getLifecycleState() == LifecycleStateEnum.STARTED;
                endpoint.announce();
                System.out.println("PASS stage 06 live native announcement and open listeners");
            };
            var listenerId = gateway.getComponentInstance();
            var endpointId = endpoint.getComponentInstance();
            var first = new IllegalStateException("gateway release confirmation");
            var next = new IllegalStateException("endpoint release confirmation");
            fixture.observation = (id, state) -> {
                if (state.status() != OperationalStatusEnum.STOPPED) return;
                assert fixture.threadsClosed;
                System.out.println("STAGE 07 " + id);
                if (mode.equals("release")) {
                    if (id.equals(listenerId)) throw first;
                    if (id.equals(endpointId)) throw next;
                }
            };
            try {
                plant.shutdown();
                assert mode.equals("remote");
            } catch (IllegalStateException failure) {
                assert failure == first && Arrays.asList(first.getSuppressed()).contains(next);
                assert plant.getUnconfirmedShutdownSteps().equals(List.of(ShutdownStepEnum.MESH));
                assert plant.getLifecycleState() == LifecycleStateEnum.FAILED;
                System.out.println("PASS primary and suppressed release failures, MESH unconfirmed");
            }
            assert fixture.threadsClosed && fixture.registrations() == 0;
            terminated(workers);
        }
    }
}
