/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;

/**
 * Request anchor for a separately authorized current-state read; it does not itself perform or authorize that read.
 * @param anchor managed-information reference used as the current-state request anchor
 */
public record Current(InformationUnitReference anchor) implements InternalReference {
    /** Requires a non-null request anchor.
     * @param anchor managed-information reference used as the current-state request anchor
     * @throws NullPointerException if {@code anchor} is {@code null}
     */
    public Current {
        Objects.requireNonNull(anchor, "anchor");
    }
}