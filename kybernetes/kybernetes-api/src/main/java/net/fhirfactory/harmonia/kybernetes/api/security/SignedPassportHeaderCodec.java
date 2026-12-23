/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.function.Function;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/** Bounded opaque HTTP header transport for SignedPassport; decoding does not verify signature or currency. */
public final class SignedPassportHeaderCodec {
    private static final int MAX_HEADER_CHARS = 128 * 1024;

    private SignedPassportHeaderCodec() {
    }

    /**
     * Encodes the key identifier, exact canonical claims and signature without rendering claims as text. Encoding
     * preserves the signed bytes; it does not validate trust, expiry, revocation, or request scope.
     *
     * @param passport signed Passport envelope to transport
     * @return three-part unpadded Base64URL header value
     * @throws NullPointerException if {@code passport} is null
     */
    public static String encode(SignedPassport passport) {
        Objects.requireNonNull(passport, "passport");
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return encoder.encodeToString(passport.keyId().getBytes(StandardCharsets.UTF_8)) + "."
                + encoder.encodeToString(passport.canonicalClaims()) + "."
                + encoder.encodeToString(passport.signature());
    }

    /**
     * Decodes bounded transport bytes into an untrusted Passport envelope.
     * The receiving Themis authoriser remains responsible for trust, expiry and revocation.
     *
     * @param header three-part Base64URL token
     * @param passportDecoder Themis canonical Passport decoder
     * @return unverified signed envelope to pass directly to Themis
     * @throws NullPointerException if an argument is null or the decoder returns null
     * @throws IllegalArgumentException if the header exceeds its bound, has invalid shape/encoding, or claims cannot
     *                                  be decoded
     */
    public static SignedPassport decode(String header, Function<byte[], Passport> passportDecoder) {
        Objects.requireNonNull(header, "header");
        Objects.requireNonNull(passportDecoder, "passportDecoder");
        if (header.length() > MAX_HEADER_CHARS) {
            throw new IllegalArgumentException("Passport header exceeds its size limit");
        }
        String[] parts = header.split("\\.", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Passport header shape is invalid");
        }
        try {
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String keyId = new String(decoder.decode(parts[0]), StandardCharsets.UTF_8);
            byte[] claims = decoder.decode(parts[1]);
            byte[] signature = decoder.decode(parts[2]);
            Passport passport = Objects.requireNonNull(passportDecoder.apply(claims), "decoded Passport");
            return new SignedPassport(passport, keyId, claims, signature);
        } catch (IllegalArgumentException failure) {
            throw new IllegalArgumentException("Passport header encoding is invalid");
        }
    }
}