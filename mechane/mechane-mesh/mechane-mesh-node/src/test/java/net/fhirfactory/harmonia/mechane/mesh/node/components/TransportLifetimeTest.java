/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.RequestExchangeTracker;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.DomainRoutingTable;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import org.jgroups.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static java.nio.charset.StandardCharsets.UTF_8;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.*;
import static org.junit.jupiter.api.Assertions.*;

/** Control scheduling at submission and discovery, independently of network convergence. */
@Timeout(12)
class TransportLifetimeTest {
    private final MeshEventCounter.Recorder events = new MeshEventCounter.Recorder();
    private final Topic bridge = MeshFixture.endpointRole("Bridge");
    private final Topic participant = MeshFixture.endpointRole("Python");
    private final Topic socket = MeshFixture.topic("Socket");
    private final Topic client = ComponentInstanceTopics.create(participant);
    private final Topic plant = ComponentInstanceTopics.create(MeshFixture.WORKER);
    private final Duration lease = Duration.ofSeconds(20);

    private DomainRoutingTable table() {
        var policy = new MeshDiscoveryConfiguration(MeshFixture.CONTROL,
                Map.of(bridge, MeshFixture.WORKER, participant, MeshFixture.WORKER),
                Map.of(bridge, socket), Set.of(participant));
        var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
        for (var domain : MeshDomainEnum.values()) policies.put(domain.getId(), policy);
        var config = new MeshControllerConfiguration(MeshFixture.CONTROL, policies, MeshFixture.ASSESSMENT);
        return new DomainRoutingTable(MeshFixture.DOMAIN, () -> config, () -> true, c -> false, events);
    }

    private MechaneMeshParcel control(Topic id, Topic nativeId, Topic ws, Topic operation, Topic type, Topic owner) {
        var now = Instant.now();
        return new MechaneMeshParcel(1, ComponentInstanceTopics.create(MeshFixture.OP), null,
                id, id, ws, nativeId, ENDPOINT_ANNOUNCEMENT, operation, now, now.plus(lease), type,
                owner == null ? new byte[0] : owner.getCanonicalNameWithVersion().getBytes(UTF_8));
    }

    @Test
    void concurrentClaimsNeedNewProofAfterWithdrawal() throws Exception {
        var routes = table();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        routes.view(List.of(a, b));
        var left = ComponentInstanceTopics.create(bridge);
        var right = ComponentInstanceTopics.create(bridge);
        var ws = ComponentInstanceTopics.create(socket);
        routes.announce(a, control(left, null, null, bridge, MeshFixture.WORKER,
                ComponentInstanceTopics.create(MeshFixture.WORKER)), lease);
        routes.announce(b, control(right, null, null, bridge, MeshFixture.WORKER,
                ComponentInstanceTopics.create(MeshFixture.WORKER)), lease);
        var first = control(client, left, ws, participant, MeshFixture.WORKER, plant);
        var second = control(client, right, ComponentInstanceTopics.create(socket), participant, MeshFixture.WORKER, plant);
        var gate = new java.util.concurrent.CyclicBarrier(2);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var x = workers.submit(() -> { gate.await(2, TimeUnit.SECONDS); routes.announce(a, first, lease); return null; });
            var y = workers.submit(() -> { gate.await(2, TimeUnit.SECONDS); routes.announce(b, second, lease); return null; });
            x.get(3, TimeUnit.SECONDS);
            y.get(3, TimeUnit.SECONDS);
        }
        assertEquals(1, events.events().count("CONFLICT"));
        assertThrows(NoSuchElementException.class, () -> routes.resolveEndpointInstance(participant));
        var eligible = Topic.fromCanonicalName("Action=Eligible");
        var withdrawal = control(client, right, second.bridgeWebSocketId(),
                Topic.fromCanonicalName("Action=Withdraw"), second.parcelId(), null);
        routes.announce(b, withdrawal, lease);
        routes.announce(b, second, lease);
        routes.announce(a, control(client, left, ws, eligible, first.parcelId(), null), lease);
        assertNull(routes.address(client));
        assertEquals(0, routes.reachable(participant, left));
        var renewal = control(client, left, ws, participant, MeshFixture.WORKER, plant);
        routes.announce(a, renewal, lease);
        assertNull(routes.address(client));
        routes.announce(a, control(client, left, ws, eligible, renewal.parcelId(), null), lease);
        assertEquals(a, routes.address(client));
        assertEquals(client, routes.resolveEndpointInstance(participant));
        assertEquals(1, events.events().count("STALE_CALLBACK"));
        // A withdrawal can overtake a renewal. It cannot remove another claim,
        // and the delayed advertisement cannot restore the withdrawn association.
        var delayed = control(client, left, ws, participant, MeshFixture.WORKER, plant);
        var adapter = new net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.BridgeForwardingAdapter(
                routes, ignored -> {}, (peer, parcel) -> {});
        var action = adapter.withdrawal(delayed);
        routes.announce(a, new MechaneMeshParcel(1, action.parcelId(), null, client, client,
                ws, left, ENDPOINT_ANNOUNCEMENT, action.interactionTopic(), action.sendInstant(),
                action.expiryInstant(), action.payloadType(), action.payload()), lease);
        routes.announce(a, delayed, lease);
        assertTrue(adapter.observed(renewal));
        assertFalse(adapter.observed(delayed));
        assertEquals(2, events.events().count("STALE_CALLBACK"));
        routes.view(List.of(b));
        assertNull(routes.address(client));
    }

    @Test
    void retirementFencesAdmissionCompletionAndDelayedSubmission() throws Exception {
        var slots = new RequestExchangeTracker(events);
        var routes = table();
        var peer = UUID.randomUUID();
        var request = NativeParcelBuilder.parcel(client, client, RMI_REQUEST,
                MeshFixture.OP, MeshFixture.WORKER, new byte[0], lease);
        var sent = new CountDownLatch(1);
        var delayed = new CompletableFuture<Object>();
        RequestExchangeTracker.Generation old = (to, p) -> { sent.countDown(); return delayed; };
        var nextSent = new CountDownLatch(1);
        RequestExchangeTracker.Generation next = (to, p) -> {
            nextSent.countDown();
            return CompletableFuture.completedFuture(null);
        };
        slots.start(old);
        try (var pool = Executors.newSingleThreadExecutor()) {
            var pending = pool.submit(() -> slots.await(old, peer, request, RMI_RESPONSE,
                    lease.toNanos(), System.nanoTime(), routes, 1));
            assertTrue(sent.await(2, TimeUnit.SECONDS));
            assertThrows(IllegalStateException.class, () -> slots.await(old, peer, request,
                    RMI_RESPONSE, lease.toNanos(), System.nanoTime(), routes, 1));
            assertEquals(1, events.events().count("CAPACITY_REJECTED"));
            slots.stop();
            slots.start(next);
            assertInstanceOf(IllegalStateException.class,
                    assertThrows(ExecutionException.class, () -> pending.get(2, TimeUnit.SECONDS)).getCause());
            assertThrows(IllegalStateException.class, () -> slots.await(old, peer, request,
                    RMI_RESPONSE, lease.toNanos(), System.nanoTime(), routes, 1));
            // Reuse the correlation deliberately. Generation must still discriminate.
            var current = pool.submit(() -> slots.await(next, peer, request, RMI_RESPONSE,
                    lease.toNanos(), System.nanoTime(), routes, 1));
            assertTrue(nextSent.await(2, TimeUnit.SECONDS));
            var reply = NativeParcelBuilder.reply(request, Instant.now(), new byte[0]);
            delayed.completeExceptionally(new IllegalStateException());
            slots.complete(old, peer, reply);
            assertFalse(current.isDone());
            slots.complete(next, peer, reply);
            assertSame(reply, current.get(2, TimeUnit.SECONDS));
            assertEquals(1, events.events().count("STALE_RESPONSE"));
            assertEquals(2, events.events().count("STALE_CALLBACK"));
        } finally {
            slots.stop();
        }
    }
}
