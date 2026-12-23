/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.snapshot;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Signs a complete semantically valid repository as an immutable full snapshot. The canonical content digest,
 * revision number and exact content bytes are bound into a snapshot-specific Ed25519 domain; activation and
 * release acceptance remain separate governance decisions.
 */
public final class SnapshotSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.snapshot.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final PolicyRepositoryCodec codec;
    private final PolicyValidator validator;
    private final Ed25519SignatureService signatures;

    /**
     * Configures Central's private signing key and the policy, canonicalization and signature services.
     *
     * @param signingKey private Ed25519 key held by the Central authority boundary
     * @param keyId stable deployment key identifier bound into the signature
     * @param codec canonical repository content codec
     * @param validator complete policy repository validator
     * @param signatures domain-separated Ed25519 service
     * @throws NullPointerException if a required collaborator is {@code null}
     * @throws IllegalArgumentException if the key identifier is malformed
     */
    public SnapshotSigner(PrivateKey signingKey, String keyId, PolicyRepositoryCodec codec,
                          PolicyValidator validator, Ed25519SignatureService signatures) {
        this.signingKey = Objects.requireNonNull(signingKey, "signingKey");
        if (keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("keyId has an invalid format");
        }
        this.keyId = keyId;
        this.codec = Objects.requireNonNull(codec, "codec");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

    /**
     * Validates complete content, assigns the requested positive sequence and signs the exact canonical projection.
     *
     * @param content full candidate repository to validate and sign
     * @param revisionNumber positive repository sequence for this accepted snapshot
     * @return signed full snapshot with matching digest, revision and canonical bytes
     * @throws IllegalArgumentException if content is invalid or revisionNumber is not positive
     * @throws IllegalStateException if the cryptographic provider cannot create the signature
     */
    public SignedSnapshot sign(PolicyRepositoryContent content, long revisionNumber) {
        PolicyValidationResult result = validator.validate(content);
        if (!result.valid()) {
            throw new IllegalArgumentException("cannot sign invalid policy repository: "
                    + result.issues().getFirst().code());
        }
        byte[] canonical = codec.encode(content);
        RepositoryRevision revision = new RepositoryRevision(revisionNumber, codec.sha256(content));
        byte[] payload = SnapshotSignaturePayload.create(revision, canonical);
        try {
            byte[] signature = signatures.sign(signingKey, SIGNATURE_DOMAIN, keyId, payload);
            return new SignedSnapshot(revision, keyId, canonical, signature);
        } catch (GeneralSecurityException failure) {
            throw new IllegalStateException("repository snapshot signing failed", failure);
        }
    }
}