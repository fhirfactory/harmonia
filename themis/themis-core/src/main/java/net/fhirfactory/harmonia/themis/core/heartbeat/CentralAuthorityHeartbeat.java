/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.time.Instant;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Immutable Central authority state distributed to Satellite as a signed heartbeat. It binds one Central node
 * identity to a repository revision, Passport authority epoch, revocation sequence and bounded revocation set;
 * the state is actionable only after signature and freshness verification. The value carries currency facts,
 * not a repository snapshot, and consumers must fail closed when it is stale or unavailable.
 */
public record CentralAuthorityHeartbeat(
        String centralNodeId,
        RepositoryRevision repositoryRevision,
        long passportAuthorityEpoch,
        long revocationSequence,
        Set<UUID> revokedPassportIds,
        Instant issuedAt) {
    /**
     * Copies revocation state into deterministic order and rejects invalid epochs or an oversized currency set.
     *
     * @param centralNodeId stable identifier of the Central issuer
     * @param repositoryRevision repository number and digest asserted as current
     * @param passportAuthorityEpoch non-negative Passport authority epoch
     * @param revocationSequence non-negative sequence for the revocation state
     * @param revokedPassportIds bounded identifiers known to be revoked
     * @param issuedAt instant used by the verifier's freshness window
     * @throws NullPointerException if a required object value is {@code null}
     * @throws IllegalArgumentException if the node id, epochs or revocation set violate configured bounds
     */
    public CentralAuthorityHeartbeat {
        if (centralNodeId == null || !centralNodeId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("centralNodeId has an invalid format");
        }
        Objects.requireNonNull(repositoryRevision, "repositoryRevision");
        if (passportAuthorityEpoch < 0 || revocationSequence < 0) {
            throw new IllegalArgumentException("authority epochs and sequences must not be negative");
        }
        Objects.requireNonNull(revokedPassportIds, "revokedPassportIds");
        if (revokedPassportIds.size() > 20_000) {
            throw new IllegalArgumentException("revocation snapshot exceeds its configured bound");
        }
        revokedPassportIds = Collections.unmodifiableSet(new TreeSet<>(revokedPassportIds));
        Objects.requireNonNull(issuedAt, "issuedAt");
    }
}