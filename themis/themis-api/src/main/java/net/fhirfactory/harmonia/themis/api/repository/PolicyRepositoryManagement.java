/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.repository;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;

/** Governed API for establishing and reading authoritative repository revisions. */
public interface PolicyRepositoryManagement {
    /** Validates, authorises and transactionally commits one complete repository candidate. */
    RepositoryRevision load(PolicyRepositoryContent content, UUID operationId,
                            long expectedCurrentRevision, SignedPassport actor);

    /** Returns a complete signed snapshot only for a confirmed committed revision. */
    SignedSnapshot currentSnapshot(SignedPassport requester);
}