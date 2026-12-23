/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.provenance;

import java.security.MessageDigest;
import java.security.PublicKey;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Separates current admission anchors from deployment-retained keys used only to verify persisted history. */
public final class SatelliteVerificationTrust {
    private final TrustAnchors currentAnchors;
    private final Map<String, List<PublicKey>> historicalKeys;
    private final Set<String> compromisedFingerprints;

    /** Validates deployment-controlled retired keys and excludes explicitly compromised key fingerprints. */
    public SatelliteVerificationTrust(TrustAnchors currentAnchors,
                                      Map<String, List<PublicKey>> historicalKeys,
                                      Set<String> compromisedFingerprints) {
        this.currentAnchors = Objects.requireNonNull(currentAnchors, "currentAnchors");
        Objects.requireNonNull(historicalKeys, "historicalKeys");
        this.compromisedFingerprints = Set.copyOf(Objects.requireNonNull(compromisedFingerprints,
                "compromisedFingerprints"));
        if (this.compromisedFingerprints.stream().anyMatch(fingerprint -> fingerprint == null
                || !fingerprint.matches("[0-9a-f]{64}"))) {
            throw new IllegalArgumentException("compromised key fingerprints must be lowercase SHA-256 hex");
        }
        TreeMap<String, List<PublicKey>> copied = new TreeMap<>();
        historicalKeys.forEach((origin, keys) -> {
            if (!isCanonicalOrigin(origin) || keys == null || keys.isEmpty()) {
                throw new IllegalArgumentException("historical verification keys require an origin and key set");
            }
            LinkedHashSet<PublicKey> distinct = new LinkedHashSet<>();
            keys.forEach(key -> distinct.add(requireEd25519(key)));
            copied.put(origin, List.copyOf(distinct));
        });
        this.historicalKeys = Map.copyOf(copied);
        currentAnchors.verificationKeys().values().forEach(key -> {
            if (this.compromisedFingerprints.contains(fingerprint(key))) {
                throw new IllegalArgumentException("a currently trusted Satellite key is marked compromised");
            }
            requireEd25519(key);
        });
    }

    /** Builds a persisted-verification view with no retired keys for callers that have not configured rotation. */
    public static SatelliteVerificationTrust currentOnly(TrustAnchors currentAnchors) {
        return new SatelliteVerificationTrust(currentAnchors, Map.of(), Set.of());
    }

    /** Returns active and retained non-compromised public keys for this stable Satellite identity. */
    public List<PublicKey> persistedVerificationKeys(UUID origin) {
        Objects.requireNonNull(origin, "origin");
        String keyId = origin.toString();
        LinkedHashSet<PublicKey> keys = new LinkedHashSet<>();
        PublicKey current = currentAnchors.verificationKeys().get(keyId);
        if (current != null) {
            keys.add(current);
        }
        keys.addAll(historicalKeys.getOrDefault(keyId, List.of()));
        return keys.stream().filter(key -> !compromisedFingerprints.contains(fingerprint(key))).toList();
    }

    /** Returns the canonical SHA-256 fingerprint of an Ed25519 SubjectPublicKeyInfo encoding. */
    public static String fingerprint(PublicKey key) {
        Objects.requireNonNull(key, "key");
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(key.getEncoded()));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("JDK SHA-256 provider is unavailable", impossible);
        }
    }

    private static PublicKey requireEd25519(PublicKey key) {
        Objects.requireNonNull(key, "verification key");
        if (!"ED25519".equalsIgnoreCase(key.getAlgorithm()) && !"EDDSA".equalsIgnoreCase(key.getAlgorithm())) {
            throw new IllegalArgumentException("Satellite source verification requires Ed25519 public keys");
        }
        return key;
    }

    private static boolean isCanonicalOrigin(String value) {
        try {
            UUID origin = UUID.fromString(value);
            return origin.version() == 4 && origin.toString().equals(value);
        } catch (RuntimeException malformed) {
            return false;
        }
    }
}