/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/**
 * Supported application logging severities and their fixed delivery contracts. Severity is structured metadata,
 * not a caller-controlled textual level, so routing cannot silently change with a logger configuration.
 */
public enum LogSeverity {
    TRACE,
    DEBUG,
    INFO,
    WARN,
    ERROR;

    /**
     * Selects the delivery contract assigned by the Logging architecture.
     *
     * @return asynchronous delivery for TRACE/DEBUG/INFO and synchronous delivery for WARN/ERROR
     */
    public DeliveryDomain deliveryDomain() {
        return switch (this) {
            case TRACE, DEBUG, INFO -> DeliveryDomain.ASYNCHRONOUS;
            case WARN, ERROR -> DeliveryDomain.SYNCHRONOUS;
        };
    }
}