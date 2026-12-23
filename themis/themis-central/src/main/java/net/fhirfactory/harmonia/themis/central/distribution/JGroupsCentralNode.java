/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.distribution.CentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.AuthorityCurrencySnapshot;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.CentralAuthorityStateSnapshot;
import net.fhirfactory.harmonia.themis.central.distribution.valuesets.SatelliteControlOperation;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlMessage;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.jgroups.Address;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
/**
 * Central JGroups endpoint for identity-verified, policy-gated Satellite registration and encrypted control traffic.
 * Active/active nodes read one coherent PostgreSQL authority snapshot and publish signed complete repository state;
 * neither cluster membership nor transport encryption grants Themis policy authority.
 */
public final class JGroupsCentralNode implements AutoCloseable {
    private static final int MAX_MESSAGE_BYTES = 12 * 1024 * 1024;
    private final String centralNodeId;
    private final String clusterName;
    private final JGroupsTransportConfiguration configuration;
    private final SatelliteControlMessageCodec messageCodec;
    private final IdentityEvidenceVerifier identityVerifier;
    private final SatelliteControlAuthorizer controlAuthorizer;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final CentralAuthoritySnapshotReader authoritySnapshotReader;
    private final SnapshotSigner snapshotSigner;
    private final CentralHeartbeatSigner heartbeatSigner;
    private final CentralOperationalGate operationalGate;
    private final CentralManagementEndpoint managementEndpoint;
    private final Clock clock;
    private final Duration heartbeatInterval;
    private final ConcurrentMap<Address, RegisteredSatellite> registeredSatellites = new ConcurrentHashMap<>();
    private volatile String lastPublicationOutcome = "NOT_ATTEMPTED";
    private volatile String lastMembershipOutcome = "NOT_OBSERVED";
    private final ScheduledExecutorService publisher;
    private volatile JChannel channel;

    /**
     * Configures node identity, secure transport, identity/policy gates, consistent state reader, signers and heartbeat cadence.
     *
     * @param centralNodeId deployment identity of this Central node
     * @param clusterName configured JGroups cluster name
     * @param configuration secret-backed authenticated/encrypted stack configuration
     * @param messageCodec bounded provider-independent message codec
     * @param identityVerifier external identity evidence verifier
     * @param controlAuthorizer current policy gate for each Satellite control operation
     * @param repositoryCodec canonical full repository codec
     * @param policyValidator complete policy validator
     * @param authoritySnapshotReader coherent PostgreSQL repository/currency reader
     * @param snapshotSigner full snapshot signing service
     * @param heartbeatSigner Central currency signing service
     * @param clock trusted timestamp source
     * @param heartbeatInterval positive delay between signed authority publications
     * @throws NullPointerException if a required dependency is absent
     * @throws IllegalArgumentException if node/cluster identifiers are invalid or interval is not positive
     */
    public JGroupsCentralNode(String centralNodeId, String clusterName,
                              JGroupsTransportConfiguration configuration,
                              SatelliteControlMessageCodec messageCodec,
                              IdentityEvidenceVerifier identityVerifier,
                              SatelliteControlAuthorizer controlAuthorizer,
                              PolicyRepositoryCodec repositoryCodec,
                              PolicyValidator policyValidator,
                              CentralAuthoritySnapshotReader authoritySnapshotReader,
                              SnapshotSigner snapshotSigner,
                              CentralHeartbeatSigner heartbeatSigner,
                              Clock clock,
                              Duration heartbeatInterval,
                              CentralOperationalGate operationalGate) {
        this(centralNodeId, clusterName, configuration, messageCodec, identityVerifier, controlAuthorizer,
                repositoryCodec, policyValidator, authoritySnapshotReader, snapshotSigner, heartbeatSigner,
                clock, heartbeatInterval, operationalGate, null);
    }

    /**
     * Configures a Central endpoint with an optional unicast management dispatcher in addition to Satellite control.
     *
     * @param centralNodeId deployment identity of this Central node
     * @param clusterName configured JGroups cluster name
     * @param configuration secret-backed authenticated/encrypted stack configuration
     * @param messageCodec bounded Satellite control codec
     * @param identityVerifier external identity evidence verifier
     * @param controlAuthorizer current policy gate for each Satellite control operation
     * @param repositoryCodec canonical full repository codec
     * @param policyValidator complete policy validator
     * @param authoritySnapshotReader coherent PostgreSQL repository/currency reader
     * @param snapshotSigner full snapshot signing service
     * @param heartbeatSigner Central currency signing service
     * @param clock trusted timestamp source
     * @param heartbeatInterval signed heartbeat publication interval
     * @param operationalGate readiness gate for essential Satellite lifecycle/publication operations
     * @param managementEndpoint optional unicast management dispatcher; null disables management traffic
     */
    public JGroupsCentralNode(String centralNodeId,
                              String clusterName,
                              JGroupsTransportConfiguration configuration,
                              SatelliteControlMessageCodec messageCodec,
                              IdentityEvidenceVerifier identityVerifier,
                              SatelliteControlAuthorizer controlAuthorizer,
                              PolicyRepositoryCodec repositoryCodec,
                              PolicyValidator policyValidator,
                              CentralAuthoritySnapshotReader authoritySnapshotReader,
                              SnapshotSigner snapshotSigner,
                              CentralHeartbeatSigner heartbeatSigner,
                              Clock clock,
                              Duration heartbeatInterval,
                              CentralOperationalGate operationalGate,
                              CentralManagementEndpoint managementEndpoint) {
        this.centralNodeId = requireText(centralNodeId, "centralNodeId");
        this.clusterName = requireText(clusterName, "clusterName");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.messageCodec = Objects.requireNonNull(messageCodec, "messageCodec");
        this.identityVerifier = Objects.requireNonNull(identityVerifier, "identityVerifier");
        this.controlAuthorizer = Objects.requireNonNull(controlAuthorizer, "controlAuthorizer");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.authoritySnapshotReader = Objects.requireNonNull(authoritySnapshotReader, "authoritySnapshotReader");
        this.snapshotSigner = Objects.requireNonNull(snapshotSigner, "snapshotSigner");
        this.heartbeatSigner = Objects.requireNonNull(heartbeatSigner, "heartbeatSigner");
        this.operationalGate = Objects.requireNonNull(operationalGate, "operationalGate");
        this.managementEndpoint = managementEndpoint;
        this.clock = Objects.requireNonNull(clock, "clock");
        this.heartbeatInterval = positive(heartbeatInterval, "heartbeatInterval");
        publisher = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "themis-central-heartbeat-" + this.centralNodeId);
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Starts the encrypted/authenticated channel and periodic signed authority publication. A failed connection
     * closes the candidate channel before the setup exception is propagated.
     *
     * @throws IllegalStateException if the node is already started
     * @throws Exception if JGroups stack setup, membership configuration or cluster connection fails
     */
    public synchronized void start() throws Exception {
        if (channel != null) {
            throw new IllegalStateException("Central JGroups channel is already started");
        }
        JChannel candidate = new JChannel(new ByteArrayInputStream(
                configuration.stackXml().getBytes(StandardCharsets.UTF_8)));
        installMembershipToken(candidate);
        candidate.setName(centralNodeId);
        candidate.setReceiver(new Receiver() {
            /**
             * Receives one bounded encoded request and dispatches it to the policy-gated control handler.
             *
             * @param message JGroups control message received from an authenticated member
             */
            @Override
            public void receive(Message message) {
                receiveControlMessage(message);
            }

            /**
             * Removes registration records for departed addresses to avoid retaining stale membership authority.
             *
             * @param view current JGroups membership view
             */
            @Override
            public void viewAccepted(View view) {
                int registeredBefore = registeredSatellites.size();
                registeredSatellites.keySet().retainAll(view.getMembers());
                lastMembershipOutcome = registeredSatellites.size() < registeredBefore
                        ? "REGISTRATION_REMOVED_BY_MEMBERSHIP_VIEW" : "MEMBERSHIP_VIEW_ACCEPTED";
            }
        });
        try {
            candidate.connect(clusterName);
            channel = candidate;
            publisher.scheduleWithFixedDelay(this::publishSafely, heartbeatInterval.toMillis(),
                    heartbeatInterval.toMillis(), TimeUnit.MILLISECONDS);
        } catch (Exception failure) {
            candidate.close();
            throw failure;
        }
    }

    /** Stops scheduled publication and closes the cluster channel without retaining stale registered nodes. */
    @Override
    public synchronized void close() {
        publisher.shutdownNow();
        operationalGate.stop();
        JChannel current = channel;
        channel = null;
        registeredSatellites.clear();
        if (current != null) {
            current.close();
        }
    }

    private void receiveControlMessage(Message message) {
        if (message == null || message.getSrc() == null || message.getArray() == null
                || message.getLength() <= 0 || message.getLength() > MAX_MESSAGE_BYTES) {
            return;
        }
        try {
            byte[] payload = java.util.Arrays.copyOfRange(message.getArray(), message.getOffset(),
                    message.getOffset() + message.getLength());
            if (CentralManagementMessageCodec.isManagementEnvelope(payload)) {
                if (managementEndpoint != null) {
                    managementEndpoint.handle(payload, response -> sendBytes(message.getSrc(), response));
                }
                return;
            }
            SatelliteControlMessage control = messageCodec.decode(payload);
            if (control instanceof SatelliteControlMessage.Register register) {
                register(message.getSrc(), register);
            } else if (control instanceof SatelliteControlMessage.Poll poll) {
                poll(message.getSrc(), poll);
            }
        } catch (RuntimeException invalid) {
            send(message.getSrc(), new SatelliteControlMessage.Failure("CONTROL_MESSAGE_INVALID"));
        }
    }

    private void register(Address address, SatelliteControlMessage.Register request) {
        if (!operationalGate.permitsEssentialOperation(EssentialOperation.SATELLITE_REGISTRATION)) {
            reject(address, request.satelliteNodeId(), "CENTRAL_NOT_READY");
            return;
        }
        try {
            VerifiedIdentity identity = identityVerifier.verify(request.identityEvidence());
            if (identity == null) {
                reject(address, request.satelliteNodeId(), "IDENTITY_UNVERIFIED");
                return;
            }
            AuthorityMaterial current = currentAuthority(true);
            RegisteredSatellite candidate = new RegisteredSatellite(request.satelliteNodeId(), identity);
            if (!authorize(candidate, SatelliteControlOperation.REGISTER, current)
                    || !authorize(candidate, SatelliteControlOperation.HEARTBEAT, current)
                    || !authorize(candidate, SatelliteControlOperation.RETRIEVE, current)) {
                reject(address, request.satelliteNodeId(), "SATELLITE_NOT_AUTHORISED");
                return;
            }
            RegisteredSatellite existing = registeredSatellites.get(address);
            if (existing != null && (!existing.nodeId().equals(request.satelliteNodeId())
                    || !existing.identity().identityId().equals(identity.identityId()))) {
                reject(address, request.satelliteNodeId(), "SATELLITE_IDENTITY_CONFLICT");
                return;
            }
            registeredSatellites.put(address, candidate);
            send(address, new SatelliteControlMessage.RegistrationResult(request.satelliteNodeId(), true,
                    current.heartbeat(), current.snapshot(), null));
        } catch (IdentityVerificationException | RuntimeException unavailable) {
            reject(address, request.satelliteNodeId(), "REGISTRATION_AUTHORITY_UNAVAILABLE");
        }
    }

    private void poll(Address address, SatelliteControlMessage.Poll request) {
        if (!operationalGate.permitsEssentialOperation(EssentialOperation.SATELLITE_POLL)) {
            send(address, new SatelliteControlMessage.Failure("CENTRAL_NOT_READY"));
            return;
        }
        RegisteredSatellite registered = registeredSatellites.get(address);
        if (registered == null || !registered.nodeId().equals(request.satelliteNodeId())) {
            send(address, new SatelliteControlMessage.Failure("SATELLITE_NOT_REGISTERED"));
            return;
        }
        try {
            AuthorityMaterial current = currentAuthority(false);
            if (!authorize(registered, SatelliteControlOperation.POLL, current)) {
                withdraw(address, registered);
                return;
            }
            if (request.knownRevision() != null
                    && request.knownRevision().number() > current.state().repository().revision().number()) {
                send(address, new SatelliteControlMessage.Failure("SATELLITE_REVISION_AHEAD"));
                return;
            }
            if (request.knownRevision() == null
                    || !request.knownRevision().equals(current.state().repository().revision())) {
                AuthorityMaterial withSnapshot = currentAuthority(true);
                if (!current.state().repository().revision().equals(withSnapshot.state().repository().revision())) {
                    send(address, new SatelliteControlMessage.Failure("REPOSITORY_CHANGED_RETRY"));
                    return;
                }
                if (!authorize(registered, SatelliteControlOperation.HEARTBEAT, withSnapshot)
                        || !authorize(registered, SatelliteControlOperation.RETRIEVE, withSnapshot)) {
                    withdraw(address, registered);
                    return;
                }
                send(address, new SatelliteControlMessage.Heartbeat(withSnapshot.heartbeat()));
                send(address, new SatelliteControlMessage.Snapshot(withSnapshot.snapshot()));
            } else {
                if (!authorize(registered, SatelliteControlOperation.HEARTBEAT, current)) {
                    withdraw(address, registered);
                    return;
                }
                send(address, new SatelliteControlMessage.Heartbeat(current.heartbeat()));
            }
        } catch (RuntimeException unavailable) {
            send(address, new SatelliteControlMessage.Failure("REPOSITORY_UNAVAILABLE"));
        }
    }

    private void publishSafely() {
        try {
            if (!operationalGate.permitsEssentialOperation(EssentialOperation.AUTHORITY_PUBLICATION)) {
                lastPublicationOutcome = "ESSENTIAL_GATE_WITHHELD";
                return;
            }
            AuthorityMaterial current = currentAuthority(false);
            if (registeredSatellites.isEmpty()) {
                lastPublicationOutcome = "NO_REGISTERED_SATELLITES";
                return;
            }
            AtomicInteger eligible = new AtomicInteger();
            registeredSatellites.forEach((address, registered) -> {
                if (!authorize(registered, SatelliteControlOperation.HEARTBEAT, current)) {
                    withdraw(address, registered);
                } else {
                    eligible.incrementAndGet();
                    send(address, new SatelliteControlMessage.Heartbeat(current.heartbeat()));
                }
            });
            lastPublicationOutcome = eligible.get() == 0 ? "NO_AUTHORIZED_SATELLITES" : "HEARTBEAT_SEND_ATTEMPTED";
        } catch (RuntimeException unavailable) {
            lastPublicationOutcome = "AUTHORITY_OR_PUBLICATION_FAILED";
            // A missing heartbeat causes Satellites to block at their configured local bound.
        }
    }

    /** Returns the latest bounded periodic publication outcome without exposing exception or payload details. */
    String lastPublicationOutcome() {
        return lastPublicationOutcome;
    }

    /** Returns a bounded membership reconciliation outcome without exposing address or identity details. */
    String lastMembershipOutcome() {
        return lastMembershipOutcome;
    }

    private boolean authorize(RegisteredSatellite satellite, SatelliteControlOperation operation,
                              AuthorityMaterial current) {
        return controlAuthorizer.authorize(satellite.identity(), satellite.nodeId(), operation, current.content(),
                current.state().repository().revision());
    }

    /** Removes current registration and sends a non-sensitive withdrawal so the agent must re-register. */
    private void withdraw(Address address, RegisteredSatellite satellite) {
        if (registeredSatellites.remove(address, satellite)) {
            send(address, new SatelliteControlMessage.Failure("SATELLITE_NOT_AUTHORISED"));
        }
    }

    private AuthorityMaterial currentAuthority(boolean includeSnapshot) {
        CentralAuthorityStateSnapshot state = authoritySnapshotReader.current().orElseThrow(() ->
                new IllegalStateException("authoritative repository is not established"));
        StoredPolicyRevision repository = state.repository();
        PolicyRepositoryContent content = repositoryCodec.decode(repository.canonicalContent());
        if (!repositoryCodec.sha256(content).equals(repository.revision().contentSha256())
                || !policyValidator.validate(content).valid()) {
            throw new IllegalStateException("authoritative repository integrity or policy validation failed");
        }
        AuthorityCurrencySnapshot currency = state.currency();
        CentralAuthorityHeartbeat heartbeat = new CentralAuthorityHeartbeat(centralNodeId, repository.revision(),
                currency.authorityEpoch(), currency.revocationSequence(), currency.revokedPassportIds(), clock.instant());
        SignedSnapshot snapshot = null;
        if (includeSnapshot) {
            snapshot = snapshotSigner.sign(content, repository.revision().number());
            if (!snapshot.revision().equals(repository.revision())) {
                throw new IllegalStateException("snapshot revision differs from the authority snapshot");
            }
        }
        return new AuthorityMaterial(state, content, heartbeatSigner.sign(heartbeat), snapshot);
    }

    private void reject(Address address, String satelliteNodeId, String reasonCode) {
        send(address, new SatelliteControlMessage.RegistrationResult(satelliteNodeId, false, null, null, reasonCode));
    }

    private void send(Address destination, SatelliteControlMessage message) {
        JChannel current = channel;
        if (current == null || current.isClosed()) {
            return;
        }
        try {
            byte[] payload = messageCodec.encode(message);
            if (payload.length > MAX_MESSAGE_BYTES) {
                throw new IllegalArgumentException("control message exceeds its configured bound");
            }
            current.send(new BytesMessage(destination, payload));
        } catch (Exception unavailable) {
            // Satellite liveness is bounded by signed heartbeat expiry.
        }
    }

    private void sendBytes(Address destination, byte[] payload) {
        JChannel current = channel;
        if (current == null || current.isClosed() || payload == null || payload.length <= 0
                || payload.length > MAX_MESSAGE_BYTES) {
            return;
        }
        try {
            current.send(new BytesMessage(destination, payload));
        } catch (Exception unavailable) {
            // Management callers use bounded request timeouts and cannot infer a mutation from a missing response.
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

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured bound");
        }
        return value;
    }

    private static Duration positive(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isZero() || value.isNegative() || value.toMillis() == 0) {
            throw new IllegalArgumentException(field + " must be at least one millisecond");
        }
        return value;
    }

    /** Keep the verified member identity attached to the current registration for subsequent polls. */
    private record RegisteredSatellite(String nodeId, VerifiedIdentity identity) {
    }

    /** Keep signed distribution material together for a single authority publication. */
    private record AuthorityMaterial(CentralAuthorityStateSnapshot state,
                                     PolicyRepositoryContent content,
                                     SignedCentralHeartbeat heartbeat,
                                     SignedSnapshot snapshot) {
    }
}