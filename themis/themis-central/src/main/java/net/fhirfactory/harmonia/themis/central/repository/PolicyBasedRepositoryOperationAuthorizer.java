/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.factory.RepositoryOperationRequestFactory;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
/**
 * Adapts fixed Central repository-operation values into registered trusted requests and routes them through Core's
 * common PDP. It supplies the actor's single selected Role and exact current content/revision pair; missing authority
 * inputs remain explicit by returning no decision rather than manufacturing a policy permit.
 */
public final class PolicyBasedRepositoryOperationAuthorizer implements RepositoryOperationAuthorizer {
    private final PolicyAdjudicator adjudicator;
    private final RepositoryOperationRequestFactory requestFactory;

    /**
     * Configures the shared adjudicator and host-owned operation-to-request mapping.
     *
     * @param adjudicator common local policy decision point
     * @param requestFactory source of registered trusted requests for fixed operation kinds
     * @throws NullPointerException if a collaborator is {@code null}
     */
    public PolicyBasedRepositoryOperationAuthorizer(PolicyAdjudicator adjudicator,
                                                    RepositoryOperationRequestFactory requestFactory) {
        this.adjudicator = Objects.requireNonNull(adjudicator, "adjudicator");
        this.requestFactory = Objects.requireNonNull(requestFactory, "requestFactory");
    }

    /**
     * Evaluates one management operation only when complete current repository and revision authority are supplied.
     *
     * @param passport verified Central actor claims
     * @param operation fixed requested management operation
     * @param currentContent current complete policy repository
     * @param currentRevision revision bound to currentContent
     * @return complete grouped decision, or null when repository authority inputs are missing
     * @throws NullPointerException if passport or operation is {@code null}
     */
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