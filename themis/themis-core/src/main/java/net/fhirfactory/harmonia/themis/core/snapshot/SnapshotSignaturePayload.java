/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.snapshot;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Internal deterministic framing for snapshot signatures. It binds the sequence, textual content digest and
 * exact canonical repository bytes using length-prefixed components, so a valid signature cannot be detached
 * from the revision it is intended to establish.
 */
final class SnapshotSignaturePayload {
    /** Utility class; instances carry no mutable signature state. */
    private SnapshotSignaturePayload() {
    }

    /**
     * Creates the exact revision-bound byte sequence used by both snapshot signer and verifier.
     *
     * @param revision positive repository sequence and canonical content digest
     * @param canonicalContent complete canonical repository bytes
     * @return unambiguous framed signature input
     * @throws NullPointerException if revision or content bytes are {@code null}
     * @throws IllegalStateException if in-memory framing unexpectedly fails
     */
    static byte[] create(RepositoryRevision revision, byte[] canonicalContent) {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(canonicalContent, "canonicalContent");
        byte[] digest = revision.contentSha256().getBytes(StandardCharsets.US_ASCII);
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(buffer)) {
                output.writeLong(revision.number());
                output.writeInt(digest.length);
                output.write(digest);
                output.writeInt(canonicalContent.length);
                output.write(canonicalContent);
            }
            return buffer.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("in-memory snapshot signature input could not be encoded", impossible);
        }
    }
}