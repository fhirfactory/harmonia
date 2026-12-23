/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.security;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;

import static net.fhirfactory.harmonia.kybernetes.central.security.HostAuthorisationFixture.*;

/**
 * In-process Themis Satellite control channel backed by live Themis Central-side evidence: registration evidence
 * is verified by the live Keycloak verifier, and every heartbeat carries the live ledger's current authority
 * epoch and revocation set, freshly signed by the Themis Central key.
 */
final class LiveAuthorityChannel implements SatelliteControlChannel {
    final String provisionedSatelliteIdentity;
    final SignedSnapshot snapshot;
    final CentralHeartbeatSigner heartbeatSigner;
    final JdbcPassportLedger ledger;
    final AtomicBoolean muted = new AtomicBoolean();
    final AtomicInteger rejectedRegistrations = new AtomicInteger();
    final List<String> registeredNodes = new ArrayList<>();
    private volatile Listener listener;

    LiveAuthorityChannel(String provisionedSatelliteIdentity, SignedSnapshot snapshot,
                         CentralHeartbeatSigner heartbeatSigner, JdbcPassportLedger ledger) {
        this.provisionedSatelliteIdentity = provisionedSatelliteIdentity;
        this.snapshot = snapshot;
        this.heartbeatSigner = heartbeatSigner;
        this.ledger = ledger;
    }

    /** Install the local test listener before registration. */
    @Override
    public void start(Listener value) {
        listener = value;
    }

    /** Verify the provisioned Keycloak identity before sending any signed currency. */
    @Override
    public synchronized void register(String satelliteNodeId, String identityEvidence) {
        boolean accepted;
        try {
            VerifiedIdentity identity = keycloak.verifier.verify(identityEvidence);
            accepted = identity != null && provisionedSatelliteIdentity.equals(identity.identityId());
        } catch (Exception rejected) {
            accepted = false;
        }
        if (!accepted) {
            rejectedRegistrations.incrementAndGet();
            listener.registrationResult(satelliteNodeId, false, null, null);
            return;
        }
        registeredNodes.add(satelliteNodeId);
        listener.registrationResult(satelliteNodeId, true, heartbeat(), snapshot);
    }

    /** Only registered, unmuted peers receive a heartbeat and any required revision update. */
    @Override
    public synchronized void poll(String satelliteNodeId, RepositoryRevision knownRevision) {
        if (muted.get() || !registeredNodes.contains(satelliteNodeId)) {
            return;
        }
        listener.heartbeat(heartbeat());
        if (knownRevision == null || !knownRevision.equals(snapshot.revision())) {
            listener.snapshot(snapshot);
        }
    }

    private net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat heartbeat() {
        var currency = ledger.currentCurrencySnapshot();
        return heartbeatSigner.sign(new CentralAuthorityHeartbeat(THEMIS_CENTRAL, snapshot.revision(),
                currency.authorityEpoch(), currency.revocationSequence(), currency.revokedPassportIds(),
                CLOCK.instant()));
    }

    /** Detach the local listener when authority publication stops. */
    @Override
    public void close() {
        listener = null;
    }
}
