/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.DateTimeException;
import java.util.UUID;

/** Bounded binary I/O over in-memory arrays for the two experiment codecs. */
final class Wire {
    static final int MAX_PAYLOAD = 1_048_576;
    static final int MAX_ITEMS = 256;

    private Wire() {
    }

    @FunctionalInterface
    interface Write {
        void accept(DataOutputStream output) throws IOException;
    }

    @FunctionalInterface
    interface Read<T> {
        T apply(DataInputStream input) throws IOException;
    }

    /** Returns one complete image. Invalid writer inputs produce no partial output. */
    static byte[] encode(Write write) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            write.accept(new DataOutputStream(buffer));
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot encode experiment data", e);
        }
        return buffer.toByteArray();
    }

    /** Rejects incomplete input, invalid timestamps and any bytes after the expected image. */
    static <T> T decode(byte[] bytes, Read<T> read) {
        DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes));
        try {
            T result = read.apply(input);
            if (input.available() != 0) {
                throw new IllegalArgumentException("Unexpected trailing bytes");
            }
            return result;
        } catch (IOException | DateTimeException e) {
            throw new IllegalArgumentException("Cannot decode experiment data", e);
        }
    }

    static void writeUuid(DataOutputStream output, UUID id) throws IOException {
        output.writeLong(id.getMostSignificantBits());
        output.writeLong(id.getLeastSignificantBits());
    }

    static UUID readUuid(DataInputStream input) throws IOException {
        return new UUID(input.readLong(), input.readLong());
    }

    static void writeBytes(DataOutputStream output, byte[] bytes, int limit) throws IOException {
        if (bytes.length > limit) {
            throw new IllegalArgumentException("Byte value exceeds the experiment limit");
        }
        output.writeInt(bytes.length);
        output.write(bytes);
    }

    static byte[] readBytes(DataInputStream input, int limit) throws IOException {
        return input.readNBytes(count(input, Math.min(limit, input.available() - Integer.BYTES)));
    }

    static int count(DataInputStream input, int limit) throws IOException {
        int size = input.readInt();
        if (size < 0 || size > limit) {
            throw new IllegalArgumentException("Invalid encoded size: " + size);
        }
        return size;
    }

    static void requireHeader(DataInputStream input, int expected) throws IOException {
        if (input.readUnsignedByte() != expected) {
            throw new IllegalArgumentException("Unsupported experiment format or value type");
        }
    }
}
