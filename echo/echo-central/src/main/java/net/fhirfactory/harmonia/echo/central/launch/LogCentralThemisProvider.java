/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

/** Supplies existing Themis local-authority and Central-issued service-Passport services to the Echo host. */
public interface LogCentralThemisProvider {
    /** Starts or attaches to the deployment's existing Themis local authority and service identity. */
    LogCentralThemisServices start(LogCentralConfiguration configuration) throws Exception;
}