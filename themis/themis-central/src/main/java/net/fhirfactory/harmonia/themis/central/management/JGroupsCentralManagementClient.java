/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.management;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;
import org.jgroups.Address;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
import org.jgroups.util.NameCache;

/**
 * JGroups client adapter for the transport-independent Central repository, Passport, Role and status contracts. It
 * unicasts prefixed management messages to the named Central, correlates responses and applies a bounded wait; it does
 * not cache a grant or infer mutation success after a timeout.
 */
public final class JGroupsCentralManagementClient implements PolicyRepositoryManagement, PassportAuthority,
        AutoCloseable {
    private final String memberId;
    private final String targetCentralId;
    private final JGroupsTransportConfiguration configuration;
    private final String clusterName;
    private final CentralManagementMessageCodec codec;
    private final Duration requestTimeout;
    private final ConcurrentMap<UUID, CompletableFuture<CentralManagementMessage>> pending =
            new ConcurrentHashMap<>();
    private final AtomicBoolean closed = new AtomicBoolean();
    private volatile JChannel channel;

    /**
     * Configures a named authenticated member and a bounded request/response interval for one target Central.
     *
     * @param memberId client deployment identity included in the cluster member allowlist
     * @param targetCentralId exact Central node name to receive requests
     * @param clusterName configured management cluster; must equal the Central cluster
     * @param configuration authenticated and encrypted JGroups stack configuration
     * @param codec strict typed management message codec
     * @param requestTimeout maximum time to discover the target and receive a response
     * @throws NullPointerException if a required input is absent
     * @throws IllegalArgumentException if identity strings or timeout are invalid
     */
    public JGroupsCentralManagementClient(String memberId, String targetCentralId, String clusterName,
                                          JGroupsTransportConfiguration configuration,
                                          CentralManagementMessageCodec codec, Duration requestTimeout) {
        this.memberId = requireText(memberId, "memberId");
        this.targetCentralId = requireText(targetCentralId, "targetCentralId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout");
        if (requestTimeout.isZero() || requestTimeout.isNegative() || requestTimeout.toMillis() == 0) {
            throw new IllegalArgumentException("requestTimeout must be at least one millisecond");
        }
    }

    /**
     * Joins the existing encrypted/authenticated cluster and waits for the named Central to become a member.
     *
     * @throws IllegalStateException if already started, membership setup fails or the Central is not discovered
     * @throws Exception if JGroups cannot establish its configured secure channel
     */
    public synchronized void start() throws Exception {
        if (channel != null || closed.get()) {
            throw new IllegalStateException("management client is already started or closed");
        }
        JChannel candidate = new JChannel(new ByteArrayInputStream(
                configuration.stackXml().getBytes(StandardCharsets.UTF_8)));
        installMembershipToken(candidate);
        candidate.setName(memberId);
        candidate.setReceiver(new Receiver() {
            @Override
            public void receive(Message message) {
                receiveResponse(message);
            }
        });
        try {
            candidate.connect(clusterName);
            channel = candidate;
            targetAddress(requestTimeout);
        } catch (Exception failure) {
            candidate.close();
            channel = null;
            throw failure;
        }
    }

    /**
     * Sends a complete repository candidate to the target Central and waits for its committed revision.
     *
     * @param content complete policy candidate
     * @param operationId stable id for uncertain-commit reconciliation
     * @param expectedCurrentRevision expected authoritative head
     * @param actor signed management Passport
     * @return committed revision
     */
    @Override
    public RepositoryRevision load(PolicyRepositoryContent content, UUID operationId,
                                   long expectedCurrentRevision, SignedPassport actor) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.LoadRepository(targetCentralId,
                id, operationId, expectedCurrentRevision, content, actor));
        if (response instanceof CentralManagementMessage.RevisionResult result) {
            return result.revision();
        }
        throw failure(response);
    }

    /**
     * Reads the current complete signed snapshot under the requester's Themis authority.
     *
     * @param requester signed Passport for repository snapshot access
     * @return signed complete snapshot
     */
    @Override
    public SignedSnapshot currentSnapshot(SignedPassport requester) {
        CentralManagementMessage response = request(id ->
                new CentralManagementMessage.ReadSnapshot(targetCentralId, id, requester));
        if (response instanceof CentralManagementMessage.SnapshotResult result) {
            return result.snapshot();
        }
        throw failure(response);
    }

    /** Issues a current Passport using external identity evidence and a single selected Role. */
    @Override
    public SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.IssuePassport(targetCentralId,
                id, identityEvidence, selectedRoleId, lifetimeSeconds(lifetime)));
        if (response instanceof CentralManagementMessage.PassportResult result) {
            return result.passport();
        }
        throw failure(response);
    }

    /** Renews exactly the supplied current Passport after fresh identity verification. */
    @Override
    public SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.RenewPassport(targetCentralId,
                id, current, identityEvidence, lifetimeSeconds(lifetime)));
        if (response instanceof CentralManagementMessage.PassportResult result) {
            return result.passport();
        }
        throw failure(response);
    }

    /** Replaces exactly the supplied Passport with a distinct eligible selected Role. */
    @Override
    public SignedPassport changeSelectedRole(SignedPassport current, String identityEvidence, String selectedRoleId,
                                             Duration lifetime) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.ChangeSelectedRole(
                targetCentralId, id, current, identityEvidence, selectedRoleId, lifetimeSeconds(lifetime)));
        if (response instanceof CentralManagementMessage.PassportResult result) {
            return result.passport();
        }
        throw failure(response);
    }

    /** Revokes one Passport with a bounded non-sensitive reason code. */
    @Override
    public void revoke(SignedPassport passport, String identityEvidence, String reasonCode) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.RevokePassport(
                targetCentralId, id, passport, identityEvidence, reasonCode));
        if (!(response instanceof CentralManagementMessage.CommandResult result) || !result.completed()) {
            throw failure(response);
        }
    }

    /** Grants an existing Role using a current Administrator Passport. */
    public long grantRole(SignedPassport administrator, String targetIdentityId, String roleId) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.AssignRole(targetCentralId,
                id, administrator, targetIdentityId, roleId));
        if (response instanceof CentralManagementMessage.RoleAssignmentResult result) {
            return result.authorityEpoch();
        }
        throw failure(response);
    }

    /** Withdraws an existing Role using a current Administrator Passport and bounded reason code. */
    public long withdrawRole(SignedPassport administrator, String targetIdentityId, String roleId, String reasonCode) {
        CentralManagementMessage response = request(id -> new CentralManagementMessage.WithdrawRole(targetCentralId,
                id, administrator, targetIdentityId, roleId, reasonCode));
        if (response instanceof CentralManagementMessage.RoleAssignmentResult result) {
            return result.authorityEpoch();
        }
        throw failure(response);
    }

    /** Reads safe local status only after current Themis readiness permission is established. */
    public CentralManagementStatusReport readiness(SignedPassport requester) {
        CentralManagementMessage response = request(id ->
                new CentralManagementMessage.Readiness(targetCentralId, id, requester));
        if (response instanceof CentralManagementMessage.StatusResult result) {
            return result.status();
        }
        throw failure(response);
    }

    /** Reads withheld local status using an independently signed deployment assertion. */
    public CentralManagementStatusReport readiness(SignedDeploymentIdentityAssertion deploymentIdentity) {
        CentralManagementMessage response = request(id ->
                new CentralManagementMessage.Readiness(targetCentralId, id, deploymentIdentity));
        if (response instanceof CentralManagementMessage.StatusResult result) {
            return result.status();
        }
        throw failure(response);
    }

    /** Closes the channel and completes all outstanding operations as unresolved. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        JChannel current = channel;
        channel = null;
        pending.forEach((requestId, future) -> future.completeExceptionally(
                new IllegalStateException("Central management client closed before response")));
        pending.clear();
        if (current != null) {
            current.close();
        }
    }

    private CentralManagementMessage request(java.util.function.Function<UUID, CentralManagementMessage> factory) {
        JChannel current = channel;
        if (current == null || current.isClosed() || closed.get()) {
            throw new IllegalStateException("Central management client is not connected");
        }
        UUID requestId = UUID.randomUUID();
        CompletableFuture<CentralManagementMessage> response = new CompletableFuture<>();
        pending.put(requestId, response);
        try {
            current.send(new BytesMessage(targetAddress(requestTimeout), codec.encode(factory.apply(requestId))));
            return response.get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Central management request was interrupted; outcome is unresolved",
                    interrupted);
        } catch (TimeoutException timeout) {
            throw new IllegalStateException("Central management response timed out; mutation outcome is unresolved",
                    timeout);
        } catch (ExecutionException unavailable) {
            throw new IllegalStateException("Central management response could not be established", unavailable);
        } catch (Exception unavailable) {
            throw new IllegalStateException("Central management request could not be sent", unavailable);
        } finally {
            pending.remove(requestId, response);
        }
    }

    private Address targetAddress(Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            JChannel current = channel;
            View view = current == null ? null : current.getView();
            if (view != null) {
                for (Address member : view.getMembers()) {
                    if (targetCentralId.equals(NameCache.get(member))) {
                        return member;
                    }
                }
            }
            try {
                Thread.sleep(25);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("interrupted while waiting for target Central membership", interrupted);
            }
        }
        throw new IllegalStateException("target Central is absent from the authenticated management view");
    }

    private void receiveResponse(Message message) {
        if (message == null || message.getArray() == null || message.getLength() <= 0
                || message.getLength() > 12 * 1024 * 1024) {
            return;
        }
        byte[] bytes = java.util.Arrays.copyOfRange(message.getArray(), message.getOffset(),
                message.getOffset() + message.getLength());
        if (!CentralManagementMessageCodec.isManagementEnvelope(bytes)) {
            return;
        }
        try {
            CentralManagementMessage result = codec.decode(bytes);
            if (targetCentralId.equals(result.targetCentralId())) {
                CompletableFuture<CentralManagementMessage> future = pending.get(result.requestId());
                if (future != null) {
                    future.complete(result);
                }
            }
        } catch (RuntimeException invalid) {
            // Invalid uncorrelated member traffic cannot complete or authorize a pending operation.
        }
    }

    private static RuntimeException failure(CentralManagementMessage response) {
        if (response instanceof CentralManagementMessage.Failure failure) {
            return new CentralManagementFailureException(failure.safeReasonCode());
        }
        return new IllegalStateException("Central management returned an unexpected response type");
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

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within its bound");
        }
        return value;
    }

    private static long lifetimeSeconds(Duration lifetime) {
        Objects.requireNonNull(lifetime, "lifetime");
        long seconds = lifetime.toSeconds();
        if (seconds <= 0) {
            throw new IllegalArgumentException("Passport lifetime must be at least one whole second");
        }
        return seconds;
    }
}