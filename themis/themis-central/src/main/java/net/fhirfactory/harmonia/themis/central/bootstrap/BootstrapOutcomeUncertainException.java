/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Preserves an unresolved initial-load outcome so callers can reconcile by operation ID. */
public final class BootstrapOutcomeUncertainException extends RuntimeException {
    private final UUID operationId;
    private final RepositoryRevision committedRevision;

    public BootstrapOutcomeUncertainException(UUID operationId, RepositoryRevision committedRevision,
                                              Throwable cause) {
        super("Bootstrap load outcome or required occurrence evidence is unresolved", cause);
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