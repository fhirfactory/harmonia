/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.components;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.mechane.foundation.components.ProcessingPlant;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.services.ProcessingPlantConfigurationLoader;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.BridgePlant;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshWellbeing;
import net.fhirfactory.harmonia.model.configuration.MeshBridgeConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;

/**
 * Bridge plant. Foundation owns startup authorisation and ordered capability release.
 * The local workshop supplies the operational assessment independently of lifecycle.
 */
@ApplicationScoped
@Typed(BridgePlant.class)
public class MeshBridge extends ProcessingPlant<MeshBridgeConfiguration> implements BridgePlant {
    private final MeshWellbeing workshop;
    private MeshBridgeConfiguration installed;

    /**
     * Supply the bootstrapped plant services and the same workshop used by Foundation.
     *
     * @param loader local configuration loader
     * @param server local configuration authority
     * @param registry local topology
     * @param workshop local Mesh aggregate observation service
     */
    @Inject
    public MeshBridge(
            ProcessingPlantConfigurationLoader<MeshBridgeConfiguration> loader,
            ConfigurationServer.Plant<MeshBridgeConfiguration> server,
            ComponentRegistry.Plant registry,
            MeshWellbeing workshop) {
        super(loader, server, registry);
        this.workshop = workshop;
    }

    /** Export only the admission decision. No transport receives a plant reference.
     * @return live phase check, including during automatic terminal stop */
    @Produces
    @ApplicationScoped
    @Named("meshParticipantAdmission")
    BooleanSupplier participantAdmission() {
        return () -> getLifecycleState() == LifecycleStateEnum.STARTED;
    }

    /** Select the bridge plant configuration. */
    @Override
    protected Topic specifyComponentConcept() {
        return Topic.fromCanonicalName("Concept=MeshBridge");
    }

    /** Each deployment supplies one plant. */
    @Override
    protected Optional<Topic> specifyComponentName() {
        return Optional.empty();
    }

    /** Keep the established transport identities until a controlled plant restart. */
    @Override
    protected void applyConfiguration(MeshBridgeConfiguration c) {
        if (installed != null && !installed.sameAllocation(c)) {
            throw new IllegalArgumentException("Incompatible plant allocation");
        }
        installed = c;
    }

    @Override
    protected void initialiseProcessingPlantInheritor() {}

    @Override
    protected void startProcessingPlantInheritor() {
        setOperationalState(workshop.getOperationalState());
    }

    @Override
    public OperationalState reassess() {
        if (getLifecycleState() != LifecycleStateEnum.STARTED)
            throw new IllegalStateException("Plant inactive");
        var assessment = workshop.reassess();
        setOperationalState(assessment);
        return assessment;
    }

    @Override
    protected void stopProcessingPlantInheritor() {
        setOperationalState(new OperationalState(OperationalStatusEnum.STOPPING));
    }

    /** Stage one owns no transport resources. Preserve failed assessments during cleanup. */
    @Override
    protected void shutdownProcessingPlantInheritor() {}
}
