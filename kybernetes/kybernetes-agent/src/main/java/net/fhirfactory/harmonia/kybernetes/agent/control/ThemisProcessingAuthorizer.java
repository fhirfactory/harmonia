/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;

/**
 * Adapts the established Themis local-authorisation contract to host work classes.
 * The host supplies operation requests from its governed vocabulary; only the
 * aggregate Themis permit allows the operation to continue.
 */
public final class ThemisProcessingAuthorizer implements ProcessingAuthorizer {
    private final LocalAuthoriser localAuthoriser;
    private final Supplier<SignedPassport> passportSupplier;
    private final Function<ProcessingWorkClass, AuthorisationRequest> requestFactory;

    /**
     * Binds local policy evaluation to a renewable service Passport and operation request builder.
     *
     * @param localAuthoriser Themis local policy boundary
     * @param passportSupplier current signed service Passport provider
     * @param requestFactory builds the host-governed request for a work class
     * @throws NullPointerException if a dependency is null
     */
    public ThemisProcessingAuthorizer(LocalAuthoriser localAuthoriser,
                                      Supplier<SignedPassport> passportSupplier,
                                      Function<ProcessingWorkClass, AuthorisationRequest> requestFactory) {
        this.localAuthoriser = Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        this.passportSupplier = Objects.requireNonNull(passportSupplier, "passportSupplier");
        this.requestFactory = Objects.requireNonNull(requestFactory, "requestFactory");
    }

    /**
     * Requires an aggregate permit from Themis for every individual host operation. This adapter does not cache a
     * previous result: the current Passport and a fresh operation request are evaluated for each admission.
     *
     * @param workClass category mapped into the host-governed Themis request
     * @return true only when Themis returns an aggregate permit
     * @throws NullPointerException if the work class, supplied Passport, or generated request is absent
     * @throws RuntimeException if the Themis authoriser or request source fails; the caller must fail closed
     */
    @Override
    public boolean permits(ProcessingWorkClass workClass) {
        Objects.requireNonNull(workClass, "workClass");
        SignedPassport passport = Objects.requireNonNull(passportSupplier.get(), "current Passport");
        AuthorisationRequest request = Objects.requireNonNull(requestFactory.apply(workClass), "authorisation request");
        return localAuthoriser.authorise(passport, request).permits();
    }
}