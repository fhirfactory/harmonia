/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
/** Themis policy decision boundary for Central repository reads and updates. */
@FunctionalInterface
public interface RepositoryOperationAuthorizer {
    /** Returns the complete decision for a trusted operation request under the current repository. */
    GroupedAuthorisationDecision authorize(Passport passport, RepositoryOperation operation,
                                           PolicyRepositoryContent currentContent,
                                           RepositoryRevision currentRevision);
}