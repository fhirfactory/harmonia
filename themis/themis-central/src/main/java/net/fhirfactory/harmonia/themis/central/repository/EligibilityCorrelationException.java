/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Indicates that an audit acknowledgement does not identify the exact durable repository operation and revision. */
public final class EligibilityCorrelationException extends RuntimeException {
    private final UUID operationId;
    private final RepositoryRevision revision;

    /** Retains the safe operation and revision identifiers associated with a rejected acknowledgement. */
    public EligibilityCorrelationException(UUID operationId, RepositoryRevision revision) {
        super("audit acknowledgement does not match the durable repository operation and revision");
        this.operationId = operationId;
        this.revision = revision;
    }

    /** @return operation identifier presented for eligibility confirmation, or {@code null} if absent */
    public UUID operationId() {
        return operationId;
    }

    /** @return revision presented for eligibility confirmation, or {@code null} if absent */
    public RepositoryRevision revision() {
        return revision;
    }
}