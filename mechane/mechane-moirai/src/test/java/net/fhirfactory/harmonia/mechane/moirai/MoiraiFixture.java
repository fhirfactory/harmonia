/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent;
import net.fhirfactory.harmonia.mechane.foundation.components.ProcessingPlant;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ComponentObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionDimensions;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.mechane.foundation.services.AuditForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.LocalLogger;
import net.fhirfactory.harmonia.mechane.foundation.services.LogForwarder;
import net.fhirfactory.harmonia.mechane.foundation.services.MeshManagement;
import net.fhirfactory.harmonia.mechane.foundation.services.MetricsBroker;
import net.fhirfactory.harmonia.mechane.foundation.services.PolicyDecisionPoint;
import net.fhirfactory.harmonia.mechane.foundation.services.ProcessingPlantConfigurationLoader;
import net.fhirfactory.harmonia.mechane.foundation.services.ThreadManagement;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionOperationEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.MoiraiConfiguration.Pool;
import net.fhirfactory.harmonia.model.configuration.MoiraiConfiguration;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

/** A real application-scoped plant and Moirai, with recording infrastructure at the CDI boundaries. */
abstract class MoiraiFixture {
    static final Topic ROLE = Topic.fromCanonicalName("Role=Receiver");
    static final Topic TASK = Topic.fromCanonicalName("Thread=Process");
    static final Topic CONCEPT = Topic.fromCanonicalName("Concept=Application");
    WeldContainer container;
    Host host;
    Plant plant;
    ThreadManagement.Executions access;
    ThreadManagement management;

    static Pool limits(boolean virtual, int concurrency, int pending) {
        return new Pool(virtual, concurrency, pending, Duration.ofMillis(100), Duration.ofSeconds(1), true);
    }

    void initialise(Pool primary, Pool activities) {
        container = new Weld().disableDiscovery().addBeanClasses(Moirai.class, Plant.class, Host.class,
                Policy.class, Echo.class, Audit.class).initialize();
        host = container.select(Host.class).get();
        host.settings = new ProcessingPlantConfiguration(ROLE, List.of(),
                new ProcessingPlantConfiguration.Participation(false, false, false, false),
                Optional.of(new MoiraiConfiguration(primary, activities)));
        container.select(Runnable.class).get().run();
        plant = host.plant;
        access = plant.access;
        management = container.select(ThreadManagement.class).get();
        assertTrue(container.select(Moirai.class).isUnsatisfied());
        assertEquals(LifecycleStateEnum.INITIALISED, plant.getLifecycleState());
    }

    void start() {
        initialise(limits(false, 1, 2), limits(true, 1, 1));
        plant.start();
    }

    @AfterEach
    void close() {
        if (container != null) container.close();
    }

    @ApplicationScoped
    @Typed(Runnable.class)
    static class Plant extends ProcessingPlant<ProcessingPlantConfiguration> implements Runnable {
        @Inject ThreadManagement management;
        @Inject Host host;
        ThreadManagement.Executions access;

        @Inject
        Plant(ProcessingPlantConfigurationLoader<ProcessingPlantConfiguration> loader,
              ConfigurationServer.Plant<ProcessingPlantConfiguration> server, ComponentRegistry.Plant registry) {
            super(loader, server, registry);
        }

        public void run() { host.plant = this; }
        protected Topic specifyComponentConcept() { return CONCEPT; }
        protected Optional<Topic> specifyComponentName() { return Optional.empty(); }
        protected void applyConfiguration(ProcessingPlantConfiguration configuration) {}
        protected void initialiseProcessingPlantInheritor() {
            access = management.forComponent(componentCredential());
        }
        protected void startProcessingPlantInheritor() {}
        protected void stopProcessingPlantInheritor() {}
        protected void shutdownProcessingPlantInheritor() { host.events.add("general"); }
        void operational() { setOperationalState(new OperationalState(OperationalStatusEnum.OPERATIONAL)); }
    }

    static class Worker extends MechaneSoftwareComponent<SoftwareComponentConfiguration> {
        Worker(ComponentRegistry registry) {
            super((concept, name) -> new SoftwareComponentConfiguration(ROLE), registry);
        }
        protected Topic specifyComponentConcept() { return CONCEPT; }
        protected Optional<Topic> specifyComponentName() { return Optional.empty(); }
        protected void applyConfiguration(SoftwareComponentConfiguration configuration) {}
        protected void initialiseComponent() {}
        protected void startComponent() {}
        protected void stopComponent() {}
        protected void shutdownComponent() {}
        ThreadManagement.Executions bind(ThreadManagement manager) {
            return manager.forComponent(componentCredential());
        }
    }

    @Singleton
    static class Host implements ProcessingPlantConfigurationLoader<ProcessingPlantConfiguration>,
            ConfigurationServer.Plant<ProcessingPlantConfiguration>, ComponentRegistry.Plant, MetricsBroker, LocalLogger {
        final List<String> events = new CopyOnWriteArrayList<>();
        final List<ExecutorObservation> pools = new CopyOnWriteArrayList<>();
        final List<ExecutionObservation> samples = new CopyOnWriteArrayList<>();
        final java.util.Map<ExecutionDimensions, Integer> totals = new java.util.concurrent.ConcurrentHashMap<>();
        final AtomicInteger late = new AtomicInteger();
        final List<ExecutionOperationEnum> decisions = new CopyOnWriteArrayList<>();
        final java.util.concurrent.CountDownLatch brokerRelease = new java.util.concurrent.CountDownLatch(1);
        volatile boolean brokerClosed;
        volatile boolean grant;
        volatile boolean unavailable;
        volatile boolean rejectMetrics;
        MoiraiFixture.Plant plant;
        ProcessingPlantConfiguration settings;

        public ProcessingPlantConfiguration load(Topic concept, Optional<Topic> name) { return settings; }
        public ProcessingPlantConfiguration resolve(Topic concept, Optional<Topic> name) { return settings; }
        public void initialConfigurationBootstrap(ProcessingPlantConfiguration initial) { assertSame(settings, initial); }
        public boolean configurationReconciliation(ProcessingPlantConfiguration effective) { return effective == settings; }
        public void establishLocalRegistry(ProcessingPlantConfiguration configuration) {}
        public void register(Topic concept, Topic role, Topic instance, OperationalState state) {}
        public void withdraw(Topic instance) { events.add("withdraw"); }
        public void report(Topic instance, OperationalState state) {}
        public Optional<Topic> parentOf(Topic instance) { return Optional.empty(); }
        public List<ComponentObservation> observe(Topic plant, Topic concept) { return List.of(); }
        public void requireAvailable() {}
        public void reportShutdownFailure(ShutdownStepEnum step) { events.add("local." + step); }
        public void initialise(ProcessingPlantConfiguration configuration) {}
        @Produces MeshManagement mesh() {
            return new MeshManagement() {
                public void initialise() {}
                public void start() {}
                public void stop() {}
                public void shutdown() { events.add("mesh.close"); }
            };
        }

        public void start() { events.add("metrics.start"); }
        public void stop() { events.add("metrics.stop"); }
        public void shutdown() { brokerClosed = true; events.add("metrics.close"); brokerRelease.countDown(); }
        public void observeExecutor(ExecutorObservation observation) {
            if (brokerClosed) late.incrementAndGet();
            if (rejectMetrics) throw new IllegalStateException("metrics unavailable");
            pools.add(observation);
        }
        public void observeExecution(ExecutionObservation observation) {
            if (brokerClosed) late.incrementAndGet();
            samples.add(observation);
            if (observation.completed() != null) totals.merge(observation.dimensions(), 1, Integer::sum);
        }
    }

    @Singleton
    static class Policy implements PolicyDecisionPoint {
        @Inject Host host;
        public void initialise(ProcessingPlantConfiguration configuration) {}
        public boolean permitsStartup(Topic plant, ProcessingPlantConfiguration settings) { return true; }
        public boolean permitsExecution(Topic caller, Topic owner, Topic execution, ExecutionOperationEnum operation) {
            assertNotEquals(caller, owner);
            host.decisions.add(operation);
            if (host.unavailable) throw new IllegalStateException("unavailable");
            return host.grant;
        }
        public void shutdown() { host.events.add("themis"); host.unavailable = true; }
    }

    @Singleton
    static class Echo implements LogForwarder {
        @Inject Host host;
        public void initialise(ProcessingPlantConfiguration configuration) {}
        public void shutdown() { host.events.add("echo"); }
        public void reportShutdownFailure(ShutdownStepEnum step) { host.events.add("echo." + step); }
    }

    @Singleton
    static class Audit implements AuditForwarder {
        @Inject Host host;
        public void initialise(ProcessingPlantConfiguration configuration) {}
        public void shutdown() { host.events.add("audit"); }
    }
}
