/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.security;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Admission;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Identity;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jgroups.auth.X509Token;
import org.jgroups.protocols.AUTH;
import org.jgroups.stack.Configurator;
import org.jgroups.util.StackType;
import org.jgroups.util.TLS;
import org.jgroups.util.TLSClientAuth;

/** JSSE first validates the chain. Role policy applies only to the adjacent socket peer. */
public final class PlantTrustManager implements X509TrustManager {
    private final Set<String> peers;
    private final X509TrustManager trust;
    private final SSLContext context;
    private final X509Certificate local;

    /**
     * Check certificate validity again at startup.
     * @throws CertificateException outside its validity period
     */
    public void validateLocal() throws CertificateException {
        local.checkValidity();
    }

    private final MeshEventCounter.Recorder events;

    static String uri(Topic role) {
        try {
            return new java.net.URI("urn", "harmonia:" + role.getCanonicalName(), null)
                    .toASCIIString();
        } catch (java.net.URISyntaxException invalid) {
            throw new IllegalArgumentException("Invalid role URI");
        }
    }

    static String role(X509Certificate cert) throws CertificateException {
        cert.checkValidity();
        var names = cert.getSubjectAlternativeNames();
        if (names == null) throw new CertificateException("Missing role");
        var roles = names.stream().filter(n -> n.getFirst().equals(6)).toList();
        if (roles.size() != 1) throw new CertificateException("Ambiguous role");
        return (String) roles.getFirst().get(1);
    }

    private static String secret(Path file) throws Exception {
        var value = Files.readString(file).stripTrailing();
        if (value.isBlank()) throw new IllegalArgumentException("Empty credential");
        return value;
    }

    /** Load the client trust boundary without granting listener selection to callers.
     * @param identity configured plant credentials
     * @param events local handshake observations
     * @throws Exception on invalid or unavailable credentials */
    public PlantTrustManager(Identity identity, MeshEventCounter.Recorder events) throws Exception {
        this(identity, events, false);
    }

    /**
     * Admit exactly one local key so JSSE cannot substitute a different role during negotiation.
     */
    PlantTrustManager(Identity id, MeshEventCounter.Recorder events, boolean server) throws Exception {
        this.events = events;
        peers = new HashSet<>();
        id.peers().forEach(t -> peers.add(uri(t)));
        var roots = KeyStore.getInstance("PKCS12");
        roots.load(null, null);
        try (var in = Files.newInputStream(id.authority())) {
            var ca =
                    (X509Certificate)
                            CertificateFactory.getInstance("X.509").generateCertificate(in);
            ca.checkValidity();
            roots.setCertificateEntry("issuer", ca);
        }
        var tm = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tm.init(roots);
        trust = (X509TrustManager) tm.getTrustManagers()[0];
        var km = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        char[] password = secret(id.password()).toCharArray();
        try {
            var keys = KeyStore.getInstance(id.store().toFile(), password);
            if (keys.size() != 1) throw new CertificateException("Expected one plant key");
            var alias = keys.aliases().nextElement();
            if (!keys.isKeyEntry(alias)) throw new CertificateException("Missing plant key");
            var chain =
                    Arrays.copyOf(
                            keys.getCertificateChain(alias),
                            keys.getCertificateChain(alias).length,
                            X509Certificate[].class);
            local = chain[0];
            if (!role(chain[0]).equals(uri(id.plantRole())))
                throw new CertificateException("Local role denied");
            // JSSE uses UNKNOWN for TLS 1.3 server checks independent of the negotiated key
            // exchange.
            if (server) trust.checkServerTrusted(chain, "UNKNOWN");
            else trust.checkClientTrusted(chain, chain[0].getPublicKey().getAlgorithm());
            km.init(keys, password);
        } finally {
            Arrays.fill(password, (char) 0);
        }
        context = SSLContext.getInstance("TLS");
        context.init(km.getKeyManagers(), new TrustManager[] {this}, null);
    }

    private void verify(X509Certificate[] chain, String type, boolean server)
            throws CertificateException {
        try {
            validateLocal();
            if (server) trust.checkServerTrusted(chain, type);
            else trust.checkClientTrusted(chain, type);
            if (!peers.contains(role(chain[0]))) throw new CertificateException("Peer role denied");
            events.observe(TransportEventEnum.TLS_VERIFIED);
        } catch (CertificateException denied) {
            events.observe(TransportEventEnum.TLS_DENIED);
            throw denied;
        }
    }

    /** Require an authorised participant on every inbound handshake. */
    @Override
    public void checkClientTrusted(X509Certificate[] c, String t) throws CertificateException {
        verify(c, t, false);
    }

    /** Require a configured repeater role on outbound connections. */
    @Override
    public void checkServerTrusted(X509Certificate[] c, String t) throws CertificateException {
        verify(c, t, true);
    }

    /** Advertise the configured trust anchor. */
    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return trust.getAcceptedIssuers();
    }

    /**
     * Require mutual TLS using the validated local context.
     * @return settings for one transport
     */
    public TLS tls() {
        return new TLS().enabled(true).setClientAuth(TLSClientAuth.NEED).setSSLContext(context);
    }

    /**
     * Configure stock group admission independently of plant TLS.
     * @param a provisioned membership credential references
     * @return configured JGroups admission protocol
     * @throws Exception if credential validation fails
     */
    public static AUTH admission(Admission a) throws Exception {
        var token = new X509Token();
        String value = secret(a.token());
        if (!value.matches("[a-f0-9]{64}"))
            throw new IllegalArgumentException("Expected a provisioned admission value");
        var properties =
                new HashMap<>(
                        Map.of(
                                "keystore_type",
                                "PKCS12",
                                "keystore_path",
                                a.store().toAbsolutePath().toString(),
                                "cert_alias",
                                "mesh",
                                "auth_value",
                                value));
        Configurator.initializeAttrs(token, properties, StackType.IPv4);
        var password = secret(a.password());
        var store = KeyStore.getInstance(a.store().toFile(), password.toCharArray());
        if (!store.isKeyEntry("mesh")
                || !(store.getCertificate("mesh") instanceof X509Certificate certificate)
                || !"RSA".equals(certificate.getPublicKey().getAlgorithm()))
            throw new CertificateException("Missing admission key");
        certificate.checkValidity();
        token.setKeyStorePassword(password);
        var auth = new AUTH().setAuthCoord(true).setAuthToken(token);
        token.setAuth(auth);
        return auth;
    }
}
