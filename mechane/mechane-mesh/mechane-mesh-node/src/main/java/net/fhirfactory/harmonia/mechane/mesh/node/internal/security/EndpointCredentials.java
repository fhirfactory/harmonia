/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.security;

import java.util.List;
import java.util.function.BiConsumer;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.transport.JGroupsChannel;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import org.jgroups.Address;
import org.jgroups.protocols.AUTH;

/**
 * Plant-lifetime trust and group admission for one endpoint. Both must load before installation.
 * Only the owning lifecycle thread creates channels, sequentially across ordinary restarts.
 * Updated budgets and router addresses come from the current snapshot at each start.
 */
public final class EndpointCredentials {
    private final Endpoint original;
    private final PlantTrustManager trust;
    private final AUTH admission;

    /** Load both credential sets without opening transport.
     * @param settings bootstrap snapshot
     * @param events endpoint observations
     * @throws IllegalStateException if either credential cannot be loaded */
    public EndpointCredentials(Endpoint settings, MeshEventCounter.Recorder events) {
        original = settings;
        try {
            trust = new PlantTrustManager(settings.identity(), events);
            admission = PlantTrustManager.admission(settings.admission());
        } catch (Exception invalid) {
            throw new IllegalStateException("Invalid endpoint credential", invalid);
        }
    }

    /** Prevent a next-start snapshot from silently reusing a different trust binding.
     * @param next proposed snapshot
     * @throws IllegalArgumentException if a plant restart is required */
    public void requireCompatible(Endpoint next) {
        if (!original.identity().equals(next.identity()) || !original.admission().equals(next.admission())
                || !original.plantInstance().equals(next.plantInstance()) || !original.cluster().equals(next.cluster()))
            throw new IllegalArgumentException("Plant restart required");
    }

    /** Revalidate the leaf before handing an unopened channel to the endpoint.
     * @param settings installed settings
     * @param events endpoint counters
     * @param membership generation-aware view callback
     * @param delivery decoded envelope callback
     * @return a fresh channel owned by the caller
     * @throws Exception for invalid trust or transport setup */
    public JGroupsChannel channel(Endpoint settings, MeshEventCounter.Recorder events,
            BiConsumer<JGroupsChannel, List<Address>> membership, JGroupsChannel.Delivery delivery) throws Exception {
        requireCompatible(settings);
        trust.validateLocal();
        return new JGroupsChannel(settings, trust.tls(), admission, events, membership, delivery);
    }
}
