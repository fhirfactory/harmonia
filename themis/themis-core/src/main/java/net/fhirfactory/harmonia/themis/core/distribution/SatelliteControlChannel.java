/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.distribution;

import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;

/** Provider-independent satellite registration, signed heartbeat and snapshot-poll channel. */
public interface SatelliteControlChannel extends AutoCloseable {
    /** Starts receiving control messages before registration begins. */
    void start(Listener listener) throws Exception;

    /** Requests authorized Satellite registration using opaque external identity evidence. */
    void register(String satelliteNodeId, String identityEvidence);

    /** Polls for the newest full snapshot after the supplied local revision. */
    void poll(String satelliteNodeId, RepositoryRevision knownRevision);

    @Override
    void close() throws Exception;

    /** Receives only transport messages; callers must verify every signed authority object. */
    interface Listener {
        void registrationResult(String satelliteNodeId, boolean accepted,
                                SignedCentralHeartbeat heartbeat, SignedSnapshot snapshot);

        void heartbeat(SignedCentralHeartbeat heartbeat);

        void snapshot(SignedSnapshot snapshot);

        void transportFailure(String safeReasonCode);
    }
}