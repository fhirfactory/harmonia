/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.launch;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Agent launch configuration fails closed on incomplete Central and HTTPS topology. */
class KybernetesAgentConfigurationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void missingRequiredCentralSetIsRejected() throws Exception {
        Path file = writeProperties(new Properties());

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> KybernetesAgentConfiguration.load(file));

        assertTrue(failure.getMessage().contains("agent.centralEngineIds is required"));
    }

    @Test
    void singleCentralMemberIsRejectedBeforeLoadingOtherSecrets() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("agent.centralEngineIds", "central-a");
        Path file = writeProperties(properties);

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> KybernetesAgentConfiguration.load(file));

        assertTrue(failure.getMessage().contains("exactly two active CentralEngine identities"));
    }

    @Test
    void cleartextOrNonRootCentralEndpointIsRejected() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("agent.centralEngineIds", "central-a,central-b");
        properties.setProperty("agent.central.central-a.meshAddress", "127.0.0.1/7901");
        properties.setProperty("agent.central.central-a.httpsBaseUri", "http://127.0.0.1:8443");
        Path file = writeProperties(properties);

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> KybernetesAgentConfiguration.load(file));

        assertTrue(failure.getMessage().contains("root HTTPS base URI"));
    }

    private Path writeProperties(Properties properties) throws Exception {
        Path file = temporaryDirectory.resolve("agent.properties");
        try (Writer writer = Files.newBufferedWriter(file)) {
            properties.store(writer, "test configuration");
        }
        return file;
    }
}