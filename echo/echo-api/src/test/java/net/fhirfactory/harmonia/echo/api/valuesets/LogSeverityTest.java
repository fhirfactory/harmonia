/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.api.valuesets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Verifies that every supported level follows its fixed architectural delivery domain. */
class LogSeverityTest {
    @Test
    void severitySelectsTheExpectedDeliveryDomain() {
        assertEquals(DeliveryDomain.ASYNCHRONOUS, LogSeverity.TRACE.deliveryDomain());
        assertEquals(DeliveryDomain.ASYNCHRONOUS, LogSeverity.DEBUG.deliveryDomain());
        assertEquals(DeliveryDomain.ASYNCHRONOUS, LogSeverity.INFO.deliveryDomain());
        assertEquals(DeliveryDomain.SYNCHRONOUS, LogSeverity.WARN.deliveryDomain());
        assertEquals(DeliveryDomain.SYNCHRONOUS, LogSeverity.ERROR.deliveryDomain());
    }
}