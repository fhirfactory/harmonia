/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.heartbeat;

import java.time.Instant;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/** Signed-cluster state required by Satellite for revision and Passport currency. */
public record CentralAuthorityHeartbeat(
        String centralNodeId,
        RepositoryRevision repositoryRevision,
        long passportAuthorityEpoch,
        long revocationSequence,
        Set<UUID> revokedPassportIds,
        Instant issuedAt) {
    /** Copies revocation state and rejects incomplete or unbounded authority snapshots. */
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