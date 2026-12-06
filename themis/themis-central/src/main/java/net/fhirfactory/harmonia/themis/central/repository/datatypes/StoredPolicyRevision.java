/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository.datatypes;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Durable repository revision with the exact canonical content persisted by Central. */
public final class StoredPolicyRevision {
    private final RepositoryRevision revision;
    private final UUID operationId;
    private final String actorIdentity;
    private final Instant committedAt;
    private final byte[] canonicalContent;

    public StoredPolicyRevision(RepositoryRevision revision, UUID operationId, String actorIdentity,
                                Instant committedAt, byte[] canonicalContent) {
        this.revision = Objects.requireNonNull(revision, "revision");
        this.operationId = Objects.requireNonNull(operationId, "operationId");
        this.actorIdentity = Objects.requireNonNull(actorIdentity, "actorIdentity");
        this.committedAt = Objects.requireNonNull(committedAt, "committedAt");
        this.canonicalContent = Objects.requireNonNull(canonicalContent, "canonicalContent").clone();
    }

    public RepositoryRevision revision() {
        return revision;
    }

    public UUID operationId() {
        return operationId;
    }

    public String actorIdentity() {
        return actorIdentity;
    }

    public Instant committedAt() {
        return committedAt;
    }

    public byte[] canonicalContent() {
        return canonicalContent.clone();
    }
}