/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * One incarnation of a canonical Calliope component-instance identity.
 * The incarnation prevents a late observation from a previous process lifetime
 * from restoring presence or permission.
 *
 * @param reference canonical Harmonia identity of the software-component instance
 * @param incarnation monotonically increasing, positive process incarnation
 */
public record ComponentIdentity(SoftwareComponentInstanceReference reference, long incarnation) {
    /**
     * Validates the canonical reference and rejects non-positive incarnations. A new process lifetime must use a new
     * incarnation so delayed evidence from an earlier process cannot restore a current lease.
     *
     * @throws NullPointerException if {@code reference} is null
     * @throws IllegalArgumentException if {@code incarnation} is not positive
     */
    public ComponentIdentity {
        Objects.requireNonNull(reference, "reference");
        if (incarnation < 1) {
            throw new IllegalArgumentException("incarnation must be positive");
        }
    }
}