/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotVerifier;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/**
 * Satellite coordinator for control-channel startup, registration, signed heartbeat processing, full-snapshot
 * activation and local authorization. A bounded scheduled control path refreshes authority independently of each
 * decision; it does not make transport payloads trusted, and any failed verification or channel event blocks local
 * decisions until matching authority is re-established.
 */
public final class SatelliteAgent implements SatelliteControlChannel.Listener, AutoCloseable {
    private final String satelliteNodeId;
    private final String identityEvidence;
    private final SatelliteControlChannel channel;
    private final SatelliteAuthorityState authorityState;
    private final CentralHeartbeatVerifier heartbeatVerifier;
    private final SnapshotVerifier snapshotVerifier;
    private final SatelliteLocalAuthoriser localAuthoriser;
    private final Duration pollingInterval;
    private final ScheduledExecutorService poller;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean registrationPending = new AtomicBoolean();

    /**
     * Configures node identity evidence, local authority validators and the periodic control-plane refresh interval.
     *
     * @param satelliteNodeId deployment identity of this Satellite node
     * @param identityEvidence opaque external registration credential retained only for channel registration
     * @param channel registration, heartbeat and snapshot transport
     * @param authorityState atomic local authority and disconnected-bound state
     * @param heartbeatVerifier trusted Central heartbeat verifier
     * @param snapshotVerifier complete signed repository verifier
     * @param localAuthoriser local-only PEP/PDP bridge
     * @param pollingInterval positive delay between refresh requests
     * @throws NullPointerException if a required collaborator or configuration is absent
     * @throws IllegalArgumentException if identity or polling interval is outside configured bounds
     */
    public SatelliteAgent(String satelliteNodeId, String identityEvidence,
                          SatelliteControlChannel channel, SatelliteAuthorityState authorityState,
                          CentralHeartbeatVerifier heartbeatVerifier, SnapshotVerifier snapshotVerifier,
                          SatelliteLocalAuthoriser localAuthoriser, Duration pollingInterval) {
        this.satelliteNodeId = requireText(satelliteNodeId, "satelliteNodeId");
        this.identityEvidence = requireIdentityEvidence(identityEvidence);
        this.channel = Objects.requireNonNull(channel, "channel");
        this.authorityState = Objects.requireNonNull(authorityState, "authorityState");
        this.heartbeatVerifier = Objects.requireNonNull(heartbeatVerifier, "heartbeatVerifier");
        this.snapshotVerifier = Objects.requireNonNull(snapshotVerifier, "snapshotVerifier");
        this.localAuthoriser = Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        this.pollingInterval = Objects.requireNonNull(pollingInterval, "pollingInterval");
        if (pollingInterval.isZero() || pollingInterval.isNegative()) {
            throw new IllegalArgumentException("pollingInterval must be positive");
        }
        this.poller = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "themis-satellite-control-" + this.satelliteNodeId);
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Opens the control channel, requests Central registration and schedules bounded revision polling. Startup failure
     * returns the agent to an unstarted state and blocks any residual authority before propagating the error.
     *
     * @throws Exception if transport setup or registration initiation fails
     * @throws IllegalStateException if the agent has already started
     */
    public void start() throws Exception {
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("Satellite agent is already started");
        }
        try {
            channel.start(this);
            requestRegistration();
            poller.scheduleWithFixedDelay(this::pollSafely, pollingInterval.toMillis(),
                    pollingInterval.toMillis(), TimeUnit.MILLISECONDS);
        } catch (Exception failure) {
            started.set(false);
            authorityState.block();
            throw failure;
        }
    }

    /**
     * Applies a registration response only for this node and requires both signed initial authority objects.
     * A rejected or incomplete response blocks existing local authority rather than preserving stale permission.
     *
     * @param nodeId node identity named by Central's response
     * @param accepted whether Central accepted this Satellite registration
     * @param heartbeat optional signed initial Central currency state
     * @param snapshot optional signed initial complete repository
     */
    @Override
    public void registrationResult(String nodeId, boolean accepted,
                                   SignedCentralHeartbeat heartbeat, SignedSnapshot snapshot) {
        if (!satelliteNodeId.equals(nodeId)) {
            return;
        }
        registrationPending.set(false);
        if (!accepted) {
            authorityState.markUnregistered();
            return;
        }
        authorityState.markRegistered();
        boolean heartbeatApplied = heartbeat != null && authorityState.applyHeartbeat(heartbeat, heartbeatVerifier);
        boolean snapshotApplied = snapshot != null && authorityState.activateSnapshot(snapshot, snapshotVerifier);
        if (!heartbeatApplied || !snapshotApplied
                || authorityState.state() != AuthorityState.OPERATIONAL) {
            pollSafely();
        }
    }

    /**
     * Verifies and applies a signed heartbeat; an invalid or mismatched update triggers a fresh control poll.
     *
     * @param heartbeat signed Central currency evidence
     */
    @Override
    public void heartbeat(SignedCentralHeartbeat heartbeat) {
        if (!authorityState.applyHeartbeat(heartbeat, heartbeatVerifier)) {
            pollSafely();
        }
    }

    /**
     * Verifies and atomically activates a full snapshot or requests a replacement when activation fails.
     *
     * @param snapshot signed full repository snapshot received from Central
     */
    @Override
    public void snapshot(SignedSnapshot snapshot) {
        if (!authorityState.activateSnapshot(snapshot, snapshotVerifier)) {
            pollSafely();
        }
    }

    /**
     * Blocks local authority after any transport failure, regardless of the diagnostic reason.
     *
     * @param safeReasonCode bounded non-sensitive transport failure code
     */
    @Override
    public void transportFailure(String safeReasonCode) {
        if (registrationWithdrawal(safeReasonCode)) {
            registrationPending.set(false);
            authorityState.markUnregistered();
        } else {
            authorityState.block();
        }
    }

    /**
     * Delegates a request to the JVM-local authorizer, which consults only verified active state and local Passport
     * currency; it never invokes the control channel for the individual decision.
     *
     * @param passport signed Passport to verify against current local authority
     * @param request grouped operation request
     * @return complete grouped decision, including explicit non-permit outcome when authority is unavailable
     */
    public GroupedAuthorisationDecision authorise(SignedPassport passport, AuthorisationRequest request) {
        return localAuthoriser.authorise(passport, request);
    }

    /**
     * Returns the current local registration/authority state used to gate decisions.
     *
     * @return unregistered, blocked or operational state
     */
    public AuthorityState state() {
        return authorityState.state();
    }

    /**
     * Stops future polls and closes an opened control channel; repeated close leaves the channel closed.
     *
     * @throws Exception if channel resource closure fails
     */
    @Override
    public void close() throws Exception {
        poller.shutdownNow();
        if (started.compareAndSet(true, false)) {
            channel.close();
        }
    }

    /** Converts scheduled transport failures into a blocked local state rather than leaving stale authority active. */
    private void pollSafely() {
        if (!started.get()) {
            return;
        }
        try {
            if (!authorityState.registered()) {
                requestRegistration();
                return;
            }
            channel.poll(satelliteNodeId, authorityState.lastKnownRevision());
        } catch (RuntimeException unavailable) {
            authorityState.block();
        }
    }

    /** Sends one registration attempt while suppressing duplicate attempts before its response arrives. */
    private void requestRegistration() {
        if (!registrationPending.compareAndSet(false, true)) {
            return;
        }
        try {
            channel.register(satelliteNodeId, identityEvidence);
        } catch (RuntimeException failure) {
            registrationPending.set(false);
            throw failure;
        }
    }

    /** Classifies only explicit Central registration withdrawal as a reason to clear registration state. */
    private static boolean registrationWithdrawal(String safeReasonCode) {
        return "SATELLITE_NOT_REGISTERED".equals(safeReasonCode)
                || "SATELLITE_NOT_AUTHORISED".equals(safeReasonCode)
                || "IDENTITY_UNVERIFIED".equals(safeReasonCode)
                || "SATELLITE_IDENTITY_CONFLICT".equals(safeReasonCode)
                || "REGISTRATION_AUTHORITY_UNAVAILABLE".equals(safeReasonCode);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured bound");
        }
        return value;
    }

    private static String requireIdentityEvidence(String value) {
        Objects.requireNonNull(value, "identityEvidence");
        if (value.isBlank() || value.length() > 65_536) {
            throw new IllegalArgumentException("identityEvidence must be non-blank and within its bound");
        }
        return value;
    }
}