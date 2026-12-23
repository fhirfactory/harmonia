/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.provenance;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;

/** Canonical, typed signature inputs for node-authenticated Echo event and ACK messages. */
public final class LogMessageProvenance {
    public static final String EVENT_SIGNATURE_PURPOSE = "HARMONIA.ECHO.EVENT.V1";
    public static final String ACK_SIGNATURE_PURPOSE = "HARMONIA.ECHO.ACK.V1";
    public static final int DIGEST_BYTES = 32;

    private LogMessageProvenance() {
    }

    /** Computes the fixed SHA-256 digest of one canonical, bounded wire payload. */
    public static byte[] digest(byte[] encodedMessage) {
        Objects.requireNonNull(encodedMessage, "encodedMessage");
        try {
            return MessageDigest.getInstance("SHA-256").digest(encodedMessage);
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("required SHA-256 digest service is unavailable");
        }
    }

    /** Encodes the event domain, verified signer, event identity and canonical content digest for signing. */
    public static byte[] eventSigningInput(DeliveryDomain domain, UUID signerNodeId, UUID eventId,
                                           byte[] contentDigest) {
        Objects.requireNonNull(domain, "domain");
        requireUuid(signerNodeId, "signerNodeId");
        requireUuid(eventId, "eventId");
        requireDigest(contentDigest);
        return encode(output -> {
            output.writeUTF("ECHO_EVENT_PROVENANCE_V1");
            output.writeUTF(domain.name());
            writeUuid(output, signerNodeId);
            writeUuid(output, eventId);
            output.write(contentDigest);
        });
    }

    /** Encodes ACK event, domain, receiver, acceptance time and content digest for signing. */
    public static byte[] acknowledgementSigningInput(ApplicationAcknowledgement acknowledgement,
                                                      UUID signerNodeId, byte[] contentDigest) {
        Objects.requireNonNull(acknowledgement, "acknowledgement");
        requireUuid(signerNodeId, "signerNodeId");
        requireDigest(contentDigest);
        if (!signerNodeId.equals(acknowledgement.receiverNodeId())) {
            throw new IllegalArgumentException("ACK signer must be its declared Central receiver");
        }
        return encode(output -> {
            output.writeUTF("ECHO_ACK_PROVENANCE_V1");
            output.writeUTF(acknowledgement.domain().name());
            writeUuid(output, acknowledgement.eventId());
            writeUuid(output, signerNodeId);
            output.writeLong(acknowledgement.acceptedAt().getEpochSecond());
            output.writeInt(acknowledgement.acceptedAt().getNano());
            output.writeUTF(acknowledgement.outcome().name());
            output.write(contentDigest);
        });
    }

    /** Compares candidate and recomputed digest without data-dependent early exit. */
    public static boolean matchesDigest(byte[] candidate, byte[] expected) {
        return candidate != null && expected != null && candidate.length == DIGEST_BYTES
                && expected.length == DIGEST_BYTES && MessageDigest.isEqual(candidate, expected);
    }

    private static void requireUuid(UUID value, String field) {
        if (value == null || value.version() != 4) {
            throw new IllegalArgumentException(field + " must be an opaque UUIDv4");
        }
    }

    private static void requireDigest(byte[] digest) {
        if (digest == null || digest.length != DIGEST_BYTES) {
            throw new IllegalArgumentException("content digest must be SHA-256 sized");
        }
    }

    private static void writeUuid(DataOutputStream output, UUID value) throws IOException {
        output.writeLong(value.getMostSignificantBits());
        output.writeLong(value.getLeastSignificantBits());
    }

    private static byte[] encode(Encoder encoder) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(bytes)) {
                encoder.write(output);
            }
            return bytes.toByteArray();
        } catch (IOException impossible) {
            throw new IllegalStateException("in-memory provenance input could not be encoded");
        }
    }

    @FunctionalInterface
    private interface Encoder {
        void write(DataOutputStream output) throws IOException;
    }
}