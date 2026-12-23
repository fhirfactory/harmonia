/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A time-bounded, revision-qualified instruction to one participant incarnation.
 * Recipients still enforce local readiness and Themis policy; receipt alone is not
 * proof of application.
 *
 * @param grantId unique grant identity
 * @param participant exact component incarnation receiving the grant
 * @param scope maximum processing class granted
 * @param targetRevision activated target revision used in the decision
 * @param controlEpoch monotonic control decision epoch
 * @param issuedAt trusted issue time
 * @param validUntil mandatory local expiry bound
 * @param essentialDesignated whether the active Operational-Target-State declares this participant's component as
 *                            an essential-capability provider that it currently advertises (HCRL software-0.0.2
 *                            DR-8.2). The host retains this designation through a SYSTEM_HALT so that bounded
 *                            essential work can continue without PostgreSQL; it never widens the granted scope.
 */
public record PermissionGrant(UUID grantId, ComponentIdentity participant, PermissionScope scope,
                              long targetRevision, long controlEpoch, Instant issuedAt, Instant validUntil,
                              boolean essentialDesignated) {
    /**
     * Creates a grant for a participant that is not designated as an essential-capability provider.
     *
     * @param grantId unique grant identity
     * @param participant exact component incarnation receiving the grant
     * @param scope maximum processing class granted
     * @param targetRevision activated target revision used in the decision
     * @param controlEpoch monotonic control decision epoch
     * @param issuedAt trusted issue time
     * @param validUntil mandatory local expiry bound
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if a revision, epoch, or time interval is invalid
     */
    public PermissionGrant(UUID grantId, ComponentIdentity participant, PermissionScope scope,
                           long targetRevision, long controlEpoch, Instant issuedAt, Instant validUntil) {
        this(grantId, participant, scope, targetRevision, controlEpoch, issuedAt, validUntil, false);
    }

    /**
     * Validates immutable identity, positive revisions and a non-empty grant interval. The validity bound is carried
     * to the host so continued use does not depend on a successful CentralEngine heartbeat arriving on time.
     *
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if a revision, epoch, or time interval is invalid
     */
    public PermissionGrant {
        Objects.requireNonNull(grantId, "grantId");
        Objects.requireNonNull(participant, "participant");
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (targetRevision < 1 || controlEpoch < 1 || !validUntil.isAfter(issuedAt)) {
            throw new IllegalArgumentException("permission grant is malformed");
        }
    }

    /**
     * Requires matching authority epochs and an unexpired grant at the host's trusted clock.
     *
     * @param now trusted host evaluation time
     * @param activeTargetRevision revision currently confirmed by the authority
     * @param activeControlEpoch control epoch currently confirmed by the authority
     * @return {@code true} only while the grant is current for both supplied authority versions
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isCurrentAt(Instant now, long activeTargetRevision, long activeControlEpoch) {
        Objects.requireNonNull(now, "now");
        return !now.isBefore(issuedAt) && now.isBefore(validUntil)
                && targetRevision == activeTargetRevision && controlEpoch == activeControlEpoch;
    }
}