/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ComponentObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.mechane.foundation.services.AuditForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.CamelEngineManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.LocalLogger;
import net.fhirfactory.harmonia.mechane.foundation.services.LogForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.MeshManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.MetricsBroker;
import net.fhirfactory.harmonia.mechane.foundation.services.PetasosConnectivity;
import net.fhirfactory.harmonia.mechane.foundation.services.PolicyDecisionPoint;
import net.fhirfactory.harmonia.mechane.foundation.services.ProcessingPlantConfigurationLoader;
import net.fhirfactory.harmonia.mechane.foundation.services.PublicationManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.SubscriptionManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.ThreadManagement;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;

import static org.junit.jupiter.api.Assertions.*;

/** Local CDI bindings with no Central, Satellite, executor, broker or network dependencies. */
@Singleton
class PlantFixture implements ProcessingPlantConfigurationLoader<ProcessingPlantConfiguration>,
        ConfigurationServer.Plant<ProcessingPlantConfiguration>, ComponentRegistry.Plant, LocalLogger {
    static final Topic CONCEPT = Topic.fromCanonicalName("Concept=Plant");
    static final Topic NAME = Topic.fromCanonicalName("Name=East");
    static final Topic ROLE = Topic.fromCanonicalName("Role=Receiver");
    static final Topic REQUIRED = Topic.fromCanonicalName("Concept=Workshop");
    static final ComponentObservation READY = new ComponentObservation(LifecycleStateEnum.STARTED,
            new OperationalState(OperationalStatusEnum.OPERATIONAL));

    final List<String> events = new ArrayList<>();
    final Map<String, RuntimeException> faults = new HashMap<>();
    ProcessingPlantConfiguration input = new ProcessingPlantConfiguration(ROLE, List.of(REQUIRED));
    ProcessingPlantConfiguration managed;
    List<ComponentObservation> observations = List.of(READY);
    boolean reconciled = true;
    boolean grant = true;
    Topic registered;
    TestPlant plant;

    /** Each named operation may fail independently, including diagnostic delivery. */
    void event(String name) {
        events.add(name);
        if (faults.containsKey(name)) throw faults.get(name);
    }

    RuntimeException fail(String name) {
        var failure = new IllegalStateException("sensitive-provider-marker");
        faults.put(name, failure);
        return failure;
    }

    public ProcessingPlantConfiguration load(Topic concept, Optional<Topic> name) {
        assertSame(CONCEPT, concept);
        assertEquals(Optional.of(NAME), name);
        event("load");
        return input;
    }

    public void initialConfigurationBootstrap(ProcessingPlantConfiguration initial) {
        assertSame(input, initial);
        event("bootstrap");
        managed = initial;
    }

    public ProcessingPlantConfiguration resolve(Topic concept, Optional<Topic> name) {
        assertSame(CONCEPT, concept);
        assertEquals(Optional.of(NAME), name);
        event("resolve");
        return managed;
    }

    public boolean configurationReconciliation(ProcessingPlantConfiguration effective) {
        assertSame(plant.getConfiguration(), effective);
        event("reconcile");
        return reconciled;
    }

    public void establishLocalRegistry(ProcessingPlantConfiguration configuration) {
        assertSame(managed, configuration);
        event("registry");
    }

    public void register(Topic concept, Topic role, Topic instance, OperationalState state) {
        assertSame(CONCEPT, concept);
        assertSame(ROLE, role);
        assertEquals(ROLE, instance.getParent());
        assertEquals(OperationalStatusEnum.UNKNOWN, state.status());
        assertNull(registered);
        event("register");
        registered = instance;
    }

    public void report(Topic instance, OperationalState state) {
        assertSame(registered, instance);
        event("report." + state.status());
    }

    public Optional<Topic> parentOf(Topic instance) {
        assertSame(registered, instance);
        event("parent");
        return Optional.empty();
    }

    public List<ComponentObservation> observe(Topic instance, Topic concept) {
        assertSame(registered, instance);
        assertEquals(REQUIRED, concept);
        event("observe");
        return observations;
    }

    public void withdraw(Topic instance) {
        assertSame(registered, instance);
        event("withdraw");
        registered = null;
    }

    public void requireAvailable() { event("local.ready"); }
    public void reportShutdownFailure(ShutdownStepEnum step) { event("local." + step); }

    /** Test-only common recording for otherwise distinct capabilities. */
    abstract class Recording {
        final String label;

        Recording(String label) { this.label = label; }

        public void initialise(ProcessingPlantConfiguration settings) {
            assertSame(managed, settings);
            event(label + ".init");
        }

        public void start() { event(label + ".start"); }
        public void stop() { event(label + ".stop"); }
        public void shutdown() { event(label + ".release"); }
    }

    class Threads extends Recording implements ThreadManagement, ThreadManagement.Control {
        public Control bindPlant(MechaneSoftwareComponent.ComponentCredential root, MetricsBroker metrics, PolicyDecisionPoint policy) {
            assertTrue(root.isPlant());
            assertSame(registered, root.instance());
            return this;
        }
        public Executions forComponent(MechaneSoftwareComponent.ComponentCredential caller) {
            throw new UnsupportedOperationException("Recording lifecycle only");
        }
        public void detachMetrics() { event("threads.detach"); }
        Threads() { super("threads"); }
    }

    class Metrics extends Recording implements MetricsBroker {
        Metrics() { super("metrics"); }
        public void observeExecutor(ExecutorObservation sample) { event("executor.sample"); }
        public void observeExecution(ExecutionObservation sample) { event("execution.sample"); }
    }

    class Audit extends Recording implements AuditForwarder {
        Audit() { super("audit"); }
    }

    class Echo extends Recording implements LogForwarder {
        Echo() { super("echo"); }
        public void reportShutdownFailure(ShutdownStepEnum step) { event("echo." + step); }
    }

    class Policy extends Recording implements PolicyDecisionPoint {
        Policy() { super("policy"); }
        public boolean permitsStartup(Topic instance, ProcessingPlantConfiguration settings) {
            assertSame(registered, instance);
            assertSame(plant.getConfiguration(), settings);
            event("permit");
            return grant;
        }
    }

    class Publications extends Recording implements PublicationManagement {
        Publications() { super("pub"); }
    }

    class Subscriptions extends Recording implements SubscriptionManagement {
        Subscriptions() { super("sub"); }
    }

    class Petasos extends Recording implements PetasosConnectivity {
        Petasos() { super("petasos"); }
    }

    class Camel extends Recording implements CamelEngineManagement<String> {
        private boolean prepared;
        private boolean route;
        private boolean instrumented;

        Camel() { super("camel"); }

        @Override
        public void initialise(ProcessingPlantConfiguration settings) {
            super.initialise(settings);
            prepared = true;
        }

        public void registerRoute(String definition) {
            assertTrue(prepared);
            event("route");
            route = true;
        }

        public void activateRouteInstrumentation() {
            assertTrue(route);
            event("instrument");
            instrumented = true;
        }

        @Override
        public void start() {
            assertTrue(instrumented);
            super.start();
        }

        @Override
        public void stop() {
            instrumented = false;
            super.stop();
        }
    }

    @Produces MeshManagement mesh() {
        return new MeshManagement() {
            public void initialise() { event("mesh.init"); }
            public void start() { event("mesh.start"); }
            public void stop() { event("mesh.stop"); }
            public void shutdown() { event("mesh.release"); }
        };
    }

    @Produces ThreadManagement threads() { return new Threads(); }
    @Produces MetricsBroker metrics() { return new Metrics(); }
    @Produces AuditForwarder audit() { return new Audit(); }
    @Produces LogForwarder logging() { return new Echo(); }
    @Produces PolicyDecisionPoint policy() { return new Policy(); }

    /** Optional bindings can be omitted entirely from the test container. */
    @Dependent
    static class OptionalProviders {
        @Inject PlantFixture fixture;

        @Produces PublicationManagement publications() {
            fixture.event("bind.pub");
            return fixture.new Publications();
        }

        @Produces SubscriptionManagement subscriptions() {
            fixture.event("bind.sub");
            return fixture.new Subscriptions();
        }

        @Produces PetasosConnectivity petasos() {
            fixture.event("bind.petasos");
            return fixture.new Petasos();
        }

        @Produces @Singleton CamelEngineManagement<String> camel() {
            fixture.event("bind.camel");
            return fixture.new Camel();
        }
    }

    /** Example application serving a configuration capability through a normal-scoped proxy. */
    @ApplicationScoped
    @Typed(ConfigurationServer.class)
    static class TestPlant extends ProcessingPlant<ProcessingPlantConfiguration>
            implements ConfigurationServer<SoftwareComponentConfiguration> {
        @Inject jakarta.enterprise.inject.Instance<CamelEngineManagement<String>> routes;
        @Inject PlantFixture fixture;

        @Inject
        TestPlant(ProcessingPlantConfigurationLoader<ProcessingPlantConfiguration> loader,
                ConfigurationServer.Plant<ProcessingPlantConfiguration> server, ComponentRegistry.Plant registry) {
            super(loader, server, registry);
        }

        protected Topic specifyComponentConcept() { return CONCEPT; }
        protected Optional<Topic> specifyComponentName() { return Optional.of(NAME); }
        protected void applyConfiguration(ProcessingPlantConfiguration proposed) {
            fixture.plant = this;
            assertSame(ROLE, getComponentRole());
            fixture.event("apply");
        }

        protected void initialiseProcessingPlantInheritor() {
            assertSame(getComponentInstance(), fixture.registered);
            fixture.event("app.init");
            if (getConfiguration().getParticipation().camel()) routes.get().registerRoute("intake");
        }

        protected void startProcessingPlantInheritor() { fixture.event("app.start"); }
        protected void stopProcessingPlantInheritor() { fixture.event("app.stop"); }
        protected void shutdownProcessingPlantInheritor() { fixture.event("app.release"); }

        public SoftwareComponentConfiguration resolve(Topic concept, Optional<Topic> name) {
            return getConfiguration();
        }
    }

    @Dependent
    static class Client {
        @Inject ConfigurationServer<SoftwareComponentConfiguration> application;
    }
}
