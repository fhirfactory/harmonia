/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.PlantTrustManager;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Admission;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Identity;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshLimits;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import net.fhirfactory.harmonia.model.operations.OperationalState;

import static java.time.Duration.ofMillis;
import static java.time.Duration.ofSeconds;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.NOTIFICATION;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_REQUEST;

/** Independent test JVM. Only the driver uses stdin, never the transport under test. */
public final class MeshFixture extends MeshNodeEndpoint {
    static final Topic DOMAIN = MeshDomainEnum.USER_SPACE_RMI.getId();

    public static final MeshControllerConfiguration.Assessment ASSESSMENT =
            new MeshControllerConfiguration.Assessment(ofSeconds(60), ofSeconds(10),
                    ofSeconds(8), ofSeconds(5));

    static Topic endpointRole(String value) {
        return Topic.fromCanonicalName("Concept=MeshNodeEndpoint.Role=" + value);
    }

    static MeshControllerConfiguration policies(MeshDiscoveryConfiguration policy) {
        var views = new HashMap<Topic, MeshDiscoveryConfiguration>();
        for (var domain : MeshDomainEnum.values()) views.put(domain.getId(), policy);
        return new MeshControllerConfiguration(CONTROL, views, ASSESSMENT);
    }

    public static final Topic WORKER = topic("Worker"),
            ROUTER = topic("Router"),
            OP = topic("Echo"),
            SLOW = topic("Slow"),
            CONTROL = topic("Controller");

    /**
     * Save the exact outgoing wire image before sending to the currently resolved member.
     * @param endpoint native test participant
     * @param controller participant discovery owner
     * @param target remote participant under test
     * @param payload synthetic notification body
     * @throws IOException if encoding or writing the comparison file fails
     */
    public static void sendOriginal(
            MeshNodeEndpoint endpoint, MeshNodeController controller, Topic target, byte[] payload)
            throws IOException {
        var original = NativeParcelBuilder.parcel(
                endpoint.getComponentInstance(), target, NOTIFICATION, OP, OP, payload, ofSeconds(3));
        Files.write(ROOT.resolve("original"), CborParcelCodec.encode(original));
        endpoint.relay(Objects.requireNonNull(controller.domain(DOMAIN).address(target)), original);
    }

    /**
     * Build a synthetic role shared by the loopback fixtures.
     * @param value role suffix
     * @return canonical fixture role
     */
    public static Topic topic(String value) {
        return Topic.fromCanonicalName("Role=" + value);
    }

    public static final ComponentRegistry REGISTRY =
            new ComponentRegistry() {
                private final Set<Topic> live = ConcurrentHashMap.newKeySet();

                public void register(Topic c, Topic r, Topic i, OperationalState s) {
                    if (!live.add(i)) throw new IllegalStateException();
                }

                public void withdraw(Topic i) {
                    if (!live.remove(i)) throw new IllegalStateException();
                }

                public void report(Topic i, OperationalState s) {
                    if (!live.contains(i)) throw new IllegalStateException();
                }

                public Optional<Topic> parentOf(Topic i) {
                    return Optional.empty();
                }
            };
    public static final String HOST = "127.0.0.1";
    public static final Path ROOT = Path.of(System.getenv().getOrDefault("WORK", "."));
    static final byte[] DATA = {0, 1, -1};

    static MeshNodeController controller() {
        return controller(false);
    }

    /** Withhold a valid remote role from this plant's discovery policy only. */
    private static MeshNodeController controller(boolean restricted) {
        var c =
                new MeshNodeController(
                        (k, n) ->
                                policies(new MeshDiscoveryConfiguration(
                                        CONTROL,
                                        restricted
                                                ? Map.of(endpointRole("a"), WORKER)
                                                : Map.of(endpointRole("a"), WORKER, endpointRole("z"), WORKER))),
                        REGISTRY);
        c.initialise();
        c.start();
        return c;
    }

    /**
     * Select the generated credential and expected adjacent role.
     * @param name local credential stem
     * @param router true for the repeater side
     * @return fixture identity referencing the temporary stores
     */
    public static Identity identity(String name, boolean router) {
        return new Identity(
                router ? ROUTER : WORKER,
                ROOT.resolve(name + ".p12"),
                ROOT.resolve("pass"),
                ROOT.resolve("ca.pem"),
                Set.of(router ? WORKER : ROUTER));
    }

    private MeshFixture(String name, List<String> addresses, MeshNodeController c, String token) {
        super(
                (k, n) ->
                        new MeshConfiguration(
                                endpointRole(name), DOMAIN,
                                new Endpoint(
                                        identity(name, false),
                                        new Admission(
                                                ROOT.resolve("group.p12"),
                                                ROOT.resolve("pass"),
                                                ROOT.resolve(token)),
                                        HOST,
                                        "native",
                                        addresses,
                                        ComponentInstanceTopics.create(WORKER),
                                        ofSeconds(2),
                                        ofSeconds(8),
                                        ofSeconds(60), new MeshLimits.Native(400, 3, 1500, ofSeconds(4),
                                                128, MeshLimits.Frames.STANDARD))),
                REGISTRY,
                c, MeshDomainEnum.USER_SPACE_RMI, topic("Native"));
    }

    private final CountDownLatch held = new CountDownLatch(1), resume = new CountDownLatch(1);

    private void subscribe() {
        registerListener(
                componentCredential(),
                RMI_REQUEST,
                topic("Held"),
                p -> {
                    held.countDown();
                    if (!resume.await(3, TimeUnit.SECONDS)) throw new IllegalStateException();
                    return DATA;
                });
        for (var kind : List.of(RMI_REQUEST, MESSAGE, NOTIFICATION))
            registerListener(componentCredential(), kind, OP, p -> p.payload());
        registerListener(
                componentCredential(),
                RMI_REQUEST,
                SLOW,
                p -> {
                    Thread.sleep(500);
                    return DATA;
                });
    }

    /**
     * Send a single observation over the driver control channel.
     * @param result synthetic control response
     */
    public static void report(Object result) {
        System.out.println("@" + result);
    }

    /** Exercise the real endpoint update boundary before an ordinary channel restart. */
    private void replaceAndRestart() throws Exception {
        var original = getConfiguration();
        var identity = getComponentInstance();
        var previous = (Endpoint) original.settings();
        if (supportsDynamicConfiguration()) throw new AssertionError("Dynamic replacement enabled");
        try {
            updateConfiguration(original);
            throw new AssertionError("Live replacement allowed");
        } catch (IllegalStateException expected) {
            if (getConfiguration() != original) throw new AssertionError();
        }
        stop();
        var role = getComponentRole();
        updateConfiguration(new MeshConfiguration(role, DOMAIN, previous));
        for (var invalid : List.of(
                new MeshConfiguration(endpointRole("other"), DOMAIN, previous),
                new MeshConfiguration(role, MeshDomainEnum.AUDIT.getId(), previous))) {
            try {
                updateConfiguration(invalid);
                throw new AssertionError("Identity change accepted");
            } catch (IllegalArgumentException expected) {
                if (!getConfiguration().domain().equals(DOMAIN)) throw new AssertionError();
            }
        }
        var limits = previous.limits();
        int reconnect = limits.reconnectMillis() + 1;
        var replacement = new Endpoint(previous.identity(), previous.admission(), previous.bind(),
                previous.cluster(), previous.routers(), previous.plantInstance(), previous.timeout(),
                previous.lifetime(), previous.lease(), new MeshLimits.Native(reconnect,
                limits.discoveryRuns(), limits.joinMillis(), limits.heartbeat(), limits.capacity(),
                limits.frames()));
        updateConfiguration(new MeshConfiguration(role, DOMAIN, replacement));
        start();
        if (!identity.equals(getComponentInstance()) || !role.equals(getComponentRole())
                || TransportProbe.reconnectInterval(this) != reconnect) throw new AssertionError();
        System.err.println("PASS STOPPED replacement, stable identity and TUNNEL interval " + reconnect);
    }

    /** Keep the control plane outside JGroups to observe total loss. */
    public static void main(String[] args) throws Exception {
        if (args[0].equals("policy")) {
            var id = identity("a", false);
            var events = new MeshEventCounter.Recorder();
            var trust = new PlantTrustManager(id, events);
            try (var socket =
                    (javax.net.ssl.SSLSocket)
                            trust.tls()
                                    .getSSLContext()
                                    .getSocketFactory()
                                    .createSocket(HOST, Integer.parseInt(args[1]))) {
                socket.setSoTimeout(2500);
                socket.startHandshake();
            }
            var wrong =
                    new Identity(WORKER, id.store(), id.password(), id.authority(), Set.of(WORKER));
            var denied = new PlantTrustManager(wrong, events);
            try (var socket =
                    (javax.net.ssl.SSLSocket)
                            denied.tls()
                                    .getSSLContext()
                                    .getSocketFactory()
                                    .createSocket(HOST, Integer.parseInt(args[1]))) {
                socket.setSoTimeout(2500);
                socket.startHandshake();
                throw new AssertionError("Unexpected router role accepted");
            } catch (javax.net.ssl.SSLHandshakeException expected) {
                if (events.events().count("TLS_DENIED") != 1) throw expected;
            }
            for (String key : List.of("missing", "wrong", "expired")) {
                try {
                    new PlantTrustManager(identity(key, false), events);
                    throw new AssertionError("Bad local credential accepted");
                } catch (IllegalArgumentException absent) {
                    if (!key.equals("missing")) throw absent;
                } catch (java.security.cert.CertificateException expected) {
                    if (key.equals("missing")) throw expected;
                    /* Rejected at bootstrap. */
                }
            }
            System.out.println(
                    "PASS outbound role checks, missing, wrong and expired plant credential");
            return;
        }
        if (args[0].equals("wire")) {
            Files.write(
                    ROOT.resolve("output"),
                    CborParcelCodec.encode(
                            CborParcelCodec.decode(Files.readAllBytes(ROOT.resolve("input")))));
            return;
        }
        var input = new Scanner(System.in);
        String name = args[0];
        boolean restricted = name.equals("restricted");
        if (restricted) name = "a";
        var c = controller(restricted);
        TransportProbe retiring = null;
        ReceiveBarrier barrier = null;
        var e =
                new MeshFixture(
                        name,
                        Arrays.stream(args).skip(2).map(port -> HOST + "[" + port + "]").toList(),
                        c,
                        args[1]);
        try {
            e.initialise();
            e.start();
            e.subscribe();
            report("ready");
            Topic peer = endpointRole(name.equals("a") ? "z" : "a");
            Topic target = null;
            while (input.hasNextLine()) {
                String cmd = input.nextLine();
                if (cmd.equals("stop")) break;
                try {
                    switch (cmd) {
                        case "held" -> report(e.held.await(2, TimeUnit.SECONDS));
                        case "resume" -> {
                            e.resume.countDown();
                            report("released");
                        }
                        case "wait" ->
                                report(
                                        e.rmi(target, topic("Held"), OP, DATA, ofMillis(1200))
                                                .isPresent());
                        case "offline" -> {
                            try {
                                e.rmi(target, OP, OP, DATA);
                                report("unexpected");
                            } catch (IllegalStateException unavailable) {
                                report("unavailable");
                            }
                        }
                        case "observe" -> {
                            retiring = new TransportProbe(e);
                            report("observing");
                        }
                        case "barrier" -> {
                            barrier = retiring.delayOneReceive();
                            report("armed");
                        }
                        case "close-held" -> {
                            try {
                                if (!barrier.held.await(3, TimeUnit.SECONDS))
                                    throw new AssertionError("No multicast");
                                e.stop();
                            } finally {
                                barrier.release.countDown();
                            }
                            if (!barrier.finished.await(3, TimeUnit.SECONDS))
                                throw new AssertionError("No completion");
                            e.start();
                            report("started");
                        }
                        case "pool" -> report(retiring.sample());
                        case "plant" ->
                                report(
                                        ((Endpoint) e.getConfiguration().settings())
                                                .plantInstance()
                                                .getCanonicalName());
                        case "instance" -> report(e.getComponentInstance().getCanonicalName());
                        case "resolved" ->
                                report(c.resolveEndpointInstance(DOMAIN, peer).getCanonicalName());
                        case "owner" ->
                                report(c.assertedPlant(DOMAIN, target).orElseThrow().getCanonicalName());
                        case "denied" -> report(c.events().count("IDENTITY_DENIED") > 0);
                        case "links" -> report(e.connections());
                        case "discover" -> {
                            e.announce();
                            try {
                                target = c.resolveEndpointInstance(DOMAIN, peer);
                                report("found");
                            } catch (NoSuchElementException missing) {
                                report("missing");
                            }
                        }
                        case "rmi" ->
                                report(
                                        Arrays.equals(
                                                DATA, e.rmi(target, OP, OP, DATA).orElseThrow()));
                        case "reject" -> report(e.rmi(target, CONTROL, OP, DATA).isEmpty());
                        case "message" -> report(e.message(target, OP, OP, DATA));
                        case "notify" -> {
                            e.notify(target, OP, OP, DATA)
                                    .toCompletableFuture()
                                    .get(2, TimeUnit.SECONDS);
                            report("sent");
                        }
                        case "heartbeat" -> report(e.heartbeat(target).status());
                        case "short", "slow" ->
                                report(
                                        e.rmi(
                                                        target,
                                                        cmd.equals("slow") ? SLOW : OP,
                                                        OP,
                                                        DATA,
                                                        ofMillis(180))
                                                .isPresent());
                        case "restart" -> {
                            e.replaceAndRestart();
                            report("started");
                        }
                        default -> report(e.events().count(cmd));
                    }
                } catch (TimeoutException timeout) {
                    report("timeout");
                }
            }
        } finally {
            e.shutdown();
            c.shutdown();
        }
    }
}
