/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.signature;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Objects;

/** Domain-separated Ed25519 signing over length-prefixed key identifiers and payload bytes. */
public final class Ed25519SignatureService {
    private static final int MAX_KEY_ID_BYTES = 256;
    private static final int MAX_PAYLOAD_BYTES = 8 * 1024 * 1024 + 1024;

    /** Signs one bounded domain-specific payload. */
    public byte[] sign(PrivateKey privateKey, String domain, String keyId, byte[] payload)
            throws GeneralSecurityException {
        Objects.requireNonNull(privateKey, "privateKey");
        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(privateKey);
        signer.update(input(domain, keyId, payload));
        return signer.sign();
    }

    /** Verifies one bounded domain-specific payload. */
    public boolean verify(PublicKey publicKey, String domain, String keyId, byte[] payload, byte[] signature)
            throws GeneralSecurityException {
        Objects.requireNonNull(publicKey, "publicKey");
        Objects.requireNonNull(signature, "signature");
        Signature verifier = Signature.getInstance("Ed25519");
        verifier.initVerify(publicKey);
        verifier.update(input(domain, keyId, payload));
        return verifier.verify(signature);
    }

    private static byte[] input(String domain, String keyId, byte[] payload) {
        Objects.requireNonNull(payload, "payload");
        if (domain == null || !domain.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || keyId == null || !keyId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("signature domain or key ID has an invalid format");
        }
        byte[] domainBytes = domain.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = keyId.getBytes(StandardCharsets.UTF_8);
        if (domainBytes.length > MAX_KEY_ID_BYTES || keyBytes.length > MAX_KEY_ID_BYTES
                || payload.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("signature input exceeds the configured size limit");
        }
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(buffer)) {
                output.writeInt(domainBytes.length);
                output.write(domainBytes);
                output.writeInt(keyBytes.length);
                output.write(keyBytes);
                output.writeInt(payload.length);
                output.write(payload);
            }
            return buffer.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("in-memory signature input could not be encoded", impossible);
        }
    }
}