/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import static org.junit.jupiter.api.Assertions.*;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.JGroupsAgentStateListener;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.central.mesh.JGroupsCentralMesh;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** Exercise the real encrypted CP-Mesh with controlled credential and handling boundaries. */
class IntegrityMeshTest {
    /** Both sockets use the same protected group, with no access to any operational installation. */
    private JGroupsTransportConfiguration config(int port, int peer, Path file, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), file.toString(), "JCEKS", password, "mesh");
    }

    /** No matching outcome can be manufactured from a missing response or another principal's receipt. */
    @Test @Timeout(60) void unicastRequiresCorrespondingReceipt(@TempDir Path directory) throws Exception {
        int a, b, c;
        try (var first=new ServerSocket(0); var second=new ServerSocket(0); var spare=new ServerSocket(0)) {
            a=first.getLocalPort();
            b=second.getLocalPort();
            c=spare.getLocalPort();
        }
        var file=directory.resolve("group.jceks");
        var password=UUID.randomUUID().toString();
        var keys=KeyStore.getInstance("JCEKS");
        keys.load(null,password.toCharArray());
        keys.setKeyEntry("mesh",KeyGenerator.getInstance("AES").generateKey(),password.toCharArray(),null);
        try (var out=Files.newOutputStream(file)) { keys.store(out,password.toCharArray()); }
        var members=Map.of("127.0.0.1/"+a,"central-a","127.0.0.1/"+c,"central-b");
        var group="mesh-"+UUID.randomUUID();
        var codec=new CanonicalJsonCodec();
        var origin = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Themis"), UUID.randomUUID());
        var record=new ThemisIntegrityReport(UUID.randomUUID(),origin,"themis-a","scope",
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE",UUID.randomUUID(),Instant.now(),Instant.now().plusSeconds(30));
        try (var central=new JGroupsCentralMesh("central-a",group,members,config(a,b,file,password),
                     codec,Runnable::run,ignored -> fail());
             var listener=new JGroupsAgentStateListener("themis-a",group,config(b,a,file,password),
                     members,codec,Runnable::run,ignored -> fail())) {
            central.installIntegrityHandler((credential,report) -> {
                assertEquals(record.fields(),report.fields());
                if (!"fixture".equals(credential)) throw new SecurityException();
                return report.receipt("issuer",7);
            });
            central.start();
            listener.start();
            assertEquals(7,listener.report(record,"issuer","fixture","central-a",Duration.ofSeconds(3)));
            assertThrows(SecurityException.class,()->listener.report(record,"other","fixture","central-a",Duration.ofSeconds(3)));
            assertThrows(java.util.concurrent.TimeoutException.class,
                    ()->listener.report(record,"issuer","denied","central-a",Duration.ofMillis(300)));
            assertEquals(7,listener.report(record,"issuer","fixture","central-a",Duration.ofSeconds(3)));
        }
    }
}
