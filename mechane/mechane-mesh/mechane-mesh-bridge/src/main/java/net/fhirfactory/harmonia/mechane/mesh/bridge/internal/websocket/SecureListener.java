/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.internal.websocket;

import io.undertow.Handlers;
import io.undertow.Undertow;
import io.undertow.UndertowOptions;
import io.undertow.websockets.core.WebSocketCallback;
import io.undertow.websockets.core.WebSocketChannel;
import io.undertow.websockets.core.WebSockets;
import java.nio.ByteBuffer;
import java.security.cert.X509Certificate;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.ListenerTransportTrust;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.CborParcelCodec;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Gateway;
import net.fhirfactory.harmonia.model.configuration.MeshLimits.Frames;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.xnio.IoUtils;
import org.xnio.Options;
import org.xnio.SslClientAuthMode;

/** Bind the WSS boundary to the verified TLS peer. Only the gateway owns sessions and workers. */
public final class SecureListener {
    private SecureListener() {}

    /** Build without opening sockets so the owner can retain the server before a partial start.
     * @param settings fixed listener and worker budgets
     * @param trust local TLS binding requiring client authentication
     * @param admitting live plant gate checked on each upgrade
     * @param upgrade receives the socket and authenticated certificate Role on the transport thread
     * @return unopened server restricted to the Mesh path */
    public static Undertow build(Gateway settings, ListenerTransportTrust trust, BooleanSupplier admitting,
            BiConsumer<WebSocketChannel, String> upgrade) {
        return Undertow.builder()
                .setIoThreads(settings.limits().ioThreads())
                .setWorkerThreads(settings.limits().workers())
                .setServerOption(UndertowOptions.SHUTDOWN_TIMEOUT, settings.limits().shutdownMillis())
                .addHttpsListener(
                        settings.port(),
                        settings.bind(),
                        trust.tls().getSSLContext())
                .setSocketOption(Options.SSL_CLIENT_AUTH_MODE, SslClientAuthMode.REQUIRED)
                .setHandler(
                        exchange -> {
                            if (!admitting.getAsBoolean()) {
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
                                                    upgrade.accept(socket, role))
                                    .handleRequest(exchange);
                        })
                .build();
    }

    /** Preserve all original envelope fields and add the two identities as a pair.
     * @param p original envelope
     * @param websocket gateway identity
     * @param bridge forwarding endpoint
     * @return immutable crossing representation */
    public static MechaneMeshParcel cross(MechaneMeshParcel p, Topic websocket, Topic bridge) {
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

    /** Keep the original listener generation through completion. A successful callback
     * establishes local transport acceptance only. Close the affected socket on failure.
     * @param socket captured session
     * @param p immutable crossing envelope
     * @param limits installed frame ceiling
     * @param live original ownership check
     * @param lifetime observations pinned to the listener start */
    public static void send(WebSocketChannel socket, MechaneMeshParcel p, Frames limits,
            BooleanSupplier live, MeshEventCounter.Recorder lifetime) {
        try {
            lifetime.observe(TransportEventEnum.WSS_ATTEMPT, p);
            WebSockets.sendBinary(
                    ByteBuffer.wrap(CborParcelCodec.encode(p, limits)),
                    socket,
                    new WebSocketCallback<Void>() {
                        @Override
                        public void complete(WebSocketChannel ws, Void unused) {
                            lifetime.observe(live.getAsBoolean() ? TransportEventEnum.WSS_SENT
                                    : TransportEventEnum.STALE_CALLBACK, p);
                        }
                        @Override
                        public void onError(WebSocketChannel ws, Void unused, Throwable cause) {
                            lifetime.observe(live.getAsBoolean() ? TransportEventEnum.WSS_FAILED
                                    : TransportEventEnum.STALE_CALLBACK, p);
                            IoUtils.safeClose(ws);
                        }
                    });
        } catch (Exception failure) {
            lifetime.observe(TransportEventEnum.WSS_FAILED, p);
            IoUtils.safeClose(socket);
        }
    }
}
