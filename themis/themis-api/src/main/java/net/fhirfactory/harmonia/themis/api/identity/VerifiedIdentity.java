/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.identity;

import java.time.Instant;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.HexFormat;

/** Provider-independent identity facts established by a trusted verifier. */
public record VerifiedIdentity(String issuer, String subject, Instant verifiedAt) {
    /** Requires identity facts produced by successful authentication verification. */
    public VerifiedIdentity {
        requireText(issuer, "issuer");
        requireText(subject, "subject");
        Objects.requireNonNull(verifiedAt, "verifiedAt");
    }

    /** Returns the stable provider-qualified identity key. */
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