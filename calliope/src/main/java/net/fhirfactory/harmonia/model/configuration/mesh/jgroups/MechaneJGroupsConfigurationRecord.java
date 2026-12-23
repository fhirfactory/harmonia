/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.configuration.mesh.jgroups;

import java.util.List;

public record MechaneJGroupsConfigurationRecord(
        TCPConfiguration tcp,
        TCPPINGConfiguration tcpPing,
        FD_ALL3Configuration fdAll3,
        SYM_ENCRYPTConfiguration symEncrypt,
        AUTHConfiguration auth,
        GMSConfiguration gms ){

    public record TCPConfiguration(
            String bindAddress,
            int bindPort,
            int portRange
    ) {}

    public record TCPPINGConfiguration(
            List<String> initialHosts,
            int portRange
    ) {
        public TCPPINGConfiguration {
            initialHosts = List.copyOf(initialHosts);
        }
    }

    public record FD_ALL3Configuration(
            long timeout,
            long interval
    ) {}

    public record SYM_ENCRYPTConfiguration(
            String keyStoreName,
            String keyStoreType,
            String storePassword,
            String keyPassword,
            String alias,
            String symmetricAlgorithm
    ) {}

    public record AUTHConfiguration(
            String authClass
    ) {}

    public record GMSConfiguration(
            long joinTimeout
    ) {}
}
