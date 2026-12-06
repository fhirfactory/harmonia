/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;

/** Immutable signed full-repository snapshot transport value. */
public final class SignedSnapshot {
    private final RepositoryRevision revision;
    private final String keyId;
    private final byte[] canonicalContent;
    private final byte[] signature;

    /** Copies all binary values to prevent caller mutation after construction. */
    public SignedSnapshot(RepositoryRevision revision, String keyId, byte[] canonicalContent, byte[] signature) {
        this.revision = Objects.requireNonNull(revision, "revision");
        if (keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("keyId has an invalid format");
        }
        this.keyId = keyId;
        this.canonicalContent = Objects.requireNonNull(canonicalContent, "canonicalContent").clone();
        this.signature = Objects.requireNonNull(signature, "signature").clone();
        if (this.canonicalContent.length == 0 || this.canonicalContent.length > 8 * 1024 * 1024
                || this.signature.length == 0) {
            throw new IllegalArgumentException("snapshot content and signature must not be empty");
        }
    }

    /** Returns the content revision. */
    public RepositoryRevision revision() {
        return revision;
    }

    /** Returns the deployment-managed signing key identifier. */
    public String keyId() {
        return keyId;
    }

    /** Returns a defensive copy of canonical repository content. */
    public byte[] canonicalContent() {
        return canonicalContent.clone();
    }

    /** Returns a defensive copy of the signature. */
    public byte[] signature() {
        return signature.clone();
    }
}