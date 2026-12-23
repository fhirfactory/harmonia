/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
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
     * Reads the latest durably eligible revision and its canonical content; a newer committed-but-ineligible head is
     * deliberately not exposed through this operational view.
     *
     * @return latest eligible revision, or empty while no revision has completed mandatory evidence reconciliation
     * @throws PolicyRepositoryStoreException if the authoritative head cannot be read or verified
     */
    Optional<StoredPolicyRevision> current();

    /**
     * Reads the latest durably committed revision, whether or not its mandatory release evidence is eligible.
     * Bootstrap and reconciliation use this view; operational consumers must use {@link #current()}.
     *
     * @return latest committed revision, or empty before the first load
     * @throws PolicyRepositoryStoreException if the authoritative head cannot be read or verified
     */
    Optional<StoredPolicyRevision> latestCommitted();

    /**
     * Retrieve or durably establish the first normal load completion observation
     * before sending it to Kleio. A store without this facility cannot safely
     * release a normal revision. Bootstrap retains its protected journal path.
     */
    default Occurrence releaseOccurrence(UUID operationId, RepositoryRevision revision) {
        throw new IllegalStateException("Durable release observation unavailable");
    }

    /**
     * Atomically records authoritative acknowledgement of the exact committed operation and revision.
     *
     * @param operationId operation whose mandatory release evidence was acknowledged
     * @param revision exact persisted revision covered by the acknowledgement
     * @param acknowledgedOccurrenceId occurrence accepted by the authoritative audit boundary
     * @return {@link EligibilityConfirmationResult#CONFIRMED} for the first transition or
     *         {@link EligibilityConfirmationResult#ALREADY_CONFIRMED} for an idempotent replay
     * @throws EligibilityCorrelationException if the acknowledgement does not match the durable operation/revision
     * @throws RevisionEligibilityPendingException if an earlier committed revision remains ineligible
     * @throws PolicyRepositoryStoreException if the durable transition cannot be established
     */
    EligibilityConfirmationResult confirmEligibility(UUID operationId, RepositoryRevision revision,
                                                      UUID acknowledgedOccurrenceId);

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
     * @throws RevisionEligibilityPendingException if the current committed head has unresolved mandatory evidence
     * @throws OperationIdConflictException if the operation ID is already bound to different facts
     * @throws RepositoryCommitUncertainException if commit status cannot be established; reconcile with the same ID
     */
    RepositoryRevision commit(byte[] canonicalContent, String contentSha256, UUID operationId,
                              String actorIdentity, long expectedCurrentRevision);
}