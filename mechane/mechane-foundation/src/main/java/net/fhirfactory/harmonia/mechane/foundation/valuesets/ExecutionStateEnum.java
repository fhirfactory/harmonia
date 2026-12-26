/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.valuesets;

/** Latest state of a managed registration. Cancellation alone never establishes termination. */
public enum ExecutionStateEnum {
    /** Retained primary registration without a start request. */
    REGISTERED,
    /** Admitted and pending the next invocation. */
    AWAITING_EXECUTION,
    /** Application behaviour has started and has not returned. */
    EXECUTING,
    /** Cancellation requested while application behaviour may still be active. */
    CANCELLATION_REQUESTED,
    /** Invocation returned normally. */
    SUCCEEDED,
    /** Invocation failed. Periodic scheduling has ceased. */
    FAILED,
    /** No application behaviour remains active after cancellation. */
    CANCELLED
}
