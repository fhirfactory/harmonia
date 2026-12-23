/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution.datatypes;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/**
 * Immutable, bounded Passport epoch and revocation view read consistently for inclusion in a signed Satellite
 * heartbeat. The set is copied to prevent post-read mutation; these values become trusted currency only after
 * Central signs them and Satellite verifies both signature and freshness.
 */
public record AuthorityCurrencySnapshot(long authorityEpoch, long revocationSequence,
                                        Set<UUID> revokedPassportIds) {
    /**
     * Captures a non-negative authority epoch, revocation sequence and bounded immutable revoked-ID set.
     *
     * @param authorityEpoch current Passport authority epoch
     * @param revocationSequence sequence number for the captured revocation state
     * @param revokedPassportIds Passport IDs known revoked in this consistent read
     * @throws IllegalArgumentException if either sequence is negative or the set exceeds the heartbeat bound
     * @throws NullPointerException if revokedPassportIds is {@code null}
     */
    public AuthorityCurrencySnapshot {
        if (authorityEpoch < 0 || revocationSequence < 0) {
            throw new IllegalArgumentException("authority epochs and sequences must not be negative");
        }
        revokedPassportIds = Set.copyOf(new TreeSet<>(Objects.requireNonNull(revokedPassportIds,
                "revokedPassportIds")));
        if (revokedPassportIds.size() > 20_000) {
            throw new IllegalArgumentException("revocation snapshot exceeds the heartbeat bound");
        }
    }
}