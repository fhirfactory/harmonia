/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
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

    /** Host actions that can be designated independently while normal permission is withheld. */
    enum EssentialOperation {
        POLICY_SNAPSHOT, PASSPORT_RENEWAL, PASSPORT_REVOCATION, SATELLITE_REGISTRATION,
        SATELLITE_POLL, AUTHORITY_PUBLICATION
    }

    /**
     * A generic essential permission cannot designate a particular restricted action.
     * Implementations must verify the active host identity, operation designation,
     * scope, current Kybernetes permission and host-local Themis authority together.
     * The default preserves ordinary operation only.
     */
    default boolean permits(EssentialOperation operation) {
        return operation != null && mayProcess();
    }

    /** Adapts the legacy single permission source without changing its fail-closed caller behavior. */
    static ProcessingPermissionSource of(BooleanSupplier normalPermission) {
        return of(normalPermission, normalPermission);
    }

    /** Adapts independently supplied normal and essential decisions. */
    static ProcessingPermissionSource of(BooleanSupplier normalPermission, BooleanSupplier essentialPermission) {
        return scoped(normalPermission, essentialPermission, operation -> false);
    }

    /** Bind a host-supplied operation decision. It is evaluated anew for each restricted invocation. */
    static ProcessingPermissionSource scoped(BooleanSupplier normalPermission, BooleanSupplier essentialPermission,
                                              java.util.function.Predicate<EssentialOperation> restricted) {
        Objects.requireNonNull(restricted, "restricted");
        Objects.requireNonNull(normalPermission, "normalPermission");
        Objects.requireNonNull(essentialPermission, "essentialPermission");
        return new ProcessingPermissionSource() {
            /** Re-evaluate ordinary processing permission on each call so revocation takes effect. */
            @Override
            public boolean mayProcess() {
                return normalPermission.getAsBoolean();
            }

            /** A restricted invocation needs its own designation when ordinary work is held. */
            @Override
            public boolean permits(EssentialOperation operation) {
                return operation != null && (mayProcess() || restricted.test(operation));
            }

            /** Check the current essential gate independently of ordinary work permission. */
            @Override
            public boolean mayProcessEssential() {
                return essentialPermission.getAsBoolean();
            }
        };
    }
}