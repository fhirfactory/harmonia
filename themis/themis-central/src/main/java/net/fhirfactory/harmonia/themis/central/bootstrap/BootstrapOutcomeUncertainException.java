/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Indicates that the initial repository load or its mandatory occurrence evidence may have committed but cannot
 * be confirmed safely. The operation ID and optional known committed revision are retained for explicit
 * reconciliation; callers must not blindly retry or infer success from the exception alone.
 */
public final class BootstrapOutcomeUncertainException extends RuntimeException {
    private final UUID operationId;
    private final RepositoryRevision committedRevision;

    /**
     * Captures the idempotency key and any revision already known to have committed.
     *
     * @param operationId stable bootstrap operation identifier for safe status reconciliation
     * @param committedRevision revision confirmed committed before evidence failure, or {@code null} if unknown
     * @param cause persistence or journal failure that prevented a certain outcome
     */
    public BootstrapOutcomeUncertainException(UUID operationId, RepositoryRevision committedRevision,
                                              Throwable cause) {
        super("Bootstrap load outcome or required occurrence evidence is unresolved", cause);
        this.operationId = operationId;
        this.committedRevision = committedRevision;
    }

    /**
     * Returns the identifier used to query/reconcile the original bootstrap operation.
     *
     * @return original operation UUID
     */
    public UUID operationId() {
        return operationId;
    }

    /**
     * Returns the revision known to have committed, if the uncertainty arose after commit confirmation.
     *
     * @return confirmed revision or {@code null} when commit status remains uncertain
     */
    public RepositoryRevision committedRevision() {
        return committedRevision;
    }
}