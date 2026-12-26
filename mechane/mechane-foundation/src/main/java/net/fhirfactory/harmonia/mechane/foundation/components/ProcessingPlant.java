/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum.*;

/**
 * Application root for Harmonia Java runtimes other than harmoniaCLI. The root
 * choreographs local capabilities through CDI interfaces. Its application-scoped
 * specialisations expose only proxyable business interfaces through Jakarta Typed.
 * The host must keep bindings valid through explicit shutdown, including Local-Logger
 * after Echo forwarding ends. Provider destruction order cannot implement this contract.
 *
 * <p>Bootstrap needs local Kybernetes services only. Neither local registration nor
 * successful lifecycle transitions confer readiness. Each start requires confirmed
 * reconciliation, an explicit policy grant and current evidence for every required
 * contained component. Each provider owns its resources, progress bounds, instrumentation,
 * enforcement and outstanding obligations. Hooks run under the inherited lifecycle lock.</p>
 *
 * <p>Specialisations apply the application settings through the inherited configuration
 * hook. Participation is fixed at bootstrap. Other supported replacements must be
 * coordinated with providers before publication. A failed update cannot undo effects.</p>
 *
 * @param <C> immutable XML-derived root and application settings
 */
public abstract class ProcessingPlant<C extends ProcessingPlantConfiguration>
        extends MechaneSoftwareComponent<C> {
    private final ProcessingPlantConfigurationLoader<C> loader;
    private final ConfigurationServer.Plant<C> configurationServer;
    private final ComponentRegistry.Plant registry;

    @Inject private LocalLogger localLogger;
    @Inject private ThreadManagement threadManagement;
    private ThreadManagement.Control threads;
    @Inject private MetricsBroker metrics;
    @Inject private LogForwarder echo;
    @Inject private PolicyDecisionPoint themis;
    @Inject private AuditForwarder kleio;
    @Inject private MeshManagement mesh;

    // Resolve each optional binding only when configured. Keep the selected contextual
    // reference for the entire lifetime, including repeated stop/start operations.
    @Inject private Instance<PublicationManagement> publicationProvider;
    @Inject private Instance<SubscriptionManagement> subscriptionProvider;
    @Inject private Instance<PetasosConnectivity> petasosProvider;
    @Inject private Instance<CamelEngineManagement<?>> camelProvider;
    private PublicationManagement publications;
    private SubscriptionManagement subscriptions;
    private PetasosConnectivity petasos;
    private CamelEngineManagement<?> camel;

    /** Enrol before setup so partial acquisition also receives ordered cleanup. */
    private final EnumMap<ShutdownStepEnum, Runnable> releases = new EnumMap<>(ShutdownStepEnum.class);
    /** Retain exact causes privately. Expose only fixed identifiers for diagnostics. */
    private final EnumMap<ShutdownStepEnum, Throwable> failures = new EnumMap<>(ShutdownStepEnum.class);
    private volatile List<ShutdownStepEnum> unconfirmed = List.of();
    private boolean forwarding;

    /**
     * Receives the root bindings through the concrete plant's injected constructor.
     * The same local server and registry also serve inherited selection and membership.
     * @param loader local XML loader independent of operational connectivity
     * @param server Kybernetes local bootstrap and reconciliation capability
     * @param registry Kybernetes local topology authority
     * @throws NullPointerException if a binding is absent
     */
    protected ProcessingPlant(ProcessingPlantConfigurationLoader<C> loader,
            ConfigurationServer.Plant<C> server, ComponentRegistry.Plant registry) {
        super(server, registry);
        this.loader = Objects.requireNonNull(loader, "loader");
        this.configurationServer = server;
        this.registry = registry;
    }

    /** Prepare application resources and register routes without commencing processing. Throw on failure. */
    protected abstract void initialiseProcessingPlantInheritor();

    /** Start application work after admission checks. Throw on incomplete startup. */
    protected abstract void startProcessingPlantInheritor();

    /** Quiesce application work and retain restart resources. Throw on incomplete stop. */
    protected abstract void stopProcessingPlantInheritor();

    /**
     * Shut down general processing and contained components, including partial setup.
     * Safeguard all outstanding obligations and throw if completion is unconfirmed.
     */
    protected abstract void shutdownProcessingPlantInheritor();

    /** {@return immutable failed steps in execution order after shutdown, without provider diagnostics} */
    public final List<ShutdownStepEnum> getUnconfirmedShutdownSteps() {
        return unconfirmed;
    }

    /** Establish local services before inherited identity publication and self-registration. */
    @Override
    final C resolveInitialConfiguration(Topic concept, Optional<Topic> name) {
        localLogger.requireAvailable();
        C loaded = Objects.requireNonNull(loader.load(concept, name), "local configuration");
        configurationServer.initialConfigurationBootstrap(loaded);
        C resolved = Objects.requireNonNull(super.resolveInitialConfiguration(concept, name), "plant configuration");
        registry.establishLocalRegistry(resolved);
        return resolved;
    }

    /** Changing the acquired capability set requires a new lifetime, even while stopped. */
    @Override
    final void validateReplacement(C proposed) {
        super.validateReplacement(proposed);
        if (!getConfiguration().getMoirai().equals(proposed.getMoirai())) {
            throw new IllegalArgumentException("Execution budgets cannot change in place");
        }
        if (!getConfiguration().getParticipation().equals(proposed.getParticipation())) {
            throw new IllegalArgumentException("Plant participation cannot change in place");
        }
    }

    /**
     * Prepare instrumentation and shared services before enabling route registration.
     * @throws IllegalStateException when setup cannot be confirmed
     */
    @Override
    protected final void initialiseComponent() {
        C settings = getConfiguration();
        // First invocation resolves the CDI proxy after local bootstrap and registration.
        mesh.initialise();
        releases.put(MESH, mesh::shutdown);
        releases.put(METRICS, this::releaseMetrics);
        metrics.initialise(settings);
        threads = threadManagement.bindPlant(componentCredential(), metrics, themis);
        releases.put(MOIRAI, threads::shutdown);
        threads.initialise(settings);
        releases.put(ECHO, echo::shutdown);
        echo.initialise(settings);
        forwarding = true;
        releases.put(THEMIS, themis::shutdown);
        themis.initialise(settings);
        releases.put(KLEIO, kleio::shutdown);
        kleio.initialise(settings);
        initialiseConfiguredCapabilities(settings);
        releases.put(GENERAL_PROCESSES, this::shutdownProcessingPlantInheritor);
        initialiseProcessingPlantInheritor();
    }

    /** Detach execution observations before closing the broker, even after partial setup. */
    private void releaseMetrics() {
        Throwable failure = threads == null ? null : attempt(null, threads::detachMetrics);
        rethrow(attempt(failure, metrics::shutdown));
    }

    /** Disabled capabilities have no lookup, acquisition or release obligation. */
    private void initialiseConfiguredCapabilities(C settings) {
        var enabled = settings.getParticipation();
        if (enabled.publication()) {
            publications = publicationProvider.get();
            releases.put(PUBLICATIONS, publications::shutdown);
            publications.initialise(settings);
        }
        if (enabled.subscription()) {
            subscriptions = subscriptionProvider.get();
            releases.put(SUBSCRIPTIONS, subscriptions::shutdown);
            subscriptions.initialise(settings);
        }
        if (enabled.petasos()) {
            petasos = petasosProvider.get();
            releases.put(PETASOS, petasos::shutdown);
            petasos.initialise(settings);
        }
        if (enabled.camel()) {
            camel = camelProvider.get();
            releases.put(CAMEL, camel::shutdown);
            camel.initialise(settings);
        }
    }

    /**
     * Recheck all prerequisites on every start. Prepare instrumentation before any
     * traffic, then enable inbound delivery only after application startup.
     * @throws IllegalStateException on unconfirmed configuration, readiness or startup
     * @throws SecurityException when startup lacks an explicit grant
     */
    @Override
    protected final void startComponent() {
        requireStartupReadiness();
        threads.start();
        if (camel != null) camel.activateRouteInstrumentation();
        mesh.start();
        if (publications != null) publications.start();
        startProcessingPlantInheritor();
        if (petasos != null) petasos.start();
        if (subscriptions != null) subscriptions.start();
        if (camel != null) camel.start();
        metrics.start();
    }

    /** A missing occurrence, uncertain assessment or incomplete phase blocks the entire start. */
    private void requireStartupReadiness() {
        C settings = getConfiguration();
        if (!configurationServer.configurationReconciliation(settings)) {
            throw new IllegalStateException("Effective configuration unconfirmed");
        }
        if (!themis.permitsStartup(getComponentInstance(), settings)) {
            throw new SecurityException("Plant startup not authorised");
        }
        for (Topic concept : settings.getRequiredComponents()) {
            var observations = registry.observe(getComponentInstance(), concept);
            if (observations.isEmpty()) throw new IllegalStateException("Required component absent");
            for (var observation : observations) {
                if (observation.lifecycle() != LifecycleStateEnum.INITIALISED
                        && observation.lifecycle() != LifecycleStateEnum.STARTED) {
                    throw new IllegalStateException("Required component not initialised for operation");
                }
                if (observation.state().status() != OperationalStatusEnum.OPERATIONAL) {
                    throw new IllegalStateException("Required component readiness unconfirmed");
                }
            }
        }
    }

    /**
     * Quiesce ingress before general processing and publication. Keep every capability
     * and route definition for restart. Attempt remaining stops after individual failures.
     * @throws IllegalStateException if a provider cannot confirm its stop
     */
    @Override
    protected final void stopComponent() {
        Throwable failure = null;
        if (camel != null) failure = attempt(failure, camel::stop);
        if (subscriptions != null) failure = attempt(failure, subscriptions::stop);
        if (petasos != null) failure = attempt(failure, petasos::stop);
        failure = attempt(failure, this::stopProcessingPlantInheritor);
        if (publications != null) failure = attempt(failure, publications::stop);
        // During final shutdown later stages still need execution resources.
        if (!isFinalStop()) {
            failure = attempt(failure, mesh::stop);
            failure = attempt(failure, threads::stop);
        }
        rethrow(attempt(failure, metrics::stop));
    }

    /**
     * Attempt every enrolled release in mandatory stage order, regardless of preceding
     * failures. Repeated calls retain any unconfirmed outcome without repeating release
     * or reactivating a terminated provider. The first cause propagates unchanged.
     * @throws IllegalStateException if a provider reports incomplete shutdown
     */
    @Override
    protected final void shutdownComponent() {
        for (ShutdownStepEnum step : ShutdownStepEnum.values()) {
            Runnable release = releases.remove(step);
            if (release == null) continue;
            if (step == ECHO) forwarding = false;
            try {
                release.run();
            } catch (RuntimeException | Error failure) {
                if (!failures.isEmpty()) suppress(failures.values().iterator().next(), failure);
                failures.put(step, failure);
                reportFailure(step, failure);
            }
        }
        unconfirmed = List.copyOf(failures.keySet());
        if (!failures.isEmpty()) rethrow(failures.values().iterator().next());
    }

    /** Never render the exception. A failed Echo admission falls back to the independent local sink. */
    private void reportFailure(ShutdownStepEnum step, Throwable failure) {
        if (forwarding) {
            try {
                echo.reportShutdownFailure(step);
                return;
            } catch (RuntimeException | Error reporting) {
                suppress(failure, reporting);
            }
        }
        attempt(failure, () -> localLogger.reportShutdownFailure(step));
    }

    /** Preserve the first failure without preventing remaining cleanup attempts. */
    private static Throwable attempt(Throwable first, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | Error failure) {
            if (first == null) return failure;
            suppress(first, failure);
        }
        return first;
    }

    /** A provider may reuse the same exception for more than one unconfirmed step. */
    private static void suppress(Throwable primary, Throwable secondary) {
        if (primary != secondary) primary.addSuppressed(secondary);
    }

    /** Lifecycle hooks admit only unchecked failures. */
    private static void rethrow(Throwable failure) {
        if (failure instanceof RuntimeException runtime) throw runtime;
        if (failure instanceof Error error) throw error;
    }
}
