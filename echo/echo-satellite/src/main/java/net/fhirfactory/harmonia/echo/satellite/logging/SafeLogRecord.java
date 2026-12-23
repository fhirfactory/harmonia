/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.logging;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;

/** Marker argument used by the Logback bridge; it carries only the typed, free-text-free operational event. */
public final class SafeLogRecord {
    private final LogEvent event;
    private final AtomicReference<ConsoleDisposition> disposition =
            new AtomicReference<>(ConsoleDisposition.UNPROCESSED);

    /** Rejects an absent event before it enters the application logging framework. */
    public SafeLogRecord(LogEvent event) {
        this.event = Objects.requireNonNull(event, "event");
    }

    /** Returns the typed event without rendering it as framework message text. */
    public LogEvent event() {
        return event;
    }

    /** Claims the one appender callback allowed to establish this record's safe console disposition. */
    boolean beginConsoleProcessing() {
        return disposition.compareAndSet(ConsoleDisposition.UNPROCESSED, ConsoleDisposition.PROCESSING);
    }

    /** Marks the event ready only after both source and console privacy checks have passed. */
    void markConsoleReady() {
        disposition.compareAndSet(ConsoleDisposition.PROCESSING, ConsoleDisposition.READY);
    }

    /** Permanently suppresses the event when any applicable source/console boundary check fails. */
    void markRejected() {
        disposition.set(ConsoleDisposition.REJECTED);
    }

    /** Allows the application facade to deliver only after the appender completed independent privacy checks. */
    boolean mayForward() {
        return disposition.get() == ConsoleDisposition.READY;
    }

    private enum ConsoleDisposition {
        UNPROCESSED,
        PROCESSING,
        READY,
        REJECTED
    }
}