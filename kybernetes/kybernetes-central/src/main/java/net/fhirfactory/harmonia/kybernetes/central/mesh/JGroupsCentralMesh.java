/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.mesh;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.BiFunction;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresProbeBatch;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.PhysicalAddress;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
import org.jgroups.stack.IpAddress;

/**
 * Secured Central JGroups endpoint for non-authoritative state-change notifications and bounded HA probe batches.
 * Fixed-membership authentication/encryption and exact physical-address mapping bind the sender; notices still trigger
 * a PostgreSQL reread, while probe payloads contribute only transient corroborating evidence.
 */
public final class JGroupsCentralMesh implements AutoCloseable {
    private static final int MAX_NOTICE_BYTES = 16 * 1024;
    private final String nodeId;
    private final String clusterName;
    private final Map<String, String> trustedCentralIdsByAddress;
    private final JGroupsTransportConfiguration transport;
    private final CanonicalJsonCodec jsonCodec;
    private final Executor notificationExecutor;
    private final Consumer<StateChangeNotice> notificationHandler;
    private volatile Consumer<PostgresProbeBatch> probeBatchHandler;
    private final AtomicBoolean started = new AtomicBoolean();
    private volatile JChannel channel;

    /**
     * Binds the authenticated Central identity, encrypted transport and off-channel notice dispatch.
     *
     * @param nodeId local Central identity
     * @param clusterName configured JGroups cluster
     * @param trustedCentralIdsByAddress exact physical address to configured Central identity mapping
     * @param transport authenticated/encrypted stack configuration
     * @param jsonCodec canonical closed-wire codec
     * @param notificationExecutor off-receiver-thread event executor
     * @param notificationHandler state-notice invalidation callback
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if the exact two-member address mapping is invalid
     */
    public JGroupsCentralMesh(String nodeId, String clusterName, Map<String, String> trustedCentralIdsByAddress,
                              JGroupsTransportConfiguration transport,
                              CanonicalJsonCodec jsonCodec, Executor notificationExecutor,
                              Consumer<StateChangeNotice> notificationHandler) {
        this.nodeId = requireText(nodeId, "nodeId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.trustedCentralIdsByAddress = Map.copyOf(
                Objects.requireNonNull(trustedCentralIdsByAddress, "trustedCentralIdsByAddress"));
        if (this.trustedCentralIdsByAddress.size() != 2
                || !this.trustedCentralIdsByAddress.containsValue(nodeId)) {
            throw new IllegalArgumentException("exactly two address-bound Central identities are required");
        }
        this.transport = Objects.requireNonNull(transport, "transport");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.notificationExecutor = Objects.requireNonNull(notificationExecutor, "notificationExecutor");
        this.notificationHandler = Objects.requireNonNull(notificationHandler, "notificationHandler");
        this.probeBatchHandler = batch -> { };
    }

    private volatile BiFunction<String, ThemisIntegrityReport, Map<String,Object>> reporting;
    private final AtomicBoolean handlingReport = new AtomicBoolean();

    /** Only this unicast schema may originate outside the Central pair. Existing notice rules stay unchanged. */
    public void installIntegrityHandler(BiFunction<String, ThemisIntegrityReport, Map<String,Object>> handler) {
        if (started.get() || reporting != null) throw new IllegalStateException("Mesh already configured");
        reporting = Objects.requireNonNull(handler);
    }

    /** Admit one bounded observation at a time. Uncertainty leaves the original report with its sender. */
    private void observe(JChannel active, Message message, Map<String,Object> frame) {
        var sender = message.getSrc();
        if (reporting == null || !active.getAddress().equals(message.getDest())
                || !nodeId.equals(frame.get("destination")) || !active.getView().containsMember(sender)
                || !frame.keySet().equals(java.util.Set.of("integrity", "passport", "attempt", "destination"))
                || !(frame.get("integrity") instanceof Map<?,?> fields)
                || !(frame.get("passport") instanceof String credential)
                || !(frame.get("attempt") instanceof String attempt)
                || !java.util.UUID.fromString(attempt).toString().equals(attempt)
                || !handlingReport.compareAndSet(false, true)) return;
        try {
            notificationExecutor.execute(() -> {
                try {
                    var receipt = reporting.apply(credential, ThemisIntegrityReport.decode(fields));
                    byte[] response = jsonCodec.encode(Map.of("handling", receipt, "attempt", attempt));
                    active.send(new BytesMessage(sender, response));
                } catch (Exception unavailable) {
                    // Do not echo protected evidence or acknowledge a failed or uncertain write.
                } finally {
                    handlingReport.set(false);
                }
            });
        } catch (RuntimeException stopped) {
            handlingReport.set(false);
        }
    }

    /**
     * Installs the handler for sender-mapped PostgreSQL evidence batches before channel startup.
     *
     * @param handler consumer for decoded closed batch records
     * @throws NullPointerException if {@code handler} is null
     * @throws IllegalStateException if the mesh has already started
     */
    public void setProbeBatchHandler(Consumer<PostgresProbeBatch> handler) {
        if (started.get()) {
            throw new IllegalStateException("probe batch handler must be installed before mesh start");
        }
        probeBatchHandler = Objects.requireNonNull(handler, "handler");
    }

    /**
     * Starts a fixed-membership authenticated, AES-encrypted JGroups channel.
     *
     * @throws Exception if the configured stack is invalid, AUTH is absent, or channel connect fails
     */
    public synchronized void start() throws Exception {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        JChannel candidate = null;
        try {
            candidate = new JChannel(new ByteArrayInputStream(
                    transport.stackXml().getBytes(StandardCharsets.UTF_8)));
            configureFixedMembership(candidate);
            candidate.setName(nodeId);
            candidate.setReceiver(new NoticeReceiver());
            channel = candidate;
            candidate.connect(clusterName);
        } catch (Exception failure) {
            channel = null;
            if (candidate != null) {
                candidate.close();
            }
            started.set(false);
            throw failure;
        }
    }

    /**
     * Publishes only an invalidation notice; receivers must reread authoritative PostgreSQL state.
     *
     * @param notice bounded state-change invalidation
     * @throws NullPointerException if {@code notice} is null
     * @throws IllegalStateException if the mesh is unavailable
     * @throws IllegalArgumentException if the encoded notice exceeds the frame limit
     * @throws Exception if JGroups publication fails
     */
    public void publish(StateChangeNotice notice) throws Exception {
        Objects.requireNonNull(notice, "notice");
        JChannel active = channel;
        if (!started.get() || active == null || !active.isConnected()) {
            throw new IllegalStateException("CENTRAL_MESH_UNAVAILABLE");
        }
        byte[] bytes = jsonCodec.encode(notice.toWireMap());
        if (bytes.length > MAX_NOTICE_BYTES) {
            throw new IllegalArgumentException("state-change notice exceeds its size bound");
        }
        active.send(new BytesMessage(null, bytes));
    }

    /**
     * Publishes an epoch-bound SYSTEM_HALT/CLEAR directive over the existing protected mesh.
     *
     * @param directive bounded control directive
     * @throws NullPointerException if {@code directive} is null
     * @throws IllegalStateException if the mesh is unavailable
     * @throws IllegalArgumentException if the encoded directive exceeds the frame limit
     * @throws Exception if JGroups publication fails
     */
    public void publish(ControlDirective directive) throws Exception {
        Objects.requireNonNull(directive, "directive");
        JChannel active = channel;
        if (!started.get() || active == null || !active.isConnected()) {
            throw new IllegalStateException("CENTRAL_MESH_UNAVAILABLE");
        }
        byte[] bytes = jsonCodec.encode(directive.toWireMap());
        if (bytes.length > MAX_NOTICE_BYTES) {
            throw new IllegalArgumentException("control directive exceeds its size bound");
        }
        active.send(new BytesMessage(null, bytes));
    }

    /**
     * Publishes one Central's direct database-member probes to the protected peer/Agent mesh.
     *
     * @param batch closed probe batch attributed to this observer
     * @throws NullPointerException if {@code batch} is null
     * @throws IllegalStateException if the mesh is unavailable
     * @throws IllegalArgumentException if the encoded batch exceeds the frame limit
     * @throws Exception if JGroups publication fails
     */
    public void publish(PostgresProbeBatch batch) throws Exception {
        Objects.requireNonNull(batch, "batch");
        JChannel active = channel;
        if (!started.get() || active == null || !active.isConnected()) {
            throw new IllegalStateException("CENTRAL_MESH_UNAVAILABLE");
        }
        byte[] bytes = jsonCodec.encode(batch.toWireMap());
        if (bytes.length > MAX_NOTICE_BYTES) {
            throw new IllegalArgumentException("PostgreSQL probe batch exceeds its size bound");
        }
        active.send(new BytesMessage(null, bytes));
    }

    /** Closes the JGroups channel and prevents further publication; repeated close calls are harmless. */
    @Override
    public synchronized void close() {
        started.set(false);
        JChannel active = channel;
        channel = null;
        if (active != null) {
            active.close();
        }
    }

    /** Installs the existing Themis transport's fixed-host authentication token before connect. */
    private void configureFixedMembership(JChannel candidate) throws java.net.UnknownHostException {
        AUTH authentication = candidate.getProtocolStack().findProtocol(AUTH.class);
        if (authentication == null) {
            throw new IllegalStateException("JGROUPS_AUTH_PROTOCOL_MISSING");
        }
        FixedMembershipToken token = new FixedMembershipToken();
        token.setMemberList(String.join(",", transport.allowedMemberHosts()));
        token.setAuth(authentication);
        authentication.setAuthToken(token);
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(name + " is invalid");
        }
        return value;
    }

    /** Parses bounded closed wire frames, maps senders to configured identities, then dispatches off-channel. */
    private final class NoticeReceiver implements Receiver {
        /** Rejects self, unmapped, oversized, malformed and misattributed frames before off-thread handling. */
        @Override
        public void receive(Message message) {
            JChannel active = channel;
            if (active == null || message.getSrc() == null || message.getSrc().equals(active.getAddress())) {
                return;
            }
            byte[] frame = message.getArray();
            int offset = message.getOffset();
            int length = message.getLength();
            if (frame == null || offset < 0 || length <= 0 || length > MAX_NOTICE_BYTES
                    || offset + length > frame.length) {
                return;
            }
            try {
                byte[] payload = java.util.Arrays.copyOfRange(frame, offset, offset + length);
                Object decoded = jsonCodec.decodeCanonical(payload);
                if (!(decoded instanceof Map<?, ?> map)) {
                    return;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> values = (Map<String, Object>) map;
                if (values.containsKey("integrity")) {
                    observe(active, message, values);
                    return;
                }
                String sender = centralId(message.getSrc());
                if (sender == null) {
                    return;
                }
                if (values.containsKey("probeBatchType")) {
                    PostgresProbeBatch batch = PostgresProbeBatch.fromWireMap(values);
                    if (!sender.equals(batch.sourceCentralId())) {
                        return;
                    }
                    notificationExecutor.execute(() -> probeBatchHandler.accept(batch));
                    return;
                }
                StateChangeNotice notice = StateChangeNotice.fromWireMap(values);
                if (!sender.equals(notice.sourceCentralId())) {
                    return;
                }
                notificationExecutor.execute(() -> {
                    try {
                        notificationHandler.accept(notice);
                    } catch (RuntimeException rejected) {
                        // Failed refresh scheduling cannot make cache contents authoritative.
                    }
                });
            } catch (RuntimeException rejected) {
                // Invalid cluster payloads are ignored; no untrusted text is logged.
            }
        }
    }

    /** Maps a JGroups logical address through its physical IP/port to the deployment-provisioned Central identity. */
    private String centralId(org.jgroups.Address address) {
        JChannel active = channel;
        if (active == null) {
            return null;
        }
        PhysicalAddress physical = active.getProtocolStack().getTransport().getPhysicalAddressFromCache(address);
        if (!(physical instanceof IpAddress ipAddress) || ipAddress.getIpAddress() == null) {
            return null;
        }
        String key = ipAddress.getIpAddress().getHostAddress() + "/" + ipAddress.getPort();
        return trustedCentralIdsByAddress.get(key);
    }
}