/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotVerifier;

import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/**
 * Satellite registration, heartbeat, snapshot polling and local authorisation
 * coordinator. Its scheduled control path never participates in each decision.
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

    public SatelliteAgent(String satelliteNodeId, String identityEvidence,
                          SatelliteControlChannel channel, SatelliteAuthorityState authorityState,
                          CentralHeartbeatVerifier heartbeatVerifier, SnapshotVerifier snapshotVerifier,
                          SatelliteLocalAuthoriser localAuthoriser, Duration pollingInterval) {
        this.satelliteNodeId = requireText(satelliteNodeId, "satelliteNodeId");
        this.identityEvidence = requireText(identityEvidence, "identityEvidence");
        if (identityEvidence.length() > 65_536) {
            throw new IllegalArgumentException("identityEvidence exceeds its configured bound");
        }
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

    /** Opens the channel, initiates identity-verified registration, and schedules bounded polling. */
    public void start() throws Exception {
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("Satellite agent is already started");
        }
        try {
            channel.start(this);
            channel.register(satelliteNodeId, identityEvidence);
            poller.scheduleWithFixedDelay(this::pollSafely, pollingInterval.toMillis(),
                    pollingInterval.toMillis(), TimeUnit.MILLISECONDS);
        } catch (Exception failure) {
            started.set(false);
            authorityState.block();
            throw failure;
        }
    }

    @Override
    public void registrationResult(String nodeId, boolean accepted,
                                   SignedCentralHeartbeat heartbeat, SignedSnapshot snapshot) {
        if (!satelliteNodeId.equals(nodeId) || !accepted) {
            authorityState.block();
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

    @Override
    public void heartbeat(SignedCentralHeartbeat heartbeat) {
        if (!authorityState.applyHeartbeat(heartbeat, heartbeatVerifier)) {
            pollSafely();
        }
    }

    @Override
    public void snapshot(SignedSnapshot snapshot) {
        if (!authorityState.activateSnapshot(snapshot, snapshotVerifier)) {
            pollSafely();
        }
    }

    @Override
    public void transportFailure(String safeReasonCode) {
        authorityState.block();
    }

    public GroupedAuthorisationDecision authorise(SignedPassport passport, AuthorisationRequest request) {
        return localAuthoriser.authorise(passport, request);
    }

    public AuthorityState state() {
        return authorityState.state();
    }

    @Override
    public void close() throws Exception {
        poller.shutdownNow();
        if (started.compareAndSet(true, false)) {
            channel.close();
        }
    }

    private void pollSafely() {
        if (!started.get()) {
            return;
        }
        try {
            channel.poll(satelliteNodeId, authorityState.lastKnownRevision());
        } catch (RuntimeException unavailable) {
            authorityState.block();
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