/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.util.Objects;
import java.time.Instant;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;

/**
 * Result of refreshing Central authority and installing a revision-bounded local grant. Authority and recovery
 * evidence are reported separately from the grant outcome because a verified recovery response does not itself
 * authorize work.
 *
 * @param status safe poll outcome
 * @param reasonCode bounded non-sensitive result category
 * @param sourceCentralId Central identity that supplied the result, when known
 * @param controlState effective global control state
 * @param readiness current target readiness
 * @param controlEpoch authority control epoch, or zero when no authoritative epoch is known
 * @param authoritative whether the response had current authoritative evidence
 * @param recoveryVerified whether the current response proved the relevant recovery contract
 * @param validUntil authority lease end when authoritative
 */
public record AgentStatePollResult(Status status, String reasonCode, String sourceCentralId,
                                   ControlState controlState, SystemReadiness readiness,
                                   long controlEpoch, boolean authoritative,
                                   boolean recoveryVerified, Instant validUntil) {
    /** Safe poll outcome classes. */
    public enum Status {
        /** A current grant passed local identity, epoch, freshness and scope checks. */
        GRANT_INSTALLED,
        /** Current authority was obtained but did not include a processing grant. */
        NO_GRANT,
        /** The authoritative state has no active target revision. */
        NO_TARGET,
        /** The request was explicitly denied by Themis or Central. */
        DENIED,
        /** Authority could not be reached and the existing lease remains independently bounded. */
        UNAVAILABLE,
        /** Response shape, evidence, or ordering could not be trusted. */
        UNVERIFIED
    }

    /**
     * Preserves the two-field construction for controlled non-HTTP clients, with no authority or recovery proof.
     *
     * @param status safe poll outcome
     * @param reasonCode bounded non-sensitive result category
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if the reason code is malformed
     */
    public AgentStatePollResult(Status status, String reasonCode) {
        this(status, reasonCode, null, ControlState.SYSTEM_HALT, SystemReadiness.INDETERMINATE,
                0, false, false, null);
    }

    /**
     * Preserves the three-field construction for controlled non-HTTP clients, with no authority or recovery proof.
     *
     * @param status safe poll outcome
     * @param reasonCode bounded non-sensitive result category
     * @param sourceCentralId known source identity
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if the reason or source identity is malformed
     */
    public AgentStatePollResult(Status status, String reasonCode, String sourceCentralId) {
        this(status, reasonCode, sourceCentralId, ControlState.SYSTEM_HALT,
                SystemReadiness.INDETERMINATE, 0, false, false, null);
    }

    /**
     * Validates the result without retaining response or Passport text. An authoritative result requires both a
     * positive control epoch and lease end; a non-authoritative result cannot claim a validity lease.
     *
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if the result or recovery authority tuple is inconsistent
     */
    public AgentStatePollResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("Agent state poll result is malformed");
        }
        if (sourceCentralId != null && !sourceCentralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("sourceCentralId is malformed");
        }
        Objects.requireNonNull(controlState, "controlState");
        Objects.requireNonNull(readiness, "readiness");
        if (controlEpoch < 0 || authoritative && (controlEpoch < 1 || validUntil == null)
                || !authoritative && validUntil != null) {
            throw new IllegalArgumentException("Agent state poll authority is malformed");
        }
        if (recoveryVerified && (!authoritative || controlState != ControlState.NONE
                || readiness != SystemReadiness.OPERATIONAL)) {
            throw new IllegalArgumentException("recovery proof requires fresh operational authority");
        }
    }
}