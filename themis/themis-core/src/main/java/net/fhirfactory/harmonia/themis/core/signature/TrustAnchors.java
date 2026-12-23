/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.signature;

import java.security.PublicKey;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
/**
 * Immutable deployment-managed map of trusted verification keys. Policy content cannot add, replace or remove
 * these anchors; callers select by stable key identifier and key rotation is performed through trusted deployment
 * configuration rather than through an unverified repository snapshot.
 */
public record TrustAnchors(Map<String, PublicKey> verificationKeys) {
    /**
     * Copies and validates key identifiers and key objects into an immutable trust snapshot.
     *
     * @param verificationKeys non-empty deployment-controlled key-id to public-key map
     * @throws NullPointerException if the map or any public key is {@code null}
     * @throws IllegalArgumentException if a key id is malformed or the map is empty
     */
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