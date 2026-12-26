/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.DomainRoutingTable;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.EndpointRouting;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.LocalController;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.MeshDomain;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshDiscovery;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshLifecycle;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.HeartbeatSnapshot;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum.STARTED;
import static net.fhirfactory.harmonia.model.operations.OperationalStatusEnum.OPERATIONAL;
import static net.fhirfactory.harmonia.model.operations.OperationalStatusEnum.STOPPED;

/**
 * One controller owns independent membership, lease and affinity state per domain. Kybernetes owns
 * containment. Consuming a qualified CDI service does not establish a parent. The controller
 * coordinates its Workshop siblings, which retain their own settings, workers and shutdown
 * obligations. Discovery may run during startup before functional admission. A local view or
 * assertion by a current member alone cannot establish remote agreement.
 */
@ApplicationScoped
@Typed({MeshDiscovery.class, EndpointRouting.class})
@LocalController
public class MeshNodeController extends MechaneSoftwareComponent<MeshControllerConfiguration>
        implements MeshDiscovery, EndpointRouting {

    private final Map<Topic, DomainRoutingTable> domains;
    private final MeshEventCounter.Recorder events = new MeshEventCounter.Recorder();

    /**
     * Construct from existing Foundation bindings. Lifecycle activation remains explicit.
     *
     * @param server bootstrapped local settings
     * @param registry local topology authority
     */
    @Inject
    public MeshNodeController(
            ConfigurationServer<MeshControllerConfiguration> server, ComponentRegistry registry) {
        super(server, registry);
        var views = new HashMap<Topic, DomainRoutingTable>();
        for (var domain : MeshDomainEnum.values()) {
            views.put(domain.getId(), new DomainRoutingTable(domain.getId(), this::getConfiguration,
                    this::active, this::permits, events));
        }
        domains = Map.copyOf(views);
    }

    /** {@return local disclosure-safe counters} */
    public MeshEventCounter events() {
        return events.events();
    }

    /** Select the configured component kind. */
    @Override
    protected Topic specifyComponentConcept() {
        return Topic.fromCanonicalName("Concept=MeshNodeController");
    }

    /** Each supplied lookup is scoped to a single component. */
    @Override
    protected Optional<Topic> specifyComponentName() {
        return Optional.empty();
    }

    private volatile boolean active;

    @Override
    public boolean admitting() { return getLifecycleState() == STARTED; }

    private boolean active() {
        return active;
    }

    /** Lookups never allocate views or choose entitlement policy. */
    @Override
    public DomainRoutingTable domain(Topic id) {
        return domains.get(MeshDomainEnum.fromId(id).getId());
    }

    private synchronized boolean permits(ComponentCredential credential) {
        return active && componentCredential().sharesRegistry(credential);
    }

    private void clear() {
        List<DomainRoutingTable> copy;
        synchronized (this) {
            active = false;
            copy = List.copyOf(domains.values());
        }
        copy.forEach(routes -> routes.view(List.of()));
    }

    @Override
    public Optional<Topic> assertedPlant(Topic domain, Topic endpoint) {
        return domain(domain).assertedPlant(endpoint);
    }

    @Override
    public Topic resolveEndpointInstance(Topic domain, Topic role) {
        return domain(domain).resolveEndpointInstance(role);
    }

    @Override
    public Optional<HeartbeatSnapshot> wellbeing(Topic domain, Topic id) {
        return domain(domain).wellbeing(id);
    }

    /** Construction of the immutable policy has already checked completeness. */
    @Override
    protected void applyConfiguration(MeshControllerConfiguration c) {
        Objects.requireNonNull(c);
    }

    private List<MeshPort> endpoints = List.of();
    private final List<MeshLifecycle> acquired = new ArrayList<>();
    // Distinguish initial convergence from loss after the first usable assessment.
    private volatile boolean established;

    /** Capture lazy CDI proxies. No component lookup may precede plant bootstrap. */
    @Inject
    void bindEndpoints(
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_METRICS) MeshPort endpointControlPlaneMetrics,
            @MeshDomain(MeshDomainEnum.CONTROL_PLANE_CONFIGURATION) MeshPort endpointControlPlaneConfiguration,
            @MeshDomain(MeshDomainEnum.LOGGING) MeshPort endpointLogging,
            @MeshDomain(MeshDomainEnum.AUTHORISATION) MeshPort endpointAuthorisation,
            @MeshDomain(MeshDomainEnum.AUDIT) MeshPort endpointAudit,
            @MeshDomain(MeshDomainEnum.USER_SPACE_RMI) MeshPort endpointUserSpaceRMI) {
        endpoints = List.of(
                endpointControlPlaneMetrics,
                endpointControlPlaneConfiguration,
                endpointLogging,
                endpointAuthorisation,
                endpointAudit,
                endpointUserSpaceRMI);
    }

    /** Initialise in dependency order. Failed CDI construction cleans itself up. */
    @Override
    protected final void initialiseComponent() {
        events.identify(getComponentInstance(), null);
        clear();
        initialiseRouters();
        endpoints.forEach(this::acquire);
        initialiseGateways();
    }

    /** Bridge specialisation registers routing resources before endpoints. */
    protected void initialiseRouters() {}

    /** Bridge specialisation registers listeners after endpoints. */
    protected void initialiseGateways() {}

    /**
     * Track only resolved registrations, avoiding accidental creation on rollback.
     * @param component qualified lazy CDI reference
     */
    protected final void acquire(MeshLifecycle component) {
        component.initialise();
        acquired.add(component);
        var workshop = getParentInstance().orElseThrow(
                () -> new IllegalStateException("Missing controller Workshop"));
        if (component.getParentInstance().filter(workshop::equals).isEmpty())
            throw new IllegalStateException("Constituent outside controller Workshop");
    }

    /** Admit discovery before connect. A failed start has no restart path. */
    @Override
    protected final void startComponent() {
        events.starting();
        active = true;
        established = false;
        try {
            startRouters();
            endpoints.forEach(MeshPort::start);
            startGateways();
            assess();
        } catch (RuntimeException | Error failure) {
            try {
                release(true);
            } catch (RuntimeException | Error cleanup) {
                if (cleanup != failure) failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    /** Bridge starts every router before connecting any native channel. */
    protected void startRouters() {}

    /** Bridge activates listeners after native channels have started. */
    protected void startGateways() {}

    /** {@return whether additional local transport dependencies are available} */
    protected boolean bridgeReady() { return true; }

    @Override
    public OperationalState reassess() {
        if (getLifecycleState() != STARTED)
            throw new IllegalStateException("Controller inactive");
        return assess();
    }

    /**
     * Sample every domain even if an earlier one is unavailable. Missing mandatory capability
     * prevents initial readiness or marks loss after establishment. A usable set below its
     * desired redundancy is degraded. Reassessment never changes the plant lifecycle.
     */
    private OperationalState assess() {
        boolean usable = endpoints.size() == domains.size() && bridgeReady();
        boolean reduced = false;
        for (MeshPort endpoint : endpoints) {
            var id = endpoint.getConfiguration().domain();
            var requirements = getConfiguration().policy(id).requirements();
            var status = endpoint.reassess().status();
            usable &= (status == OPERATIONAL || status == OperationalStatusEnum.DEGRADED)
                    && endpoint.members() >= requirements.members();
            reduced |= status == OperationalStatusEnum.DEGRADED;
            for (var need : requirements.remote().entrySet()) {
                long available = domain(id).reachable(need.getKey(), endpoint.getComponentInstance());
                usable &= available > 0;
                reduced |= available < need.getValue();
            }
        }
        var result = new OperationalState(usable ? (reduced ? OperationalStatusEnum.DEGRADED : OPERATIONAL)
                : established ? OperationalStatusEnum.FAILED : OperationalStatusEnum.INITIALISING);
        established |= usable;
        if (!result.equals(getOperationalState())) setOperationalState(result);
        return result;
    }

    /** Quiesce every active constituent before invalidating the discovery views. */
    @Override
    protected final void stopComponent() {
        release(false);
        setOperationalState(new OperationalState(STOPPED));
    }

    /** Also covers partial initialisation and failed ordinary stop. */
    @Override
    protected final void shutdownComponent() {
        release(true);
    }

    /** Reverse acquisition keeps channels available for listener withdrawal. */
    private void release(boolean terminal) {
        Throwable first = null;
        for (var component : acquired.reversed()) {
            try {
                if (terminal) component.shutdown();
                else if (component.getLifecycleState() == STARTED)
                    component.stop();
            } catch (RuntimeException | Error failure) {
                if (first == null) first = failure;
                else if (first != failure) first.addSuppressed(failure);
            }
        }
        clear();
        if (first instanceof RuntimeException problem) throw problem;
        if (first instanceof Error error) throw error;
    }
}
