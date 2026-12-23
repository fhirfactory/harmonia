/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;
/**
 * Indicates that a repository operation UUID already identifies a different actor or canonical content digest.
 * Reusing an idempotency key for a distinct operation is rejected so uncertain-commit recovery cannot silently
 * return another request's revision.
 */
public final class OperationIdConflictException extends PolicyRepositoryStoreException {
    private final UUID operationId;

    /**
     * Identifies the conflicting idempotency key without retaining repository payload data.
     *
     * @param operationId UUID already bound to another operation identity or content
     */
    public OperationIdConflictException(UUID operationId) {
        super("operation ID is already bound to different actor identity or repository content");
        this.operationId = operationId;
    }

    /**
     * Returns the operation UUID that was reused with conflicting request facts.
     *
     * @return conflicting idempotency key
     */
    public UUID operationId() {
        return operationId;
    }
}