/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.distribution;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
/**
 * Closed provider-independent message vocabulary for the Central/Satellite control exchange. Messages are
 * encoded by Core and transported by the JGroups adapter; their contents are operational protocol data, not
 * trusted authority. In particular, registration evidence is opaque and signed heartbeats/snapshots require
 * separate cryptographic and currency verification before use.
 */
public sealed interface SatelliteControlMessage permits SatelliteControlMessage.Register,
        SatelliteControlMessage.Poll, SatelliteControlMessage.RegistrationResult,
        SatelliteControlMessage.Heartbeat, SatelliteControlMessage.Snapshot,
        SatelliteControlMessage.Failure {

    /**
     * Registration request carrying a deployment node identity and opaque external identity evidence. The credential
     * is intentionally not exposed in object rendering because transport logs must not leak authentication material.
     */
    record Register(String satelliteNodeId, String identityEvidence) implements SatelliteControlMessage {
        /**
         * Validates bounded identifiers and retains opaque evidence without exposing it in object rendering.
         *
         * @param satelliteNodeId deployment identity of the Satellite node
         * @param identityEvidence evidence for Central-side verification
         * @throws NullPointerException if either value is {@code null}
         * @throws IllegalArgumentException if a value is blank or exceeds its configured bound
         */
        public Register {
            requireText(satelliteNodeId, "satelliteNodeId");
            requireIdentityEvidence(identityEvidence);
        }

        /**
         * Redacts identity evidence so diagnostic rendering cannot expose an authentication credential.
         *
         * @return node label and a fixed redaction marker
         */
        @Override
        public String toString() {
            return "Register{node=" + satelliteNodeId + ", identityEvidence=redacted}";
        }
    }

    /**
     * Requests current Central authority relative to the revision already held by one Satellite. A missing known
     * revision means initial synchronization and does not imply that any response is trusted or activated.
     */
    record Poll(String satelliteNodeId, RepositoryRevision knownRevision) implements SatelliteControlMessage {
        /**
         * Requires a node identity; a null revision means the node has no known snapshot yet.
         *
         * @param satelliteNodeId registered Satellite node identity
         * @param knownRevision last locally activated revision, or null before initial registration
         * @throws NullPointerException if the node identifier is {@code null}
         * @throws IllegalArgumentException if the node identifier is blank or too long
         */
        public Poll {
            requireText(satelliteNodeId, "satelliteNodeId");
        }
    }

    /**
     * Central's registration decision, optionally carrying signed initial authority and a safe failure code. An
     * accepted response must contain both signed heartbeat and snapshot; a rejection may carry only safe diagnostics.
     */
    record RegistrationResult(String satelliteNodeId, boolean accepted,
                              SignedCentralHeartbeat heartbeat,
                              SignedSnapshot snapshot, String reasonCode) implements SatelliteControlMessage {
        /**
         * Enforces that accepted registration carries both initial signed authority objects.
         *
         * @param satelliteNodeId node identity whose registration was evaluated
         * @param accepted whether Central accepted the node
         * @param heartbeat signed Central currency evidence, required on acceptance
         * @param snapshot signed complete snapshot, required on acceptance
         * @param reasonCode optional bounded safe rejection reason
         * @throws IllegalArgumentException if an accepted result lacks required authority or the reason is malformed
         */
        public RegistrationResult {
            requireText(satelliteNodeId, "satelliteNodeId");
            if (reasonCode != null && !reasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("reasonCode has an invalid format");
            }
            if (accepted && (heartbeat == null || snapshot == null)) {
                throw new IllegalArgumentException("accepted registration requires signed heartbeat and snapshot");
            }
        }
    }

    /**
     * Carries signed Central revision and Passport-currency state for verification by Satellite. The wrapper does not
     * establish freshness or authenticity, so local authority state must not change before verification succeeds.
     */
    record Heartbeat(SignedCentralHeartbeat heartbeat) implements SatelliteControlMessage {
        /**
         * Requires signed heartbeat evidence; this wrapper does not verify its signature or freshness.
         *
         * @param heartbeat signed Central authority heartbeat
         * @throws NullPointerException if heartbeat is absent
         */
        public Heartbeat {
            Objects.requireNonNull(heartbeat, "heartbeat");
        }
    }

    /**
     * Carries a complete signed repository snapshot for downstream verification and activation. The Satellite must
     * validate the complete repository and activate atomically; receipt alone must not replace active content.
     */
    record Snapshot(SignedSnapshot snapshot) implements SatelliteControlMessage {
        /**
         * Requires signed snapshot evidence; this wrapper does not activate or trust the repository content.
         *
         * @param snapshot signed complete repository snapshot
         * @throws NullPointerException if snapshot is absent
         */
        public Snapshot {
            Objects.requireNonNull(snapshot, "snapshot");
        }
    }

    /**
     * Carries a bounded non-sensitive control-channel failure identifier without provider exception text or payloads.
     * This is a safe protocol classification only; it does not assert whether prior requests committed or whether
     * authority should be restored, so callers must reconcile state through the normal verified control path.
     */
    record Failure(String safeReasonCode) implements SatelliteControlMessage {
        /**
         * Rejects unbounded or free-form reason text that could disclose provider or request details.
         *
         * @param safeReasonCode uppercase safe failure identifier
         * @throws IllegalArgumentException if the reason is null or outside the allowed format
         */
        public Failure {
            if (safeReasonCode == null || !safeReasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("safeReasonCode has an invalid format");
            }
        }
    }

    /** Rejects absent, blank and oversized protocol text before it enters the bounded wire representation. */
    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured bound");
        }
    }

    /** External credentials allow JWT claim growth but remain bounded independently from short node names. */
    private static void requireIdentityEvidence(String value) {
        Objects.requireNonNull(value, "identityEvidence");
        if (value.isBlank() || value.length() > 65_536) {
            throw new IllegalArgumentException("identityEvidence must be non-blank and within its configured bound");
        }
    }
}