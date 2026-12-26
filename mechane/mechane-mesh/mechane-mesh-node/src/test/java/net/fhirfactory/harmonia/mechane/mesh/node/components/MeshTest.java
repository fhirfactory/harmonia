/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.ListenerRegistry;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.RequestExchangeTracker;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.ListenerTransportTrust;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshListener;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshLimits.Frames;
import net.fhirfactory.harmonia.model.configuration.MeshNames;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import org.jgroups.util.UUID;
import org.junit.jupiter.api.Test;

import static java.nio.charset.StandardCharsets.UTF_8;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ASSESSMENT;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.CONTROL;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.DATA;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.DOMAIN;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.OP;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.REGISTRY;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.WORKER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.controller;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.topic;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.NOTIFICATION;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_REQUEST;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_RESPONSE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercise envelope boundaries, live Foundation ownership and membership changes without a network.
 */
class MeshTest {
    private static final Duration LEASE = Duration.ofSeconds(60);
    private static final Topic ROLE = MeshFixture.endpointRole("a"),
            INSTANCE = ComponentInstanceTopics.create(ROLE),
            PLANT = ComponentInstanceTopics.create(WORKER);

    private static MechaneMeshParcel parcel(MechaneMeshInteractionTypeEnum kind, byte[] data) {
        var now = Instant.now();
        return new MechaneMeshParcel(
                1,
                topic("Id"),
                kind.response() ? topic("Request") : null,
                INSTANCE,
                INSTANCE,
                null,
                null,
                kind,
                OP,
                now,
                now.plus(LEASE),
                WORKER,
                data);
    }

    @Test
    void rejectMalformedBindings() throws Exception {
        var wire = CborParcelCodec.encode(parcel(MESSAGE, new byte[] {1, 2, 3}));
        // Replace the native byte string with a same-length CBOR text string.
        var text = wire.clone();
        int marker = wire.length - 5;
        assertEquals(0x43, wire[marker]);
        text[marker] = 0x63;
        assertThrows(IOException.class, () -> CborParcelCodec.decode(text));
        // Repeat the first key and value within the indefinite-length map.
        int length = "parcelVersion".length() + 2;
        var duplicate = Arrays.copyOf(wire, wire.length + length);
        System.arraycopy(wire, 1, duplicate, wire.length - 1, length);
        duplicate[duplicate.length - 1] = (byte) 0xff;
        assertThrows(IOException.class, () -> CborParcelCodec.decode(duplicate));
        assertThrows(IOException.class, () -> CborParcelCodec.decode(new byte[1048577]));
    }

    @Test
    void binaryCopiesAndStrictRoundTrip() throws Exception {
        for (var kind : MechaneMeshInteractionTypeEnum.values()) {
            var data = DATA.clone();
            var p = parcel(kind, data);
            data[0] = 3;
            p.payload()[0] = 4;
            assertArrayEquals(DATA, p.payload());
            assertEquals(p, CborParcelCodec.decode(CborParcelCodec.encode(p)));
        }
        var p = parcel(MESSAGE, DATA);
        var crossed =
                new MechaneMeshParcel(
                        1,
                        OP,
                        null,
                        INSTANCE,
                        INSTANCE,
                        ROLE,
                        WORKER,
                        MESSAGE,
                        OP,
                        p.sendInstant(),
                        p.expiryInstant(),
                        OP,
                        DATA);
        assertEquals(crossed, CborParcelCodec.decode(CborParcelCodec.encode(crossed)));
        var wire = CborParcelCodec.encode(p);
        assertThrows(
                IOException.class, () -> CborParcelCodec.decode(Arrays.copyOf(wire, wire.length + 1)));
        assertThrows(
                IOException.class, () -> CborParcelCodec.decode(Arrays.copyOf(wire, wire.length - 1)));
        wire["parcelVersion".length() + 2] = 2;
        assertThrows(IOException.class, () -> CborParcelCodec.decode(wire));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new MechaneMeshParcel(
                                1,
                                OP,
                                null,
                                INSTANCE,
                                INSTANCE,
                                null,
                                null,
                                MESSAGE,
                                OP,
                                p.sendInstant(),
                                p.sendInstant(),
                                OP,
                                DATA));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new MechaneMeshParcel(
                                1,
                                OP,
                                null,
                                INSTANCE,
                                INSTANCE,
                                ROLE,
                                null,
                                MESSAGE,
                                OP,
                                p.sendInstant(),
                                p.expiryInstant(),
                                OP,
                                DATA));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        new MechaneMeshParcel(
                                1,
                                OP,
                                null,
                                INSTANCE,
                                INSTANCE,
                                null,
                                null,
                                RMI_RESPONSE,
                                OP,
                                p.sendInstant(),
                                p.expiryInstant(),
                                OP,
                                DATA));
    }

    /** A credential is issued only by real Foundation registration. */
    private static class Owner extends MeshNodeController {
        Owner() {
            super(
                    (k, n) -> MeshFixture.policies(new MeshDiscoveryConfiguration(CONTROL, Map.of(ROLE, WORKER))),
                    REGISTRY);
            initialise();
        }

        ComponentCredential proof() {
            return componentCredential();
        }
    }

    @Test
    void ownershipRevocationAndFanout() {
        var first = new Owner();
        var second = new Owner();
        var a = first.proof();
        var b = second.proof();
        var events = new MeshEventCounter.Recorder();
        var table = new ListenerRegistry(b, events);
        var calls = new AtomicInteger();
        MeshListener ok =
                p -> {
                    calls.incrementAndGet();
                    return DATA;
                };
        MeshListener fails =
                p -> {
                    throw new IOException();
                };
        assertThrows(SecurityException.class, () -> table.change(null, RMI_REQUEST, OP, ok, true));
        table.change(a, RMI_REQUEST, OP, ok, true);
        assertThrows(IllegalStateException.class, () -> table.change(b, RMI_REQUEST, OP, ok, true));
        assertThrows(SecurityException.class, () -> table.change(b, RMI_REQUEST, OP, ok, false));
        assertArrayEquals(DATA, table.dispatch(parcel(RMI_REQUEST, DATA)));
        for (var kind : List.of(MESSAGE, NOTIFICATION)) {
            assertNull(table.dispatch(parcel(kind, DATA)));
            table.change(a, kind, OP, fails, true);
            table.change(b, kind, OP, ok, true);
            assertNull(table.dispatch(parcel(kind, DATA)));
            table.change(a, kind, OP, fails, false);
            assertNotNull(table.dispatch(parcel(kind, DATA)));
        }
        assertEquals(5, calls.get());
        assertEquals(2, events.events().count("NOTIFICATION_FAILURE"));
        first.shutdown();
        assertNull(table.dispatch(parcel(RMI_REQUEST, DATA)));
        assertThrows(SecurityException.class, () -> table.change(a, MESSAGE, OP, ok, true));
        table.change(b, RMI_REQUEST, OP, ok, true);
        table.change(b, RMI_REQUEST, OP, ok, false);
        assertNull(table.dispatch(parcel(RMI_REQUEST, DATA)));
        second.shutdown();
    }

    private static MechaneMeshParcel claim(Topic id, Topic plant) {
        var now = Instant.now();
        return new MechaneMeshParcel(
                1,
                OP,
                null,
                id,
                id,
                null,
                null,
                ENDPOINT_ANNOUNCEMENT,
                ROLE,
                now,
                now.plus(LEASE),
                WORKER,
                plant.getCanonicalName().getBytes(UTF_8));
    }

    @Test
    void affinityIsEarnedAndAmbiguousClaimsAreExcluded() {
        var c = controller();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        var third = UUID.randomUUID();
        var replica = ComponentInstanceTopics.create(ROLE);
        var other = ComponentInstanceTopics.create(WORKER);
        c.domain(DOMAIN).view(List.of(a, b));
        c.domain(DOMAIN).announce(third, claim(INSTANCE, PLANT), LEASE);
        c.domain(DOMAIN).announce(a, claim(INSTANCE, INSTANCE), LEASE);
        assertThrows(NoSuchElementException.class, () -> c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).announce(a, claim(INSTANCE, PLANT), LEASE);
        c.domain(DOMAIN).announce(b, claim(replica, other), LEASE);
        assertEquals(Optional.of(PLANT), c.assertedPlant(DOMAIN, INSTANCE));
        assertBoth(c, replica);
        c.domain(DOMAIN).contacted(a, INSTANCE);
        for (int i = 0; i < 64; i++) assertEquals(INSTANCE, c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).failed(INSTANCE);
        assertBoth(c, replica);
        c.domain(DOMAIN).contacted(a, INSTANCE);
        c.domain(DOMAIN).announce(a, claim(replica, other), LEASE);
        assertEquals(3, c.events().count("IDENTITY_DENIED"));
        c.domain(DOMAIN).view(List.of(a, b, third));
        c.domain(DOMAIN).announce(third, claim(INSTANCE, PLANT), LEASE);
        assertNull(c.domain(DOMAIN).address(INSTANCE));
        assertEquals(replica, c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).view(List.of(a, b));
        assertBoth(c, replica);
        c.domain(DOMAIN).contacted(a, INSTANCE);
        c.domain(DOMAIN).view(List.of(b));
        assertEquals(replica, c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).view(List.of(a, b));
        assertNull(c.domain(DOMAIN).address(INSTANCE));
        c.shutdown();
    }

    @Test
    void rejectPlantReassignmentAndInvalidateOnDisconnect() {
        var c = controller();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        c.domain(DOMAIN).view(List.of(a, b));
        c.domain(DOMAIN).announce(a, claim(INSTANCE, PLANT), LEASE);
        c.domain(DOMAIN).announce(b, claim(ComponentInstanceTopics.create(ROLE), PLANT), LEASE);
        assertThrows(NoSuchElementException.class, () -> c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).view(List.of(a));
        assertEquals(INSTANCE, c.resolveEndpointInstance(DOMAIN, ROLE));
        c.domain(DOMAIN).disconnected();
        assertThrows(NoSuchElementException.class, () -> c.resolveEndpointInstance(DOMAIN, ROLE));
        c.shutdown();
    }

    @Test
    void unmatchedAndExpiredRepliesCannotCompleteCalls() {
        var events = new MeshEventCounter.Recorder();
        var e = new RequestExchangeTracker(events);
        var member = UUID.randomUUID();
        RequestExchangeTracker.Generation source = (peer, request) -> { throw new AssertionError(); };
        e.start(source);
        e.complete(source, member, parcel(RMI_RESPONSE, DATA));
        e.complete(source,
                member,
                new MechaneMeshParcel(
                        1,
                        OP,
                        ROLE,
                        INSTANCE,
                        INSTANCE,
                        null,
                        null,
                        RMI_RESPONSE,
                        OP,
                        Instant.EPOCH,
                        Instant.EPOCH.plusSeconds(1),
                        WORKER,
                        DATA));
        assertEquals(1, events.events().count("UNMATCHED"));
        assertEquals(1, events.events().count("LATE"));
    }

    private static void assertBoth(MeshNodeController c, Topic replica) {
        var seen = new HashSet<Topic>();
        for (int i = 0; i < 128; i++) seen.add(c.resolveEndpointInstance(DOMAIN, ROLE));
        assertEquals(Set.of(INSTANCE, replica), seen);
    }

    @Test
    void sharedTopicVectors() throws Exception {
        var file = Path.of(getClass().getResource("/mesh-topics.tsv").toURI());
        for (var line : Files.readAllLines(file)) {
            var fields = line.split("\t");
            String input = fields[1], expected = fields[2];
            if (fields[0].equals("invalid")) {
                assertThrows(IllegalArgumentException.class, () -> Topic.fromCanonicalNameWithVersion(input));
                continue;
            }
            var value = Topic.fromCanonicalNameWithVersion(input);
            assertEquals(input, value.toString());
            switch (fields[0]) {
                case "domain" -> assertEquals(MeshDomainEnum.values()[Integer.parseInt(expected)],
                        MeshDomainEnum.fromId(value));
                case "unknown" -> assertThrows(IllegalArgumentException.class, () -> MeshDomainEnum.fromId(value));
                case "same" -> assertEquals(value, Topic.fromCanonicalNameWithVersion(expected));
                case "different" -> assertNotEquals(value, Topic.fromCanonicalNameWithVersion(expected));
                case "uri" -> assertEquals(expected, ListenerTransportTrust.uri(value));
                case "instance" -> assertEquals(Boolean.parseBoolean(expected),
                        ComponentInstanceTopics.belongsTo(topic("Echo"), value));
                case "role" -> {
                    if (Boolean.parseBoolean(expected)) MeshDiscoveryConfiguration.requireEndpointRole(value);
                    else assertThrows(IllegalArgumentException.class,
                            () -> MeshDiscoveryConfiguration.requireEndpointRole(value));
                }
                default -> throw new AssertionError(line);
            }
        }
    }

    @Test
    void completeAllocationAndReplacementAreIndependentOfLookupOrder() {
        var names = new HashMap<Topic, Topic>();
        var policies = new HashMap<Topic, MeshDiscoveryConfiguration>();
        var allowed = new MeshDiscoveryConfiguration(CONTROL, Map.of(ROLE, WORKER));
        var other = new MeshDiscoveryConfiguration(CONTROL, Map.of(MeshFixture.endpointRole("other"), WORKER));
        for (var domain : MeshDomainEnum.values()) {
            names.put(domain.getId(), Topic.builder().addEntry("Name", "local" + names.size()).build());
            policies.put(domain.getId(), other);
        }
        var selectors = new MeshNames(names);
        assertEquals(6, selectors.names().size());
        names.put(DOMAIN, selectors.name(MeshDomainEnum.AUDIT));
        assertThrows(IllegalArgumentException.class, () -> new MeshNames(names));
        names.remove(DOMAIN);
        assertThrows(IllegalArgumentException.class, () -> new MeshNames(names));
        var controller = new MeshNodeController((concept, name) -> {
            assertEquals("Concept=MeshNodeController", concept.toString());
            assertTrue(name.isEmpty());
            return new MeshControllerConfiguration(CONTROL, policies, ASSESSMENT);
        }, REGISTRY);
        controller.initialise();
        try {
            var identity = controller.getComponentInstance();
            var routes = controller.domain(DOMAIN);
            assertFalse(controller.supportsDynamicConfiguration());
            assertThrows(IllegalArgumentException.class, () -> controller.domain(topic("Unknown")));
            controller.start();
            policies.put(DOMAIN, allowed);
            var replacement = new MeshControllerConfiguration(CONTROL, policies, ASSESSMENT);
            assertThrows(IllegalStateException.class, () -> controller.updateConfiguration(replacement));
            var member = UUID.randomUUID();
            var contextual = ComponentInstanceTopics.create(ROLE, "A", "N", "P", "Pod");
            routes.view(List.of(member));
            routes.announce(member, claim(contextual, PLANT), LEASE);
            assertThrows(NoSuchElementException.class, () -> controller.resolveEndpointInstance(DOMAIN, ROLE));
            controller.stop();
            controller.updateConfiguration(replacement);
            controller.start();
            assertEquals(identity, controller.getComponentInstance());
            for (var domain : MeshDomainEnum.values()) {
                var view = controller.domain(domain.getId());
                view.view(List.of(member));
                view.announce(member, claim(contextual, PLANT), LEASE);
                if (domain.getId().equals(DOMAIN)) assertEquals(contextual, routes.resolveEndpointInstance(ROLE));
                else assertThrows(NoSuchElementException.class, () -> view.resolveEndpointInstance(ROLE));
            }
            policies.remove(DOMAIN);
            assertThrows(IllegalArgumentException.class, () -> new MeshControllerConfiguration(CONTROL, policies, ASSESSMENT));
        } finally {
            controller.shutdown();
        }
    }

    @Test
    void encodedBaseAndEnrichedFrameHaveSeparateLimits() throws Exception {
        var base = parcel(MESSAGE, new byte[4096]);
        int size = CborParcelCodec.encode(base).length;
        var exact = new Frames(size, size + 69632);
        var shortBudget = new Frames(size - 1, size + 69632);
        assertThrows(IllegalArgumentException.class, () -> new Frames(size, size + 69631));
        assertThrows(IOException.class, () -> CborParcelCodec.encode(base, shortBudget));
        assertThrows(IOException.class, () -> CborParcelCodec.decode(CborParcelCodec.encode(base, exact), shortBudget));
        var crossing = ComponentInstanceTopics.create(ROLE, "A", "B", "C", "D");
        var enriched = new MechaneMeshParcel(1, base.parcelId(), null, INSTANCE, INSTANCE,
                crossing, INSTANCE, MESSAGE, OP, base.sendInstant(), base.expiryInstant(), WORKER, base.payload());
        var frame = CborParcelCodec.encode(enriched, exact);
        assertTrue(frame.length > size);
        assertEquals(enriched, CborParcelCodec.decode(frame, exact));
        assertThrows(IOException.class, () -> CborParcelCodec.decode(new byte[exact.frame() + 1], exact));
    }
}
