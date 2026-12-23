/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository.datatypes;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Immutable in-memory projection of a durable Central revision, including the exact canonical bytes committed in
 * the same transaction. The digest and bytes must remain paired; defensive copying prevents callers from changing
 * content after it has been associated with a revision, while operation and actor metadata support reconciliation.
 */
public final class StoredPolicyRevision {
    private final RepositoryRevision revision;
    private final UUID operationId;
    private final String actorIdentity;
    private final Instant committedAt;
    private final byte[] canonicalContent;

    /**
     * Captures committed revision provenance and isolates the persisted content bytes from caller mutation.
     *
     * @param revision monotonic sequence and digest bound to canonicalContent
     * @param operationId operation that committed this revision
     * @param actorIdentity verified actor recorded by Central
     * @param committedAt authoritative database commit timestamp
     * @param canonicalContent exact canonical policy content persisted for the revision
     * @throws NullPointerException if a required argument is {@code null}
     */
    public StoredPolicyRevision(RepositoryRevision revision, UUID operationId, String actorIdentity,
                                Instant committedAt, byte[] canonicalContent) {
        this.revision = Objects.requireNonNull(revision, "revision");
        this.operationId = Objects.requireNonNull(operationId, "operationId");
        this.actorIdentity = Objects.requireNonNull(actorIdentity, "actorIdentity");
        this.committedAt = Objects.requireNonNull(committedAt, "committedAt");
        this.canonicalContent = Objects.requireNonNull(canonicalContent, "canonicalContent").clone();
    }

    /**
     * Returns the sequence and digest metadata bound to the stored bytes.
     *
     * @return immutable repository revision
     */
    public RepositoryRevision revision() {
        return revision;
    }

    /**
     * Returns the idempotency key that established this revision.
     *
     * @return committing repository operation UUID
     */
    public UUID operationId() {
        return operationId;
    }

    /**
     * Returns the verified actor identity recorded at commit time.
     *
     * @return stable provider-qualified identity identifier
     */
    public String actorIdentity() {
        return actorIdentity;
    }

    /**
     * Returns the authoritative commit timestamp read from Central's persistence record.
     *
     * @return database commit instant
     */
    public Instant committedAt() {
        return committedAt;
    }

    /**
     * Returns a defensive copy of the exact canonical content associated with the revision digest.
     *
     * @return new byte array containing the persisted canonical representation
     */
    public byte[] canonicalContent() {
        return canonicalContent.clone();
    }
}