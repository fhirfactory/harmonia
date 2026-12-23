/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;

/**
 * Deployment-provisioned configuration of a host-local Themis Satellite (DR-7).
 *
 * <p>The Satellite node identity and its identity evidence are provisioned by deployment for the host, not invented
 * by Kybernetes; Themis Central decides whether that identity may register. The identity evidence is a credential:
 * {@link #toString()} never renders it.</p>
 *
 * @param satelliteNodeId deployment identity of the host-local Satellite node
 * @param identityEvidence opaque registration credential presented to Themis Central
 * @param trustedCentralNodeIds Themis Central node identities whose signed heartbeats are accepted
 * @param disconnectedOperationBound Themis bound on decisions after the last verified heartbeat
 * @param heartbeatMaximumAge maximum accepted age of a signed Themis Central heartbeat
 * @param heartbeatMaximumFutureSkew maximum accepted future skew of a heartbeat
 * @param pollingInterval Satellite refresh interval towards Themis Central
 * @param maximumRequestAge bound used by {@link KybernetesHostRequestFacts} for request freshness
 */
public record HostSatelliteSettings(String satelliteNodeId, String identityEvidence,
                                    Set<String> trustedCentralNodeIds, Duration disconnectedOperationBound,
                                    Duration heartbeatMaximumAge, Duration heartbeatMaximumFutureSkew,
                                    Duration pollingInterval, Duration maximumRequestAge) {
    /**
     * Validates every field so a misconfigured host fails at startup rather than permitting by omission. These
     * settings identify trust and time bounds; they do not supply a Themis policy grant.
     *
     * @throws NullPointerException if the trusted Central set or a duration is null
     * @throws IllegalArgumentException if identity, credential, trust-set, or a required positive duration is invalid
     */
    public HostSatelliteSettings {
        if (satelliteNodeId == null || !satelliteNodeId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) {
            throw new IllegalArgumentException("satelliteNodeId is invalid");
        }
        if (identityEvidence == null || identityEvidence.isBlank()) {
            throw new IllegalArgumentException("identityEvidence is required");
        }
        trustedCentralNodeIds = Set.copyOf(Objects.requireNonNull(trustedCentralNodeIds, "trustedCentralNodeIds"));
        if (trustedCentralNodeIds.isEmpty()) {
            throw new IllegalArgumentException("at least one trusted Themis Central node is required");
        }
        positive(disconnectedOperationBound, "disconnectedOperationBound");
        positive(heartbeatMaximumAge, "heartbeatMaximumAge");
        positive(heartbeatMaximumFutureSkew, "heartbeatMaximumFutureSkew");
        positive(pollingInterval, "pollingInterval");
        positive(maximumRequestAge, "maximumRequestAge");
    }

    /** Rejects disabled or negative safety intervals that would otherwise remove a freshness bound. */
    private static void positive(Duration value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }

    /**
     * Renders non-secret settings for diagnostics while deliberately redacting the deployment identity credential.
     *
     * @return safe configuration summary with {@code identityEvidence} redacted
     */
    @Override
    public String toString() {
        return "HostSatelliteSettings[satelliteNodeId=" + satelliteNodeId + ", trustedCentralNodeIds="
                + trustedCentralNodeIds + ", disconnectedOperationBound=" + disconnectedOperationBound
                + ", identityEvidence=<redacted>]";
    }
}
