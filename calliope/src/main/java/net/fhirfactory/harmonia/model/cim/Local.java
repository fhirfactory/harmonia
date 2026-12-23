/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.util.Objects;

/**
 * Reference to a target designated within the contained root's local identifier namespace.
 * @param target root-scoped local identifier of the target
 */
public record Local(LocalIdentifier target) implements InternalReference {
    /** Requires a target designation.
     * @param target root-scoped local identifier of the target
     * @throws NullPointerException if {@code target} is {@code null}
     */
    public Local {
        Objects.requireNonNull(target, "target");
    }
}