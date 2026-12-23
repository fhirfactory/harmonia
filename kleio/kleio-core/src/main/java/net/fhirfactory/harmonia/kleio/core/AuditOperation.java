/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Protected operation evidence supplied independently by the adjudicating host.
 * The assignment reference identifies the original policy and purpose decision.
 * This is separate from the parcel, which never grants permission. Actor and
 * subject facts are optional for observations with no subject action.
 */
public record AuditOperation(UUID operation, String function, String assignmentReference, UUID unit, Long revision,
                             String actor, Instant subjectTime, String outcome, UUID corrects) {
    /** Never infer a Managed Revision from a native FHIR version. */
    public AuditOperation {
        Objects.requireNonNull(operation);
        if (function.isBlank() || assignmentReference.isBlank() || unit != null && revision == null
                || revision != null && revision < 0 || actor != null && actor.isBlank()
                || outcome != null && outcome.isBlank()) {
            throw new IllegalArgumentException("Incomplete audit operation evidence");
        }
        for (String field : List.of(function, assignmentReference, Objects.toString(actor, ""), Objects.toString(outcome, ""))) {
            if (field.length() > 16384 || !StandardCharsets.UTF_8.newEncoder().canEncode(field)) {
                throw new IllegalArgumentException("Unsupported audit operation field");
            }
        }
    }

    /** Canonical ordered scalars for protected persistence. Empty optional values have no other meaning. */
    public List<String> fields() {
        return List.of(operation.toString(), function, assignmentReference, Objects.toString(unit, ""),
                Objects.toString(revision, ""), Objects.toString(actor, ""), Objects.toString(subjectTime, ""),
                Objects.toString(outcome, ""), Objects.toString(corrects, ""));
    }

    /** Verify canonical stored fields before using them for reconciliation or retrieval. */
    public static AuditOperation decode(String[] fields) {
        var operation = new AuditOperation(UUID.fromString(fields[0]), fields[1], fields[2],
                fields[3].isEmpty() ? null : UUID.fromString(fields[3]),
                fields[4].isEmpty() ? null : Long.valueOf(fields[4]), fields[5].isEmpty() ? null : fields[5],
                fields[6].isEmpty() ? null : Instant.parse(fields[6]), fields[7].isEmpty() ? null : fields[7],
                fields[8].isEmpty() ? null : UUID.fromString(fields[8]));
        if (!operation.fields().equals(Arrays.asList(fields))) {
            throw new IllegalArgumentException("Invalid audit operation evidence");
        }
        return operation;
    }

    /** Bind the signed transport request to the provider's independently verified operation record. */
    public byte[] binding() {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            digest.update("KleioOperation.v1".getBytes(StandardCharsets.US_ASCII));
            for (String field : fields()) {
                byte[] bytes = field.getBytes(StandardCharsets.UTF_8);
                digest.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
                digest.update(bytes);
            }
            return digest.digest();
        } catch (java.security.NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("Required message digest unavailable");
        }
    }

    /** Identity, policy references and subject details never belong in diagnostic output. */
    @Override public String toString() { return "Protected audit operation"; }
}
