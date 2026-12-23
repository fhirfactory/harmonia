/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.wire;

/** Closed wire-message family; implementations carry only typed event or event-specific acceptance data. */
public sealed interface LogWireMessage permits LogEventMessage, ApplicationAcknowledgementMessage,
        SignedLogEventMessage, SignedApplicationAcknowledgementMessage {
}