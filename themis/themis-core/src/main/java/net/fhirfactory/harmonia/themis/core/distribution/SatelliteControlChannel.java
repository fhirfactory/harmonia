/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.distribution;

import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
/**
 * Provider-independent control-channel contract used by Satellite to register with Central, receive signed
 * authority heartbeats and request full repository snapshots. Implementations transport messages only: callers
 * must independently verify every signed authority object, and transport success never implies authorization
 * or snapshot activation. The lifecycle is explicitly started and closed by the owning Satellite component.
 */
public interface SatelliteControlChannel extends AutoCloseable {
    /**
     * Installs the message listener and starts receiving before any registration request is issued.
     *
     * @param listener receiver for registration, heartbeat, snapshot and failure events
     * @throws Exception if transport setup fails and the channel cannot become operational
     */
    void start(Listener listener) throws Exception;

    /**
     * Requests Central-side authorization for this Satellite node using opaque identity evidence.
     *
     * @param satelliteNodeId stable deployment identity of the requesting node
     * @param identityEvidence external evidence to be verified by the Central boundary
     */
    void register(String satelliteNodeId, String identityEvidence);

    /**
     * Requests repository state newer than the Satellite's known revision; a null revision represents no
     * established local snapshot and does not itself authorize the returned data.
     *
     * @param satelliteNodeId registered node identity
     * @param knownRevision last locally activated revision, or null before first activation
     */
    void poll(String satelliteNodeId, RepositoryRevision knownRevision);

    /**
     * Stops transport resources and message delivery. Implementations should make repeated close safe.
     *
     * @throws Exception if transport resources cannot be released cleanly
     */
    @Override
    void close() throws Exception;

    /**
     * Asynchronous callback boundary for transport messages. Signed heartbeat and snapshot values remain
     * untrusted until the receiving authority verifier accepts them; callback implementations should return
     * promptly and hand off expensive processing to their owning component.
     */
    interface Listener {
        /**
         * Reports the Central registration result and any initial signed authority material.
         *
         * @param satelliteNodeId node identity to which the result applies
         * @param accepted whether Central accepted registration
         * @param heartbeat initial signed heartbeat, if supplied
         * @param snapshot initial signed full snapshot, if supplied
         */
        void registrationResult(String satelliteNodeId, boolean accepted,
                                SignedCentralHeartbeat heartbeat, SignedSnapshot snapshot);

        /**
         * Delivers a signed Central currency heartbeat for independent verification.
         *
         * @param heartbeat signed heartbeat evidence received over the channel
         */
        void heartbeat(SignedCentralHeartbeat heartbeat);

        /**
         * Delivers a signed complete repository snapshot for verification before activation.
         *
         * @param snapshot signed snapshot evidence received over the channel
         */
        void snapshot(SignedSnapshot snapshot);

        /**
         * Reports a transport failure using a safe reason code rather than raw provider diagnostics.
         *
         * @param safeReasonCode non-sensitive bounded failure identifier
         */
        void transportFailure(String safeReasonCode);
    }
}