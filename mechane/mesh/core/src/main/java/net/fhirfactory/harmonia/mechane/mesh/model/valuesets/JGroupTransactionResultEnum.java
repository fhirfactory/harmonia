/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.fhirfactory.harmonia.mechane.mesh.model.valuesets;

public enum JGroupTransactionResultEnum {
    JGROUPS_TRANSACTION_RESULT_OK("OK", "Harmonia.Methane.Mesh.Transaction.OK", "JGroups Transaction Successful"),
    JGROUPS_TRANSACTION_RESULT_FAILED("FAILED", "Harmonia.Methane.Mesh.Transaction.Failed", "JGroups Transaction Failed"),
    JGROUPS_TRANSACTION_RESULT_UNKNOWN("UNKNOWN", "Harmonia.Methane.Mesh.Transaction.Unknown", "JGroups Transaction Unknown");

    private final String code;
    private final String description;
    private final String longCode;

    JGroupTransactionResultEnum(String transactionResultCode, String transactionResultLongCode, String transactionResultDescription) {
        this.code = transactionResultCode;
        this.description = transactionResultDescription;
        this.longCode = transactionResultLongCode;
    }

    public String getCode() {
        return code;
    }
    public String getDescription() {return description;}
    public String getLongCode() {return longCode;}
}
