/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

/** Semantic category of managed work, independent of the supporting JVM thread type. */
public enum ThreadCategoryEnum {
    /** Explicitly deregistered service, eligible for owner-controlled restart. */
    PRIMARY_SERVICES,
    /** Discrete work whose registration ends with confirmed termination. */
    TRANSIENT_ACTIVITY
}
