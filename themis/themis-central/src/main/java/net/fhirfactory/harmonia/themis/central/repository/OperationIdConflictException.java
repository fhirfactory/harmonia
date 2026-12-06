/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;

/** An idempotency key was reused for different actor identity or canonical repository content. */
public final class OperationIdConflictException extends PolicyRepositoryStoreException {
    private final UUID operationId;

    public OperationIdConflictException(UUID operationId) {
        super("operation ID is already bound to different actor identity or repository content");
        this.operationId = operationId;
    }

    public UUID operationId() {
        return operationId;
    }
}