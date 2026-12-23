/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Indicates a repository revision is committed but its mandatory post-commit authoritative audit capture was not
 * confirmed. The operation ID and committed revision support reconciliation; callers must not repeat the update,
 * and this result does not claim that Kleio accepted the event.
 */
public final class RepositoryAuditUnconfirmedException extends RuntimeException {
    private final UUID operationId;
    private final RepositoryRevision committedRevision;

    /**
     * Preserves the exact committed operation identity and revision for audit reconciliation.
     *
     * @param operationId operation UUID used for idempotent retry/reconciliation
     * @param committedRevision revision confirmed by the repository store
     */
    public RepositoryAuditUnconfirmedException(UUID operationId, RepositoryRevision committedRevision) {
        super("repository commit succeeded but mandatory audit confirmation is unresolved");
        this.operationId = operationId;
        this.committedRevision = committedRevision;
    }

    /**
     * Returns the operation identifier for tracing the committed update.
     *
     * @return idempotent repository operation UUID
     */
    public UUID operationId() {
        return operationId;
    }

    /**
     * Returns the revision whose commit succeeded but audit confirmation remains unresolved.
     *
     * @return committed repository revision
     */
    public RepositoryRevision committedRevision() {
        return committedRevision;
    }
}