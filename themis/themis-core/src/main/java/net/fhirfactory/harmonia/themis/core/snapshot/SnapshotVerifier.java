/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.snapshot;

import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
/**
 * Contract for verifying the complete signed repository authority before Satellite activation. A successful
 * return establishes decoded and valid content only; the owning Satellite still controls atomic activation and
 * currency state, while any failed gate must withhold the candidate snapshot.
 */
@FunctionalInterface
public interface SnapshotVerifier {
    /**
     * Verifies all trust and policy gates before exposing any repository content.
     *
     * @param snapshot signed full repository candidate to verify
     * @return complete decoded policy content after every required check succeeds
     * @throws SnapshotVerificationException if trust, integrity, revision binding or policy validity fails
     */
    PolicyRepositoryContent verify(SignedSnapshot snapshot) throws SnapshotVerificationException;
}