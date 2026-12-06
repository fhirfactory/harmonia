/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution.datatypes;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/** Consistent Central Passport epoch/revocation state for signed Satellite heartbeats. */
public record AuthorityCurrencySnapshot(long authorityEpoch, long revocationSequence,
                                        Set<UUID> revokedPassportIds) {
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