/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Resolved root of one application's local configuration hierarchy. Specialisations
 * retain the immutable nested settings required by the application's capabilities.
 * Loading XML and managing revisions remain outside this value.
 */
public class ProcessingPlantConfiguration extends SoftwareComponentConfiguration {
    /**
     * Participation for one plant lifetime. The two directions of Mesh are independent.
     * @param camel enable the shared engine
     * @param publication publish through Mesh
     * @param subscription subscribe through Mesh
     * @param petasos connect to Petasos
     */
    public record Participation(boolean camel, boolean publication, boolean subscription, boolean petasos) {}

    private final Optional<MoiraiConfiguration> moirai;
    private final Participation participation;
    private final List<Topic> requiredComponents;

    /**
     * Defaults to one shared Camel engine with no Mesh or Petasos participation.
     * @param role configured plant function
     * @param requiredComponents contained component Concepts required for startup
     * @throws NullPointerException for absent input or a null Concept
     */
    public ProcessingPlantConfiguration(Topic role, List<Topic> requiredComponents) {
        this(role, requiredComponents, new Participation(true, false, false, false));
    }

    /**
     * Copies the declared requirements. An empty list explicitly declares no required
     * contained components. It grants no operational permission.
     * @param role configured plant function
     * @param requiredComponents required Concepts within this plant, retaining versions
     * @param participation enabled runtime capabilities
     * @throws NullPointerException for absent input or a null Concept
     */
    public ProcessingPlantConfiguration(Topic role, List<Topic> requiredComponents, Participation participation) {
        this(role, requiredComponents, participation, Optional.empty());
    }

    /**
     * Captures explicit execution budgets for a plant using Mechane-Moirai.
     * @param role configured plant function
     * @param requiredComponents required contained Concepts
     * @param participation capability participation for this lifetime
     * @param moirai explicit pool settings, required by the Moirai provider
     * @throws NullPointerException for missing inputs or null required Concepts
     */
    public ProcessingPlantConfiguration(Topic role, List<Topic> requiredComponents, Participation participation,
                                        Optional<MoiraiConfiguration> moirai) {
        super(role);
        this.moirai = Objects.requireNonNull(moirai, "moirai");
        this.requiredComponents = List.copyOf(requiredComponents);
        this.participation = Objects.requireNonNull(participation, "participation");
    }

    /** {@return explicit execution budgets, empty for a configuration without Moirai settings} */
    public final Optional<MoiraiConfiguration> getMoirai() {
        return moirai;
    }

    /** {@return participation declared by the resolved root} */
    public final Participation getParticipation() {
        return participation;
    }

    /** {@return immutable startup requirements to check against local observations} */
    public final List<Topic> getRequiredComponents() {
        return requiredComponents;
    }
}
