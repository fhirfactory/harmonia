/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.distribution;

import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;

/** Typed, provider-independent control messages carried by the JGroups adapter. */
public sealed interface SatelliteControlMessage permits SatelliteControlMessage.Register,
        SatelliteControlMessage.Poll, SatelliteControlMessage.RegistrationResult,
        SatelliteControlMessage.Heartbeat, SatelliteControlMessage.Snapshot,
        SatelliteControlMessage.Failure {

    record Register(String satelliteNodeId, String identityEvidence) implements SatelliteControlMessage {
        public Register {
            requireText(satelliteNodeId, "satelliteNodeId");
            requireText(identityEvidence, "identityEvidence");
            if (identityEvidence.length() > 65_536) {
                throw new IllegalArgumentException("identityEvidence exceeds its configured bound");
            }
        }

        @Override
        public String toString() {
            return "Register{node=" + satelliteNodeId + ", identityEvidence=redacted}";
        }
    }

    record Poll(String satelliteNodeId, RepositoryRevision knownRevision) implements SatelliteControlMessage {
        public Poll {
            requireText(satelliteNodeId, "satelliteNodeId");
        }
    }

    record RegistrationResult(String satelliteNodeId, boolean accepted,
                              SignedCentralHeartbeat heartbeat,
                              SignedSnapshot snapshot, String reasonCode) implements SatelliteControlMessage {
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

    record Heartbeat(SignedCentralHeartbeat heartbeat) implements SatelliteControlMessage {
        public Heartbeat {
            Objects.requireNonNull(heartbeat, "heartbeat");
        }
    }

    record Snapshot(SignedSnapshot snapshot) implements SatelliteControlMessage {
        public Snapshot {
            Objects.requireNonNull(snapshot, "snapshot");
        }
    }

    record Failure(String safeReasonCode) implements SatelliteControlMessage {
        public Failure {
            if (safeReasonCode == null || !safeReasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("safeReasonCode has an invalid format");
            }
        }
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > 128) {
            throw new IllegalArgumentException(field + " must be non-blank and within the configured bound");
        }
    }
}