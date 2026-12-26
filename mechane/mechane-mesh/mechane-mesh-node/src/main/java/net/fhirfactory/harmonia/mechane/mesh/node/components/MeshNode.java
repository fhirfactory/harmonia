/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.components.Workshop;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.MeshManagement;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.qualifiers.LocalController;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshDiscovery;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshWellbeing;
import net.fhirfactory.harmonia.model.configuration.MeshNodeConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;

/**
 * The single communications Workshop in either plant deployment. Its own
 * lifecycle and aggregate assessment are registered independently. The
 * qualified controller alone schedules sibling acquisition and reverse release.
 */
@ApplicationScoped
@Typed({MeshManagement.class, MeshWellbeing.class})
public class MeshNode extends Workshop<MeshNodeConfiguration> implements MeshManagement, MeshWellbeing {
    private final MeshDiscovery controller;
    private final MeshEventCounter.Recorder recorder = new MeshEventCounter.Recorder();
    private MeshNodeConfiguration allocation;
    private boolean acquired;

    @Inject
    MeshNode(ConfigurationServer<MeshNodeConfiguration> server, ComponentRegistry registry,
             @LocalController MeshDiscovery controller) {
        super(server, registry);
        this.controller = controller;
    }

    @Override
    protected Topic specifyComponentConcept() { return Topic.fromCanonicalName("Concept=MeshNode"); }

    @Override
    protected Optional<Topic> specifyComponentName() { return Optional.empty(); }

    @Override
    protected void applyConfiguration(MeshNodeConfiguration proposed) {
        if (allocation != null && !allocation.sameAllocation(proposed))
            throw new IllegalArgumentException("Workshop reallocation requires plant restart");
        allocation = proposed;
    }

    @Override
    protected void initialiseComponent() {
        recorder.identify(getComponentInstance(), null);
        requireContainer(allocation.plantRole());
        // A failed CDI construction already handles its own partial shutdown.
        controller.initialise();
        acquired = true;
        if (controller.getParentInstance().filter(getComponentInstance()::equals).isEmpty()
                || !ComponentInstanceTopics.belongsTo(allocation.controllerRole(), controller.getComponentInstance()))
            throw new IllegalStateException("Controller outside configured Workshop");
        recorder.observe(TransportEventEnum.INITIALISED);
    }

    @Override
    protected void startComponent() {
        recorder.starting();
        controller.start();
        report(controller.getOperationalState());
    }

    @Override
    public OperationalState reassess() {
        if (getLifecycleState() != LifecycleStateEnum.STARTED)
            throw new IllegalStateException("Workshop inactive");
        return report(controller.reassess());
    }

    private OperationalState report(OperationalState assessment) {
        recorder.observe(TransportEventEnum.ASSESSED);
        if (!getOperationalState().equals(assessment)) setOperationalState(assessment);
        return assessment;
    }

    @Override
    public MeshEventCounter events() { return recorder.events(); }

    @Override
    protected void stopComponent() {
        controller.stop();
        setOperationalState(new OperationalState(OperationalStatusEnum.STOPPED));
    }

    @Override
    protected void shutdownComponent() {
        if (acquired) controller.shutdown();
    }
}
