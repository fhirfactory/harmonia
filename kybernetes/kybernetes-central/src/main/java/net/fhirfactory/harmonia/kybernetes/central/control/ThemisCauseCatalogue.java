/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.central.repository.ControlCause;

/**
 * Classifies each recorded restriction cause by the evidence Kybernetes uses to assess resolution (HCRL
 * software-0.0.2 DR-8.3). Audit-related reasons identify a failed capture function; Kybernetes assesses operational
 * restoration from qualified post-cause capture outcomes without claiming that an individual earlier AuditEvent was
 * recorded.
 *
 * <p><b>Source of the reason codes.</b> The Themis codes below are exactly the HOLD_GLOBAL reason codes that Themis
 * Central passes to {@code ControlSignalSink.request(HOLD_GLOBAL, reasonCode)} today
 * ({@code CentralOperationalGate}, {@code PolicyRepositoryManagementService}, {@code PassportService} and
 * {@code IdentityRoleAssignmentService}). Themis SYSTEM_HALT requests are refused at the sink under DR-3 and never
 * become recorded causes.</p>
 *
 * <p><b>Classes.</b></p>
 * <ul>
 *   <li>{@link Resolution#REPOSITORY_AUTHORITY}: authoritative Themis repository availability or integrity. Existing
 *       Themis contracts can evidence resolution: the readiness facts {@code authoritativeRepositoryAvailable},
 *       {@code repositoryIntegrityVerified} and {@code revisionEligibilityVerified} returned by the Themis Central
 *       management {@code Readiness} operation, which Themis recomputes from its own verified repository probe.</li>
 *   <li>{@link Resolution#AUDIT_CAPTURE_FUNCTION}: mandatory audit capture was unavailable or unconfirmed. Recovery
 *       requires current service assessment plus actual mandatory-capture path evidence, observed strictly after this
 *       cause under the snapshot's decision epoch; it is not evidence that an earlier AuditEvent was captured.</li>
 *   <li>{@link Resolution#OPERATOR_DIRECTED}: an authorised operator hold. It carries no failed condition, so it is
 *       resolved under the existing general recovery contract.</li>
 *   <li>{@link Resolution#UNRECOGNISED}: any other code. Never cleared automatically (fail closed), so a new Themis
 *       reason cannot be cleared by evidence that does not correspond to it.</li>
 * </ul>
 */
public final class ThemisCauseCatalogue {
    /** Evidence class that can establish resolution of a cause. */
    public enum Resolution {
        /** Themis repository availability/integrity can be checked using its current readiness report. */
        REPOSITORY_AUTHORITY,
        /** A mandatory capture-function outcome must be re-established after the attributed cause. */
        AUDIT_CAPTURE_FUNCTION,
        /** No failed condition is attributed; general recovery evidence is applicable. */
        OPERATOR_DIRECTED,
        /** Unknown Themis code has no matching recovery contract and remains fail-closed. */
        UNRECOGNISED
    }

    private static final Map<String, Resolution> THEMIS_REASONS = Map.of(
            "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE", Resolution.REPOSITORY_AUTHORITY,
            "THEMIS_REPOSITORY_INTEGRITY_FAILURE", Resolution.REPOSITORY_AUTHORITY,
            "THEMIS_REPOSITORY_AUDIT_UNAVAILABLE", Resolution.AUDIT_CAPTURE_FUNCTION,
            "THEMIS_REPOSITORY_AUDIT_UNCONFIRMED", Resolution.AUDIT_CAPTURE_FUNCTION,
            "THEMIS_PASSPORT_AUDIT_UNAVAILABLE", Resolution.AUDIT_CAPTURE_FUNCTION,
            "THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE", Resolution.AUDIT_CAPTURE_FUNCTION,
            "THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE", Resolution.AUDIT_CAPTURE_FUNCTION,
            "THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE", Resolution.AUDIT_CAPTURE_FUNCTION);

    private ThemisCauseCatalogue() {
    }

    /**
     * Classifies one recorded cause.
     *
     * @param cause recorded cause
     * @return its resolution evidence class; never {@code null}
     */
    public static Resolution classify(ControlCause cause) {
        Objects.requireNonNull(cause, "cause");
        return switch (cause.source()) {
            case OPERATOR -> Resolution.OPERATOR_DIRECTED;
            case THEMIS -> THEMIS_REASONS.getOrDefault(cause.reasonCode(), Resolution.UNRECOGNISED);
        };
    }
}
