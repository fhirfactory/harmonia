/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import java.util.UUID;

/**
 * Applies a conservative structural check to technical UUIDs carried by operational LogEvents.
 * A UUID's shape cannot prove that it was generated randomly or is contextually safe; source construction therefore
 * generates identifiers locally, while independent boundaries reject common encoded-marker and low-entropy forms.
 */
public final class OpaqueIdentifierPolicy {
    private static final int MAX_GENERATION_ATTEMPTS = 32;
    private static final int MIN_DISTINCT_NIBBLES = 6;
    private static final int MAX_IDENTICAL_NIBBLE_RUN = 7;

    private OpaqueIdentifierPolicy() {
    }

    /** Rejects non-RFC-9562 UUIDv4 values and common decimal, repeated or low-diversity encodings. */
    public static boolean isSafe(UUID identifier) {
        if (identifier == null || identifier.version() != 4 || identifier.variant() != 2) {
            return false;
        }
        String hexadecimal = identifier.toString().replace("-", "");
        boolean decimalOnly = true;
        boolean[] seen = new boolean[16];
        int distinct = 0;
        int runLength = 0;
        char previous = 0;
        for (int index = 0; index < hexadecimal.length(); index++) {
            char nibble = hexadecimal.charAt(index);
            int value = Character.digit(nibble, 16);
            if (value < 0) {
                return false;
            }
            if (nibble < '0' || nibble > '9') {
                decimalOnly = false;
            }
            if (!seen[value]) {
                seen[value] = true;
                distinct++;
            }
            runLength = nibble == previous ? runLength + 1 : 1;
            if (runLength > MAX_IDENTICAL_NIBBLE_RUN) {
                return false;
            }
            previous = nibble;
        }
        return !decimalOnly && distinct >= MIN_DISTINCT_NIBBLES;
    }

    /** Generates a locally sourced identifier that passes the same structural checks used by receivers. */
    public static UUID generate() {
        return generateDistinctFrom(null);
    }

    /** Generates a locally sourced identifier distinct from one already assigned to the same event. */
    public static UUID generateDistinctFrom(UUID existing) {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            UUID candidate = UUID.randomUUID();
            if (isSafe(candidate) && !candidate.equals(existing)) {
                return candidate;
            }
        }
        throw new IllegalStateException("safe opaque identifier generation did not complete");
    }
}