/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.util.AnnotationLiteral;
import jakarta.inject.Singleton;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ComponentObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.mechane.foundation.services.AuditForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.LocalLogger;
import net.fhirfactory.harmonia.mechane.foundation.services.LogForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.MetricsBroker;
import net.fhirfactory.harmonia.mechane.foundation.services.PolicyDecisionPoint;
import net.fhirfactory.harmonia.mechane.foundation.services.ProcessingPlantConfigurationLoader;
import net.fhirfactory.harmonia.mechane.foundation.services.ThreadManagement;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridge;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshBridgeController;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.GatewayDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.internal.configuration.RepeaterDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.BridgePlant;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.GatewayPort;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNode;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeController;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.configuration.EndpointDomainBinding;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshBootstrap;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration.Binding;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Admission;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Identity;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshLimits;
import net.fhirfactory.harmonia.model.configuration.MeshNames;
import net.fhirfactory.harmonia.model.configuration.MeshNodeConfiguration;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;

import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ASSESSMENT;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.CONTROL;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.HOST;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ROOT;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ROUTER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.WORKER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.topic;

/** Local-only Weld services. No provider runs an executor or contacts a remote service. */
@Singleton
public class BridgeFixture
        implements ComponentRegistry.Plant, MeshBootstrap,
                ConfigurationServer.Plant<MeshBridgeConfiguration>,
                ProcessingPlantConfigurationLoader<MeshBridgeConfiguration>,
                ThreadManagement,
                MetricsBroker,
                LogForwarder,
                AuditForwarder,
                PolicyDecisionPoint,
                LocalLogger {
    static final class Slot extends AnnotationLiteral<MeshDomain> implements MeshDomain {
        private final MeshDomainEnum domain;
        Slot(MeshDomainEnum domain) { this.domain = domain; }
        public MeshDomainEnum value() { return domain; }
    }

    static final Topic PY = topic("Python");
    static int[] ports;
    static String name;
    private MeshBridgeConfiguration config;
    private final Set<Topic> live = new HashSet<>();
    boolean threadsClosed;

    // Test-only observation and fault injection at the existing local service boundaries.
    Runnable beforePlantStarted = () -> {};
    Runnable beforeMoiraiRelease = () -> {};
    BiConsumer<Topic, OperationalState> observation = (id, state) -> {};
    UnaryOperator<MeshControllerConfiguration> policy = settings -> settings;
    UnaryOperator<MeshConfiguration> selection = settings -> settings;

    int registrations() { return live.size(); }

    static Topic role(String prefix, MeshDomainEnum d) {
        return Topic.fromCanonicalName("Concept=MeshNodeEndpoint.Role=" + prefix + d.ordinal());
    }

    static MeshDiscoveryConfiguration discovery(MeshDomainEnum d) {
        return new MeshDiscoveryConfiguration(
                CONTROL,
                Map.of(role("Bridge", d), ROUTER, role("Java", d), WORKER, role("Python", d), PY),
                Map.of(role("Bridge", d), Topic.fromCanonicalName("Concept=MeshWebSocketGateway.Role=Socket" + d.ordinal())),
                Set.of(role("Python", d)));
    }

    static List<String> routers(MeshDomainEnum d) {
        var result = new ArrayList<String>();
        for (int i = d.ordinal(); i < ports.length; i += 12)
            result.add(HOST + "[" + ports[i] + "]");
        return result;
    }

    static Identity id(String file, Topic local, Set<Topic> peers) {
        return new Identity(
                local,
                ROOT.resolve(file + ".p12"),
                ROOT.resolve("pass"),
                ROOT.resolve("ca.pem"),
                peers);
    }

    static Admission group(MeshDomainEnum d) {
        return new Admission(
                ROOT.resolve("group.p12"),
                ROOT.resolve("pass"),
                ROOT.resolve("token" + d.ordinal()));
    }

    public MeshBridgeConfiguration load(Topic kind, Optional<Topic> selector) {
        var domains = new HashMap<Topic, Binding>();
        for (var d : MeshDomainEnum.values()) {
            int index = Integer.parseInt(name.substring(1)) * 12 + d.ordinal();
            domains.put(
                    d.getId(),
                    new Binding(
                            d.getId().toString(),
                            routers(d),
                            group(d),
                            role("Bridge", d),
                            topic("Repeater" + d.ordinal()),
                            new Repeater(
                                    id(name, ROUTER, Set.of(ROUTER, WORKER)), HOST, ports[index], 128),
                            ports[index + 6],
                            Set.of(PY),
                            discovery(d),
                            Duration.ofSeconds(30),
                            new MeshBridgeConfiguration.Names(topic("Endpoint"+index),
                                    topic("Router"+index), topic("Socket"+index)),
                            Duration.ofSeconds(3), Duration.ofSeconds(5),
                            new MeshLimits.Native(400, 3, 1500, Duration.ofSeconds(4), 128,
                                    MeshLimits.Frames.STANDARD),
                            new MeshLimits.Web(1, 3, 3000, 128, 5000, 60000,
                                    MeshLimits.Frames.STANDARD)));
        }
        return new MeshBridgeConfiguration(
                id(name, ROUTER, Set.of(ROUTER)), domains, topic("LocalMesh"), CONTROL, ASSESSMENT, Optional.empty());
    }

    private Topic plantInstance;
    private Topic workshopInstance;
    private MeshNodeConfiguration node;
    boolean ordinary;
    final Map<Topic, Topic> parents = new HashMap<>();
    final Map<Topic, Topic> concepts = new HashMap<>();

    @Produces
    ConfigurationServer<MeshNodeConfiguration> workshop() {
        return (concept, name) -> {
            if (!concept.toString().equals("Concept=MeshNode") || name.isPresent())
                throw new AssertionError("Wrong Workshop selector");
            return node;
        };
    }
    private final Set<List<Topic>> selections = new HashSet<>();

    public MeshNames names(Topic concept) {
        return config.names(concept);
    }

    static MeshControllerConfiguration controllerPolicy() {
        var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
        for (var domain : MeshDomainEnum.values()) policies.put(domain.getId(), discovery(domain));
        return new MeshControllerConfiguration(CONTROL, policies, ASSESSMENT);
    }

    @Produces
    ConfigurationServer<MeshControllerConfiguration> controller() {
        return (concept, selector) -> {
            if (!concept.toString().equals("Concept=MeshNodeController") || selector.isPresent()) {
                throw new AssertionError("Wrong controller selection");
            }
            return policy.apply(config.controller());
        };
    }

    @Produces
    ConfigurationServer<MeshConfiguration> components() {
        return (concept, selector) -> {
            var selected = selector.orElseThrow();
            if (!selections.add(List.of(concept, selected))) throw new AssertionError("Duplicate selection");
            return selection.apply(config.resolve(concept, selected, plantInstance));
        };
    }

    public void initialConfigurationBootstrap(MeshBridgeConfiguration c) {
        config = c;
        var declared = c.node();
        node = ordinary ? new MeshNodeConfiguration(declared.getComponentRole(), declared.plantRole(),
                declared.controllerRole(), declared.endpoints(), Map.of(), Map.of()) : declared;
    }

    public MeshBridgeConfiguration resolve(Topic k, Optional<Topic> n) {
        if (!k.equals(Topic.fromCanonicalName(ordinary ? "Concept=Ordinary" : "Concept=MeshBridge")) || n.isPresent()) {
            throw new IllegalArgumentException("Unknown plant selection");
        }
        return config;
    }

    public boolean configurationReconciliation(MeshBridgeConfiguration c) {
        return config.sameAllocation((MeshBridgeConfiguration) c);
    }

    public void establishLocalRegistry(ProcessingPlantConfiguration c) {}

    public synchronized void register(Topic c, Topic r, Topic i, OperationalState s) {
        // This fixture is the single local Kybernetes registry in this deployment.
        switch (c.toString()) {
            case "Concept=MeshBridge", "Concept=Ordinary" -> {
                if (!r.equals(node.plantRole())) throw new AssertionError();
                plantInstance = i;
            }
            case "Concept=MeshNode" -> {
                if (!r.equals(node.getComponentRole()) || !live.contains(plantInstance)) throw new AssertionError();
                parents.put(i, plantInstance);
                workshopInstance = i;
            }
            default -> {
                boolean assigned = switch (c.toString()) {
                    case "Concept=MeshNodeController" -> r.equals(node.controllerRole());
                    case "Concept=MeshNodeEndpoint" -> node.endpoints().containsValue(r);
                    case "Concept=MeshRepeater" -> node.repeaters().containsValue(r);
                    case "Concept=MeshWebSocketGateway" -> node.gateways().containsValue(r);
                    default -> false;
                };
                if (!assigned || !live.contains(workshopInstance)) throw new AssertionError();
                parents.put(i, workshopInstance);
            }
        }
        concepts.put(i, c);
        if (!live.add(i)) throw new AssertionError();
    }

    public synchronized void report(Topic i, OperationalState s) {
        if (!live.contains(i)) throw new AssertionError();
        observation.accept(i, s);
    }

    public synchronized void withdraw(Topic i) {
        parents.remove(i);
        concepts.remove(i);
        if (!live.remove(i)) throw new AssertionError();
    }

    public Optional<Topic> parentOf(Topic i) {
        if (!live.contains(i)) throw new IllegalStateException("Missing registration");
        return Optional.ofNullable(parents.get(i));
    }

    public List<ComponentObservation> observe(Topic p, Topic c) {
        return List.of();
    }

    public void requireAvailable() {}

    public void reportShutdownFailure(ShutdownStepEnum step) {
        System.err.println(step);
    }

    public boolean permitsStartup(Topic i, ProcessingPlantConfiguration c) {
        return config.sameAllocation((MeshBridgeConfiguration) c);
    }

    public void observeExecutor(ExecutorObservation o) {}

    public void observeExecution(ExecutionObservation o) {}

    public void initialise(ProcessingPlantConfiguration c) {}

    public void start() { beforePlantStarted.run(); }

    public void stop() {}

    public void shutdown() {}

    public Executions forComponent(ComponentCredential c) {
        throw new UnsupportedOperationException();
    }

    public Control bindPlant(ComponentCredential c, MetricsBroker b, PolicyDecisionPoint p) {
        return new Control() {
            public void initialise(ProcessingPlantConfiguration s) {}

            public void start() {}

            public void stop() {}

            public void detachMetrics() {}

            public void shutdown() {
                beforeMoiraiRelease.run();
                threadsClosed = true;
            }
        };
    }

    /** Attribute local observations to this JVM and domain without asserting convergence. */
    private static void sample(WeldContainer host, BridgePlant plant) {
        System.err.println("Mesh assessment " + plant.reassess().status());
        for (var domain : MeshDomainEnum.values()) {
            var endpoint = host.select(MeshPort.class, new Slot(domain)).get();
            System.err.printf("SAMPLE pid=%d domain=%s links=%d view=%d status=%s%n",
                    ProcessHandle.current().pid(), domain.getId(), endpoint.connections(),
                    endpoint.members(), endpoint.getOperationalState().status());
        }
    }

    /** One JVM per plant. A separate mode hosts an ordinary Java peer. */
    public static void main(String[] args) throws Exception {
        name = args[0];
        ports = Arrays.stream(args[1].split(",")).mapToInt(Integer::parseInt).toArray();
        var input = new Scanner(System.in);
        if (name.equals("a")) {
            BridgePeer.run(input);
            return;
        }
        try (var container =
                new Weld()
                        .disableDiscovery()
                        .addBeanClasses(
                                BridgeFixture.class, MeshNode.class, MeshBridge.class, MeshBridgeController.class,
                                MeshNodeController.class)
                        .addBeanClasses(EndpointDomainBinding.class.getDeclaredClasses())
                        .addBeanClasses(RepeaterDomainBinding.class.getDeclaredClasses())
                        .addBeanClasses(GatewayDomainBinding.class.getDeclaredClasses())
                        .initialize()) {
            var services = container.select(BridgeFixture.class).get();
            var plant = container.select(BridgePlant.class).get();
            plant.start();
            if (services.live.size() != 21 || services.selections.size() != 18
                    || !container.select(MeshNodeController.class).isUnsatisfied()
                    || !container.select(MeshBridge.class).isUnsatisfied()) throw new AssertionError();
            var rebuilt = services.load(Topic.fromCanonicalName("Concept=MeshBridge"), Optional.empty());
            try {
                plant.updateConfiguration(rebuilt);
                throw new AssertionError("Running replacement accepted");
            } catch (IllegalStateException expected) {
                if (!services.config.sameAllocation(rebuilt)) throw new AssertionError();
            }
            System.err.println("PASS 21 registrations, 18 unique CDI selections, restricted types, live update rejected");
            sample(container, plant);
            System.out.println("@ready");
            while (input.hasNextLine()) {
                var cmd = input.nextLine();
                if (cmd.equals("stop")) break;
                String[] parts = cmd.split(" ");
                var gateway = container.select(GatewayPort.class, new Slot(MeshDomainEnum.values()[Integer.parseInt(parts[1])])).get();
                if (parts[0].equals("count")) {
                    System.out.println("@" + gateway.events().count(parts[2]));
                    continue;
                }
                if (parts[0].equals("down")) gateway.stop();
                else if (parts[0].equals("up")) gateway.start();
                System.out.println("@ok");
            }
            sample(container, plant);
            var identity = plant.getComponentInstance();
            plant.stop();
            plant.updateConfiguration(rebuilt);
            if (!identity.equals(plant.getComponentInstance())) throw new AssertionError();
            System.err.println("PASS reconstructed STOPPED plant snapshot and stable identity");
            plant.shutdown();
            if (!services.live.isEmpty()
                    || !services.threadsClosed
                    || !plant.getUnconfirmedShutdownSteps().isEmpty()) throw new AssertionError();
            System.err.println("RELEASED " + name);
        }
    }
}
