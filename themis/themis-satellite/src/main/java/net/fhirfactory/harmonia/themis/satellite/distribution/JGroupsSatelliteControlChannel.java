/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.distribution;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlMessage;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
/**
 * Satellite-side JGroups adapter for authenticated membership and encrypted bounded control messages. It validates
 * node identity, message size and request order, but transport membership is not Themis authorization: Central must
 * independently verify registration evidence, and Satellite must verify every signed heartbeat and snapshot before
 * changing authority state. Callback failures are reduced to safe reason codes to avoid leaking wire or credential data.
 */
public final class JGroupsSatelliteControlChannel implements SatelliteControlChannel {
    private static final int MAX_MESSAGE_BYTES = 12 * 1024 * 1024;
    private final String satelliteNodeId;
    private final String clusterName;
    private final JGroupsTransportConfiguration configuration;
    private final SatelliteControlMessageCodec codec;
    private final AtomicBoolean registrationRequested = new AtomicBoolean();
    private volatile Listener listener;
    private volatile JChannel channel;

    /**
     * Configures the local node, cluster, secret-backed JGroups stack and provider-independent message codec.
     *
     * @param satelliteNodeId stable deployment identity for this Satellite
     * @param clusterName configured JGroups cluster shared with Central nodes
     * @param configuration authenticated and encrypted stack configuration
     * @param codec bounded typed control-message codec
     * @throws NullPointerException if a required argument is {@code null}
     * @throws IllegalArgumentException if node or cluster identity is blank or oversized
     */
    public JGroupsSatelliteControlChannel(String satelliteNodeId, String clusterName,
                                          JGroupsTransportConfiguration configuration,
                                          SatelliteControlMessageCodec codec) {
        this.satelliteNodeId = requireText(satelliteNodeId, "satelliteNodeId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    /**
     * Creates the configured channel, installs authenticated membership and a bounded receiver, then connects it.
     * Failed connection closes the candidate channel and clears its listener before propagating the setup failure.
     *
     * @param listener receiver for typed control events
     * @throws Exception if stack construction, authentication setup or cluster connection fails
     * @throws IllegalStateException if a channel is already open
     */
    @Override
    public synchronized void start(Listener listener) throws Exception {
        if (channel != null) {
            throw new IllegalStateException("JGroups Satellite channel is already started");
        }
        this.listener = Objects.requireNonNull(listener, "listener");
        JChannel candidate = new JChannel(new ByteArrayInputStream(
                configuration.stackXml().getBytes(StandardCharsets.UTF_8)));
        installMembershipToken(candidate);
        candidate.setName(satelliteNodeId);
        candidate.setReceiver(new Receiver() {
            /**
             * Hands each received JGroups payload to the bounded typed control decoder.
             *
             * @param message received JGroups message to validate and dispatch
             */
            @Override
            public void receive(Message message) {
                receiveControlMessage(message);
            }
        });
        try {
            candidate.connect(clusterName);
            channel = candidate;
        } catch (Exception failure) {
            candidate.close();
            this.listener = null;
            throw failure;
        }
    }

    /**
     * Sends one opaque identity-evidence registration request only for this channel's configured node identity.
     * The evidence is passed to Central for verification and is never placed in diagnostic messages.
     *
     * @param nodeId node identity expected by this channel
     * @param identityEvidence bounded opaque external identity credential
     * @throws IllegalArgumentException if node identity differs or evidence is invalid/oversized
     * @throws IllegalStateException if transport is not open or send fails
     */
    @Override
    public void register(String nodeId, String identityEvidence) {
        if (!satelliteNodeId.equals(nodeId)) {
            throw new IllegalArgumentException("registration node identifier does not match this channel");
        }
        if (identityEvidence == null || identityEvidence.isBlank() || identityEvidence.length() > 65_536) {
            throw new IllegalArgumentException("identity evidence is missing or outside its configured bound");
        }
        registrationRequested.set(true);
        send(new SatelliteControlMessage.Register(nodeId, identityEvidence));
    }

    /**
     * Polls only after registration has been requested and sends the last known verified revision, if any.
     *
     * @param nodeId configured Satellite node identity
     * @param knownRevision last locally activated revision, or null before initial synchronization
     * @throws IllegalStateException if registration is not pending or channel is unavailable
     * @throws IllegalArgumentException if nodeId does not match this channel
     */
    @Override
    public void poll(String nodeId, RepositoryRevision knownRevision) {
        if (!satelliteNodeId.equals(nodeId) || !registrationRequested.get()) {
            throw new IllegalStateException("Satellite must request registration before polling");
        }
        send(new SatelliteControlMessage.Poll(nodeId, knownRevision));
    }

    /**
     * Closes transport resources, clears registration state and drops the listener reference.
     */
    @Override
    public synchronized void close() {
        JChannel current = channel;
        channel = null;
        registrationRequested.set(false);
        if (current != null) {
            current.close();
        }
        listener = null;
    }

    /** Encodes and sends within the message-size bound, notifying the owner before propagating send failure. */
    private void send(SatelliteControlMessage message) {
        JChannel current = channel;
        if (current == null || current.isClosed()) {
            notifyFailure("CONTROL_CHANNEL_UNAVAILABLE");
            throw new IllegalStateException("JGroups Satellite channel is not open");
        }
        try {
            byte[] payload = codec.encode(message);
            if (payload.length > MAX_MESSAGE_BYTES) {
                throw new IllegalArgumentException("JGroups control message exceeds its configured bound");
            }
            current.send(new BytesMessage(null, payload));
        } catch (Exception unavailable) {
            notifyFailure("CONTROL_SEND_FAILED");
            throw new IllegalStateException("JGroups control message could not be sent", unavailable);
        }
    }

    /** Installs the fixed-host membership allowlist into the configured AUTH protocol before joining the cluster. */
    private void installMembershipToken(JChannel candidate) throws java.net.UnknownHostException {
        AUTH auth = candidate.getProtocolStack().findProtocol(AUTH.class);
        if (auth == null) {
            throw new IllegalStateException("JGroups AUTH protocol is missing from the configured stack");
        }
        FixedMembershipToken token = new FixedMembershipToken();
        token.setMemberList(String.join(",", configuration.allowedMemberHosts()));
        token.setAuth(auth);
        auth.setAuthToken(token);
    }

    /** Rejects oversized/invalid wire payloads, dispatches only server response types, and gates delivery on registration. */
    private void receiveControlMessage(Message message) {
        if (message == null || message.getArray() == null || message.getLength() <= 0
                || message.getLength() > MAX_MESSAGE_BYTES) {
            notifyFailure("CONTROL_MESSAGE_INVALID");
            return;
        }
        try {
            byte[] payload = Arrays.copyOfRange(message.getArray(), message.getOffset(),
                    message.getOffset() + message.getLength());
            SatelliteControlMessage control = codec.decode(payload);
            if (control instanceof SatelliteControlMessage.Register || control instanceof SatelliteControlMessage.Poll) {
                return;
            }
            Listener current = listener;
            if (current == null) {
                return;
            }
            if (control instanceof SatelliteControlMessage.RegistrationResult result) {
                current.registrationResult(result.satelliteNodeId(), result.accepted(),
                        result.heartbeat(), result.snapshot());
            } else if (control instanceof SatelliteControlMessage.Heartbeat heartbeat) {
                if (registrationRequested.get()) {
                    current.heartbeat(heartbeat.heartbeat());
                }
            } else if (control instanceof SatelliteControlMessage.Snapshot snapshot) {
                if (registrationRequested.get()) {
                    current.snapshot(snapshot.snapshot());
                }
            } else if (control instanceof SatelliteControlMessage.Failure failure) {
                current.transportFailure(failure.safeReasonCode());
            }
        } catch (RuntimeException invalid) {
            notifyFailure("CONTROL_MESSAGE_INVALID");
        }
    }

    /** Swallows listener exceptions because a failing observer cannot restore transport or authority trust. */
    private void notifyFailure(String reasonCode) {
        Listener current = listener;
        if (current != null) {
            try {
                current.transportFailure(reasonCode);
            } catch (RuntimeException ignored) {
                // Listener failures cannot restore transport authority.
            }
        }
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured bound");
        }
        return value;
    }
}