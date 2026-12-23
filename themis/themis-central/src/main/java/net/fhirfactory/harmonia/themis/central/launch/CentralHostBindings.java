/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import java.util.Objects;
import java.util.function.Function;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.journal.SourceJournal;

/**
 * One trusted host's complete set of local enforcement dependencies. The host retains lifecycle
 * responsibility for the underlying Satellites and control paths. Themis opens its own custody
 * file and passes that exact journal to the audit factory before Bootstrap begins. No independent
 * journal path or unauthenticated origin can be supplied by the audited operation.
 *
 * @param identity resolves the deployment-authenticated identity for this Central node
 * @param permissions live processing and restricted-operation decisions for this host
 * @param signals governed Kybernetes control boundary
 * @param capture binds the host's mandatory provider to this Central's protected source
 */
public record CentralHostBindings(SourceJournal.Identity identity, ProcessingPermissionSource permissions,
                                  ControlSignalSink signals, Function<SourceJournal, MandatoryAuditCapture> capture) {
    /** Reject incomplete compositions instead of mixing providers from different hosts. */
    public CentralHostBindings {
        Objects.requireNonNull(identity);
        Objects.requireNonNull(permissions);
        Objects.requireNonNull(signals);
        Objects.requireNonNull(capture);
    }

    /** Omit protected contents and references from incidental diagnostic rendering. */
    @Override public String toString() { return "Protected Central host bindings"; }
}
