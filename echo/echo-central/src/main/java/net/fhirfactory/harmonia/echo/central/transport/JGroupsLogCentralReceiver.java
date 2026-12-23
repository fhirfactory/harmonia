/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.time.Clock;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.LogWireMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.jgroups.Address;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;

/**
 * Receives typed events over two independent authenticated/encrypted clusters and returns an application ACK only
 * after the handler has established safe bounded Central ownership. Node identity is established from verified
 * per-node Ed25519 provenance, not JGroups member naming.
 */
public final class JGroupsLogCentralReceiver implements AutoCloseable {
    private static final int MAX_WIRE_BYTES = LogWireCodec.MAX_MESSAGE_BYTES;
    private static final String SYNCHRONOUS_CLUSTER = "Log-Event-Synchronous";
    private static final String ASYNCHRONOUS_CLUSTER = "Log-Event-Asynchronous";
    private final UUID centralNodeId;
    private final Map<DeliveryDomain, CentralDomainChannelConfiguration> configurations;
    private final LogWireCodec codec;
    private final Clock clock;
    private final LogCentralEventHandler eventHandler;
    private final CentralLogMessageProvenance provenance;
    private final ConcurrentMap<DeliveryDomain, JChannel> channels = new ConcurrentHashMap<>();
    private final AtomicBoolean closed = new AtomicBoolean();

    /** Configures one exact protected cluster per delivery domain and an opaque Central UUIDv4 identity. */
    public JGroupsLogCentralReceiver(UUID centralNodeId,
                                     Map<DeliveryDomain, CentralDomainChannelConfiguration> configurations,
                                     LogWireCodec codec, Clock clock, PrivateKey signingKey,
                                     TrustAnchors satelliteTrustAnchors, LogCentralEventHandler eventHandler) {
        this.centralNodeId = Objects.requireNonNull(centralNodeId, "centralNodeId");
        this.configurations = Map.copyOf(Objects.requireNonNull(configurations, "configurations"));
        this.codec = Objects.requireNonNull(codec, "codec");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.eventHandler = Objects.requireNonNull(eventHandler, "eventHandler");
        this.provenance = new CentralLogMessageProvenance(centralNodeId, signingKey, satelliteTrustAnchors, codec);
        if (centralNodeId.version() != 4 || this.configurations.size() != DeliveryDomain.values().length
                || !SYNCHRONOUS_CLUSTER.equals(this.configurations.get(DeliveryDomain.SYNCHRONOUS).clusterName())
                || !ASYNCHRONOUS_CLUSTER.equals(this.configurations.get(DeliveryDomain.ASYNCHRONOUS).clusterName())) {
            throw new IllegalArgumentException("exact protected Logging domains and a Central UUIDv4 are required");
        }
    }

    /** Joins both protected clusters and closes partial startup state on any failure. */
    public synchronized void start() {
        if (!channels.isEmpty() || closed.get()) {
            throw new IllegalStateException("Log-Central JGroups receiver is already started or closed");
        }
        EnumMap<DeliveryDomain, JChannel> opened = new EnumMap<>(DeliveryDomain.class);
        try {
            for (DeliveryDomain domain : DeliveryDomain.values()) {
                CentralDomainChannelConfiguration configuration = configurations.get(domain);
                JChannel channel = new JChannel(new ByteArrayInputStream(configuration.transport().stackXml()
                        .getBytes(StandardCharsets.UTF_8)));
                opened.put(domain, channel);
                installMembershipToken(channel, configuration);
                channel.setReceiver(new Receiver() {
                    @Override
                    public void receive(Message message) {
                        receiveEvent(domain, channel, message);
                    }
                });
                channel.connect(configuration.clusterName());
            }
            channels.putAll(opened);
        } catch (Exception unavailable) {
            opened.values().forEach(JChannel::close);
            throw new IllegalStateException("Log-Central protected JGroups domains could not be established");
        }
    }

    /** Closes all receiver channels without acknowledging events not admitted by Central. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        channels.values().forEach(JChannel::close);
        channels.clear();
    }

    private void receiveEvent(DeliveryDomain domain, JChannel channel, Message message) {
        if (closed.get() || message == null || message.getSrc() == null || message.getArray() == null
                || message.getLength() <= 0 || message.getLength() > MAX_WIRE_BYTES) {
            return;
        }
        Address source = message.getSrc();
        long end = (long) message.getOffset() + message.getLength();
        if (message.getOffset() < 0 || end > message.getArray().length) {
            return;
        }
        byte[] payload = Arrays.copyOfRange(message.getArray(), message.getOffset(), (int) end);
        try {
            LogWireMessage decoded = codec.decode(payload);
            if (!(decoded instanceof SignedLogEventMessage signedEvent)) {
                return;
            }
            Optional<LogEventSourceAttestation> sourceAttestation =
                    provenance.verifiedSourceAttestation(signedEvent, domain);
            if (sourceAttestation.isEmpty()
                    || !eventHandler.admit(domain, signedEvent.event(), sourceAttestation.orElseThrow())) {
                return;
            }
            ApplicationAcknowledgement acknowledgement = new ApplicationAcknowledgement(signedEvent.event().eventId(), domain,
                    centralNodeId, clock.instant(), DeliveryOutcome.ACCEPTED);
            channel.send(new BytesMessage(source, codec.encode(provenance.signAcknowledgement(acknowledgement))));
        } catch (Exception invalidOrUnavailable) {
            // Invalid input, policy uncertainty, capacity exhaustion or ACK transport failure never implies acceptance.
        }
    }

    private static void installMembershipToken(JChannel channel, CentralDomainChannelConfiguration configuration)
            throws java.net.UnknownHostException {
        AUTH auth = channel.getProtocolStack().findProtocol(AUTH.class);
        if (auth == null) {
            throw new IllegalStateException("configured JGroups stack lacks AUTH");
        }
        FixedMembershipToken token = new FixedMembershipToken();
        token.setMemberList(String.join(",", configuration.transport().allowedMemberHosts()));
        token.setAuth(auth);
        auth.setAuthToken(token);
    }
}