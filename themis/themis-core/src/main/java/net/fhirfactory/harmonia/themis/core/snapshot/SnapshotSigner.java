/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.snapshot;

import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/** Signs a complete validated policy repository into an immutable snapshot. */
public final class SnapshotSigner {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.snapshot.v1";
    private final PrivateKey signingKey;
    private final String keyId;
    private final PolicyRepositoryCodec codec;
    private final PolicyValidator validator;
    private final Ed25519SignatureService signatures;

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

    /** Signs only a semantically valid full repository and binds content, digest and revision. */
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