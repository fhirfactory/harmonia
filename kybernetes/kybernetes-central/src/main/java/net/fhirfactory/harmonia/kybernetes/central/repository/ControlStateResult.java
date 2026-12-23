/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;

/**
 * Durable control-state transition result; unresolved outcomes never imply a successful change.
 *
 * @param status applied, rejected, unresolved or not-found outcome
 * @param operationId idempotency identity
 * @param state resulting durable state when outcome is established
 * @param controlEpoch resulting durable epoch when outcome is established
 * @param reasonCode bounded non-sensitive result code
 */
public record ControlStateResult(Status status, UUID operationId, ControlState state,
                                 long controlEpoch, String reasonCode) {
    /** Confirmed transition, rejection and unresolved authority outcomes remain distinct. */
    public enum Status {
        /** The operation was durably applied or confirmed idempotently. */
        APPLIED,
        /** The operation was durably rejected and its current state is known. */
        REJECTED,
        /** The operation outcome cannot be established from current durable state. */
        UNRESOLVED,
        /** No durable idempotency record exists for the requested operation. */
        NOT_FOUND
    }

    /**
     * Validates the control version and safe operation result code.
     *
     * @throws NullPointerException if status, operation identity, or reason is null
     * @throws IllegalArgumentException if the result fields conflict with the outcome or reason syntax
     */
    public ControlStateResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if ((status == Status.APPLIED || status == Status.REJECTED) && (state == null || controlEpoch < 1)
                || (status == Status.UNRESOLVED || status == Status.NOT_FOUND)
                && (state != null || controlEpoch != 0)
                || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("control-state result is malformed");
        }
    }
}