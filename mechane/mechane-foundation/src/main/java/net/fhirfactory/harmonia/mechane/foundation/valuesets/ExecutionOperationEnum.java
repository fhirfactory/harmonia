/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.valuesets;

/** Cross-component actions requiring an explicit Themis decision for a specific execution. */
public enum ExecutionOperationEnum {
    /** Read execution state without results. */
    INSPECT,
    /** Start or restart retained service behaviour. */
    START,
    /** Request cooperative cancellation. */
    CANCEL,
    /** Remove an inactive retained registration. */
    DEREGISTER
}
