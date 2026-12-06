/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.control;

/** Reads the separately governed operational permission required before processing resumes. */
@FunctionalInterface
public interface ProcessingPermissionSource {
    /** Returns whether the owning operational authority currently permits processing. */
    boolean mayProcess();
}