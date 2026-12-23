/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.launch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Protected deployment material validation tests. */
class KybernetesHostLaunchSupportTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void ownerOnlyCredentialIsReadAsUtf8() throws Exception {
        Path secret = temporaryDirectory.resolve("passport.header");
        Files.writeString(secret, "opaque-passport\n");
        Files.setPosixFilePermissions(secret, Set.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));

        assertEquals("opaque-passport", KybernetesHostLaunchSupport.readProtectedText(secret));
    }

    @Test
    void groupReadableCredentialIsRejected() throws Exception {
        Path secret = temporaryDirectory.resolve("exposed-secret");
        Files.writeString(secret, "secret-value");
        Files.setPosixFilePermissions(secret, Set.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.GROUP_READ));

        assertThrows(IOException.class, () -> KybernetesHostLaunchSupport.readProtectedText(secret));
    }

    @Test
    void symlinkCredentialIsRejected() throws Exception {
        Path secret = temporaryDirectory.resolve("secret");
        Path link = temporaryDirectory.resolve("secret-link");
        Files.writeString(secret, "secret-value");
        Files.setPosixFilePermissions(secret, Set.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE));
        Files.createSymbolicLink(link, secret.getFileName());

        assertThrows(IOException.class, () -> KybernetesHostLaunchSupport.readProtectedText(link));
    }
}