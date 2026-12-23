/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.repository;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
/**
 * Central application contract for establishing complete authoritative policy revisions and obtaining their
 * signed snapshots. Implementations validate repository semantics, authorize the management operation and
 * commit with expected-revision concurrency control; callers receive committed authority, not a local cache
 * mutation or a partially accepted candidate.
 */
public interface PolicyRepositoryManagement {
    /**
     * Validates and authorizes a complete repository candidate, then commits it only if the current revision
     * matches the supplied expectation. The operation identifier allows an implementation to reconcile a
     * repeated request after an uncertain commit instead of applying the same update twice.
     *
     * @param content complete candidate repository content for one release
     * @param operationId stable identifier for this management operation and any safe retry
     * @param expectedCurrentRevision revision number that must still be current at commit time
     * @param actor signed Passport whose authority is checked for repository management
     * @return committed revision bound to the canonical content digest
     */
    RepositoryRevision load(PolicyRepositoryContent content, UUID operationId,
                            long expectedCurrentRevision, SignedPassport actor);

    /**
     * Returns a complete signed repository representation only after Central confirms a committed revision.
     *
     * @param requester signed Passport whose read authority must be checked
     * @return complete snapshot including revision, canonical content and signature
     */
    SignedSnapshot currentSnapshot(SignedPassport requester);
}