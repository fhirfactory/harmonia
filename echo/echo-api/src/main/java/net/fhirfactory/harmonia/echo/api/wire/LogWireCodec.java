/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

import java.util.Objects;
import net.fhirfactory.harmonia.echo.api.event.LogEventWireCodec;

/**
 * Bounded versioned binary codec for the closed Logging message family. The format has no string payload for caller
 * messages, exceptions, PHI, credentials or arbitrary metadata; only typed event fields and fixed provenance bytes
 * cross the wire.
 */
public final class LogWireCodec {
    public static final int MAX_MESSAGE_BYTES = 1_024;
    private final LogEventWireCodec delegate = new LogEventWireCodec();

    /** Encodes one closed typed event or acceptance acknowledgement. */
    public byte[] encode(LogWireMessage message) {
        return delegate.encode(Objects.requireNonNull(message, "message"));
    }

    /**
     * Decodes one bounded, versioned message and rejects unknown types, enum values, truncation and trailing bytes.
     *
     * @param encoded raw JGroups payload
     * @return typed event or ACK message
     * @throws IllegalArgumentException if the payload is null, malformed, oversized or has unsupported content
     */
    public LogWireMessage decode(byte[] encoded) {
        return delegate.decode(encoded);
    }
}