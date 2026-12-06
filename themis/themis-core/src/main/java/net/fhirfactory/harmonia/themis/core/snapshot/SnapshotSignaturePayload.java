/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.snapshot;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Builds unambiguous signed fields that bind snapshot bytes to one revision and digest. */
final class SnapshotSignaturePayload {
    private SnapshotSignaturePayload() {
    }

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