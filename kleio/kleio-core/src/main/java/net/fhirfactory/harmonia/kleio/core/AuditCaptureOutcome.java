/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.util.Objects;
import java.util.UUID;

/**
 * Caller-visible capture result unrelated to the outcome of the audited action.
 * The occurrence identifies the exact submission for later reconciliation. A local
 * refusal or filtered no-op has no submitted occurrence. Only CONFIRMED permits
 * progression dependent on successful mandatory capture.
 */
public record AuditCaptureOutcome(Status status, UUID occurrence) {
    /** Distinguish local eligibility, definite negative results and uncertain remote effects. */
    public enum Status { FILTERED, DENIED, PENDING, FAILED, INDETERMINATE, CONFIRMED }

    /** Prevent positive or pending results without an occurrence to which they apply. */
    public AuditCaptureOutcome {
        Objects.requireNonNull(status);
        if ((status == Status.CONFIRMED || status == Status.PENDING) && occurrence == null
                || status == Status.FILTERED && occurrence != null) {
            throw new IllegalArgumentException("Capture result and occurrence disagree");
        }
    }
}
