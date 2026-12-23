/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.kybernetes.agent.AgentStateChangeChannel;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.PhysicalAddress;
import org.jgroups.Receiver;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
import org.jgroups.stack.IpAddress;

/**
 * Agent-side secured JGroups listener. Protected directives are dispatched to the local gate handler, while ordinary
 * state notices merely schedule a fresh HTTPS authority poll; JGroups payloads never establish Current-State or
 * permission.
 */
public final class JGroupsAgentStateListener implements AgentStateChangeChannel {
    private static final int MAX_NOTICE_BYTES = 16 * 1024;
    private final String nodeId;
    private final String clusterName;
    private final JGroupsTransportConfiguration transport;
    private final Map<String, String> trustedCentralIdsByAddress;
    private final CanonicalJsonCodec jsonCodec;
    private final Executor pollExecutor;
    private final Consumer<StateChangeNotice> pollTrigger;
    private volatile Consumer<ControlDirective> controlDirectiveHandler;
    private final AtomicBoolean started = new AtomicBoolean();
    private volatile JChannel channel;

    /**
     * Binds the local Agent identity, secure transport and asynchronous poll trigger. The address map binds physical
     * JGroups sender addresses to configured Central identities, adding an application-level source check to the
     * transport's authenticated fixed membership.
     *
     * @param nodeId local JGroups Agent identity
     * @param clusterName configured control cluster
     * @param transport authenticated/encrypted transport stack and allowed member hosts
     * @param trustedCentralIdsByAddress configured physical-address to Central-identity map
     * @param jsonCodec canonical closed-wire codec
     * @param pollExecutor bounded or host-managed executor for notice callbacks
     * @param pollTrigger action that starts a fresh authoritative poll
     * @throws NullPointerException if a required dependency is null
     * @throws IllegalArgumentException if node or cluster names are blank or exceed their bound
     */
    public JGroupsAgentStateListener(String nodeId, String clusterName, JGroupsTransportConfiguration transport,
                                     Map<String, String> trustedCentralIdsByAddress,
                                     CanonicalJsonCodec jsonCodec, Executor pollExecutor,
                                     Consumer<StateChangeNotice> pollTrigger) {
        this.nodeId = requireText(nodeId, "nodeId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.trustedCentralIdsByAddress = Map.copyOf(
                Objects.requireNonNull(trustedCentralIdsByAddress, "trustedCentralIdsByAddress"));
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.pollExecutor = Objects.requireNonNull(pollExecutor, "pollExecutor");
        this.pollTrigger = Objects.requireNonNull(pollTrigger, "pollTrigger");
        this.controlDirectiveHandler = directive -> { };
    }

    /**
     * Installs the gate-bound handler before the channel begins receiving control directives.
     *
     * @param handler local handler for authenticated and source-matched directives
     * @throws NullPointerException if {@code handler} is null
     */
    @Override
    public void setControlDirectiveHandler(Consumer<ControlDirective> handler) {
        controlDirectiveHandler = Objects.requireNonNull(handler, "handler");
    }

    /**
     * Starts fixed-member authenticated and encrypted JGroups reception. Startup failure closes the partially created
     * channel and resets the lifecycle flag, allowing a controlled retry.
     *
     * @throws Exception if the transport cannot connect or lacks required authentication setup
     */
    public synchronized void start() throws Exception {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        JChannel candidate = null;
        try {
            candidate = new JChannel(new ByteArrayInputStream(
                    transport.stackXml().getBytes(StandardCharsets.UTF_8)));
            AUTH authentication = candidate.getProtocolStack().findProtocol(AUTH.class);
            if (authentication == null) {
                throw new IllegalStateException("JGROUPS_AUTH_PROTOCOL_MISSING");
            }
            FixedMembershipToken token = new FixedMembershipToken();
            token.setMemberList(String.join(",", transport.allowedMemberHosts()));
            token.setAuth(authentication);
            authentication.setAuthToken(token);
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

    /** Closes the channel without retaining transport state; repeated calls are harmless. */
    @Override
    public synchronized void close() {
        started.set(false);
        JChannel active = channel;
        channel = null;
        if (active != null) {
            active.close();
        }
    }

    /** Validates bounded transport identifiers before they are used as cluster or member names. */
    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(name + " is invalid");
        }
        return value;
    }

    /** One in-flight correlation per host. A timeout never upgrades an observation to a confirmed hold. */
    private record Attempt(String nonce, org.jgroups.Address peer, CompletableFuture<Map<?,?>> response) { }
    private final AtomicReference<Attempt> pending = new AtomicReference<>();

    /** Unicast to a configured Central only. No Passport or report is broadcast to other participants. */
    public long report(ThemisIntegrityReport report, String identity, String credential,
                       String central, java.time.Duration budget) throws Exception {
        long deadline = System.nanoTime() + budget.toNanos();
        var active = Objects.requireNonNull(channel, "Mesh inactive");
        var peer = active.getView().getMembers().stream().filter(a -> central.equals(centralId(a)))
                .findFirst().orElseThrow();
        var attempt = new Attempt(UUID.randomUUID().toString(), peer, new CompletableFuture<>());
        if (!pending.compareAndSet(null, attempt)) throw new IllegalStateException("Reporting busy");
        try {
            byte[] payload = jsonCodec.encode(Map.of("integrity",report.fields(), "passport",credential,
                    "destination",central, "attempt",attempt.nonce()));
            if (payload.length > MAX_NOTICE_BYTES || deadline - System.nanoTime() <= 0)
                throw new IllegalStateException("Reporting budget exhausted");
            active.send(new org.jgroups.BytesMessage(peer, payload));
            var result = attempt.response().get(deadline - System.nanoTime(), TimeUnit.NANOSECONDS);
            return report.verify(identity, result);
        } finally {
            pending.compareAndSet(attempt, null);
        }
    }

    /** Per-channel JGroups adapter that validates transport frames before notifying the Agent off the receive thread. */
    private final class NoticeReceiver implements Receiver {
        /**
         * Accepts only bounded canonical objects from a configured Central address and matching claimed identity.
         * Malformed, unrelated, oversized or unmapped frames are discarded without changing authority or logging
         * payloads; callbacks run off the JGroups receive thread.
         */
        @Override
        public void receive(Message message) {
            JChannel active = channel;
            if (active == null || message.getSrc() == null || message.getSrc().equals(active.getAddress())) {
                return;
            }
            String expectedCentralId = centralId(message.getSrc());
            if (expectedCentralId == null) {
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
                if (values.containsKey("handling")) {
                    var attempt = pending.get();
                    if (attempt != null && attempt.peer().equals(message.getSrc())
                            && active.getAddress().equals(message.getDest())
                            && values.keySet().equals(java.util.Set.of("handling", "attempt"))
                            && attempt.nonce().equals(values.get("attempt"))
                            && values.get("handling") instanceof Map<?,?> receipt) {
                        attempt.response().complete(receipt);
                    }
                    return;
                }
                if (values.containsKey("directiveType")) {
                    ControlDirective directive = ControlDirective.fromWireMap(values);
                    if (!expectedCentralId.equals(directive.sourceCentralId())) {
                        return;
                    }
                    pollExecutor.execute(() -> controlDirectiveHandler.accept(directive));
                    return;
                }
                StateChangeNotice notice = StateChangeNotice.fromWireMap(values);
                if (!expectedCentralId.equals(notice.sourceCentralId())) {
                    return;
                }
                pollExecutor.execute(() -> {
                    try {
                        pollTrigger.accept(notice);
                    } catch (RuntimeException rejected) {
                        // Failed polling has no authority effect; the next heartbeat retries.
                    }
                });
            } catch (RuntimeException rejected) {
                // Malformed notifications do not influence local authority or get echoed to logs.
            }
        }
    }

    /** Maps a transport sender's physical IP/port to the deployment-provisioned Central identity. */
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