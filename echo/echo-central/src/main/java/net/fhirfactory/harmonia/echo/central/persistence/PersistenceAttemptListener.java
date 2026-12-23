/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

/** Receives safe attempt facts separately from event acceptance and durable event content. */
@FunctionalInterface
public interface PersistenceAttemptListener {
    /** Receives one attempt outcome; implementations must not echo exception details or event payloads. */
    void onAttempt(PersistenceAttempt attempt);

    /** Emits one qualified loss report through the primary operational channel when available. */
    default boolean onLossReport(LossReport report) {
        return false;
    }
}