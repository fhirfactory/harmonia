/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.access;

/** Central operation was withheld because current identity or Themis authority was not established. */
public final class CentralAccessDeniedException extends RuntimeException {
    public CentralAccessDeniedException(String message) {
        super(message);
    }
}