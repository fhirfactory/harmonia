/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

/**
 * The two independently protected Logging communication domains. The domain identifies the application delivery
 * contract and does not imply transport receipt, Central acceptance or durable persistence.
 */
public enum DeliveryDomain {
    SYNCHRONOUS,
    ASYNCHRONOUS
}