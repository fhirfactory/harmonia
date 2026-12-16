/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.control;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Reads the separately governed operational permission required before Central resumes restricted or ordinary
 * processing. This is an external control decision, not a consequence inferred from repository or journal state;
 * an unavailable or failed source must not be interpreted as permission.
 */
@FunctionalInterface
public interface ProcessingPermissionSource {
    /**
     * Queries the current operational control authority for permission to proceed.
     *
     * @return {@code true} only when permission is affirmatively established; failure must be fail-closed
     */
    boolean mayProcess();

    /**
     * Queries the separately scoped permission for essential diagnostic, control and recovery work. Existing sources
     * retain their former behavior by default; a deployment may supply a narrower essential decision independently.
     *
     * @return true only when essential processing is affirmatively established
     */
    default boolean mayProcessEssential() {
        return mayProcess();
    }

    /** Adapts the legacy single permission source without changing its fail-closed caller behavior. */
    static ProcessingPermissionSource of(BooleanSupplier normalPermission) {
        Objects.requireNonNull(normalPermission, "normalPermission");
        return of(normalPermission, normalPermission);
    }

    /** Adapts independently supplied normal and essential decisions. */
    static ProcessingPermissionSource of(BooleanSupplier normalPermission, BooleanSupplier essentialPermission) {
        Objects.requireNonNull(normalPermission, "normalPermission");
        Objects.requireNonNull(essentialPermission, "essentialPermission");
        return new ProcessingPermissionSource() {
            @Override
            public boolean mayProcess() {
                return normalPermission.getAsBoolean();
            }

            @Override
            public boolean mayProcessEssential() {
                return essentialPermission.getAsBoolean();
            }
        };
    }
}