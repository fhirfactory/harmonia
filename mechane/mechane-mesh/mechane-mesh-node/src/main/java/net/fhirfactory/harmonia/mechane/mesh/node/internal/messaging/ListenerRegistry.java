/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshListener;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;

import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.NOTIFICATION;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_REQUEST;

/**
 * Local capability table. Snapshot under lock and release before invoking application code.
 * RMI selects one target. Message and Notification visit the captured fan-out even after an
 * ordinary rejection. Registry withdrawal, retirement and expiry fence further admissions
 * without cancelling work that already entered a listener.
 */
public final class ListenerRegistry {
    private record RegisteredMethod(
            ComponentCredential credential, MeshListener target) {}

    private final Map<Topic, RegisteredMethod> rmiListenerMap = new HashMap<>();
    private final Map<Topic, List<RegisteredMethod>> messageListenerMap = new HashMap<>(),
            notificationListenerMap = new HashMap<>();
    private final ComponentCredential endpoint;
    private final MeshEventCounter.Recorder events;

    /**
     * Bind the listener table to its registered endpoint.
     * @param endpoint local credential
     * @param events endpoint observations
     */
    public ListenerRegistry(ComponentCredential endpoint, MeshEventCounter.Recorder events) {
        this.endpoint = endpoint;
        this.events = events;
    }

    private Map<Topic, List<RegisteredMethod>> fanout(MechaneMeshInteractionTypeEnum kind) {
        return switch (kind) {
            case MESSAGE -> messageListenerMap;
            case NOTIFICATION -> notificationListenerMap;
            default -> throw new IllegalArgumentException("Not a listener kind");
        };
    }

    /**
     * Remove registrations whose owner credentials are no longer live.
     */
    public synchronized void sweep() {
        rmiListenerMap.values().removeIf(m -> !m.credential.isLive());
        for (var map : List.of(messageListenerMap, notificationListenerMap))
            map.values()
                    .removeIf(
                            list -> {
                                list.removeIf(m -> !m.credential.isLive());
                                return list.isEmpty();
                            });
    }

    /**
     * Check registry ownership before adding or removing the exact listener.
     * @param owner caller proof
     * @param kind supported listener kind
     * @param topic dispatch identity
     * @param listener local invocation target
     * @param add true for registration
     */
    public synchronized void change(
            ComponentCredential owner,
            MechaneMeshInteractionTypeEnum kind,
            Topic topic,
            MeshListener listener,
            boolean add) {
        if (!endpoint.sharesRegistry(owner))
            throw new SecurityException("Invalid local credential");
        Objects.requireNonNull(topic);
        Objects.requireNonNull(listener);
        sweep();
        var entry = new RegisteredMethod(owner, listener);
        if (kind == RMI_REQUEST) {
            if (add) {
                if (rmiListenerMap.putIfAbsent(topic, entry) != null)
                    throw new IllegalStateException("Duplicate RMI");
            } else {
                var old = rmiListenerMap.get(topic);
                if (old == null || old.credential != owner || old.target != listener)
                    throw new SecurityException("Unowned target");
                rmiListenerMap.remove(topic);
            }
        } else {
            var map = fanout(kind);
            if (add) map.computeIfAbsent(topic, k -> new ArrayList<>()).add(entry);
            else {
                var list = map.get(topic);
                if (list == null
                        || !list.removeIf(m -> m.credential == owner && m.target == listener))
                    throw new SecurityException("Unowned target");
                if (list.isEmpty()) map.remove(topic);
            }
        }
    }

    private synchronized List<RegisteredMethod> snapshot(MechaneMeshParcel p) {
        sweep();
        if (p.interactionType() == RMI_REQUEST)
            return Optional.ofNullable(rmiListenerMap.get(p.interactionTopic())).stream().toList();
        return List.copyOf(
                fanout(p.interactionType()).getOrDefault(p.interactionTopic(), List.of()));
    }

    /**
     * Invoke a snapshot and complete fan-out even after ordinary rejection.
     * @param p received interaction
     * @return reply bytes or null for aggregate rejection
     */
    public byte[] dispatch(MechaneMeshParcel p) {
        return dispatch(p, () -> true);
    }

    /** Recheck lifetime before each invocation. Admitted work may still have side effects.
     * @param p received interaction
     * @param active admission check for the original channel
     * @return reply bytes or null on aggregate rejection */
    public byte[] dispatch(MechaneMeshParcel p, java.util.function.BooleanSupplier active) {
        var observations = events.snapshot();
        var targets = snapshot(p);
        if (targets.isEmpty()) observations.observe(TransportEventEnum.NO_LISTENER, p);
        boolean success = !targets.isEmpty();
        byte[] result = new byte[0];
        if (!Instant.now().isBefore(p.expiryInstant())) {
            observations.observe(TransportEventEnum.EXPIRED, p);
            return null;
        }
        boolean interrupted = false;
        for (var method : targets) {
            try {
                if (!endpoint.sharesRegistry(method.credential)) throw new SecurityException();
                if (!active.getAsBoolean()) return null;
                if (!Instant.now().isBefore(p.expiryInstant())) {
                    observations.observe(TransportEventEnum.EXPIRED, p);
                    return null;
                }
                var value = method.target.invoke(p);
                if (p.interactionType() == RMI_REQUEST) result = Objects.requireNonNull(value);
                observations.observe(TransportEventEnum.INVOKED, p);
            } catch (Exception rejected) {
                if (rejected instanceof InterruptedException) interrupted = true;
                success = false;
                observations.observe(TransportEventEnum.INVOCATION_FAILED, p);
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
        events.invocation(p.interactionType(), success);
        return success ? result : null;
    }
}
