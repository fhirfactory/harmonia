/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.passport.factory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;

import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
/** Canonically encodes Passport claims without provider-specific identity fields. */
public final class PassportCodec {
    private final CanonicalJsonCodec json;

    public PassportCodec(CanonicalJsonCodec json) {
        this.json = Objects.requireNonNull(json, "json");
    }

    /** Encodes the exact signed claim set in canonical UTF-8. */
    public byte[] encode(Passport passport) {
        Objects.requireNonNull(passport, "passport");
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("passportId", passport.passportId().toString());
        values.put("identityId", passport.identityId());
        values.put("selectedRoleId", passport.selectedRoleId());
        values.put("issuedAt", passport.issuedAt().toString());
        values.put("expiresAt", passport.expiresAt().toString());
        values.put("authorityEpoch", passport.authorityEpoch());
        return json.encode(values);
    }

    /** Decodes a canonical Passport claim set, rejecting missing or unknown claims. */
    public Passport decode(byte[] canonicalClaims) {
        Object parsed = json.decodeCanonical(canonicalClaims);
        if (!(parsed instanceof Map<?, ?> fields)
                || fields.size() != 6
                || !fields.keySet().containsAll(List.of(
                        "passportId", "identityId", "selectedRoleId", "issuedAt", "expiresAt", "authorityEpoch"))) {
            throw new IllegalArgumentException("Passport claims are missing or contain unknown fields");
        }
        try {
            return new Passport(UUID.fromString(text(fields, "passportId")), text(fields, "identityId"),
                    text(fields, "selectedRoleId"), Instant.parse(text(fields, "issuedAt")),
                    Instant.parse(text(fields, "expiresAt")), number(fields, "authorityEpoch").longValueExact());
        } catch (RuntimeException invalid) {
            throw new IllegalArgumentException("Passport claims are malformed", invalid);
        }
    }

    private static String text(Map<?, ?> fields, String key) {
        Object value = fields.get(key);
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("Passport claim must be a string");
        }
        return text;
    }

    private static BigDecimal number(Map<?, ?> fields, String key) {
        Object value = fields.get(key);
        if (!(value instanceof BigDecimal number)) {
            throw new IllegalArgumentException("Passport epoch claim must be a number");
        }
        return number;
    }
}