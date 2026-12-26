/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.DomainRoutingTable;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jgroups.Address;

import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.FAILURE;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.PROBE;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.SUCCESS;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_CHALLENGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_RESPONSE;

/**
 * Correlates live requests only. Termination, cancellation and timeout release the pending slot.
 * Admission, retirement and reply matching share a monitor. Blocking submission and waits
 * run outside it. An exact-value removal cannot evict a successor that reused the key.
 * Only a validated response within both deadlines supplies a functional outcome. Failure or
 * interruption after submission leaves remote effects uncertain. This table never resubmits.
 */
public final class RequestExchangeTracker {
    private final MeshEventCounter.Recorder events;

    /**
     * Maintain outstanding replies for one endpoint.
     * @param events endpoint observations
     */
    public RequestExchangeTracker(MeshEventCounter.Recorder events) {
        this.events = events;
    }

    /** Each channel instance is a distinct local generation, never sent on the wire. */
    @FunctionalInterface
    public interface Generation {
        /** Submit once on this transport.
         * @param peer destination
         * @param request outbound parcel
         * @return local submission result */
        CompletableFuture<Object> send(Address peer, MechaneMeshParcel request);
    }

    private Generation active;

    /** Open admission on a fresh transport after retirement.
     * @param next single-use channel identity */
    public synchronized void start(Generation next) {
        if (active != null) throw new IllegalStateException("Already started");
        active = java.util.Objects.requireNonNull(next);
    }

    /** Close admission and release every slot before allowing a subsequent start. */
    public synchronized void stop() {
        active = null;
        departed(List.of());
        pending.clear();
    }

    private record Pending(
            Generation generation,
            Address address,
            MechaneMeshParcel request,
            MechaneMeshInteractionTypeEnum expected,
            CompletableFuture<MechaneMeshParcel> reply) {}

    private final Map<Topic, Pending> pending = new ConcurrentHashMap<>();

    /**
     * Fail pending waits for departed peers.
     * @param members remaining channel members
     */
    public synchronized void departed(List<Address> members) {
        pending.values().stream()
                .filter(p -> !members.contains(p.address))
                .forEach(p -> p.reply.completeExceptionally(new IllegalStateException("Departed")));
    }

    /**
     * Include submission in the monotonic deadline and release the slot on every exit.
     * @param current channel used for submission
     * @param address observed target member
     * @param request outgoing parcel
     * @param expected matching response kind
     * @param budget nanoseconds available
     * @param start monotonic start time
     * @param controller domain routing view
     * @param capacity maximum pending exchanges
     * @return the validated reply
     * @throws InterruptedException if interrupted
     * @throws TimeoutException if the budget expires
     */
    public MechaneMeshParcel await(
            Generation current,
            Address address,
            MechaneMeshParcel request,
            MechaneMeshInteractionTypeEnum expected,
            long budget,
            long start,
            DomainRoutingTable controller, int capacity)
            throws InterruptedException, TimeoutException {
        var observations = events.snapshot();
        var to = request.targetId();
        var kind = request.interactionType();
        var wait = new Pending(current, address, request, expected, new CompletableFuture<>());
        synchronized (this) {
            if (current == null || current != active) {
                observations.observe(TransportEventEnum.STALE_CALLBACK, request);
                throw new IllegalStateException("Transport retired");
            }
            if (pending.size() >= capacity) {
                observations.observe(TransportEventEnum.CAPACITY_REJECTED, request);
                throw new IllegalStateException("Exchange capacity exhausted");
            }
            if (pending.putIfAbsent(request.parcelId(), wait) != null)
                throw new IllegalStateException("Duplicate pending request");
        }
        try {
            if (Thread.interrupted()) throw new InterruptedException();
            if (!Instant.now().isBefore(request.expiryInstant()) || System.nanoTime() - start >= budget)
                throw new TimeoutException();
            current.send(address, request)
                    .whenComplete(
                            (r, error) -> {
                                synchronized (this) {
                                    if (active != current) observations.observe(TransportEventEnum.STALE_CALLBACK, request);
                                    else if (error != null) wait.reply.completeExceptionally(error);
                                }
                            });
            var response =
                    wait.reply.get(budget - (System.nanoTime() - start), TimeUnit.NANOSECONDS);
            if (System.nanoTime() - start >= budget) throw new TimeoutException();
            synchronized (this) {
                if (active == current && (kind != HEARTBEAT_CHALLENGE
                        || Arrays.equals(request.payload(), response.payload())))
                    controller.contacted(address, to);
            }
            observations.observe(TransportEventEnum.COMPLETED, response);
            if (expected != HEARTBEAT_RESPONSE) {
                observations.observe(SUCCESS.equals(response.payloadType())
                        ? TransportEventEnum.REMOTE_SUCCESS : TransportEventEnum.REMOTE_FAILURE, response);
            }
            return response;
        } catch (InterruptedException interrupted) {
            observations.observe(TransportEventEnum.INTERRUPTED, request);
            throw interrupted;
        } catch (TimeoutException expired) {
            observations.observe(TransportEventEnum.TIMEOUT, request);
            throw expired;
        } catch (ExecutionException | IllegalStateException failure) {
            synchronized (this) {
                if (active == current) controller.failed(to);
            }
            throw new IllegalStateException("Communication failed", failure);
        } finally {
            pending.remove(request.parcelId(), wait);
        }
    }

    /**
     * Complete only the current matching request from the expected sender.
     * @param source receiving generation
     * @param from observed peer
     * @param reply received response
     */
    public synchronized void complete(Generation source, Address from, MechaneMeshParcel reply) {
        if (source == null || active != source) {
            events.observe(TransportEventEnum.STALE_RESPONSE, reply);
            return;
        }
        var wait = pending.get(reply.correlationId());
        if (!Instant.now().isBefore(reply.expiryInstant())) {
            events.observe(TransportEventEnum.LATE, reply);
            return;
        }
        if (wait == null || wait.generation != source
                || !from.equals(wait.address)
                || wait.expected != reply.interactionType()
                || !wait.request.sourceId().equals(reply.targetId())
                || !wait.request.targetId().equals(reply.sourceId())
                || !wait.request.interactionTopic().equals(reply.interactionTopic())
                || !wait.request.expiryInstant().equals(reply.expiryInstant())
                || !(wait.expected == HEARTBEAT_RESPONSE
                        ? PROBE.equals(reply.payloadType())
                        : SUCCESS.equals(reply.payloadType())
                                || FAILURE.equals(reply.payloadType()))
                || !wait.reply.complete(reply)) events.observe(TransportEventEnum.UNMATCHED, reply);
    }
}
