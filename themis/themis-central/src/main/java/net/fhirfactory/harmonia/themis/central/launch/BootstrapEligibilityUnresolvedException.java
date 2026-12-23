/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import java.util.UUID;

/** Fail-closed startup result when a committed initial revision cannot be reconciled with Bootstrap evidence. */
public final class BootstrapEligibilityUnresolvedException extends IllegalStateException {
    private final UUID operationId;
    private final long revisionNumber;

    /** Identifies the persisted initial operation whose mandatory release evidence still requires reconciliation. */
    public BootstrapEligibilityUnresolvedException(UUID operationId, long revisionNumber, String reason) {
        super("Bootstrap eligibility for committed revision " + revisionNumber + " is unresolved: " + reason);
        this.operationId = operationId;
        this.revisionNumber = revisionNumber;
    }

    /** @return original restricted Bootstrap operation identifier */
    public UUID operationId() {
        return operationId;
    }

    /** @return committed revision number that has not been made eligible */
    public long revisionNumber() {
        return revisionNumber;
    }
}