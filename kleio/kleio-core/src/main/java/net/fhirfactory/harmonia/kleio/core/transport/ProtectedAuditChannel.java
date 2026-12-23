/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core.transport;

import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import org.jgroups.Address;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
import org.jgroups.protocols.SYM_ENCRYPT;

/**
 * Dedicated JGroups capture channel. The encrypted group protects transport.
 * Role-specific deployment anchors authenticate each application message even
 * when other members know the group key. A verified signature supplies identity
 * only. Central still has to authorise the operation and verify source facts.
 */
public final class ProtectedAuditChannel implements AutoCloseable {
    private static final int SIGNATURE_SIZE = 64;
    private final int maxBody;
    final AuditTiming timing;
    private static final String CAPTURE = "kleio.capture.v3";
    private static final String RECEIPT = "kleio.receipt.v2";
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();
    private final UUID node;
    private final PrivateKey key;
    private final TrustAnchors peers;
    private final boolean central;
    private final JChannel channel;

    /** A verified frame has a return address and a distinct authenticated signing identity. */
    record Frame(Address address, UUID signer, byte[] body) {
        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit frame"; }
    }

    /** Configure before joining. Never expose the secret-bearing stack or parser errors. */
    public ProtectedAuditChannel(JGroupsTransportConfiguration config, UUID node, PrivateKey key,
                                 TrustAnchors oppositeRole, boolean central) {
        this(config, node, key, oppositeRole, central, AuditTiming.supplied());
    }

    /** A deployment may supply a validated profile shared with the local dispatcher. */
    public ProtectedAuditChannel(JGroupsTransportConfiguration config, UUID node, PrivateKey key,
                                 TrustAnchors oppositeRole, boolean central, AuditTiming timing) {
        this.timing = Objects.requireNonNull(timing);
        maxBody = Math.toIntExact(timing.bytes("transport.frame"));
        this.node = Objects.requireNonNull(node);
        this.key = Objects.requireNonNull(key);
        peers = Objects.requireNonNull(oppositeRole);
        this.central = central;
        if (peers.verificationKeys().containsKey(node.toString())) {
            throw new IllegalArgumentException("Conflicting audit roles");
        }
        JChannel created = null;
        try {
            created = new JChannel(new ByteArrayInputStream(config.stackXml().getBytes(StandardCharsets.UTF_8)));
            AUTH auth = created.getProtocolStack().findProtocol(AUTH.class);
            if (auth == null || created.getProtocolStack().findProtocol(SYM_ENCRYPT.class) == null) {
                throw new IllegalStateException();
            }
            var token = new FixedMembershipToken();
            token.setMemberList(String.join(",", config.allowedMemberHosts()));
            token.setAuth(auth);
            auth.setAuthToken(token);
            channel = created;
        } catch (Exception invalid) {
            if (created != null) {
                created.close();
            }
            throw new IllegalArgumentException("Cannot initialise protected audit channel");
        }
    }

    /** Share the immutable, validated channel profile with the database and admission controller. */
    public AuditTiming timing() { return timing; }

    /** A peer's group address is only a routing hint. Never use it to grant authority. */
    public Address address() { return channel.getAddress(); }

    /** Install exactly the intended receiver role before allowing traffic. */
    void join(String cluster, boolean receiverIsCentral, Consumer<Frame> handler) {
        if (receiverIsCentral != central || !cluster.matches("[A-Za-z0-9._-]{1,128}") || channel.isConnected()) {
            throw new IllegalArgumentException("Invalid audit channel assignment");
        }
        channel.setReceiver(new Receiver() {
            /** Pass incoming bytes through the protected channel checks before delivering any application frame. */
            @Override public void receive(Message message) {
                try {
                    Frame frame = authenticate(message);
                    if (frame != null) {
                        handler.accept(frame);
                    }
                } catch (Exception invalid) {
                    // Untrusted input, unavailable handler or invalid signature. No receipt or diagnostic echo.
                }
            }
        });
        try {
            channel.connect(cluster);
        } catch (Exception unavailable) {
            close();
            throw new IllegalStateException("Protected audit channel unavailable");
        }
    }

    /** Reject oversize frames and unknown signers before any application payload is decoded. */
    private Frame authenticate(Message message) throws Exception {
        int length = message.getLength();
        if (!(message instanceof BytesMessage) || message.getSrc() == null || length <= 16 + SIGNATURE_SIZE
                || length > maxBody + 16 + SIGNATURE_SIZE) {
            return null;
        }
        var input = ByteBuffer.wrap(message.getArray(), message.getOffset(), length);
        UUID id = new UUID(input.getLong(), input.getLong());
        var anchor = peers.verificationKeys().get(id.toString());
        if (anchor == null) {
            return null;
        }
        byte[] signature = new byte[SIGNATURE_SIZE];
        input.get(signature);
        byte[] body = new byte[input.remaining()];
        input.get(body);
        return signatures.verify(anchor, central ? CAPTURE : RECEIPT, id.toString(), body, signature)
                ? new Frame(message.getSrc(), id, body) : null;
    }

    /** Unicast only. A completed send carries no implication of durable receipt. */
    void send(Address destination, byte[] body) throws Exception {
        Objects.requireNonNull(destination);
        if (body.length > maxBody || !channel.isConnected() || !channel.getView().containsMember(destination)) {
            throw new IllegalStateException("Unavailable audit destination or unsupported frame");
        }
        byte[] signature = signatures.sign(key, central ? RECEIPT : CAPTURE, node.toString(), body);
        var wire = ByteBuffer.allocate(16 + signature.length + body.length)
                .putLong(node.getMostSignificantBits()).putLong(node.getLeastSignificantBits())
                .put(signature).put(body).array();
        channel.send(new BytesMessage(destination, wire));
    }

    private java.util.concurrent.ScheduledExecutorService sweeper;

    /** Reclaim expired partial transfers even after the last sender disconnects. */
    synchronized void supervise(AuditFrames frames) {
        if (!channel.isConnected() || sweeper != null) throw new IllegalStateException("Inactive receiver");
        sweeper = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(
                Thread.ofPlatform().daemon().name("kleio-ingress-expiry").factory());
        long period = timing.duration("transport.dispose").toNanos();
        sweeper.scheduleWithFixedDelay(() -> frames.expire(System.nanoTime()), period, period,
                java.util.concurrent.TimeUnit.NANOSECONDS);
    }

    /** Leave the group and release transport resources. */
    @Override public synchronized void close() {
        if (sweeper != null) sweeper.shutdownNow();
        channel.close();
    }
}
