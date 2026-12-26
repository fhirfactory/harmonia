/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.ListenerRegistry;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.RequestExchangeTracker;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.BridgeForwardingAdapter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.DomainRoutingTable;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.routing.EndpointRouting;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.PlantTrustManager;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.transport.JGroupsChannel;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshListener;
import net.fhirfactory.harmonia.mechane.mesh.node.services.MeshPort;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;
import net.fhirfactory.harmonia.model.operations.Heartbeat;
import net.fhirfactory.harmonia.model.operations.HeartbeatSnapshot;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.jgroups.Address;
import org.jgroups.protocols.AUTH;

import static java.nio.charset.StandardCharsets.UTF_8;
import static net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum.STARTED;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.PROBE;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.SUCCESS;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.parcel;
import static net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder.reply;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_CHALLENGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_RESPONSE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE_RESPONSE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.NOTIFICATION;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_REQUEST;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_RESPONSE;

/**
 * One native communications domain. Caller threads await individual replies. JGroups delivers
 * incoming operations directly to explicitly registered targets. A timeout leaves effects
 * uncertain.
 */
public class MeshNodeEndpoint extends MechaneSoftwareComponent<MeshConfiguration> implements MeshPort {
    private final Topic domain;
    private final Topic name;
    private final MeshEventCounter.Recorder events = new MeshEventCounter.Recorder();

    /**
     * Construct from existing Foundation bindings. Lifecycle activation remains explicit.
     *
     * @param server bootstrapped local settings
     * @param registry local topology authority
     * @param controller local discovery owner
     * @param domain explicit communication slot
     * @param name local bootstrap discriminator
     */
    public MeshNodeEndpoint(ConfigurationServer<MeshConfiguration> server, ComponentRegistry registry,
                            EndpointRouting controller, MeshDomainEnum domain, Topic name) {
        super(server, registry);
        this.domain = domain.getId();
        this.name = Objects.requireNonNull(name);
        this.routing = controller;
    }

    @Override
    public BridgeForwardingAdapter forwarding() {
        var lifetime = channel;
        return new BridgeForwardingAdapter(controller, receiver -> {
            synchronized (exchanges) {
                if (current(lifetime)) gateway = receiver;
            }
        }, (target, parcel) -> relay(lifetime, target, parcel));
    }

    @Override
    public MeshEventCounter events() {
        return events.events();
    }

    /** Select the configured component kind. */
    @Override
    protected Topic specifyComponentConcept() {
        return Topic.fromCanonicalName("Concept=MeshNodeEndpoint");
    }

    /** Each supplied lookup is scoped to a single component. */
    @Override
    protected Optional<Topic> specifyComponentName() {
        return Optional.of(name);
    }

    private final EndpointRouting routing;
    private DomainRoutingTable controller;
    private volatile BridgeForwardingAdapter.Receiver gateway;

    /** A fresh channel object is the endpoint's local generation identifier. */
    private boolean current(JGroupsChannel source) {
        if (source != null && source == channel) return true;
        events.observe(TransportEventEnum.STALE_CALLBACK);
        return false;
    }

    /** Submit an already constructed native parcel on the current channel. */
    void relay(Address target, MechaneMeshParcel parcel) {
        relay(channel, target, parcel);
    }

    private void relay(JGroupsChannel current, Address target, MechaneMeshParcel parcel) {
        if (!current(current) || !Instant.now().isBefore(parcel.expiryInstant()))
            throw new IllegalStateException("Forwarding unavailable");
        current.send(target, parcel);
    }

    private volatile JGroupsChannel channel;
    private JGroupsChannel retiring;
    private PlantTrustManager trust;
    private AUTH auth;
    private ComponentCredential binding;
    private volatile ListenerRegistry listeners;

    private final RequestExchangeTracker exchanges = new RequestExchangeTracker(events);

    private ListenerRegistry registrations() {
        var current = listeners;
        if (current == null) throw new IllegalStateException("Endpoint not registered");
        return current;
    }

    private Endpoint settings() {
        return (Endpoint) getConfiguration().settings();
    }

    /** Load local credentials during bootstrap. */
    @Override
    protected void applyConfiguration(MeshConfiguration c) {
        if (!domain.equals(c.domain()) || !(c.settings() instanceof Endpoint e)) {
            throw new IllegalArgumentException("Incorrect endpoint allocation");
        }
        if (trust != null) {
            var previous = settings();
            if (!previous.identity().equals(e.identity())
                    || !previous.admission().equals(e.admission())
                    || !previous.plantInstance().equals(e.plantInstance())
                    || !previous.cluster().equals(e.cluster()))
                throw new IllegalArgumentException("Plant restart required");
            return;
        }
        try {
            var checked = new PlantTrustManager(e.identity(), events);
            var admission = PlantTrustManager.admission(e.admission());
            trust = checked;
            auth = admission;
        } catch (Exception invalid) {
            throw new IllegalStateException("Invalid endpoint credential", invalid);
        }
    }

    /** Bind listener ownership only after successful local registration. */
    @Override
    protected void initialiseComponent() {
        listeners = new ListenerRegistry(componentCredential(), events);
    }

    /** Join only after validating the local identity against permitted configuration. */
    @Override
    protected void startComponent() {
        var c = settings();
        // Delay the proxy call until the owning controller has completed CDI creation.
        controller = routing.domain(domain);
        controller.attach(componentCredential(), getComponentRole(), c);
        binding = componentCredential();
        try {
            trust.validateLocal();
            var next = new JGroupsChannel(c, trust.tls(), auth, events, this::members, this::receive);
            synchronized (exchanges) {
                exchanges.start(next);
                channel = next;
            }
            channel.open(c.cluster());
            announce();
            assessTransport();
        } catch (Exception failure) {
            var problem = new IllegalStateException("Mesh join failed", failure);
            try {
                release();
            } catch (RuntimeException | Error cleanup) {
                problem.addSuppressed(cleanup);
            }
            throw problem;
        }
    }

    private void release() {
        var old = channel != null ? channel : retiring;
        Throwable first = null;
        try {
            synchronized (exchanges) {
                channel = null;
                gateway = null;
                exchanges.stop();
            }
        } catch (RuntimeException | Error failure) {
            first = failure;
        }
        try {
            if (binding != null) controller.detach(binding);
            binding = null;
        } catch (RuntimeException | Error failure) {
            if (first == null) first = failure;
            else if (failure != first) first.addSuppressed(failure);
        }
        try {
            if (old != null) {
                old.close();
                retiring = null;
                events.observe(TransportEventEnum.DISCONNECTED);
            }
        } catch (RuntimeException | Error failure) {
            retiring = old;
            if (first == null) first = failure;
            else if (failure != first) first.addSuppressed(failure);
        }
        if (first instanceof RuntimeException problem) throw problem;
        if (first instanceof Error error) throw error;
    }

    @Override
    protected void stopComponent() {
        release();
        setOperationalState(new OperationalState(OperationalStatusEnum.STOPPED));
    }

    /** Drop registrations and credentials even after partial startup. */
    @Override
    protected void shutdownComponent() {
        release();
        listeners = null;
        trust = null;
        auth = null;
    }

    @Override
    public int connections() {
        var c = channel;
        if (c == null) return 0;
        int n = c.links();
        if (n == 0) synchronized (exchanges) {
            if (current(c)) controller.disconnected();
        }
        return n;
    }

    private void members(JGroupsChannel source, List<Address> members) {
        synchronized (exchanges) {
            if (!current(source)) return;
            controller.view(members);
            exchanges.departed(members);
        }
        if (getLifecycleState() == STARTED) advertise(source, settings());
    }

    @Override
    public void announce() {
        var c = settings();
        registrations().sweep();
        int count = connections();
        if (getLifecycleState() == STARTED) assessTransport();
        if (count == 0) return;
        var current = channel;
        if (current == null) throw new IllegalStateException("Endpoint stopped");
        advertise(current, c);
    }

    @Override
    public int members() {
        var current = channel;
        return current == null ? 0 : current.members();
    }

    @Override
    public boolean ready() {
        return getLifecycleState() == STARTED && members() > 0 && connections() > 0;
    }

    @Override
    public OperationalState reassess() {
        if (getLifecycleState() != STARTED) return getOperationalState();
        return assessTransport();
    }

    /** Never equate an open channel with a usable authenticated route. */
    private OperationalState assessTransport() {
        int links = connections();
        var status = links == 0 || members() == 0 ? OperationalStatusEnum.INITIALISING
                : links < settings().routers().size() ? OperationalStatusEnum.DEGRADED
                : OperationalStatusEnum.OPERATIONAL;
        if (getOperationalState().status() != status) setOperationalState(new OperationalState(status));
        return getOperationalState();
    }

    private void advertise(JGroupsChannel current, Endpoint c) {
        current.send(
                null,
                parcel(
                        getComponentInstance(),
                        getComponentInstance(),
                        ENDPOINT_ANNOUNCEMENT,
                        getComponentRole(),
                        c.identity().plantRole(),
                        c.plantInstance().getCanonicalNameWithVersion().getBytes(UTF_8),
                        c.lease()));
    }

    @Override
    public void registerListener(
            ComponentCredential owner,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            MeshListener target) {
        registrations().change(owner, kind, operation, target, true);
    }

    @Override
    public void deregisterListener(
            ComponentCredential owner,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            MeshListener target) {
        registrations().change(owner, kind, operation, target, false);
    }

    /**
     * The two time budgets share the same origin. Use monotonic time for waiting and UTC for peer
     * expiry.
     */
    private MechaneMeshParcel exchange(
            Topic to,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            Topic type,
            byte[] data,
            Duration timeout,
            MechaneMeshInteractionTypeEnum expected)
            throws TimeoutException, InterruptedException {
        long budget = timeout.toNanos(), start = System.nanoTime();
        var request = parcel(getComponentInstance(), to, kind, operation, type, data, timeout);
        var current = channel;
        var address = destination(to);
        if (current == null || current != channel) throw new IllegalStateException("Disconnected");
        return exchanges.await(current, address, request, expected, budget, start, controller, settings().limits().capacity());
    }

    private Address destination(Topic to) {
        if (connections() == 0) {
            events.observe(TransportEventEnum.UNREACHABLE);
            throw new IllegalStateException("No router");
        }
        var address = controller.address(Objects.requireNonNull(to));
        if (address == null || !ready() || !routing.admitting()) {
            events.observe(TransportEventEnum.UNREACHABLE);
            throw new IllegalStateException("No live association");
        }
        return address;
    }

    @Override
    public Optional<byte[]> rmi(Topic to, Topic operation, Topic type, byte[] data)
            throws TimeoutException, InterruptedException {
        return rmi(to, operation, type, data, settings().timeout());
    }

    @Override
    public Optional<byte[]> rmi(
            Topic to, Topic operation, Topic type, byte[] data, Duration timeout)
            throws TimeoutException, InterruptedException {
        var reply = exchange(to, RMI_REQUEST, operation, type, data, timeout, RMI_RESPONSE);
        return SUCCESS.equals(reply.payloadType())
                ? Optional.of(reply.payload())
                : Optional.empty();
    }

    @Override
    public boolean message(Topic to, Topic operation, Topic type, byte[] data)
            throws TimeoutException, InterruptedException {
        return message(to, operation, type, data, settings().timeout());
    }

    @Override
    public boolean message(Topic to, Topic operation, Topic type, byte[] data, Duration timeout)
            throws TimeoutException, InterruptedException {
        var reply = exchange(to, MESSAGE, operation, type, data, timeout, MESSAGE_RESPONSE);
        return SUCCESS.equals(reply.payloadType());
    }

    @Override
    public CompletionStage<Void> notify(Topic to, Topic operation, Topic type, byte[] data) {
        var current = channel;
        var address = destination(to);
        if (current == null || current != channel) throw new IllegalStateException("Disconnected");
        return current.send(
                        address,
                        parcel(
                                getComponentInstance(),
                                to,
                                NOTIFICATION,
                                operation,
                                type,
                                data,
                                settings().lifetime()))
                .thenApply(ignored -> null);
    }

    @Override
    public HeartbeatSnapshot heartbeat(Topic to) throws InterruptedException {
        var lifetime = channel;
        var window = settings().limits().heartbeat();
        var beat = new Heartbeat(to, Duration.ZERO, window, window);
        String challenge = ComponentInstanceTopics.create(PROBE).getCanonicalName();
        beat.issueChallenge(challenge, Instant.now());
        try {
            var response =
                    exchange(
                            to,
                            HEARTBEAT_CHALLENGE,
                            PROBE,
                            PROBE,
                            challenge.getBytes(UTF_8),
                            window,
                            HEARTBEAT_RESPONSE);
            var echo = new String(response.payload(), UTF_8);
            var now = Instant.now();
            if (challenge.equals(echo)) beat.recordValidResponse(echo, now, now);
            else beat.recordInvalidResponse(echo, now);
        } catch (TimeoutException expired) {
            beat.recordExpiredAssessment(Instant.now());
        }
        synchronized (exchanges) {
            if (current(lifetime)) controller.assess(to, beat.snapshot());
        }
        return beat.snapshot();
    }

    /** Validate membership and deadline before invoking any integration code. */
    private void receive(JGroupsChannel source, Address from, MechaneMeshParcel p) {
        if (!current(source)) {
            if (p.interactionType().response()) events.observe(TransportEventEnum.STALE_RESPONSE);
            return;
        }
        if (connections() == 0) return;
        events.observe(TransportEventEnum.RECEIVED);
        if (!Instant.now().isBefore(p.expiryInstant())) {
            events.observe(TransportEventEnum.EXPIRED);
            if (p.interactionType().response()) events.observe(TransportEventEnum.LATE);
            return;
        }
        if (p.interactionType() == ENDPOINT_ANNOUNCEMENT) {
            BridgeForwardingAdapter.Receiver receiver;
            synchronized (exchanges) {
                if (!current(source)) return;
                controller.announce(from, p, settings().lease());
                receiver = gateway;
            }
            if (receiver != null && current(source)) receiver.confirm(p);
            return;
        }
        if (!ready() || !routing.admitting()) return;
        if (!controller.accepts(from, p)) {
            events.observe(TransportEventEnum.IDENTITY_DENIED);
            return;
        }
        var forwarding = gateway;
        if (!current(source)) return;
        if (forwarding != null) {
            forwarding.deliver(p);
            return;
        }
        if (!getComponentInstance().equals(p.targetId())) {
            events.observe(TransportEventEnum.IDENTITY_DENIED);
            return;
        }
        if (p.interactionType().response()) {
            exchanges.complete(source, from, p);
            return;
        }
        if (p.interactionType() == HEARTBEAT_CHALLENGE
                && (!PROBE.equals(p.payloadType()) || !PROBE.equals(p.interactionTopic()))) {
            events.observe(TransportEventEnum.INVALID_PROBE);
            return;
        }
        boolean probe = p.interactionType() == HEARTBEAT_CHALLENGE;
        byte[] result = probe ? p.payload() : registrations().dispatch(p,
                () -> current(source) && getLifecycleState() == STARTED && routing.admitting());
        if (!current(source)) return;
        if (p.interactionType() == NOTIFICATION) return;
        var now = Instant.now();
        if (!now.isBefore(p.expiryInstant())) {
            events.observe(TransportEventEnum.LATE_COMPLETION);
            return;
        }
        source.send(from, reply(p, now, result));
    }
}
