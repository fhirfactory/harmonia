/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Exercises orchestration against observable, plant-local test capabilities. */
@Timeout(8)
class MechaneSoftwareComponentTest {
    static final Topic CONCEPT = Topic.fromCanonicalName("Concept=Processor");
    static final Topic ROLE = Topic.fromCanonicalName("Role=Intake");
    static final Topic NAME = Topic.fromCanonicalName("Name=North");
    static final SoftwareComponentConfiguration INITIAL = new SoftwareComponentConfiguration(ROLE);
    private final Registry registry = new Registry();
    private final Component component = new Component((concept, name) -> {
        assertSame(CONCEPT, concept);
        assertEquals(Optional.of(NAME), name);
        return INITIAL;
    }, registry);

    static class Registry implements ComponentRegistry {
        Topic instance;
        Topic parent;
        OperationalState state;
        int registrations;
        int withdrawals;
        RuntimeException reportingFailure;
        RuntimeException registrationFailure;
        RuntimeException withdrawalFailure;

        public void register(Topic concept, Topic role, Topic instance, OperationalState state) {
            if (registrationFailure != null) throw registrationFailure;
            assertNull(this.instance);
            assertSame(CONCEPT, concept);
            assertSame(ROLE, role);
            assertEquals(role, instance.getParent());
            this.instance = instance;
            this.state = state;
            registrations++;
        }

        public void report(Topic instance, OperationalState state) {
            assertSame(this.instance, instance);
            if (reportingFailure != null) throw reportingFailure;
            this.state = state;
        }

        public Optional<Topic> parentOf(Topic instance) {
            assertSame(this.instance, instance);
            return Optional.ofNullable(parent);
        }

        public void withdraw(Topic instance) {
            assertSame(this.instance, instance);
            if (withdrawalFailure != null) throw withdrawalFailure;
            this.instance = null;
            withdrawals++;
        }
    }

    private static final class Component extends MechaneSoftwareComponent<SoftwareComponentConfiguration> {
        final List<LifecycleStateEnum> events = new ArrayList<>();
        final RuntimeException failure = new IllegalStateException("unsafe-marker");
        final Registry registry;
        LifecycleStateEnum failAt;
        boolean dynamic;
        Runnable onApply = () -> {};

        Component(ConfigurationServer<SoftwareComponentConfiguration> server, Registry registry) {
            super(server, registry);
            this.registry = registry;
        }

        protected Topic specifyComponentConcept() { return CONCEPT; }
        protected Optional<Topic> specifyComponentName() { return Optional.of(NAME); }
        public boolean supportsDynamicConfiguration() { return dynamic; }
        protected void applyConfiguration(SoftwareComponentConfiguration proposal) { onApply.run(); }

        protected void initialiseComponent() {
            assertSame(registry.instance, getComponentInstance());
            assertSame(INITIAL, getConfiguration());
            observe(INITIALISING);
        }

        protected void startComponent() { observe(STARTING); }
        protected void stopComponent() { observe(STOPPING); }
        protected void shutdownComponent() { observe(SHUTTING_DOWN); }

        private void observe(LifecycleStateEnum expected) {
            assertEquals(expected, getLifecycleState());
            events.add(expected);
            if (failAt == expected) throw failure;
        }
    }

    @Test
    void lifecycleRetainsMembershipIdentityAndSeparateHealth() {
        assertEquals(UNINITIALISED, component.getLifecycleState());
        assertEquals(OperationalStatusEnum.UNKNOWN, component.getOperationalState().status());
        assertThrows(IllegalStateException.class, component::getConfiguration);
        assertThrows(IllegalStateException.class, component::getParentInstance);
        assertThrows(IllegalStateException.class, component::start);
        assertThrows(IllegalStateException.class, component::stop);
        assertThrows(IllegalStateException.class, component::shutdown);
        component.initialise();
        component.initialise();
        assertEquals(INITIALISED, component.getLifecycleState());
        assertThrows(IllegalStateException.class, component::stop);
        Topic instance = component.getComponentInstance();
        assertSame(CONCEPT, component.getComponentConcept());
        assertSame(ROLE, component.getComponentRole());
        assertTrue(component.getParentInstance().isEmpty());
        registry.parent = NAME;
        assertEquals(Optional.of(NAME), component.getParentInstance());
        component.start();
        component.start();
        assertEquals(STARTED, component.getLifecycleState());
        assertThrows(IllegalStateException.class, component::initialise);
        var degraded = new OperationalState(OperationalStatusEnum.DEGRADED);
        component.setOperationalState(degraded);
        assertThrows(NullPointerException.class, () -> component.setOperationalState(null));
        assertSame(degraded, registry.state);
        component.stop();
        component.stop();
        assertEquals(STOPPED, component.getLifecycleState());
        component.start();
        assertSame(instance, component.getComponentInstance());
        assertSame(degraded, component.getOperationalState());
        component.shutdown();
        component.shutdown();
        assertEquals(SHUTDOWN, component.getLifecycleState());
        assertEquals(List.of(INITIALISING, STARTING, STOPPING, STARTING, STOPPING, SHUTTING_DOWN), component.events);
        assertEquals(1, registry.registrations);
        assertEquals(1, registry.withdrawals);
        assertThrows(IllegalStateException.class, component::start);
        assertThrows(IllegalStateException.class, () -> component.updateConfiguration(INITIAL));
    }

    @Test
    void replacementRequiresOptInExceptWhenStoppedAndPreservesIdentity() {
        var proposal = new SoftwareComponentConfiguration(ROLE);
        component.initialise();
        assertThrows(NullPointerException.class, () -> component.updateConfiguration(null));
        assertThrows(IllegalStateException.class, () -> component.updateConfiguration(proposal));
        component.start();
        assertThrows(IllegalStateException.class, () -> component.updateConfiguration(proposal));
        component.stop();
        assertThrows(IllegalArgumentException.class,
                () -> component.updateConfiguration(new SoftwareComponentConfiguration(NAME)));
        component.updateConfiguration(proposal);
        assertSame(proposal, component.getConfiguration());
        component.start();
        component.dynamic = true;
        component.onApply = () -> {
            assertSame(proposal, component.getConfiguration());
            assertThrows(IllegalStateException.class, component::stop);
            assertThrows(IllegalStateException.class, () -> component.updateConfiguration(INITIAL));
            throw component.failure;
        };
        assertSame(component.failure, assertThrows(RuntimeException.class, () -> component.updateConfiguration(INITIAL)));
        assertSame(proposal, component.getConfiguration());
        component.onApply = () -> {};
        component.updateConfiguration(INITIAL);
        assertSame(INITIAL, component.getConfiguration());
        component.shutdown();
    }

    @Test
    void readersSeeOldSnapshotWhileStopWaitsForReplacement() throws Exception {
        component.initialise();
        component.start();
        component.dynamic = true;
        var proposal = new SoftwareComponentConfiguration(ROLE);
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var stopping = new CountDownLatch(1);
        component.onApply = () -> {
            entered.countDown();
            try {
                assertTrue(release.await(4, TimeUnit.SECONDS));
            } catch (InterruptedException failure) {
                Thread.currentThread().interrupt();
                throw new AssertionError(failure);
            }
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var update = pool.submit(() -> component.updateConfiguration(proposal));
            assertTrue(entered.await(2, TimeUnit.SECONDS));
            var stop = pool.submit(() -> {
                stopping.countDown();
                component.stop();
            });
            try {
                assertTrue(stopping.await(2, TimeUnit.SECONDS));
                assertThrows(TimeoutException.class, () -> stop.get(1100, TimeUnit.MILLISECONDS));
                assertSame(INITIAL, component.getConfiguration());
                assertEquals(STARTED, component.getLifecycleState());
            } finally {
                release.countDown();
            }
            update.get(2, TimeUnit.SECONDS);
            stop.get(2, TimeUnit.SECONDS);
        }
        assertSame(proposal, component.getConfiguration());
        assertEquals(STOPPED, component.getLifecycleState());
        component.shutdown();
    }

    @ParameterizedTest
    @EnumSource(value = LifecycleStateEnum.class, names = {"INITIALISING", "STARTING", "STOPPING", "SHUTTING_DOWN"})
    void hookFailurePreservesPrimaryAndAllowsCleanup(LifecycleStateEnum phase) {
        component.failAt = phase;
        var failure = assertThrows(RuntimeException.class, () -> {
            component.initialise();
            component.start();
            component.stop();
            component.shutdown();
        });
        assertSame(component.failure, failure);
        assertEquals(FAILED, component.getLifecycleState());
        assertEquals(OperationalStatusEnum.FAILED, component.getOperationalState().status());
        assertSame(component.getOperationalState(), registry.state);
        assertFalse(component.getOperationalState().toString().contains("unsafe-marker"));
        assertThrows(IllegalStateException.class, component::initialise);
        assertThrows(IllegalStateException.class, component::start);
        assertThrows(IllegalStateException.class, () -> component.updateConfiguration(INITIAL));
        component.failAt = null;
        component.shutdown();
        assertEquals(SHUTDOWN, component.getLifecycleState());
        assertNull(registry.instance);
    }

    @Test
    void missingBootstrapDoesNotFabricateRegistrationOrReadiness() {
        var unavailable = new Component((concept, name) -> { throw component.failure; }, registry);
        assertSame(component.failure, assertThrows(RuntimeException.class, unavailable::initialise));
        assertThrows(IllegalStateException.class, unavailable::getComponentInstance);
        assertEquals(0, registry.registrations);
        assertEquals(FAILED, unavailable.getLifecycleState());
        unavailable.shutdown();
        assertEquals(0, registry.withdrawals);
    }

    @Test
    void reportingFailureCannotMaskAutomaticStopFailureOrPreventCleanup() {
        component.initialise();
        component.start();
        component.failAt = STOPPING;
        registry.reportingFailure = new IllegalStateException("registry unavailable");
        var failure = assertThrows(RuntimeException.class, component::shutdown);
        assertSame(component.failure, failure);
        assertSame(registry.reportingFailure, failure.getSuppressed()[0]);
        assertEquals(FAILED, component.getLifecycleState());
        assertEquals(SHUTTING_DOWN, component.events.getLast());
        assertEquals(1, registry.withdrawals);
    }

    @Test
    void rejectedRegistrationSkipsSpecialisedSetupAndWithdrawal() {
        registry.registrationFailure = component.failure;
        assertSame(component.failure, assertThrows(RuntimeException.class, component::initialise));
        assertTrue(component.events.isEmpty());
        assertEquals(FAILED, component.getLifecycleState());
        component.shutdown();
        assertEquals(0, registry.withdrawals);
    }

    @Test
    void explicitCleanupAfterWithdrawalFailureDoesNotRepeatSuccessfulResourceRelease() {
        component.initialise();
        registry.withdrawalFailure = component.failure;
        assertSame(component.failure, assertThrows(RuntimeException.class, component::shutdown));
        assertEquals(FAILED, component.getLifecycleState());
        assertEquals(OperationalStatusEnum.FAILED, registry.state.status());
        registry.withdrawalFailure = null;
        component.shutdown();
        assertEquals(List.of(INITIALISING, SHUTTING_DOWN), component.events);
        assertEquals(1, registry.withdrawals);
        assertEquals(SHUTDOWN, component.getLifecycleState());
    }

    @Test
    void initialApplyFailureLeavesNoPublishedConfiguration() {
        component.onApply = () -> {
            assertEquals(INITIALISING, component.getLifecycleState());
            assertSame(ROLE, component.getComponentRole());
            throw component.failure;
        };
        assertSame(component.failure, assertThrows(RuntimeException.class, component::initialise));
        assertEquals(FAILED, component.getLifecycleState());
        assertThrows(IllegalStateException.class, component::getConfiguration);
        assertEquals(0, registry.registrations);
        component.shutdown();
    }
}
