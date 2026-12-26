/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.util.Objects;

/**
 * Immutable snapshot of an owner's actual local operational status and optional safe explanations.
 *
 * <p>This value does not represent desired state, external availability, observation freshness, or
 * permission to execute. The owner publishes a complete replacement rather than mutating a tuple.</p>
 *
 * @param status mandatory actual local status
 * @param operationalStatusReason optional safe reason code or short reason
 * @param operationalStatusDescription optional safe explanatory description
 */
public record OperationalState(
        OperationalStatusEnum status,
        String operationalStatusReason,
        String operationalStatusDescription) {

    /** Rejects a missing status while preserving the independent optional text fields. */
    public OperationalState {
        Objects.requireNonNull(status, "status");
    }

    /**
     * Creates a state with no optional reason or description.
     *
     * @param status mandatory actual local status
     */
    public OperationalState(OperationalStatusEnum status) {
        this(status, null, null);
    }
}