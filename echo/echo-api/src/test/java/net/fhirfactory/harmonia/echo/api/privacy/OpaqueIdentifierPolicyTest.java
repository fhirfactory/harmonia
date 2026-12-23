/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.privacy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Verifies structural rejection and source generation rules for opaque operational identifiers. */
class OpaqueIdentifierPolicyTest {
    @Test
    void rejectsSyntheticClinicalEncodingsAndNonRfcVariants() {
        assertFalse(OpaqueIdentifierPolicy.isSafe(UUID.fromString("00000000-0000-4000-8000-009876543210")));
        assertFalse(OpaqueIdentifierPolicy.isSafe(UUID.fromString("98765432-1098-4765-8321-098765432109")));
        assertFalse(OpaqueIdentifierPolicy.isSafe(UUID.fromString("4d524e30-3034-4200-8000-000000000000")));
        assertFalse(OpaqueIdentifierPolicy.isSafe(UUID.fromString("12121212-1212-4121-9212-121212121212")));
        assertFalse(OpaqueIdentifierPolicy.isSafe(UUID.fromString("3f2a9c1e-7b4d-4e8a-c6f1-2d9e8b7a6c5f")));
    }

    @Test
    void acceptsOpaqueControlAndGeneratedIdentifiers() {
        UUID control = UUID.fromString("c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6");
        UUID generated = OpaqueIdentifierPolicy.generate();
        UUID distinct = OpaqueIdentifierPolicy.generateDistinctFrom(generated);

        assertTrue(OpaqueIdentifierPolicy.isSafe(control));
        assertTrue(OpaqueIdentifierPolicy.isSafe(generated));
        assertTrue(OpaqueIdentifierPolicy.isSafe(distinct));
        assertNotEquals(generated, distinct);
    }
}