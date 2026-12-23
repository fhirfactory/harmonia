/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/**
 * Reference pinned to the exact managed revision represented by its target; it does not retrieve the revision.
 * @param target managed-information reference identifying a revision-specific target
 */
public record Snapshot(InformationUnitReference target) implements InternalReference {
    /** Requires a revision-specific target reference.
     * @param target managed-information reference identifying a revision-specific target
     * @throws NullPointerException if {@code target} is {@code null}
     */
    public Snapshot {
        Objects.requireNonNull(target, "target");
    }
}