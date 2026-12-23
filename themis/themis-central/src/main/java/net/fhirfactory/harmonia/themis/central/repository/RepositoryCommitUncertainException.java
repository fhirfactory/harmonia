/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;
/**
 * Indicates the database outcome of a repository commit could not be established after a connection or transaction
 * failure. The same operation ID must be used for reconciliation because the transaction may have committed; a new
 * ID or blind retry could create a second revision or obscure the original result.
 */
public final class RepositoryCommitUncertainException extends PolicyRepositoryStoreException {
    private final UUID operationId;

    /**
     * Preserves the idempotency key and underlying failure that prevented commit-status confirmation.
     *
     * @param operationId stable UUID for querying the original operation
     * @param cause persistence or connection failure that left commit status uncertain
     */
    public RepositoryCommitUncertainException(UUID operationId, Throwable cause) {
        super("repository commit outcome is unresolved; reconcile using the same operation ID", cause);
        this.operationId = operationId;
    }

    /**
     * Returns the only operation identifier safe to use when reconciling this uncertain commit.
     *
     * @return original repository operation UUID
     */
    public UUID operationId() {
        return operationId;
    }
}