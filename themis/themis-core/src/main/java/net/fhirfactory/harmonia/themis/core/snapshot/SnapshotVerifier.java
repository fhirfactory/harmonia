/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.snapshot;

import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;

/** Verifies signature, content digest, revision binding and full policy validity before activation. */
@FunctionalInterface
public interface SnapshotVerifier {
    /** Returns verified complete content or throws without exposing partial authority. */
    PolicyRepositoryContent verify(SignedSnapshot snapshot) throws SnapshotVerificationException;
}