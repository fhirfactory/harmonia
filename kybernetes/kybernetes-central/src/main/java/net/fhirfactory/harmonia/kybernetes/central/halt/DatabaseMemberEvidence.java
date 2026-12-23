/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Instant;
import java.util.Objects;

/**
 * Scope-bound read/write, role and timeline result from one independent member probe.
 *
 * @param deploymentScope deployment whose pair is being assessed
 * @param memberId configured PostgreSQL member identity
 * @param observerId CentralEngine that performed the direct probe
 * @param reachable whether a connection was established
 * @param readFunctional whether role/timeline reads succeeded
 * @param writeFunctional whether the rollback-only primary write probe succeeded
 * @param role observed primary/standby/fenced/unknown role
 * @param timeline observed PostgreSQL timeline
 * @param fenced whether this member must not write
 * @param observedAt probe time
 * @param validUntil latest time the evidence may be used
 * @param authoritative whether this sample is qualified for authoritative member-availability decisions
 */
public record DatabaseMemberEvidence(String deploymentScope, String memberId, String observerId,
                                    boolean reachable, boolean readFunctional, boolean writeFunctional,
                                    DatabaseMemberRole role, long timeline, boolean fenced,
                                    Instant observedAt, Instant validUntil, boolean authoritative) {
    /**
     * Validates bounded member identity, role/timeline consistency and evidence lifetime.
     *
     * @throws NullPointerException if a required identity, role, or time is null
     * @throws IllegalArgumentException if identity, role/function or evidence interval is inconsistent
     */
    public DatabaseMemberEvidence {
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(memberId, "memberId");
        Objects.requireNonNull(observerId, "observerId");
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(validUntil, "validUntil");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !memberId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || !observerId.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || timeline < 0 || !validUntil.isAfter(observedAt)
                || role != DatabaseMemberRole.UNKNOWN && timeline < 1
                || role == DatabaseMemberRole.UNKNOWN && (readFunctional || writeFunctional)
                || writeFunctional && (!readFunctional || role != DatabaseMemberRole.PRIMARY || fenced)) {
            throw new IllegalArgumentException("database member evidence is malformed");
        }
    }

    /**
     * Reports an available non-fenced member only when its live read and role are qualified.
     *
     * @return true for a reachable, readable primary or standby that is not fenced
     */
    public boolean functional() {
        return reachable && readFunctional && role != DatabaseMemberRole.UNKNOWN && !fenced;
    }

    /**
     * Reports an authoritative writer only when role, read, write and fencing checks all succeed.
     *
     * @return true only for a functional primary whose rollback-only write probe succeeded
     */
    public boolean authoritativeWriter() {
        return functional() && role == DatabaseMemberRole.PRIMARY && writeFunctional;
    }

    /**
     * Distinguishes a qualified unreachable/fenced member from an unresolved probe.
     *
     * @return true only when the probe qualifies a member as unavailable
     */
    public boolean qualifiedUnavailable() {
        return authoritative && (role == DatabaseMemberRole.FENCED
                || role != DatabaseMemberRole.UNKNOWN && !functional()
                || role == DatabaseMemberRole.UNKNOWN && !reachable);
    }

    /**
     * Returns true only while qualified member evidence is current and not future-dated.
     *
     * @param now trusted evaluation time
     * @return true for authoritative evidence with {@code observedAt <= now < validUntil}
     * @throws NullPointerException if {@code now} is null
     */
    public boolean isCurrentAt(Instant now) {
        Objects.requireNonNull(now, "now");
        return authoritative && !observedAt.isAfter(now) && validUntil.isAfter(now);
    }
}