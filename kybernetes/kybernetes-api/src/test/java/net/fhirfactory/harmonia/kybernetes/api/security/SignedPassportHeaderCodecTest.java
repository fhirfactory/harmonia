/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.security;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Bounded, opaque Passport transport checks; cryptographic verification remains delegated to Themis. */
class SignedPassportHeaderCodecTest {
    @Test
    @DisplayName("KYBERNETES-AUTH-0002 preserves signed Passport bytes for Themis verification")
    void roundTripsOpaqueSignedMaterial() {
        Passport passport = new Passport(UUID.randomUUID(), "opaque-user-72", "kybernetes-operator",
                Instant.parse("2026-12-13T08:00:00Z"), Instant.parse("2026-12-13T08:05:00Z"), 4);
        byte[] claims = new byte[]{12, 0, 7};
        byte[] signature = new byte[]{1, 2, 3, 4};
        SignedPassport signed = new SignedPassport(passport, "key-1", claims, signature);

        SignedPassport decoded = SignedPassportHeaderCodec.decode(SignedPassportHeaderCodec.encode(signed),
                bytes -> {
                    assertArrayEquals(claims, bytes);
                    return passport;
                });

        assertEquals("key-1", decoded.keyId());
        assertArrayEquals(signature, decoded.signature());
        assertEquals(passport, decoded.passport());
    }

    @Test
    @DisplayName("KYBERNETES-AUTH-0003 rejects malformed or oversized Passport headers")
    void malformedHeadersFailClosed() {
        assertThrows(IllegalArgumentException.class,
                () -> SignedPassportHeaderCodec.decode("not-a-passport", bytes -> null));
        assertThrows(IllegalArgumentException.class,
                () -> SignedPassportHeaderCodec.decode("a.b.c.".repeat(30_000), bytes -> null));
    }
}