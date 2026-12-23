/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.transport;

import java.util.Objects;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;

/** One existing protected JGroups stack and its release-configured cluster name for a Logging delivery domain. */
public record DomainChannelConfiguration(JGroupsTransportConfiguration transport, String clusterName) {
    /** Validates the protected stack and bounded cluster identifier. */
    public DomainChannelConfiguration {
        Objects.requireNonNull(transport, "transport");
        Objects.requireNonNull(clusterName, "clusterName");
        if (!clusterName.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("clusterName has an invalid safe format");
        }
    }
}