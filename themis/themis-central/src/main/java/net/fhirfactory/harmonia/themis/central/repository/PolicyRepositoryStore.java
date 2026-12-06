/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/** Central-owned durable revision store; every implementation must preserve CAS and idempotency. */
public interface PolicyRepositoryStore {
    /** Creates/validates the store schema and initial empty head. */
    void initialize();

    /** Returns the current complete head, or empty before bootstrap establishes a repository. */
    Optional<StoredPolicyRevision> current();

    /** Commits one complete candidate only when the expected head still matches. */
    RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                              String actorIdentity, long expectedCurrentRevision);
}