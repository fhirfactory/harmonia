/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.components;

import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.model.configuration.SoftwareComponentConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;

/**
 * A registered unit of containment inside a plant. The registry answers topology
 * questions. A Workshop retains neither a Java parent nor a child registry.
 * @param <C> immutable Workshop configuration
 */
public abstract class Workshop<C extends SoftwareComponentConfiguration> extends MechaneSoftwareComponent<C> {
    /**
     * Capture local services without resolving the plant during CDI construction.
     * @param server local snapshot authority
     * @param registry local membership authority
     */
    protected Workshop(ConfigurationServer<C> server, ComponentRegistry registry) {
        super(server, registry);
    }

    /**
     * Fail closed when registration disagrees with the configured containing Role.
     * @param role expected parent Role from this Workshop's snapshot
     */
    protected final void requireContainer(Topic role) {
        if (getParentInstance().filter(id -> ComponentInstanceTopics.belongsTo(role, id)).isEmpty())
            throw new IllegalStateException("Workshop containment unconfirmed");
    }
}
