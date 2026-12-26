/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.transport;

import java.net.InetAddress;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.BiConsumer;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.messaging.RequestExchangeTracker;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshLimits.Frames;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import org.jgroups.Address;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.protocols.AUTH;
import org.jgroups.protocols.FD_ALL3;
import org.jgroups.protocols.FRAG2;
import org.jgroups.protocols.MERGE3;
import org.jgroups.protocols.PING;
import org.jgroups.protocols.TUNNEL;
import org.jgroups.protocols.UNICAST3;
import org.jgroups.protocols.pbcast.GMS;
import org.jgroups.protocols.pbcast.NAKACK2;
import org.jgroups.protocols.pbcast.STABLE;
import org.jgroups.util.TLS;

/**
 * One endpoint start owns one native channel. JGroups supplies the transport threads.
 * Closing fences new work. An in-flight callback may still run, so the endpoint receives
 * the original channel for admission checks and observations retain the start generation.
 * A successful local submission supplies no evidence of remote dispatch.
 */
public final class JGroupsChannel implements Receiver, RequestExchangeTracker.Generation {
    /** Native delivery retains the source channel so the endpoint can reject retired callbacks. */
    @FunctionalInterface
    public interface Delivery {
        /** Deliver one decoded parcel.
         * @param source receiving channel
         * @param sender observed member
         * @param parcel validated envelope */
        void receive(JGroupsChannel source, Address sender, MechaneMeshParcel parcel);
    }

    private final MeshEventCounter.Recorder events;
    private final BiConsumer<JGroupsChannel, List<Address>> membership;
    private final Delivery delivery;
    private final Frames frames;
    private final TUNNEL transport;
    private final JChannel channel;
    private volatile boolean closed;
    private int connected;

    /**
     * Build a channel with repeated discovery and stock admission immediately below GMS.
     * @param c installed settings
     * @param tls validated plant transport
     * @param auth domain admission
     * @param events endpoint observations
     * @param membership endpoint view callback
     * @param delivery validated receive callback
     * @throws Exception if stack construction fails
     */
    public JGroupsChannel(Endpoint c, TLS tls, AUTH auth, MeshEventCounter.Recorder events,
                          BiConsumer<JGroupsChannel, List<Address>> membership, Delivery delivery)
            throws Exception {
        this.events = events.snapshot();
        this.membership = membership;
        this.delivery = delivery;
        frames = c.limits().frames();
        transport =
                new TUNNEL()
                        .<TUNNEL>setPortRange(0)
                        .useNio(false)
                        .tls(tls)
                        .setReconnectInterval(c.limits().reconnectMillis())
                        .setGossipRouterHosts(String.join(",", c.routers()));
        transport.setBindAddress(InetAddress.getByName(c.bind()));
        var ping = new PING();
        ping.setValue("num_discovery_runs", c.limits().discoveryRuns());
        channel =
                new JChannel(
                        transport,
                        ping,
                        new MERGE3(),
                        new FD_ALL3(),
                        new NAKACK2().useMcastXmit(false),
                        new UNICAST3(),
                        new STABLE(),
                        auth,
                        new GMS().setJoinTimeout(c.limits().joinMillis()),
                        new FRAG2());
        transport.getDiagnosticsHandler().setEnabled(false);
        channel.setReceiver(this);
    }

    /**
     * Connect and require at least one authenticated router.
     * @param cluster configured JGroups group
     * @throws Exception if the channel cannot join
     */
    public void open(String cluster) throws Exception {
        try {
            channel.connect(cluster);
        } catch (SecurityException rejected) {
            events.observe(TransportEventEnum.GROUP_DENIED);
            throw rejected;
        }
        if (links() == 0) throw new IllegalStateException("No authenticated router");
    }

    /**
     * Sample connected router links and record changes.
     * @return current count, zero after close
     */
    public synchronized int links() {
        int available = closed ? 0 : transport.getStubManager().connectedStubs();
        if (available != connected) {
            events.observe(available > connected ? TransportEventEnum.CONNECTED : TransportEventEnum.LINK_LOST);
            connected = available;
        }
        return available;
    }

    /** {@return size of a live view containing this channel, or zero during transition} */
    public int members() {
        var view = channel.getView();
        return !closed && channel.isConnected() && view != null && view.containsMember(channel.getAddress())
                ? view.size() : 0;
    }

    /** Deliver membership on the GMS callback without waiting for remote responses. */
    @Override
    public void viewAccepted(View view) {
        if (closed) {
            events.observe(TransportEventEnum.STALE_CALLBACK);
            return;
        }
        events.observe(view.size() == 1 ? TransportEventEnum.SINGLETON_VIEW : TransportEventEnum.SHARED_VIEW);
        membership.accept(this, view.getMembers());
    }

    /**
     * Consume only the native byte slice. Never call a Java object deserialiser on transport data.
     */
    @Override
    public void receive(Message msg) {
        if (closed) {
            events.observe(TransportEventEnum.STALE_CALLBACK);
            return;
        }
        MechaneMeshParcel parcel;
        try {
            if (!(msg instanceof BytesMessage) || msg.getLength() > frames.frame())
                throw new IllegalArgumentException();
            parcel =
                    CborParcelCodec.decode(
                            Arrays.copyOfRange(
                                    msg.getArray(),
                                    msg.getOffset(),
                                    msg.getOffset() + msg.getLength()), frames);
        } catch (Exception malformed) {
            events.observe(TransportEventEnum.MALFORMED);
            return;
        }
        try {
            delivery.receive(this, msg.getSrc(), parcel);
        } catch (RuntimeException failed) {
            events.observe(TransportEventEnum.DISPATCH_FAILED, parcel);
        }
    }

    /**
     * Submit without extending the caller deadline for socket backpressure.
     * @param to destination member or null for multicast
     * @param p validated envelope
     * @return local submission completion, with no guarantee of remote execution
     */
    public CompletableFuture<Object> send(Address to, MechaneMeshParcel p) {
        if (closed || !channel.isConnected()) {
            events.observe(TransportEventEnum.UNREACHABLE, p);
            throw new IllegalStateException("Channel unavailable");
        }
        BytesMessage msg;
        try {
            msg = new BytesMessage(to, CborParcelCodec.encode(p, frames));
            if (closed || !Instant.now().isBefore(p.expiryInstant())) {
                events.observe(closed ? TransportEventEnum.STALE_CALLBACK : TransportEventEnum.EXPIRED, p);
                throw new IllegalStateException("Retired or expired submission");
            }
            msg.setFlag(Message.TransientFlag.DONT_BLOCK);
        } catch (java.io.IOException failure) {
            events.observe(TransportEventEnum.MALFORMED, p);
            throw new IllegalArgumentException("Unencodable parcel", failure);
        }
        events.observe(TransportEventEnum.SENT, p);
        try {
            return channel.down(msg, true)
                    .whenComplete(
                            (result, error) -> {
                                events.observe(error == null ? TransportEventEnum.ACCEPTED
                                        : TransportEventEnum.SEND_FAILED, p);
                            });
        } catch (RuntimeException failure) {
            events.observe(TransportEventEnum.SEND_FAILED, p);
            throw failure;
        }
    }

    /**
     * Close this channel and stop delivering callbacks.
     */
    public void close() {
        closed = true;
        var executor = transport.getThreadPool().pool();
        channel.close();
        if (executor instanceof ExecutorService pool && !pool.isTerminated())
            throw new IllegalStateException("Channel executor release unconfirmed");
        if (channel.isOpen()) throw new IllegalStateException("Channel release unconfirmed");
        links();
    }
}
