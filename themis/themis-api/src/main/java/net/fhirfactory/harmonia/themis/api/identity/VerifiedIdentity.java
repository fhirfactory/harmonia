/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.identity;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
/**
 * Provider-independent issuer and subject facts produced only after successful identity evidence verification.
 * The pair is retained rather than trusting a caller-supplied identity key; {@link #identityId()} derives a
 * stable framed digest for local persistence without embedding raw subject text in downstream identifiers.
 */
public record VerifiedIdentity(String issuer, String subject, Instant verifiedAt) {
    /**
     * Requires explicit, non-blank issuer and subject values and records when verification succeeded.
     *
     * @param issuer trusted identity-provider issuer URI or identifier
     * @param subject issuer-scoped identity subject
     * @param verifiedAt instant the verifier established these facts
     * @throws NullPointerException if a required fact is {@code null}
     * @throws IllegalArgumentException if issuer or subject is blank
     */
    public VerifiedIdentity {
        requireText(issuer, "issuer");
        requireText(subject, "subject");
        Objects.requireNonNull(verifiedAt, "verifiedAt");
    }

    /**
     * Derives a deterministic provider-qualified key by hashing length-framed UTF-8 issuer and subject bytes.
     * Framing prevents ambiguous concatenations, and the raw identity values are not returned in the key.
     *
     * @return {@code oidc:} followed by the lowercase SHA-256 digest of the framed identity pair
     * @throws IllegalStateException if the required JDK SHA-256 implementation is unavailable
     */
    public String identityId() {
        byte[] issuerBytes = issuer.getBytes(StandardCharsets.UTF_8);
        byte[] subjectBytes = subject.getBytes(StandardCharsets.UTF_8);
        ByteBuffer identity = ByteBuffer.allocate(Integer.BYTES * 2 + issuerBytes.length + subjectBytes.length);
        identity.putInt(issuerBytes.length).put(issuerBytes).putInt(subjectBytes.length).put(subjectBytes);
        try {
            return "oidc:" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(identity.array()));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("required JDK SHA-256 implementation is unavailable", impossible);
        }
    }

    /**
     * Redacts issuer and subject values from routine object rendering.
     *
     * @return constant redacted representation
     */
    @Override
    public String toString() {
        return "VerifiedIdentity{redacted}";
    }

    private static void requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}