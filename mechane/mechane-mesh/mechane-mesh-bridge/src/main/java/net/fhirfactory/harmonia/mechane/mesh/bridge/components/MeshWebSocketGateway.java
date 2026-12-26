/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.components;

import io.undertow.Handlers;
import io.undertow.Undertow;
import io.undertow.UndertowOptions;
import io.undertow.websockets.core.AbstractReceiveListener;
import io.undertow.websockets.core.BufferedBinaryMessage;
import io.undertow.websockets.core.StreamSourceFrameChannel;
import io.undertow.websockets.core.WebSocketCallback;
import io.undertow.websockets.core.WebSocketChannel;
import io.undertow.websockets.core.WebSockets;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.nio.ByteBuffer;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_CHALLENGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_RESPONSE;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.GatewayPort;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.BridgeForwardingAdapter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.ListenerTransportTrust;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Gateway;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.xnio.IoUtils;
import org.xnio.Options;
import org.xnio.SslClientAuthMode;
import org.xnio.XnioWorker;

import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT;

/**
 * One WSS boundary. Owns live authenticated socket bindings only. Discovery and ambiguity decisions
 * stay with the controller. Transport libraries own every callback thread.
 */
public abstract class MeshWebSocketGateway extends MechaneSoftwareComponent<MeshConfiguration>
        implements BridgeForwardingAdapter.Receiver, GatewayPort {
    // Lazy proxy. Read the phase only on admission, never during plant construction.
    @Inject @Named("meshParticipantAdmission") private BooleanSupplier admission;
    private final MeshPort endpoint;
    private final Topic domain;
    private final Topic name;
    private final MeshEventCounter.Recorder recorder = new MeshEventCounter.Recorder();
    private BridgeForwardingAdapter forwarding;
    private Topic websocket, bridge;
    private ListenerTransportTrust trust;
    // The monitor covers only local ownership and retirement, never transport work.
    private volatile Object generation;
    private final Map<Topic, Session> owners = new ConcurrentHashMap<>();
    private final Set<WebSocketChannel> channels = ConcurrentHashMap.newKeySet();
    private volatile Undertow server;
    /** Keep evidence of the retiring executor even if Undertow clears its worker reference. */
    private XnioWorker retiring;

    /** Capture lazy dependencies without acquiring transport or resolving identities.
     * @param endpoint domain-local forwarding endpoint
     * @param server local configuration service
     * @param registry plant registration authority
     * @param domain assigned domain
     * @param name bootstrap Name
     */
    protected MeshWebSocketGateway(MeshPort endpoint, ConfigurationServer<MeshConfiguration> server,
            ComponentRegistry registry, MeshDomainEnum domain, Topic name) {
        super(server, registry);
        this.endpoint = endpoint;
        this.domain = domain.getId();
        this.name = name;
    }

    @Override
    protected Topic specifyComponentConcept() {
        return Topic.fromCanonicalName("Concept=MeshWebSocketGateway");
    }

    @Override
    protected Optional<Topic> specifyComponentName() { return Optional.of(name); }

    @Override
    public MeshEventCounter events() { return recorder.events(); }

    private Gateway binding() { return (Gateway) getConfiguration().settings(); }

    @Override
    protected void applyConfiguration(MeshConfiguration proposed) {
        if (!domain.equals(proposed.domain()) || !(proposed.settings() instanceof Gateway next)
                || trust != null && !binding().identity().equals(next.identity()))
            throw new IllegalArgumentException("Invalid listener allocation or credential change");
        if (trust == null) {
            try {
                trust = new ListenerTransportTrust(next.identity(), recorder);
            } catch (Exception invalid) {
                throw new IllegalStateException("Invalid listener credential", invalid);
            }
        }
    }

    @Override
    protected void initialiseComponent() {
        if (!domain.equals(endpoint.getConfiguration().domain()))
            throw new IllegalArgumentException("Wrong forwarding domain");
        bridge = endpoint.getComponentInstance();
        websocket = getComponentInstance();
    }

    @Override
    protected void startComponent() {
        if (!endpoint.ready()) throw new IllegalStateException("Native endpoint unavailable");
        generation = new Object();
        forwarding = endpoint.forwarding();
        forwarding.bind(this);
        try {
            trust.validateLocal();
            open();
            if (!bound()) throw new IllegalStateException("Listener unavailable");
            recorder.observe(TransportEventEnum.LISTENING);
            setOperationalState(new OperationalState(OperationalStatusEnum.OPERATIONAL));
        } catch (Exception failure) {
            var problem = new IllegalStateException("Listener start failed", failure);
            try {
                release();
            } catch (RuntimeException | Error cleanup) {
                problem.addSuppressed(cleanup);
            }
            throw problem;
        }
    }

    private boolean bound() {
        var current = server;
        return current != null && current.getWorker() != null && !current.getWorker().isShutdown()
                && !current.getListenerInfo().isEmpty() && !current.getListenerInfo().getFirst().isSuspended();
    }

    /** Publish observed listener loss on the caller's assessment path, outside transport callbacks. */
    @Override
    public OperationalState reassess() {
        if (getLifecycleState() == LifecycleStateEnum.STARTED) {
            var status = listening() ? OperationalStatusEnum.OPERATIONAL : OperationalStatusEnum.FAILED;
            if (getOperationalState().status() != status) setOperationalState(new OperationalState(status));
        }
        return getOperationalState();
    }

    @Override
    public boolean listening() {
        return getLifecycleState() == LifecycleStateEnum.STARTED && bound() && endpoint.ready();
    }

    /** Quiesce new participation at plant stop while established sessions drain until stage seven. */
    @Override
    public boolean admitting() {
        return listening() && admission.getAsBoolean();
    }

    /**
     * Require the TLS peer leaf from the actual connection at upgrade. No forwarded identity
     * headers.
     */
    private void open() {
        var lifetime = generation;
        var nativeSettings = (Endpoint) endpoint.getConfiguration().settings();
        if (!nativeSettings.limits().frames().equals(binding().limits().frames())) {
            throw new IllegalStateException("Inconsistent crossing budgets");
        }
        server =
                Undertow.builder()
                        .setIoThreads(binding().limits().ioThreads())
                        .setWorkerThreads(binding().limits().workers())
                        .setServerOption(UndertowOptions.SHUTDOWN_TIMEOUT, binding().limits().shutdownMillis())
                        .addHttpsListener(
                                binding().port(),
                                binding().bind(),
                                trust.tls().getSSLContext())
                        .setSocketOption(Options.SSL_CLIENT_AUTH_MODE, SslClientAuthMode.REQUIRED)
                        .setHandler(
                                exchange -> {
                                    if (!admitting()) {
                                        exchange.setStatusCode(503).endExchange();
                                        return;
                                    }
                                    if (!"/mesh".equals(exchange.getRequestPath())) {
                                        exchange.setStatusCode(404).endExchange();
                                        return;
                                    }
                                    var cert =
                                            (X509Certificate)
                                                    exchange.getConnection()
                                                            .getSslSession()
                                                            .getPeerCertificates()[0];
                                    var role = ListenerTransportTrust.role(cert);
                                    Handlers.websocket(
                                                    (request, socket) ->
                                                            new Session(socket, role, lifetime).open())
                                            .handleRequest(exchange);
                                })
                        .build();
        server.start();
    }

    @Override
    protected void stopComponent() {
        release();
        setOperationalState(new OperationalState(OperationalStatusEnum.STOPPED));
    }

    @Override
    protected void shutdownComponent() {
        release();
        trust = null;
    }

    /** Admission has already closed. Withdraw while native forwarding is available. */
    private void release() {
        var current = server;
        synchronized (owners) {
            generation = null;
        }
        // Close tasks can be delayed until after Undertow stops. Publish each
        // withdrawal now while native forwarding is still available.
        for (var session : Set.copyOf(owners.values())) session.releaseClaim();
        Throwable first = null;
        for (var socket : Set.copyOf(channels)) {
            try {
                socket.close();
            } catch (Exception | Error failed) {
                if (first == null) first = failed;
                else if (first != failed) first.addSuppressed(failed);
            }
        }
        try {
            if (current != null) {
                if (retiring == null) retiring = current.getWorker();
                current.stop();
                if (retiring != null && !retiring.isTerminated())
                    throw new IllegalStateException("Listener worker release unconfirmed");
                retiring = null;
                server = null;
                recorder.observe(TransportEventEnum.CLOSED);
            }
            if (channels.stream().anyMatch(WebSocketChannel::isOpen))
                throw new IllegalStateException("Session release unconfirmed");
            owners.clear();
            channels.clear();
        } catch (RuntimeException | Error failed) {
            if (first == null) first = failed;
            else if (first != failed) first.addSuppressed(failed);
        }
        if (forwarding != null) forwarding.bind(null);
        if (first instanceof Error error) throw error;
        if (first instanceof RuntimeException failure) throw failure;
        if (first != null) throw new IllegalStateException("Session close failed", first);
    }

    /**
     * JGroups has already checked the native sender. Only the uniquely associated live client can
     * receive.
     */
    @Override
    public void deliver(MechaneMeshParcel p) {
        var session = owners.get(p.targetId());
        if (!listening() || p.bridgeJGroupsId() != null
                || session == null
                || !session.routable()
                || !forwarding.via(p.targetId(), bridge, websocket)) {
            recorder.observe(TransportEventEnum.UNROUTABLE);
            return;
        }
        session.write(enrich(p));
    }

    /** Observation permits a challenge. Only controller acceptance permits confirmation. */
    @Override
    public void confirm(MechaneMeshParcel p) {
        if (!listening() || !bridge.equals(p.bridgeJGroupsId()) || !websocket.equals(p.bridgeWebSocketId())) return;
        var session = owners.get(p.sourceId());
        if (session == null || !session.live()) return;
        var claim = session.claim;
        if (p.parcelId().equals(claim.parcelId()) && forwarding.observed(p)) {
            session.challenge(claim);
        } else if (claim.parcelId().equals(p.payloadType()) && forwarding.confirmed(p)) {
            session.assessedUntil = claim.expiryInstant();
            session.write(p);
        }
    }

    private MechaneMeshParcel enrich(MechaneMeshParcel p) {
        return new MechaneMeshParcel(
                p.parcelVersion(),
                p.parcelId(),
                p.correlationId(),
                p.sourceId(),
                p.targetId(),
                websocket,
                bridge,
                p.interactionType(),
                p.interactionTopic(),
                p.sendInstant(),
                p.expiryInstant(),
                p.payloadType(),
                p.payload());
    }

    /**
     * One authenticated connection can own one assertion. Renewals must preserve plant and
     * endpoint.
     */
    private final class Session extends AbstractReceiveListener {
        private final WebSocketChannel socket;
        private final String role;
        private volatile MechaneMeshParcel claim;
        private final Object lifetime;
        private final BridgeForwardingAdapter transport;
        private MechaneMeshParcel probe;
        private volatile Instant assessedUntil = Instant.EPOCH;

        /** Never transfer the predecessor's routing permission to a replacement socket. */
        private boolean routable() {
            return live() && Instant.now().isBefore(assessedUntil);
        }
        private boolean closed;

        Session(WebSocketChannel socket, String role, Object lifetime) {
            this.lifetime = lifetime;
            this.transport = forwarding;
            this.socket = socket;
            this.role = role;
        }

        void open() {
            int limit = binding().limits().sessions();
            synchronized (owners) {
                if (generation == lifetime && channels.size() < limit) channels.add(socket);
            }
            if (!channels.contains(socket)) {
                IoUtils.safeClose(socket);
                return;
            }
            socket.addCloseTask(ws -> withdraw());
            if (!admitting()) {
                IoUtils.safeClose(socket);
                return;
            }
            socket.setIdleTimeout(binding().limits().admissionMillis());
            socket.getReceiveSetter().set(this);
            socket.resumeReceives();
            recorder.observe(TransportEventEnum.WSS_CONNECTED);
        }

        boolean live() {
            var p = claim;
            return generation == lifetime && p != null
                    && Instant.now().isBefore(p.expiryInstant())
                    && socket.isOpen()
                    && owners.get(p.sourceId()) == this;
        }

        /** Bound fragments before pooling a complete binary parcel. */
        @Override
        protected long getMaxBinaryBufferSize() {
            return binding().limits().frames().frame();
        }

        /** Reject text without buffering arbitrary input. */
        @Override
        protected void onText(WebSocketChannel ws, StreamSourceFrameChannel message) {
            IoUtils.safeClose(ws);
        }

        /** Reassemble exactly one map and release Undertow's pooled buffers on every path. */
        @Override
        protected void onFullBinaryMessage(WebSocketChannel ws, BufferedBinaryMessage message) {
            try (var pooled = message.getData()) {
                ByteBuffer buffer = WebSockets.mergeBuffers(pooled.getResource());
                byte[] bytes = new byte[buffer.remaining()];
                buffer.get(bytes);
                accept(CborParcelCodec.decode(bytes, binding().limits().frames()));
            } catch (Exception invalid) {
                recorder.observe(TransportEventEnum.WSS_DENIED);
                IoUtils.safeClose(socket);
            }
        }

        /** Only one pending challenge per session. Renewal retires the previous challenge. */
        private void challenge(MechaneMeshParcel current) {
            var window = ((Endpoint) endpoint.getConfiguration().settings()).limits().heartbeat();
            var request = NativeParcelBuilder.parcel(bridge, current.sourceId(), HEARTBEAT_CHALLENGE,
                    NativeParcelBuilder.PROBE, NativeParcelBuilder.PROBE,
                    java.util.UUID.randomUUID().toString().getBytes(java.nio.charset.StandardCharsets.UTF_8), window);
            synchronized (owners) {
                if (closed || lifetime != generation || claim != current || owners.get(current.sourceId()) != this)
                    return;
                probe = request;
            }
            write(enrich(request));
        }

        /** Compare and consume the proof before announcing it. A replay cannot extend the lease. */
        private void assess(MechaneMeshParcel response) {
            MechaneMeshParcel current;
            synchronized (owners) {
                current = claim;
                if (closed || lifetime != generation || owners.get(response.sourceId()) != this
                        || probe == null || !probe.parcelId().equals(response.correlationId())
                        || !probe.expiryInstant().equals(response.expiryInstant())
                        || !probe.interactionTopic().equals(response.interactionTopic())
                        || !probe.payloadType().equals(response.payloadType())
                        || !Arrays.equals(probe.payload(), response.payload())) {
                    recorder.observe(TransportEventEnum.STALE_RESPONSE);
                    return;
                }
                probe = null;
            }
            if (live()) transport.announce(enrich(transport.eligibility(current, binding().lease())));
        }

        private void accept(MechaneMeshParcel p) {
            if (generation != lifetime) {
                recorder.observe(TransportEventEnum.STALE_CALLBACK);
                return;
            }
            if (!listening() || p.bridgeJGroupsId() != null)
                throw new SecurityException();
            if (!Instant.now().isBefore(p.expiryInstant())) {
                recorder.observe(TransportEventEnum.EXPIRED);
                return;
            }
            if (p.interactionType() == ENDPOINT_ANNOUNCEMENT) {
                if (claim == null && !admitting()) throw new IllegalStateException("Admission closed");
                transport.validate(p, binding().lease());
                if (!role.equals(ListenerTransportTrust.uri(p.payloadType()))) throw new SecurityException();
                Session previous;
                synchronized (owners) {
                    if (closed || generation != lifetime || claim != null
                            && (!claim.sourceId().equals(p.sourceId())
                            || !Arrays.equals(claim.payload(), p.payload())
                            || !p.sendInstant().isAfter(claim.sendInstant())))
                        throw new SecurityException();
                    previous = owners.get(p.sourceId());
                    if (previous != null && previous != this
                            && Instant.now().isBefore(previous.claim.expiryInstant()))
                        throw new SecurityException();
                    if (previous != null && previous != this) previous.closed = true;
                    claim = p;
                    probe = null;
                    owners.put(p.sourceId(), this);
                }
                if (previous != null && previous != this) IoUtils.safeClose(previous.socket);
                socket.setIdleTimeout(binding().limits().idleMillis());
                if (!live()) return;
                endpoint.announce();
                if (live() && claim == p) transport.announce(enrich(p));
                return;
            }
            if (!live() || !claim.sourceId().equals(p.sourceId())) throw new SecurityException();
            if (p.interactionType() == HEARTBEAT_RESPONSE && bridge.equals(p.targetId())) {
                assess(p);
                return;
            }
            var target = transport.nativeDestination(p.targetId());
            if (!routable() || target == null || !transport.via(p.sourceId(), bridge, websocket)) {
                recorder.observe(TransportEventEnum.UNROUTABLE);
                return;
            }
            if (!live()) return;
            target.accept(enrich(p));
            recorder.observe(TransportEventEnum.WSS_TO_MESH);
        }

        void write(MechaneMeshParcel p) {
            if (!live() || !Instant.now().isBefore(p.expiryInstant())) return;
            try {
                WebSockets.sendBinary(
                        ByteBuffer.wrap(CborParcelCodec.encode(p, binding().limits().frames())),
                        socket,
                        new WebSocketCallback<Void>() {
                            @Override
                            public void complete(WebSocketChannel ws, Void unused) {
                                recorder.observe(live() ? TransportEventEnum.WSS_SENT : TransportEventEnum.STALE_CALLBACK);
                            }

                            @Override
                            public void onError(WebSocketChannel ws, Void unused, Throwable cause) {
                                recorder.observe(live() ? TransportEventEnum.WSS_FAILED : TransportEventEnum.STALE_CALLBACK);
                                IoUtils.safeClose(ws);
                            }
                        });
            } catch (Exception failure) {
                recorder.observe(TransportEventEnum.WSS_FAILED);
                IoUtils.safeClose(socket);
            }
        }

        /**
         * Remove only this socket's lease. A missed withdrawal is bounded by its original expiry.
         */
        void withdraw() {
            channels.remove(socket);
            recorder.observe(TransportEventEnum.WSS_DISCONNECTED);
            releaseClaim();
        }

        /** Release exactly once, independently of socket close timing. */
        private void releaseClaim() {
            boolean removed;
            synchronized (owners) {
                closed = true;
                removed = claim != null && owners.remove(claim.sourceId(), this);
            }
            if (!removed) {
                if (claim != null && lifetime == generation) recorder.observe(TransportEventEnum.STALE_CALLBACK);
                return;
            }
            if (!Instant.now().isBefore(claim.expiryInstant())) return;
            try {
                transport.announce(enrich(transport.withdrawal(claim)));
            } catch (RuntimeException failure) {
                recorder.observe(TransportEventEnum.WITHDRAW_UNCONFIRMED);
            }
        }
    }
}
