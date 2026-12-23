/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;
/**
 * Immutable transport value for a signed complete repository snapshot. It carries the revision identity,
 * signer key identifier, canonical bytes and signature as evidence; consumers must verify trust, signature,
 * digest and full policy validity before activation, because this data carrier makes no authority decision.
 */
public final class SignedSnapshot {
    private final RepositoryRevision revision;
    private final String keyId;
    private final byte[] canonicalContent;
    private final byte[] signature;

    /**
     * Captures the exact signed bytes defensively and checks envelope bounds before transport or verification.
     *
     * @param revision revision and content digest asserted by the snapshot
     * @param keyId deployment-managed identifier of the signing key
     * @param canonicalContent complete canonical repository representation
     * @param signature signature over the domain-separated snapshot payload
     * @throws NullPointerException if a required argument is {@code null}
     * @throws IllegalArgumentException if the key identifier is malformed or content/signature is empty,
     *         or if content exceeds the supported size limit
     */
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

    /**
     * Returns the revision claim that verification must bind to the canonical content digest.
     *
     * @return immutable revision number and digest
     */
    public RepositoryRevision revision() {
        return revision;
    }

    /**
     * Returns the identifier used to select a trusted verification key.
     *
     * @return deployment-managed signing key identifier
     */
    public String keyId() {
        return keyId;
    }

    /**
     * Returns the exact canonical content bytes claimed by the signer, isolated from caller mutation.
     *
     * @return a new array containing the complete canonical repository representation
     */
    public byte[] canonicalContent() {
        return canonicalContent.clone();
    }

    /**
     * Returns the signature bytes to be checked by the configured cryptographic verifier.
     *
     * @return a new array containing the snapshot signature
     */
    public byte[] signature() {
        return signature.clone();
    }
}