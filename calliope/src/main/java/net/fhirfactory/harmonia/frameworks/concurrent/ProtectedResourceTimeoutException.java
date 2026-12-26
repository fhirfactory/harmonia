/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import java.io.Serial;

/**
 * Reports that a bounded attempt to acquire a {@link ProtectedResource} did not obtain its lock.
 *
 * <p>This checked outcome is distinct from interruption: a timeout means the caller's acquisition
 * budget elapsed, while {@link InterruptedException} means the waiting thread was interrupted.</p>
 */
public class ProtectedResourceTimeoutException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    /** Creates the fixed, non-sensitive timeout failure used by protected-resource operations. */
    public ProtectedResourceTimeoutException() {
        super("Timed out acquiring protected resource");
    }
}