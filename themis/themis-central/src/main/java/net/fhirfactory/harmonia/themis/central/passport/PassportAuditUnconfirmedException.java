/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.passport;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
/**
 * Indicates a Passport lifecycle transition committed but required completion audit capture was not confirmed. The
 * Passport ID and operation code support reconciliation; callers must not assume the transition rolled back or
 * repeat it blindly, and this exception does not assert Kleio accepted the event.
 */
public final class PassportAuditUnconfirmedException extends RuntimeException {
    private final UUID passportId;
    private final String operationCode;

    /**
     * Preserves the affected Passport and operation when post-mutation evidence is uncertain.
     *
     * @param passportId Passport lifecycle identifier changed by the operation
     * @param operationCode bounded lifecycle action code
     * @param cause audit or post-commit failure that prevented confirmation
     */
    public PassportAuditUnconfirmedException(UUID passportId, String operationCode, Throwable cause) {
        super("Passport lifecycle outcome is committed but mandatory audit confirmation is unresolved", cause);
        this.passportId = passportId;
        this.operationCode = operationCode;
    }

    /**
     * Returns the Passport whose lifecycle state must be reconciled with audit evidence.
     *
     * @return affected Passport UUID
     */
    public UUID passportId() {
        return passportId;
    }

    /**
     * Returns the safe operation code associated with the uncertain completion capture.
     *
     * @return bounded Passport lifecycle operation code
     */
    public String operationCode() {
        return operationCode;
    }
}