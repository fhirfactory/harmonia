/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.passport;

import java.util.UUID;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/** Passport lifecycle state changed, but mandatory completion audit confirmation is unresolved. */
public final class PassportAuditUnconfirmedException extends RuntimeException {
    private final UUID passportId;
    private final String operationCode;

    public PassportAuditUnconfirmedException(UUID passportId, String operationCode, Throwable cause) {
        super("Passport lifecycle outcome is committed but mandatory audit confirmation is unresolved", cause);
        this.passportId = passportId;
        this.operationCode = operationCode;
    }

    public UUID passportId() {
        return passportId;
    }

    public String operationCode() {
        return operationCode;
    }
}