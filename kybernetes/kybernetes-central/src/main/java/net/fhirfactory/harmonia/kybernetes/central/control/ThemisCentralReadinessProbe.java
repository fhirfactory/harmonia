/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;

/**
 * Port to the existing Themis Central management {@code Readiness} operation for one Themis Central member.
 *
 * <p>Production binds this to {@code JGroupsCentralManagementClient#readiness} over the protected Themis management
 * channel, using the CentralEngine host's own Themis Passport (an operational Themis Central requires a Passport
 * whose selected Role is permitted the existing {@code themis.central.readiness} context). No new Themis operation,
 * privilege or signal is introduced; Kybernetes only reads the status Themis already reports.</p>
 *
 * <p>The returned report carries neither a timestamp nor a member identity. The caller therefore binds it to the
 * member it addressed and treats it as observed no earlier than the instant the request was issued.</p>
 */
@FunctionalInterface
public interface ThemisCentralReadinessProbe {
    /**
     * Queries one Themis Central member.
     *
     * @param themisCentralId deployment-configured Themis Central member identity
     * @return that member's current readiness report
     * @throws Exception when the member cannot be queried or refuses; callers treat this as missing evidence
     */
    CentralManagementStatusReport readiness(String themisCentralId) throws Exception;
}
