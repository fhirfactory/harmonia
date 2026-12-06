/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/**
 * Central-owned durable repository boundary that preserves compare-and-set revision commits and operation-ID
 * idempotency across active/active instances. The store persists exact canonical bytes and digest metadata; policy
 * validation, caller authorization and mandatory audit are performed by the service layer before/after this boundary.
 */
public interface PolicyRepositoryStore {
    /**
     * Creates or validates the repository schema and its singleton empty head without fabricating a policy revision.
     *
     * @throws PolicyRepositoryStoreException if schema or initial-head setup fails
     */
    void initialize();

    /**
     * Reads the current complete committed revision and its canonical content atomically, if a head exists.
     *
     * @return current persisted revision, or empty until restricted Bootstrap establishes one
     * @throws PolicyRepositoryStoreException if the authoritative head cannot be read or verified
     */
    Optional<StoredPolicyRevision> current();

    /**
     * Commits exact canonical bytes only when the current head equals the expected sequence, while binding the
     * operation ID to its actor and digest for safe retry. Conflict and uncertain outcome are distinct: a known
     * mismatch raises {@link ConcurrentRevisionException}, whereas an ambiguous transaction requires retry with
     * the same operation ID.
     *
     * @param canonicalContent complete canonical candidate bytes
     * @param contentSha256 lowercase digest of those exact bytes
     * @param operationId stable idempotency key for this update
     * @param actorIdentity verified actor identifier recorded with the revision
     * @param expectedCurrentRevision head sequence required for compare-and-set
     * @return committed revision bound to candidate digest
     * @throws IllegalArgumentException if candidate bytes or operation identity are invalid
     * @throws ConcurrentRevisionException if the repository head differs from the expected sequence
     * @throws OperationIdConflictException if the operation ID is already bound to different facts
     * @throws RepositoryCommitUncertainException if commit status cannot be established; reconcile with the same ID
     */
    RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                              String actorIdentity, long expectedCurrentRevision);
}