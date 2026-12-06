/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;

/** Commit outcome could not be reconciled; retry only with the same operation ID. */
public final class RepositoryCommitUncertainException extends PolicyRepositoryStoreException {
    private final UUID operationId;

    public RepositoryCommitUncertainException(UUID operationId, Throwable cause) {
        super("repository commit outcome is unresolved; reconcile using the same operation ID", cause);
        this.operationId = operationId;
    }

    public UUID operationId() {
        return operationId;
    }
}