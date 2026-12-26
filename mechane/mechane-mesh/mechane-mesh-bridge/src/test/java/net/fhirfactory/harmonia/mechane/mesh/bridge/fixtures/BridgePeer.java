/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import java.nio.file.Files;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeController;
import net.fhirfactory.harmonia.mechane.mesh.node.components.MeshNodeEndpoint;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshLimits;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;

import static net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.BridgeFixture.group;
import static net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.BridgeFixture.id;
import static net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.BridgeFixture.role;
import static net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures.BridgeFixture.routers;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.CONTROL;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.HOST;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.OP;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.REGISTRY;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ROOT;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ROUTER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.SLOW;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.WORKER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.sendOriginal;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.topic;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.NOTIFICATION;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_REQUEST;

/**
 * Native peer on the user-space domain. Publish only synthetic observations in the test directory.
 */
final class BridgePeer extends MeshNodeEndpoint {
    private static final MeshDomainEnum DOMAIN = MeshDomainEnum.USER_SPACE_RMI;
    private static final Topic AGG = topic("Aggregate");
    private final AtomicInteger secondInvocations = new AtomicInteger();
    private final byte[] bytes = new byte[256];

    private BridgePeer(MeshNodeController c) {
        super(
                (k, n) ->
                        new MeshConfiguration(
                                role("Java", DOMAIN), DOMAIN.getId(),
                                new Endpoint(
                                        id("a", WORKER, Set.of(ROUTER)),
                                        group(DOMAIN),
                                        HOST,
                                        DOMAIN.getId().toString(),
                                        routers(DOMAIN),
                                        ComponentInstanceTopics.create(WORKER),
                                        Duration.ofSeconds(3),
                                        Duration.ofSeconds(2),
                                        Duration.ofSeconds(30), new MeshLimits.Native(400, 3, 1500,
                                                Duration.ofSeconds(4), 128, MeshLimits.Frames.STANDARD))),
                REGISTRY,
                c, DOMAIN, Topic.fromCanonicalName("Name=Peer"));
        for (int i = 0; i < bytes.length; i++) bytes[i] = (byte) i;
    }

    private void bind() {
        for (var kind : List.of(RMI_REQUEST, MESSAGE, NOTIFICATION))
            registerListener(
                    componentCredential(),
                    kind,
                    OP,
                    p -> {
                        Files.write(ROOT.resolve("seen-" + kind), CborParcelCodec.encode(p));
                        return p.payload();
                    });
        registerListener(
                componentCredential(),
                RMI_REQUEST,
                SLOW,
                p -> {
                    Thread.sleep(500);
                    return bytes;
                });
        registerListener(
                componentCredential(),
                MESSAGE,
                AGG,
                p -> {
                    throw new IllegalArgumentException();
                });
        registerListener(
                componentCredential(),
                MESSAGE,
                AGG,
                p -> {
                    secondInvocations.incrementAndGet();
                    return bytes;
                });
    }

    static void run(Scanner input) throws Exception {
        var c = new MeshNodeController((k, n) -> BridgeFixture.controllerPolicy(), REGISTRY);
        c.initialise();
        c.start();
        var e = new BridgePeer(c);
        try {
            e.initialise();
            e.start();
            e.bind();
            System.out.println("@" + e.getComponentInstance().getCanonicalName());
            Topic target = null;
            while (input.hasNextLine()) {
                var cmd = input.nextLine();
                if (cmd.equals("stop")) break;
                try {
                    Object result =
                            switch (cmd) {
                                case "resolve" -> {
                                    e.announce();
                                    target = c.resolveEndpointInstance(DOMAIN.getId(), role("Python", DOMAIN));
                                    yield target.getCanonicalName();
                                }
                                case "original" -> {
                                    sendOriginal(e, c, target, e.bytes);
                                    yield "sent";
                                }
                                case "rmi" ->
                                        Arrays.equals(
                                                e.bytes,
                                                e.rmi(target, OP, OP, e.bytes).orElseThrow());
                                case "message" -> e.message(target, OP, OP, e.bytes);
                                case "aggregate" -> e.message(target, AGG, OP, e.bytes);
                                case "reject" -> e.rmi(target, CONTROL, OP, e.bytes).isEmpty();
                                case "slow" ->
                                        e.rmi(target, SLOW, OP, e.bytes, Duration.ofMillis(180))
                                                .isPresent();
                                case "heartbeat" -> e.heartbeat(target).status();
                                case "notify" -> {
                                    e.notify(target, OP, OP, e.bytes)
                                            .toCompletableFuture()
                                            .get(2, java.util.concurrent.TimeUnit.SECONDS);
                                    yield "sent";
                                }
                                case "SECOND" -> e.secondInvocations.get();
                                case "conflict" -> c.events().count("CONFLICT");
                                case "withdrawn" -> c.events().count("WITHDRAWN");
                                default -> e.events().count(cmd);
                            };
                    System.out.println("@" + result);
                } catch (NoSuchElementException missing) {
                    System.out.println("@missing");
                } catch (TimeoutException expired) {
                    System.out.println("@timeout");
                } catch (IllegalStateException denied) {
                    System.out.println("@unavailable");
                }
            }
        } finally {
            e.shutdown();
            c.shutdown();
        }
    }
}
