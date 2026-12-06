/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;

import net.fhirfactory.harmonia.themis.central.repository.factory.RepositoryOperationRequestFactory;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
/** Routes Central management checks through the shared Themis PDP and current repository. */
public final class PolicyBasedRepositoryOperationAuthorizer implements RepositoryOperationAuthorizer {
    private final PolicyAdjudicator adjudicator;
    private final RepositoryOperationRequestFactory requestFactory;

    public PolicyBasedRepositoryOperationAuthorizer(PolicyAdjudicator adjudicator,
                                                    RepositoryOperationRequestFactory requestFactory) {
        this.adjudicator = Objects.requireNonNull(adjudicator, "adjudicator");
        this.requestFactory = Objects.requireNonNull(requestFactory, "requestFactory");
    }

    @Override
    public GroupedAuthorisationDecision authorize(Passport passport, RepositoryOperation operation,
                                                  PolicyRepositoryContent currentContent,
                                                  RepositoryRevision currentRevision) {
        Objects.requireNonNull(passport, "passport");
        Objects.requireNonNull(operation, "operation");
        if (currentContent == null || currentRevision == null) {
            return null;
        }
        return adjudicator.adjudicate(currentContent, currentRevision, passport.selectedRoleId(),
                requestFactory.create(operation));
    }
}