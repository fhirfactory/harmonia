/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import static net.fhirfactory.harmonia.mechane.foundation.components.PlantFixture.*;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ComponentObservation;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration.Participation;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Executes the real root lifecycle through injected test capabilities and a Weld client proxy. */
@Timeout(15)
class ProcessingPlantTest {
    private WeldContainer container;
    private PlantFixture fixture;
    private static final Participation ALL = new Participation(true, true, true, true);
    private static final Participation NONE = new Participation(false, false, false, false);
    private static final List<String> RELEASES = List.of("app.release", "petasos.release",
            "audit.release", "camel.release", "policy.release", "echo.release",
            "metrics.release", "threads.release", "sub.release", "pub.release", "mesh.release");

    private void prepare(boolean optionalBindings) {
        var weld = new Weld().disableDiscovery().addBeanClasses(PlantFixture.class, TestPlant.class, Client.class);
        if (optionalBindings) weld.addBeanClass(OptionalProviders.class);
        container = weld.initialize();
        fixture = container.select(PlantFixture.class).get();
    }

    private TestPlant bootstrap() {
        assertTrue(container.select(TestPlant.class).isUnsatisfied());
        var client = container.select(Client.class).get();
        assertSame(fixture.input, client.application.resolve(CONCEPT, Optional.of(NAME)));
        return fixture.plant;
    }

    private TestPlant configured(Participation participation) {
        fixture.input = new ProcessingPlantConfiguration(ROLE, List.of(REQUIRED), participation);
        return bootstrap();
    }

    @AfterEach
    void close() {
        if (container != null) container.close();
        container = null;
    }

    private List<String> releases() {
        return fixture.events.stream().filter(event -> event.endsWith(".release")).toList();
    }

    @Test
    void choreographyCannotBeOverridden() throws Exception {
        assertEquals(MechaneSoftwareComponent.class, ProcessingPlant.class.getSuperclass());
        for (String phase : List.of("initialise", "start", "stop", "shutdown")) {
            var hook = ProcessingPlant.class.getDeclaredMethod(phase + "Component");
            assertTrue(Modifier.isFinal(hook.getModifiers()));
            assertTrue(Modifier.isAbstract(ProcessingPlant.class
                    .getDeclaredMethod(phase + "ProcessingPlantInheritor").getModifiers()));
        }
    }

    @Test
    void localBootstrapNeedsNeitherRemoteReconciliationNorOperationalPermission() {
        prepare(true);
        fixture.reconciled = false;
        fixture.grant = false;
        TestPlant plant = bootstrap();
        assertEquals(LifecycleStateEnum.INITIALISED, plant.getLifecycleState());
        assertEquals(OperationalStatusEnum.UNKNOWN, plant.getOperationalState().status());
        assertSame(fixture.registered, plant.getComponentInstance());
        assertEquals(List.of("local.ready", "load", "bootstrap", "resolve", "registry", "apply", "register",
                "mesh.init", "metrics.init", "threads.init", "echo.init", "policy.init", "audit.init", "bind.camel",
                "camel.init", "app.init", "route"), fixture.events);
        assertTrue(plant.getParentInstance().isEmpty());
        assertTrue(fixture.events.contains("parent"));
        assertThrows(IllegalStateException.class, plant::start);
        assertFalse(fixture.events.contains("permit"));
        assertFalse(fixture.events.contains("app.start"));
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
    }

    @Test
    void restartRechecksReadinessAndRetainsRoutesAndIdentityThenCdiClosesInOrder() {
        prepare(true);
        var plant = configured(ALL);
        var id = plant.getComponentInstance();
        for (int run = 0; run < 2; run++) {
            fixture.events.clear();
            plant.start();
            plant.start();
            assertSame(id, plant.getComponentInstance());
            assertEquals(List.of("reconcile", "permit", "observe", "threads.start", "instrument", "mesh.start", "pub.start", "app.start",
                    "petasos.start", "sub.start", "camel.start", "metrics.start"), fixture.events);
            if (run == 0) {
                fixture.events.clear();
                plant.stop();
                plant.stop();
                assertEquals(List.of("camel.stop", "sub.stop", "petasos.stop", "app.stop", "pub.stop",
                        "mesh.stop", "threads.stop", "metrics.stop"), fixture.events);
                assertThrows(IllegalArgumentException.class, () -> plant.updateConfiguration(
                        new ProcessingPlantConfiguration(ROLE, List.of(REQUIRED), NONE)));
                assertSame(fixture.input, plant.getConfiguration());
            }
        }
        close();
        assertEquals(RELEASES, releases());
        assertTrue(fixture.events.indexOf("threads.detach") >= 0);
        assertTrue(fixture.events.indexOf("threads.detach") < fixture.events.indexOf("metrics.release"));
        assertFalse(fixture.events.contains("threads.stop"));
        assertFalse(fixture.events.contains("mesh.stop"));
        assertEquals("withdraw", fixture.events.getLast());
        assertNull(fixture.registered);
        assertEquals(LifecycleStateEnum.SHUTDOWN, plant.getLifecycleState());
        assertTrue(plant.getUnconfirmedShutdownSteps().isEmpty());
    }

    @Test
    void noOptionalProviderIsRequiredWhenDisabled() {
        prepare(false);
        var plant = configured(NONE);
        plant.start();
        plant.shutdown();
        assertEquals(List.of("app.release", "audit.release", "policy.release", "echo.release",
                "metrics.release", "threads.release", "mesh.release"), releases());
    }

    @Test
    void missingEnabledProviderFailsAndReleasesOnlyAttemptedResources() {
        prepare(false);
        assertThrows(RuntimeException.class, this::bootstrap);
        assertFalse(fixture.events.contains("app.init"));
        assertEquals(List.of("audit.release", "policy.release", "echo.release", "metrics.release",
                "threads.release", "mesh.release"), releases());
        assertNull(fixture.registered);
    }

    @ParameterizedTest
    @ValueSource(strings = {"pub", "sub", "petasos"})
    void optionalBindingsAreIndependent(String selected) {
        prepare(true);
        var plant = configured(new Participation(false, selected.equals("pub"),
                selected.equals("sub"), selected.equals("petasos")));
        plant.start();
        plant.shutdown();
        assertEquals(List.of("bind." + selected), fixture.events.stream().filter(e -> e.startsWith("bind.")).toList());
        assertTrue(fixture.events.contains(selected + ".start"));
        assertTrue(releases().contains(selected + ".release"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"denied", "absent", "initialising", "unknown", "degraded", "failed"})
    void uncertainOrDeniedStartupNeverCommencesProcessing(String condition) {
        prepare(true);
        var plant = configured(ALL);
        switch (condition) {
            case "denied" -> fixture.grant = false;
            case "absent" -> fixture.observations = List.of();
            case "initialising" -> fixture.observations = List.of(new ComponentObservation(
                    LifecycleStateEnum.INITIALISING, READY.state()));
            default -> fixture.observations = List.of(READY, new ComponentObservation(
                    LifecycleStateEnum.STARTED, new OperationalState(
                            OperationalStatusEnum.valueOf(condition.toUpperCase(java.util.Locale.ROOT)))));
        }
        var failure = assertThrows(RuntimeException.class, plant::start);
        if (condition.equals("denied")) assertInstanceOf(SecurityException.class, failure);
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
        assertEquals(OperationalStatusEnum.FAILED, plant.getOperationalState().status());
        assertTrue(fixture.events.stream().noneMatch(event -> event.endsWith(".start")));
        assertThrows(IllegalStateException.class, plant::start);
    }

    @Test
    void partialSetupReleasesFailedParticipantButNeverCreatesRemainingProviders() {
        prepare(true);
        fixture.fail("sub.init");
        assertThrows(RuntimeException.class, () -> configured(ALL));
        assertFalse(fixture.events.contains("bind.petasos"));
        assertFalse(fixture.events.contains("bind.camel"));
        assertEquals(List.of("audit.release", "policy.release", "echo.release", "metrics.release",
                "threads.release", "sub.release", "pub.release", "mesh.release"), releases());
    }

    @Test
    void everyStageIsAttemptedAndFailuresRemainVisibleWithoutRetries() {
        prepare(true);
        var plant = configured(ALL);
        var faults = RELEASES.stream().map(fixture::fail).toList();
        var failure = assertThrows(RuntimeException.class, plant::shutdown);
        assertSame(faults.getFirst(), failure);
        assertEquals(faults.subList(1, faults.size()), Arrays.asList(failure.getSuppressed()));
        assertEquals(RELEASES, releases());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), plant.getUnconfirmedShutdownSteps()
                .stream().map(ShutdownStepEnum::stage).distinct().toList());
        assertEquals(List.of("echo.GENERAL_PROCESSES", "echo.PETASOS", "echo.KLEIO", "echo.CAMEL",
                "echo.THEMIS", "local.ECHO", "local.METRICS", "local.MOIRAI", "local.SUBSCRIPTIONS",
                "local.PUBLICATIONS", "local.MESH"), fixture.events.stream().filter(e -> e.matches("(echo|local)\\.[A-Z_]+")).toList());
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
        assertEquals(OperationalStatusEnum.FAILED, plant.getOperationalState().status());
        assertSame(failure, assertThrows(RuntimeException.class, plant::shutdown));
        close();
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
        assertEquals(RELEASES, releases());
        assertEquals(1, fixture.events.stream().filter("withdraw"::equals).count());
        assertTrue(fixture.events.stream().noneMatch(e -> e.contains("sensitive-provider-marker")));
    }

    @Test
    void reportingFailuresCannotHideMandatoryAuditFailureOrInterruptCleanup() {
        prepare(true);
        var plant = configured(ALL);
        var audit = fixture.fail("audit.release");
        var echo = fixture.fail("echo.KLEIO");
        var local = fixture.fail("local.KLEIO");
        assertSame(audit, assertThrows(RuntimeException.class, plant::shutdown));
        assertEquals(List.of(echo, local), Arrays.asList(audit.getSuppressed()));
        assertEquals(RELEASES, releases());
        assertEquals(List.of(ShutdownStepEnum.KLEIO), plant.getUnconfirmedShutdownSteps());
    }

    @Test
    void failedAutomaticStopPreservesFirstFailureAndContinuesShutdown() {
        prepare(true);
        var plant = configured(ALL);
        plant.start();
        var stop = fixture.fail("camel.stop");
        var release = fixture.fail("threads.release");
        assertSame(stop, assertThrows(RuntimeException.class, plant::shutdown));
        assertSame(release, stop.getSuppressed()[0]);
        assertTrue(fixture.events.contains("app.stop"));
        assertEquals(RELEASES, releases());
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
    }

    @ParameterizedTest
    @ValueSource(strings = {"local.ready", "load", "bootstrap", "resolve", "registry"})
    void incompleteBootstrapCannotRegisterOrStartProviders(String step) {
        prepare(true);
        fixture.fail(step);
        assertThrows(RuntimeException.class, this::bootstrap);
        assertEquals(step, fixture.events.getLast());
        assertFalse(fixture.events.contains("register"));
        assertNull(fixture.registered);
        assertTrue(releases().isEmpty());
    }

    @Test
    void routeInstrumentationFailureBlocksOperationalStartupAndPreservesItsCause() {
        prepare(true);
        var plant = configured(ALL);
        var failure = fixture.fail("instrument");
        assertSame(failure, assertThrows(RuntimeException.class, plant::start));
        assertTrue(fixture.events.stream().filter(e -> e.endsWith(".start")).allMatch("threads.start"::equals));
        assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
        plant.shutdown();
        assertEquals(RELEASES, releases());
    }

    @Test
    void stoppedReplacementUsesTheNewRequirementsAndMustReconcileAgain() {
        prepare(true);
        var plant = configured(ALL);
        plant.start();
        plant.stop();
        var replacement = new ProcessingPlantConfiguration(ROLE, List.of(), ALL);
        plant.updateConfiguration(replacement);
        assertSame(replacement, plant.getConfiguration());
        fixture.events.clear();
        fixture.reconciled = false;
        assertThrows(IllegalStateException.class, plant::start);
        assertEquals(List.of("reconcile", "report.FAILED"), fixture.events);
    }

    @Test
    void unavailableEchoDuringSetupUsesLocalDiagnosticsOnly() {
        prepare(true);
        fixture.fail("echo.init");
        fixture.fail("echo.release");
        fixture.fail("threads.release");
        assertThrows(RuntimeException.class, this::bootstrap);
        assertEquals(List.of("echo.release", "metrics.release", "threads.release", "mesh.release"), releases());
        assertTrue(fixture.events.containsAll(List.of("local.ECHO", "local.MOIRAI")));
        assertFalse(fixture.events.contains("echo.ECHO"));
    }
}
