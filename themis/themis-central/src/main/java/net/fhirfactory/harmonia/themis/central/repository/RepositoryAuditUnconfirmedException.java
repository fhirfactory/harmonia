/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Repository commit is known, but its mandatory post-commit evidence was not confirmed. */
public final class RepositoryAuditUnconfirmedException extends RuntimeException {
    private final UUID operationId;
    private final RepositoryRevision committedRevision;

    public RepositoryAuditUnconfirmedException(UUID operationId, RepositoryRevision committedRevision) {
        super("repository commit succeeded but mandatory audit confirmation is unresolved");
        this.operationId = operationId;
        this.committedRevision = committedRevision;
    }

    public UUID operationId() {
        return operationId;
    }

    public RepositoryRevision committedRevision() {
        return committedRevision;
    }
}