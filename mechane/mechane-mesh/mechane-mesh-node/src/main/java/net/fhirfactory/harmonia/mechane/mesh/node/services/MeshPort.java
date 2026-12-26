/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.services;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.BridgeForwardingAdapter;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.HeartbeatSnapshot;
import net.fhirfactory.harmonia.model.operations.OperationalState;

/** One qualified endpoint. Forwarding never exposes its native channel. */
public interface MeshPort extends MeshLifecycle {
    /** {@return transport adapter for this domain} */
    BridgeForwardingAdapter forwarding();
    /** {@return stable local Instance} */
    Topic getComponentInstance();
    /** {@return installed settings} */
    MeshConfiguration getConfiguration();
    /** Validate and install settings for the next start.
     * @param proposed validated replacement while stopped */
    void updateConfiguration(MeshConfiguration proposed);
    /** {@return live view size including self, zero without confirmed membership} */
    int members();
    /** {@return whether this endpoint can currently admit local forwarding} */
    boolean ready();
    /** {@return fresh local transport assessment} */
    OperationalState reassess();
    /** {@return available router count} */
    int connections();
    /** Renew the native identity claim. */
    void announce();
    /** {@return local operational observations} */
    MeshEventCounter events();

    /**
     * Bind one explicit target. Duplicate RMI operations are rejected.
     *
     * @param owner live credential in this plant
     * @param kind RMI_REQUEST, MESSAGE or NOTIFICATION
     * @param operation dispatch identity
     * @param target explicit local invocation
     * @throws SecurityException for invalid ownership
     */
    void registerListener(
            ComponentCredential owner,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            MeshListener target);

    /**
     * Remove only the exact owned target.
     *
     * @param owner live credential in this plant
     * @param kind RMI_REQUEST, MESSAGE or NOTIFICATION
     * @param operation dispatch identity
     * @param target explicit local invocation
     * @throws SecurityException for invalid ownership
     */
    void deregisterListener(
            ComponentCredential owner,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            MeshListener target);

    /**
     * Invoke one registered operation. Communication failures raise IllegalStateException.
     *
     * @param to explicit endpoint instance
     * @param operation dispatch topic
     * @param type payload format
     * @param data opaque integration bytes
     * @return return bytes or empty on functional rejection
     * @throws TimeoutException if completion remains uncertain
     * @throws InterruptedException if the caller stops waiting
     */
    Optional<byte[]> rmi(Topic to, Topic operation, Topic type, byte[] data)
            throws TimeoutException, InterruptedException;

    /**
     * Invoke one registered operation. Communication failures raise IllegalStateException.
     *
     * @param to explicit endpoint instance
     * @param operation dispatch topic
     * @param type payload format
     * @param data opaque integration bytes
     * @param timeout positive invocation budget
     * @return return bytes or empty on functional rejection
     * @throws TimeoutException if completion remains uncertain
     * @throws InterruptedException if the caller stops waiting
     */
    Optional<byte[]> rmi(
            Topic to, Topic operation, Topic type, byte[] data, Duration timeout)
            throws TimeoutException, InterruptedException;

    /**
     * Await all receivers. Communication failures raise IllegalStateException.
     *
     * @param to explicit endpoint instance
     * @param operation dispatch topic
     * @param type payload format
     * @param data opaque integration bytes
     * @return true only for complete fan-out success
     * @throws TimeoutException if completion remains uncertain
     * @throws InterruptedException if the caller stops waiting
     */
    boolean message(Topic to, Topic operation, Topic type, byte[] data)
            throws TimeoutException, InterruptedException;

    /**
     * Await all receivers. Communication failures raise IllegalStateException.
     *
     * @param to explicit endpoint instance
     * @param operation dispatch topic
     * @param type payload format
     * @param data opaque integration bytes
     * @param timeout positive invocation budget
     * @return true only for complete fan-out success
     * @throws TimeoutException if completion remains uncertain
     * @throws InterruptedException if the caller stops waiting
     */
    boolean message(Topic to, Topic operation, Topic type, byte[] data, Duration timeout)
            throws TimeoutException, InterruptedException;

    /**
     * Submit once. Completion indicates transport submission only.
     *
     * @param to explicit endpoint instance
     * @param operation broadcast topic at that endpoint
     * @param type payload encoding
     * @param data opaque content
     * @return asynchronous submission outcome
     */
    CompletionStage<Void> notify(Topic to, Topic operation, Topic type, byte[] data);

    /**
     * Assess reachability without granting identity or functional authority.
     *
     * @param to discovered endpoint
     * @return assessed challenge
     * @throws InterruptedException if interrupted while waiting
     */
    HeartbeatSnapshot heartbeat(Topic to) throws InterruptedException;
}
