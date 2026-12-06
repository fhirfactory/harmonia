/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.snapshot;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.util.HexFormat;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
/** Verifies snapshot key trust, signature, canonical bytes, digest, revision and complete policy validity. */
public final class CryptographicSnapshotVerifier implements SnapshotVerifier {
    private static final String SIGNATURE_DOMAIN = "harmonia.themes.snapshot.v1";
    private final Supplier<TrustAnchors> trustAnchors;
    private final PolicyRepositoryCodec codec;
    private final PolicyValidator validator;
    private final Ed25519SignatureService signatures;

    public CryptographicSnapshotVerifier(Supplier<TrustAnchors> trustAnchors,
                                         PolicyRepositoryCodec codec,
                                         PolicyValidator validator,
                                         Ed25519SignatureService signatures) {
        this.trustAnchors = Objects.requireNonNull(trustAnchors, "trustAnchors");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.signatures = Objects.requireNonNull(signatures, "signatures");
    }

    @Override
    public PolicyRepositoryContent verify(SignedSnapshot snapshot) throws SnapshotVerificationException {
        if (snapshot == null) {
            throw new SnapshotVerificationException("snapshot is missing");
        }
        try {
            TrustAnchors anchors = Objects.requireNonNull(trustAnchors.get(), "trust anchors");
            PublicKey key = anchors.verificationKeys().get(snapshot.keyId());
            if (key == null) {
                throw new SnapshotVerificationException("snapshot signing key is not trusted");
            }
            byte[] bytes = snapshot.canonicalContent();
            if (!sha256(bytes).equals(snapshot.revision().contentSha256())) {
                throw new SnapshotVerificationException("snapshot content digest does not match its revision");
            }
            byte[] payload = SnapshotSignaturePayload.create(snapshot.revision(), bytes);
            if (!signatures.verify(key, SIGNATURE_DOMAIN, snapshot.keyId(), payload, snapshot.signature())) {
                throw new SnapshotVerificationException("snapshot signature is invalid");
            }
            PolicyRepositoryContent decoded = codec.decode(bytes);
            PolicyValidationResult validation = validator.validate(decoded);
            if (!validation.valid()) {
                throw new SnapshotVerificationException("snapshot policy content is invalid: "
                        + validation.issues().getFirst().code());
            }
            return decoded;
        } catch (SnapshotVerificationException failure) {
            throw failure;
        } catch (GeneralSecurityException | RuntimeException failure) {
            throw new SnapshotVerificationException("snapshot verification could not establish authority", failure);
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("required JDK SHA-256 implementation is unavailable", impossible);
        }
    }
}