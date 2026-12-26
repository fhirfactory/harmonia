/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.util.Objects;

/**
 * Immutable snapshot of an owner's actual local operational status and optional explanations.
 *
 * <p>This value does not represent desired state, external availability, observation freshness, or
 * permission to execute. Its framework-enforced invariant is only that {@code status} is non-null;
 * the optional strings are retained unchanged and are not validated or sanitized. The caller must
 * supply safe operational text that contains no protected or identifying information. The record's
 * generated {@code toString()} includes those strings, so it is safe for diagnostics only when the
 * caller-provided values are safe to disclose.</p>
 *
 * <p>As an immutable value, an owner publishes a complete replacement rather than mutating a tuple.
 * The owner remains responsible for ensuring that the reported status reflects actual local state.</p>
 *
 * @param status non-null actual local status
 * @param operationalStatusReason optional caller-supplied safe reason code or short reason; not
 *     validated or sanitized
 * @param operationalStatusDescription optional caller-supplied safe explanatory description; not
 *     validated or sanitized
 */
public record OperationalState(
        OperationalStatusEnum status,
        String operationalStatusReason,
        String operationalStatusDescription) {

    /**
     * Rejects a missing status while preserving the independent optional text fields.
     *
     * @throws NullPointerException if {@code status} is null
     */
    public OperationalState {
        Objects.requireNonNull(status, "status");
    }

    /**
     * Creates a state with no optional reason or description.
     *
     * @param status non-null actual local status
     * @throws NullPointerException if {@code status} is null
     */
    public OperationalState(OperationalStatusEnum status) {
        this(status, null, null);
    }
}