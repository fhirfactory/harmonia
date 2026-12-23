/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.central.persistence.LossEvidenceVerifier;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.ScopedLocalAuthoriser;

/** Existing Themis runtime objects required by Echo for default-deny event admission and independent loss evidence. */
public record LogCentralThemisServices(ScopedLocalAuthoriser localAuthoriser, SignedPassport servicePassport,
                                       LossEvidenceVerifier lossEvidenceVerifier, AutoCloseable lifecycle)
        implements AutoCloseable {
    /** Requires a Themis PEP, Central-issued signed service Passport, independent verifier and lifecycle owner. */
    public LogCentralThemisServices {
        Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        Objects.requireNonNull(servicePassport, "servicePassport");
        Objects.requireNonNull(lossEvidenceVerifier, "lossEvidenceVerifier");
        Objects.requireNonNull(lifecycle, "lifecycle");
    }

    /** Closes the provider-owned local Themis authority after Echo has stopped accepting work. */
    @Override
    public void close() throws Exception {
        lifecycle.close();
    }

    /** Redacts signed authority and collaborator internals from operational diagnostics. */
    @Override
    public String toString() {
        return "LogCentralThemisServices{localAuthoriser=configured, servicePassport=redacted, "
                + "lossEvidenceVerifier=configured, lifecycle=configured}";
    }
}