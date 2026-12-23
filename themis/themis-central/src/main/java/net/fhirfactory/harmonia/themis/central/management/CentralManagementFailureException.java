/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.management;

/** Safe typed exception retaining the Central response classification without merging denial and availability. */
public final class CentralManagementFailureException extends RuntimeException {
    private final String safeReasonCode;

    /**
     * Preserves the bounded non-sensitive reason returned by Central.
     *
     * @param safeReasonCode protocol reason such as OPERATION_NOT_PERMITTED or AUTHORITY_UNAVAILABLE
     */
    public CentralManagementFailureException(String safeReasonCode) {
        super("Central management operation was not completed: " + safeReasonCode);
        if (safeReasonCode == null || !safeReasonCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("safeReasonCode has an invalid format");
        }
        this.safeReasonCode = safeReasonCode;
    }

    /** @return non-sensitive Central failure classification */
    public String safeReasonCode() {
        return safeReasonCode;
    }
}