/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditPolicySession;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Central independently binds an authenticated member and exact assertion to
 * current enforcement evidence. AuditCentral repeats admission before commit.
 * A changed assignment, expired determination or lost permission withholds it.
 */
public final class GovernedCentralAuthority implements AuditCentral.Authority {
    /** Only trusted Central evidence may establish the principal, original facts and current policy. */
    public interface Host {
        /** Resolve the protected dispatch record and independent local facts, including historical custody on import. */
        Assessment assess(UUID member, AuditParcel source, boolean importing);

        /** Distinguish current work from recovery without relying on a submitted priority. */
        CentralCapacity.Work workload(UUID member, AuditCentral.Admission admission, AuditParcel source);

        /** Verify the authorised response destination without creating another submission or historical disclosure. */
        boolean mayRespond(UUID member, AuditCentral.Admission admission, AuditParcel established);
    }

    /** Evidence references must remain resolvable throughout the retention period. */
    public record Assessment(AuditPolicySession session, SoftwareComponentInstanceReference detector,
                             AuditOperation operation, UUID dispatch, AuditEnforcement.Facts facts) {
        /** Prevent incidental logging of trusted host attributes. */
        @Override public String toString() { return "Protected Central assessment"; }
    }

    private final Host host;

    /** Require the local deployment's trusted fact resolver. */
    public GovernedCentralAuthority(Host host) { this.host = Objects.requireNonNull(host); }

    /** Re-evaluate ordinary submission, including exact resubmission. */
    @Override public AuditCentral.Admission admit(UUID member, AuditParcel source) {
        return verify(member, source, false);
    }

    /** Import cannot use the exception or an ordinary submission grant. */
    @Override public AuditCentral.Admission admitJournal(UUID member, AuditParcel source) {
        return verify(member, source, true);
    }

    /** Use the same verified facts for both eligibility and the evidence written in the transaction. */
    private AuditCentral.Admission verify(UUID member, AuditParcel source, boolean importing) {
        var assessment = host.assess(member, source, importing);
        var path = assessment.session().verify(assessment.facts(), importing);
        var evidence = new AuditEnforcement.Evidence(assessment.dispatch(), assessment.facts().evidence(), path);
        return new AuditCentral.Admission(assessment.detector(), assessment.operation(), evidence);
    }

    /** Re-evaluate the host's scheduling assignment at each capacity check. */
    @Override public CentralCapacity.Work workload(UUID member, AuditCentral.Admission admission, AuditParcel source) {
        return Objects.requireNonNull(host.workload(member, admission, source));
    }

    /** Release a minimal receipt only to the currently verified response destination. */
    @Override public boolean confirm(UUID member, AuditCentral.Admission admission, AuditParcel established) {
        return host.mayRespond(member, admission, established);
    }
}
