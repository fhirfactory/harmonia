/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.transport;

import java.io.ByteArrayInputStream;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.api.wire.LogWireMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;

/**
 * Owns separate authenticated/encrypted JGroups channels for synchronous and asynchronous event domains. Only the
 * bounded signed wire codec crosses the transport; event and ACK identities are verified from deployment trust anchors,
 * independently of JGroups member naming.
 */
public final class JGroupsEventSender implements EventTransport {
    private static final int MAX_WIRE_BYTES = LogWireCodec.MAX_MESSAGE_BYTES;
    private final UUID localNodeId;
    private final Map<DeliveryDomain, DomainChannelConfiguration> configurations;
    private final LogWireCodec codec;
    private final SatelliteLogMessageProvenance provenance;
    private final ConcurrentMap<DeliveryDomain, JChannel> channels = new ConcurrentHashMap<>();
    private final AtomicBoolean closed = new AtomicBoolean();
    private volatile AcknowledgementListener listener;

    /**
     * Configures exactly one protected cluster for each independent delivery domain.
     *
     * @param localNodeId provisioned opaque UUIDv4 identity for the Satellite signing key
     * @param configurations separate authenticated/encrypted channel settings for both domains
     * @param codec bounded event and ACK wire codec
     * @param signingKey deployment-provisioned Ed25519 Satellite private key
     * @param centralTrustAnchors immutable keys for authorised Central signers, keyed by node UUID
     * @throws NullPointerException if a required configuration is absent
     * @throws IllegalArgumentException if either domain configuration is missing or the member identity is not UUIDv4
     */
    public JGroupsEventSender(UUID localNodeId, Map<DeliveryDomain, DomainChannelConfiguration> configurations,
                              LogWireCodec codec, PrivateKey signingKey, TrustAnchors centralTrustAnchors) {
        this.localNodeId = Objects.requireNonNull(localNodeId, "localNodeId");
        this.configurations = Map.copyOf(Objects.requireNonNull(configurations, "configurations"));
        this.codec = Objects.requireNonNull(codec, "codec");
        this.provenance = new SatelliteLogMessageProvenance(localNodeId, signingKey, centralTrustAnchors, codec);
        if (localNodeId.version() != 4 || !this.configurations.keySet().containsAll(
                java.util.Set.of(DeliveryDomain.SYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS))) {
            throw new IllegalArgumentException("both protected domains and an opaque UUIDv4 identity are required");
        }
    }

    /** Joins both existing secured clusters, cleaning up partially opened channels on any failure. */
    @Override
    public synchronized void start(AcknowledgementListener acknowledgementListener) {
        Objects.requireNonNull(acknowledgementListener, "acknowledgementListener");
        if (!channels.isEmpty() || closed.get()) {
            throw new IllegalStateException("Echo JGroups sender is already started or closed");
        }
        listener = acknowledgementListener;
        EnumMap<DeliveryDomain, JChannel> opened = new EnumMap<>(DeliveryDomain.class);
        try {
            for (DeliveryDomain domain : DeliveryDomain.values()) {
                DomainChannelConfiguration configuration = configurations.get(domain);
                JChannel channel = new JChannel(new ByteArrayInputStream(configuration.transport().stackXml()
                        .getBytes(StandardCharsets.UTF_8)));
                installMembershipToken(channel, configuration);
                channel.setReceiver(new Receiver() {
                    @Override
                    public void receive(Message message) {
                        receiveAcknowledgement(domain, message);
                    }
                });
                opened.put(domain, channel);
                channel.connect(configuration.clusterName());
            }
            channels.putAll(opened);
        } catch (Exception unavailable) {
            opened.values().forEach(JChannel::close);
            listener = null;
            throw new IllegalStateException("Echo protected JGroups channels could not be established");
        }
    }

    /** Sends a typed event on its severity-selected domain; transport receipt is not an application ACK. */
    @Override
    public void send(DeliveryDomain domain, LogEvent event) {
        Objects.requireNonNull(domain, "domain");
        Objects.requireNonNull(event, "event");
        if (!event.sourceCreated()) {
            throw new IllegalArgumentException("satellite transport requires an application source-factory event");
        }
        JChannel channel = channels.get(domain);
        if (channel == null || channel.isClosed() || closed.get()) {
            throw new IllegalStateException("Echo protected channel is not available");
        }
        try {
            SignedLogEventMessage signed = provenance.signEvent(domain, event);
            channel.send(new BytesMessage(null, codec.encode(signed)));
        } catch (Exception unavailable) {
            throw new IllegalStateException("Echo event could not be submitted to its protected domain");
        }
    }

    /** Closes both secured channels and prevents future send or start calls. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        channels.values().forEach(JChannel::close);
        channels.clear();
        listener = null;
    }

    private void receiveAcknowledgement(DeliveryDomain receivedOn, Message message) {
        if (message == null || message.getSrc() == null || message.getArray() == null
                || message.getLength() <= 0 || message.getLength() > MAX_WIRE_BYTES) {
            return;
        }
        long end = (long) message.getOffset() + message.getLength();
        if (message.getOffset() < 0 || end > message.getArray().length) {
            return;
        }
        byte[] payload = Arrays.copyOfRange(message.getArray(), message.getOffset(),
                (int) end);
        try {
            LogWireMessage decoded = codec.decode(payload);
            if (!(decoded instanceof SignedApplicationAcknowledgementMessage signedAcknowledgement)) {
                return;
            }
            SatelliteLogMessageProvenance.VerifiedAcknowledgement verified = provenance.verifyAcknowledgement(
                    signedAcknowledgement, receivedOn);
            if (verified == null) {
                return;
            }
            AcknowledgementListener current = listener;
            if (current != null) {
                current.onAcknowledgement(receivedOn, verified.acknowledgement(), verified.signerNodeId());
            }
        } catch (RuntimeException invalidOrUnregistered) {
            // Uncorrelated, malformed or untrusted signed traffic cannot complete an application operation.
        }
    }

    private static void installMembershipToken(JChannel channel, DomainChannelConfiguration configuration)
            throws UnknownHostException {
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