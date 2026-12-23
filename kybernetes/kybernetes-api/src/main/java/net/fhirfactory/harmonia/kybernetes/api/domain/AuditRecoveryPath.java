/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Correlates a recovery probe with an attributed control cause and the actual
 * failed mandatory operation. The opaque path fits the existing wire field.
 * It carries no permission. The service registry independently checks deployment,
 * member, observer and freshness, and the decision epoch brackets the probe.
 */
public record AuditRecoveryPath(UUID causeId, Function function) {
    /** Separate operations must never share a positive recovery observation. */
    public enum Function {
        REPOSITORY_REQUEST("THEMIS_REPOSITORY_AUDIT_UNAVAILABLE"),
        REPOSITORY_RESULT("THEMIS_REPOSITORY_AUDIT_UNCONFIRMED"),
        PASSPORT("THEMIS_PASSPORT_AUDIT_UNAVAILABLE"),
        REVOCATION("THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE"),
        ROLE_REQUEST("THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE"),
        ROLE_RESULT("THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE");

        private final String reason;
        Function(String reason) { this.reason = reason; }
    }

    /** Reject incomplete attributions instead of falling back to the generic path. */
    public AuditRecoveryPath {
        Objects.requireNonNull(causeId);
        Objects.requireNonNull(function);
    }

    /** Resolve the exact recorded cause without assuming a shared failure domain. */
    public static AuditRecoveryPath forCause(UUID id, String reason) {
        for (var function : Function.values()) {
            if (function.reason.equals(reason)) {
                return new AuditRecoveryPath(id, function);
            }
        }
        throw new IllegalArgumentException("Unmapped audit cause");
    }

    /** Existing bounded capability path, with no actor or clinical text. */
    public String path() {
        return prefix(function) + causeId;
    }

    /** The generic path is still a service observation. Only the exact path can resolve a cause. */
    public static boolean recognised(String path) {
        if (ServiceMemberObservation.MANDATORY_AUDIT_CAPTURE_PATH.equals(path)) {
            return true;
        }
        for (var function : Function.values()) {
            String prefix = prefix(function);
            if (path.startsWith(prefix)) {
                try {
                    String id = path.substring(prefix.length());
                    return UUID.fromString(id).toString().equals(id);
                } catch (IllegalArgumentException invalid) {
                    return false;
                }
            }
        }
        return false;
    }

    private static String prefix(Function function) {
        return "audit-" + function.name().toLowerCase(java.util.Locale.ROOT).replace('_', '-') + "-";
    }
}
