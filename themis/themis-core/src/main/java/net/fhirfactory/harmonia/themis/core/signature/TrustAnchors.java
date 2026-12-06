/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.signature;

import java.security.PublicKey;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Immutable deployment-managed verification key set with stable key identifiers. */
public record TrustAnchors(Map<String, PublicKey> verificationKeys) {
    /** Copies a key-id map; policy content cannot add or replace trust anchors. */
    public TrustAnchors {
        Objects.requireNonNull(verificationKeys, "verificationKeys");
        TreeMap<String, PublicKey> copy = new TreeMap<>();
        verificationKeys.forEach((key, value) -> {
            if (key == null || !key.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
                throw new IllegalArgumentException("key identifier has an invalid format");
            }
            copy.put(key, Objects.requireNonNull(value, "verification key"));
        });
        verificationKeys = Map.copyOf(copy);
        if (verificationKeys.isEmpty()) {
            throw new IllegalArgumentException("at least one deployment trust anchor is required");
        }
    }
}