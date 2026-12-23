/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.provenance;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;

/** Reconstructs Candidate 004's v2 signature input only for persisted historical-proof verification. */
final class LegacyLogEventSignedContent {
    private static final int MAGIC = 0x4543484f;
    private static final int VERSION = 2;
    private static final int EVENT = 1;

    private LegacyLogEventSignedContent() {
    }

    /** Encodes the exact v2 event bytes; the legacy opaque identifier is never returned as a current LogEvent field. */
    static byte[] encode(LogEvent event, UUID legacyCorrelationId) {
        Objects.requireNonNull(event, "event");
        if (!OpaqueIdentifierPolicy.isSafe(legacyCorrelationId)
                || legacyCorrelationId.equals(event.eventId())
                || legacyCorrelationId.equals(event.originatingNodeId())) {
            throw new IllegalArgumentException("legacy signed event identity is invalid");
        }
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(128);
            try (DataOutputStream output = new DataOutputStream(bytes)) {
                output.writeInt(MAGIC);
                output.writeByte(VERSION);
                output.writeByte(EVENT);
                writeUuid(output, event.eventId());
                writeUuid(output, event.originatingNodeId());
                output.writeLong(event.occurredAt().getEpochSecond());
                output.writeInt(event.occurredAt().getNano());
                output.writeUTF(event.severity().name());
                output.writeUTF(event.component().name());
                output.writeUTF(event.operation().name());
                output.writeUTF(event.classification().name());
                writeUuid(output, legacyCorrelationId);
            }
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("in-memory legacy signed-content encoding failed", impossible);
        }
    }

    private static void writeUuid(DataOutputStream output, UUID value) throws IOException {
        output.writeLong(value.getMostSignificantBits());
        output.writeLong(value.getLeastSignificantBits());
    }
}