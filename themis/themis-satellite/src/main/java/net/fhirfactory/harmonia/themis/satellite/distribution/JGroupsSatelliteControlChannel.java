/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite.distribution;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlMessage;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;

/** Encrypted/authenticated JGroups adapter for Satellite registration and control messages. */
public final class JGroupsSatelliteControlChannel implements SatelliteControlChannel {
    private static final int MAX_MESSAGE_BYTES = 12 * 1024 * 1024;
    private final String satelliteNodeId;
    private final String clusterName;
    private final JGroupsTransportConfiguration configuration;
    private final SatelliteControlMessageCodec codec;
    private final AtomicBoolean registrationRequested = new AtomicBoolean();
    private volatile Listener listener;
    private volatile JChannel channel;

    public JGroupsSatelliteControlChannel(String satelliteNodeId, String clusterName,
                                          JGroupsTransportConfiguration configuration,
                                          SatelliteControlMessageCodec codec) {
        this.satelliteNodeId = requireText(satelliteNodeId, "satelliteNodeId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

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

    @Override
    public void poll(String nodeId, RepositoryRevision knownRevision) {
        if (!satelliteNodeId.equals(nodeId) || !registrationRequested.get()) {
            throw new IllegalStateException("Satellite must request registration before polling");
        }
        send(new SatelliteControlMessage.Poll(nodeId, knownRevision));
    }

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