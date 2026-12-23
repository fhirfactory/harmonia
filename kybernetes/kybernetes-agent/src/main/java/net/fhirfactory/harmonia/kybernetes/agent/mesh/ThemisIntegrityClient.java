/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.IOException;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;

/** Bounded HTTPS binding. An unrecognised or incomplete outcome always leaves the original report pending. */
public final class ThemisIntegrityClient {
    private final KybernetesHttpStateClient mesh;

    /** Use the existing authenticated CP-Mesh client and its bounded request and response handling. */
    public ThemisIntegrityClient(KybernetesHttpStateClient mesh) { this.mesh = Objects.requireNonNull(mesh); }

    /** Require exact acknowledgement correspondence. No response supplies any processing permission. */
    public long report(ThemisIntegrityReport report, SignedPassport credential) throws IOException, InterruptedException {
        var reply = mesh.post(ThemisIntegrityReport.ROUTE, report.fields(), SignedPassportHeaderCodec.encode(credential));
        if (reply.status() != 200) throw new IOException("Themis handling unresolved");
        return report.verify(credential.passport().identityId(), mesh.decodeObject(reply.body()));
    }
}
