/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable accepted XML target revision returned from authoritative history.
 * The document bytes are defensively copied at both boundaries.
 *
 * @param revision monotonically increasing target revision
 * @param operationId idempotent activation operation identity
 * @param targetId administrator-supplied target identity
 * @param document exact accepted XML bytes
 * @param sha256 lowercase SHA-256 of the accepted XML bytes
 * @param submittedBy safe authenticated administrative identity
 * @param createdAt authoritative revision creation time
 * @param rollbackFromRevision prior accepted revision reused by rollback, or {@code null}
 */
public record TargetRevision(long revision, UUID operationId, String targetId, byte[] document,
                             String sha256, String submittedBy, Instant createdAt,
                             Long rollbackFromRevision) {
    /**
     * Validates metadata and freezes the exact accepted XML representation.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if revision, target, digest, submitter or rollback provenance is invalid
     */
    public TargetRevision {
        Objects.requireNonNull(operationId, "operationId");
        Objects.requireNonNull(targetId, "targetId");
        document = Objects.requireNonNull(document, "document").clone();
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(submittedBy, "submittedBy");
        Objects.requireNonNull(createdAt, "createdAt");
        if (revision < 1 || !targetId.matches("[a-z][A-Za-z0-9._-]{0,127}")
                || !sha256.matches("[a-f0-9]{64}")
                || !submittedBy.matches("[A-Za-z0-9][A-Za-z0-9._:@-]{0,127}")
                || rollbackFromRevision != null && (rollbackFromRevision < 1 || rollbackFromRevision >= revision)) {
            throw new IllegalArgumentException("target revision metadata is malformed");
        }
    }

    /**
     * Returns a copy so callers cannot mutate retained history.
     *
     * @return defensive copy of exact accepted XML bytes
     */
    @Override
    public byte[] document() {
        return document.clone();
    }
}