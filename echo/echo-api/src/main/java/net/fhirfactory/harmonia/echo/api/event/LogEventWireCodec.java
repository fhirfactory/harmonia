/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.event;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.provenance.LogMessageProvenance;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.api.wire.ApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogEventMessage;
import net.fhirfactory.harmonia.echo.api.wire.LogWireMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedApplicationAcknowledgementMessage;
import net.fhirfactory.harmonia.echo.api.wire.SignedLogEventMessage;

/** Package-level bounded decoder used only by the public transport facade to construct typed wire records. */
public final class LogEventWireCodec {
    private static final int MAGIC = 0x4543484f;
    private static final int VERSION = 3;
    private static final int EVENT = 1;
    private static final int ACKNOWLEDGEMENT = 2;
    private static final int SIGNED_EVENT = 3;
    private static final int SIGNED_ACKNOWLEDGEMENT = 4;
    private static final int MAX_MESSAGE_BYTES = 1_024;

    /** Encodes exactly one known event or acceptance acknowledgement. */
    public byte[] encode(LogWireMessage message) {
        Objects.requireNonNull(message, "message");
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(bytes)) {
                output.writeInt(MAGIC);
                output.writeByte(VERSION);
                if (message instanceof LogEventMessage eventMessage) {
                    output.writeByte(EVENT);
                    writeEvent(output, eventMessage.event());
                } else if (message instanceof ApplicationAcknowledgementMessage ackMessage) {
                    output.writeByte(ACKNOWLEDGEMENT);
                    writeAcknowledgement(output, ackMessage.acknowledgement());
                } else if (message instanceof SignedLogEventMessage eventMessage) {
                    output.writeByte(SIGNED_EVENT);
                    writeUuid(output, eventMessage.signerNodeId());
                    output.writeUTF(eventMessage.domain().name());
                    writeBytes(output, eventMessage.contentDigest());
                    writeBytes(output, eventMessage.signature());
                    writeEvent(output, eventMessage.event());
                } else if (message instanceof SignedApplicationAcknowledgementMessage ackMessage) {
                    output.writeByte(SIGNED_ACKNOWLEDGEMENT);
                    writeUuid(output, ackMessage.signerNodeId());
                    writeBytes(output, ackMessage.contentDigest());
                    writeBytes(output, ackMessage.signature());
                    writeAcknowledgement(output, ackMessage.acknowledgement());
                } else {
                    throw new IllegalArgumentException("wire message type is not supported");
                }
            }
            byte[] encoded = bytes.toByteArray();
            if (encoded.length > MAX_MESSAGE_BYTES) {
                throw new IllegalArgumentException("encoded wire message exceeds its fixed bound");
            }
            return encoded;
        } catch (IOException impossible) {
            throw new IllegalStateException("in-memory wire encoding failed", impossible);
        }
    }

    /** Decodes one bounded, versioned message and rejects unsupported, malformed or trailing content. */
    public LogWireMessage decode(byte[] encoded) {
        if (encoded == null || encoded.length < 6 || encoded.length > MAX_MESSAGE_BYTES) {
            throw new IllegalArgumentException("wire message is absent or outside its configured bound");
        }
        try (DataInputStream input = new DataInputStream(new ByteArrayInputStream(encoded))) {
            if (input.readInt() != MAGIC || input.readUnsignedByte() != VERSION) {
                throw new IllegalArgumentException("wire message header is unsupported");
            }
            int kind = input.readUnsignedByte();
            LogWireMessage result = switch (kind) {
                case EVENT -> new LogEventMessage(readEvent(input));
                case ACKNOWLEDGEMENT -> new ApplicationAcknowledgementMessage(readAcknowledgement(input));
                case SIGNED_EVENT -> readSignedEvent(input);
                case SIGNED_ACKNOWLEDGEMENT -> readSignedAcknowledgement(input);
                default -> throw new IllegalArgumentException("wire message type is unsupported");
            };
            if (input.available() != 0) {
                throw new IllegalArgumentException("wire message contains trailing bytes");
            }
            return result;
        } catch (IOException | DateTimeException | IllegalArgumentException malformed) {
            throw new IllegalArgumentException("wire message is malformed", malformed);
        }
    }

    private static void writeEvent(DataOutputStream output, LogEvent event) throws IOException {
        writeUuid(output, event.eventId());
        writeUuid(output, event.originatingNodeId());
        writeInstant(output, event.occurredAt());
        output.writeUTF(event.severity().name());
        output.writeUTF(event.component().name());
        output.writeUTF(event.operation().name());
        output.writeUTF(event.classification().name());
    }

    private static LogEvent readEvent(DataInputStream input) throws IOException {
        return new LogEvent(readUuid(input), readUuid(input), readInstant(input), enumValue(LogSeverity.class, input),
                enumValue(LogComponent.class, input), enumValue(LogOperation.class, input),
                enumValue(LogClassification.class, input), false);
    }

    private static void writeAcknowledgement(DataOutputStream output, ApplicationAcknowledgement ack)
            throws IOException {
        writeUuid(output, ack.eventId());
        output.writeUTF(ack.domain().name());
        writeUuid(output, ack.receiverNodeId());
        writeInstant(output, ack.acceptedAt());
        output.writeUTF(ack.outcome().name());
    }

    private static ApplicationAcknowledgement readAcknowledgement(DataInputStream input) throws IOException {
        return new ApplicationAcknowledgement(readUuid(input), enumValue(DeliveryDomain.class, input),
                readUuid(input), readInstant(input), enumValue(DeliveryOutcome.class, input));
    }

    private static SignedLogEventMessage readSignedEvent(DataInputStream input) throws IOException {
        UUID signerNodeId = readUuid(input);
        DeliveryDomain domain = enumValue(DeliveryDomain.class, input);
        byte[] contentDigest = readFixed(input, LogMessageProvenance.DIGEST_BYTES);
        byte[] signature = readFixed(input, 64);
        LogEvent event = readEvent(input);
        return new SignedLogEventMessage(signerNodeId, domain, event, contentDigest, signature);
    }

    private static SignedApplicationAcknowledgementMessage readSignedAcknowledgement(DataInputStream input)
            throws IOException {
        UUID signerNodeId = readUuid(input);
        byte[] contentDigest = readFixed(input, LogMessageProvenance.DIGEST_BYTES);
        byte[] signature = readFixed(input, 64);
        ApplicationAcknowledgement acknowledgement = readAcknowledgement(input);
        return new SignedApplicationAcknowledgementMessage(signerNodeId, acknowledgement, contentDigest, signature);
    }

    private static void writeUuid(DataOutputStream output, UUID value) throws IOException {
        output.writeLong(value.getMostSignificantBits());
        output.writeLong(value.getLeastSignificantBits());
    }

    private static UUID readUuid(DataInputStream input) throws IOException {
        return new UUID(input.readLong(), input.readLong());
    }

    private static void writeBytes(DataOutputStream output, byte[] value) throws IOException {
        output.writeByte(value.length);
        output.write(value);
    }

    private static byte[] readFixed(DataInputStream input, int expectedLength) throws IOException {
        int length = input.readUnsignedByte();
        if (length != expectedLength) {
            throw new IllegalArgumentException("wire provenance field has an invalid length");
        }
        byte[] value = input.readNBytes(length);
        if (value.length != expectedLength) {
            throw new IllegalArgumentException("wire provenance field is truncated");
        }
        return value;
    }

    private static void writeInstant(DataOutputStream output, Instant value) throws IOException {
        output.writeLong(value.getEpochSecond());
        output.writeInt(value.getNano());
    }

    private static Instant readInstant(DataInputStream input) throws IOException {
        long seconds = input.readLong();
        int nanos = input.readInt();
        if (nanos < 0 || nanos > 999_999_999) {
            throw new IllegalArgumentException("wire timestamp has invalid nanoseconds");
        }
        return Instant.ofEpochSecond(seconds, nanos);
    }

    private static <E extends Enum<E>> E enumValue(Class<E> type, DataInputStream input) throws IOException {
        String encoded = input.readUTF();
        try {
            return Enum.valueOf(type, encoded);
        } catch (IllegalArgumentException unknown) {
            throw new IllegalArgumentException("wire enum value is unsupported", unknown);
        }
    }
}