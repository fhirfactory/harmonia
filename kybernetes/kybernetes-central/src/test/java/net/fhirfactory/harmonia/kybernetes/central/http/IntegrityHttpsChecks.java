/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import static org.junit.jupiter.api.Assertions.*;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.security.KeyStore;
import java.time.Clock;
import java.time.Duration;
import javax.net.ssl.*;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesHttpStateClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.ThemisIntegrityClient;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.central.control.ThemisIntegrityReceiver;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.distribution.KybernetesDistributedTestSupport.TlsMaterial;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

/** Replay a committed report over the other binding with independently trusted ephemeral TLS. */
public final class IntegrityHttpsChecks {
    /** The generic Agent supplier must never replace the reporting credential, even after renewal. */
    public static void exercise(TlsMaterial tls, ThemisIntegrityReceiver receiver, KybernetesThemisAuthorizer pep,
            ThemisIntegrityReport report, SignedPassport reporter, SignedPassport operator, long epoch) throws Exception {
        var password = Files.readString(tls.serverPasswordFile()).strip().toCharArray();
        var keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keys.init(KeyStore.getInstance(tls.serverKeyStore().toFile(), password), password);
        var trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trust.init(KeyStore.getInstance(tls.trustStore().toFile(),
                Files.readString(tls.trustPasswordFile()).strip().toCharArray()));
        var serverContext = SSLContext.getInstance("TLS");
        serverContext.init(keys.getKeyManagers(), null, null);
        var clientContext = SSLContext.getInstance("TLS");
        clientContext.init(null, trust.getTrustManagers(), null);
        var server = HttpsServer.create(new InetSocketAddress("127.0.0.1", 0), 4);
        try (var http = HttpClient.newBuilder().sslContext(clientContext).build()) {
            server.setHttpsConfigurator(new HttpsConfigurator(serverContext));
            var json = new CanonicalJsonCodec();
            KybernetesHttpApiServer.installIntegrityRoute(server, receiver, pep, new PassportCodec(json), json);
            server.start();
            var client = new ThemisIntegrityClient(new KybernetesHttpStateClient(http,
                    URI.create("https://127.0.0.1:" + server.getAddress().getPort()),
                    () -> fail("unexpected renewal"), json, Clock.systemUTC(), Duration.ofSeconds(3)));
            assertThrows(java.io.IOException.class, () -> client.report(report, operator));
            assertEquals(epoch, client.report(report, reporter));
        } finally {
            server.stop(0);
        }
    }
}
