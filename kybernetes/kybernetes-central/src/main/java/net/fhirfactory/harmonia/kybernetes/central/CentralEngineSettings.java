/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Deployment-owned CentralEngine identity, endpoint and bounded lease configuration.
 *
 * @param nodeId this CentralEngine's configured identity
 * @param clusterName protected JGroups CP-Mesh cluster
 * @param httpsAddress local HTTPS listener bind address
 * @param centralEngineIds exact two-member CentralEngine deployment
 * @param heartbeatLease registered participant lease and notice heartbeat basis
 * @param maximumObservationLifetime maximum participant evidence lifetime
 * @param maximumClockSkew tolerated host/source clock difference
 * @param authorityLease PostgreSQL snapshot authority lifetime
 * @param grantLifetime maximum issued permission interval
 * @param startupGracePeriod bounded startup status window
 * @param reconciliationInterval authoritative state refresh cadence
 * @param solutionName Calliope solution identity reconciled by Synkrisis
 * @param postgresMemberIds exact PostgreSQL HA pair
 * @param postgresProbeInterval direct HA probe cadence
 * @param postgresProbeLifetime maximum validity of direct probe evidence
 * @param centralEngineIdsByAddress configured physical-address to Central identity mapping for JGroups senders
 */
public record CentralEngineSettings(String nodeId, String clusterName, InetSocketAddress httpsAddress,
                                    Set<String> centralEngineIds, Duration heartbeatLease,
                                    Duration maximumObservationLifetime, Duration maximumClockSkew,
                                    Duration authorityLease, Duration grantLifetime,
                                    Duration startupGracePeriod, Duration reconciliationInterval,
                                    String solutionName, Set<String> postgresMemberIds,
                                    Duration postgresProbeInterval, Duration postgresProbeLifetime,
                                    Map<String, String> centralEngineIdsByAddress) {

    /**
     * Validates member identity and positive finite timing bounds before the engine opens listeners.
     *
     * @throws NullPointerException if a required field or duration is null
     * @throws IllegalArgumentException if identities, member mappings, or timing relationships are invalid
     */
    public CentralEngineSettings {
        Objects.requireNonNull(nodeId, "nodeId");
        Objects.requireNonNull(clusterName, "clusterName");
        Objects.requireNonNull(httpsAddress, "httpsAddress");
        Objects.requireNonNull(solutionName, "solutionName");
        centralEngineIds = Set.copyOf(Objects.requireNonNull(centralEngineIds, "centralEngineIds"));
        postgresMemberIds = Set.copyOf(Objects.requireNonNull(postgresMemberIds, "postgresMemberIds"));
        centralEngineIdsByAddress = Map.copyOf(
                Objects.requireNonNull(centralEngineIdsByAddress, "centralEngineIdsByAddress"));
        if (!nodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || clusterName.isBlank() || !solutionName.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !centralEngineIds.contains(nodeId) || centralEngineIds.size() != 2
                || centralEngineIds.stream().anyMatch(value -> !value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))
                || postgresMemberIds.size() != 2 || postgresMemberIds.stream()
                .anyMatch(value -> !value.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}"))
                || centralEngineIdsByAddress.size() != 2
                || !new HashSet<>(centralEngineIdsByAddress.values()).equals(centralEngineIds)
                || centralEngineIdsByAddress.entrySet().stream().anyMatch(entry -> !validAddress(entry.getKey()))) {
            throw new IllegalArgumentException("CentralEngine identity or member set is invalid");
        }
        heartbeatLease = positive(heartbeatLease, "heartbeatLease");
        maximumObservationLifetime = positive(maximumObservationLifetime, "maximumObservationLifetime");
        maximumClockSkew = positive(maximumClockSkew, "maximumClockSkew");
        authorityLease = positive(authorityLease, "authorityLease");
        grantLifetime = positive(grantLifetime, "grantLifetime");
        startupGracePeriod = positive(startupGracePeriod, "startupGracePeriod");
        reconciliationInterval = positive(reconciliationInterval, "reconciliationInterval");
        postgresProbeInterval = positive(postgresProbeInterval, "postgresProbeInterval");
        postgresProbeLifetime = positive(postgresProbeLifetime, "postgresProbeLifetime");
        if (authorityLease.compareTo(heartbeatLease) > 0 || grantLifetime.compareTo(heartbeatLease) > 0
                || maximumObservationLifetime.compareTo(heartbeatLease.multipliedBy(4)) > 0
                || postgresProbeLifetime.compareTo(heartbeatLease) > 0
                || postgresProbeInterval.compareTo(postgresProbeLifetime.dividedBy(2)) >= 0) {
            throw new IllegalArgumentException("authority and observation leases exceed safe heartbeat bounds");
        }
    }

    /**
     * Rejects a disabled timer instead of allowing an unbounded lease or a silent supervision gap.
     *
     * @param value configured duration
     * @param name setting name used in the validation error
     * @return the same positive duration
     * @throws NullPointerException if {@code value} is null
     * @throws IllegalArgumentException if it is zero or negative
     */
    private static Duration positive(Duration value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    /**
     * Accepts only explicit {@code host/port} physical addresses used by the JGroups sender mapping.
     *
     * @param value configured physical address
     * @return true when it has a bounded non-empty host and valid TCP port
     */
    private static boolean validAddress(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        int separator = value.lastIndexOf('/');
        if (separator <= 0 || separator == value.length() - 1) {
            return false;
        }
        try {
            int port = Integer.parseInt(value.substring(separator + 1));
            return port > 0 && port <= 65535;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }
}