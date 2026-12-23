/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Central launch configuration rejects missing or non-HA deployment topology before starting resources. */
class KybernetesCentralConfigurationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void missingCentralTopologyIsRejected() throws Exception {
        Path file = writeProperties(new Properties());

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> KybernetesCentralConfiguration.load(file));

        assertTrue(failure.getMessage().contains("central.engineIds is required"));
    }

    @Test
    void singleCentralMemberIsRejectedBeforeDatabaseOrSecretLoading() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("central.engineIds", "central-a");
        Path file = writeProperties(properties);

        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> KybernetesCentralConfiguration.load(file));

        assertTrue(failure.getMessage().contains("exactly two active CentralEngine identities"));
    }

    private Path writeProperties(Properties properties) throws Exception {
        Path file = temporaryDirectory.resolve("central.properties");
        try (Writer writer = Files.newBufferedWriter(file)) {
            properties.store(writer, "test configuration");
        }
        return file;
    }
}