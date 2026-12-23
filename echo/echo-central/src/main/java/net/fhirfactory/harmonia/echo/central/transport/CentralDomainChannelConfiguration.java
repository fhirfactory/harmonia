/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** Secret-bearing secured JGroups settings and exact cluster name for one Logging communication domain. */
public record CentralDomainChannelConfiguration(JGroupsTransportConfiguration transport, String clusterName) {
    /** Validates the configured transport and bounded cluster identifier without rendering secret material. */
    public CentralDomainChannelConfiguration {
        Objects.requireNonNull(transport, "transport");
        Objects.requireNonNull(clusterName, "clusterName");
        if (!clusterName.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("clusterName has an invalid safe format");
        }
    }
}