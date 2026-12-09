/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.control;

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
}