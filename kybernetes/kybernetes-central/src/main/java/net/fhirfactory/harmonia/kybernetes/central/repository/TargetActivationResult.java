/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.util.Objects;
import java.util.UUID;

/**
 * Durable target-activation outcome; unresolved is never treated as active or retryable by itself.
 *
 * @param status activation outcome
 * @param operationId durable idempotency identity
 * @param revision newly activated revision when known
 * @param controlEpoch corresponding control epoch when known
 * @param reasonCode bounded safe result reason
 */
public record TargetActivationResult(Status status, UUID operationId, Long revision,
                                     long controlEpoch, String reasonCode) {
    /** Result states preserve conflict, uncertainty and confirmed activation as distinct facts. */
    public enum Status {
        /** The immutable target revision and effective selection committed. */
        ACTIVATED,
        /** The request was durably rejected or its expected revision conflicted. */
        REJECTED,
        /** Commit outcome remains uncertain; resolve the durable operation before retrying. */
        UNRESOLVED,
        /** No durable idempotency record exists for the operation. */
        NOT_FOUND
    }

    /**
     * Validates result identity and keeps unresolved outcomes from carrying a claimed revision.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if revision, epoch, status and reason values conflict
     */
    public TargetActivationResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (revision != null && revision < 1 || controlEpoch < 0
                || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                || status == Status.UNRESOLVED && revision != null) {
            throw new IllegalArgumentException("target activation result is malformed");
        }
    }
}