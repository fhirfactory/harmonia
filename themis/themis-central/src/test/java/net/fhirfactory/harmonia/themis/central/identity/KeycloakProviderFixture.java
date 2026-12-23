/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.identity;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.central.identity.OidcJwtVerifier;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Real Keycloak 26 and PostgreSQL identity-provider fixture shared by joined Central/Satellite scenarios. */
public final class KeycloakProviderFixture implements AutoCloseable {
    public final String issuer;
    public final URI jwksUri;
    public final OidcJwtVerifier verifier;
    public final String bootstrapEvidence;
    public final String userEvidence;
    public final String administratorEvidence;
    public final String agentEvidence;
    public final String agentBEvidence;
    public final String pythonEvidence;
    public final VerifiedIdentity bootstrap;
    public final VerifiedIdentity user;
    public final VerifiedIdentity administrator;
    public final VerifiedIdentity agent;
    public final VerifiedIdentity agentB;
    public final VerifiedIdentity python;
    private final Network network;
    private final PostgreSQLContainer database;
    private final GenericContainer<?> server;
    private final AtomicBoolean closed = new AtomicBoolean();

    private KeycloakProviderFixture(Network network, PostgreSQLContainer database, GenericContainer<?> server,
                                   String issuer, URI jwksUri, OidcJwtVerifier verifier, String bootstrapEvidence,
                                   String userEvidence, String administratorEvidence, String agentEvidence,
                                   String agentBEvidence, String pythonEvidence, VerifiedIdentity bootstrap,
                                   VerifiedIdentity user, VerifiedIdentity administrator, VerifiedIdentity agent,
                                   VerifiedIdentity agentB, VerifiedIdentity python) {
        this.network = network;
        this.database = database;
        this.server = server;
        this.issuer = issuer;
        this.jwksUri = jwksUri;
        this.verifier = verifier;
        this.bootstrapEvidence = bootstrapEvidence;
        this.userEvidence = userEvidence;
        this.administratorEvidence = administratorEvidence;
        this.agentEvidence = agentEvidence;
        this.agentBEvidence = agentBEvidence;
        this.pythonEvidence = pythonEvidence;
        this.bootstrap = bootstrap;
        this.user = user;
        this.administrator = administrator;
        this.agent = agent;
        this.agentB = agentB;
        this.python = python;
    }

    /** Issues fresh OIDC identity evidence through the live provider for a selected fixture user. */
    public String authenticate(String username, String password) throws Exception {
        return accessToken(issuer, username, password);
    }

    /** @return currently bound host ports occupied by the Keycloak service and its real database */
    public List<Integer> mappedHostPorts() {
        return List.of(database.getMappedPort(5432), server.getMappedPort(8080));
    }

    public static KeycloakProviderFixture start() throws Exception {
        Network network = Network.newNetwork();
        PostgreSQLContainer database = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withNetwork(network).withNetworkAliases("keycloak-database")
                .withDatabaseName("keycloak").withUsername("keycloak").withPassword("keycloak-db-password")
                .withStartupTimeout(java.time.Duration.ofMinutes(2));
        GenericContainer<?> keycloak = new GenericContainer<>(
                DockerImageName.parse("quay.io/keycloak/keycloak:26.0.0"))
                .withNetwork(network).withNetworkAliases("keycloak").withExposedPorts(8080)
                .withEnv("KC_BOOTSTRAP_ADMIN_USERNAME", "admin")
                .withEnv("KC_BOOTSTRAP_ADMIN_PASSWORD", "admin-password")
                .withEnv("KC_DB", "postgres").withEnv("KC_DB_URL_HOST", "keycloak-database")
                .withEnv("KC_DB_URL_DATABASE", "keycloak").withEnv("KC_DB_USERNAME", "keycloak")
                .withEnv("KC_DB_PASSWORD", "keycloak-db-password").withEnv("KC_HTTP_ENABLED", "true")
                .withEnv("KC_HOSTNAME_STRICT", "false").withEnv("KC_HOSTNAME_STRICT_HTTPS", "false")
                .withCopyFileToContainer(MountableFile.forClasspathResource("keycloak/themis-live-realm.json"),
                        "/opt/keycloak/data/import/themis-live-realm.json")
                .withCommand("start-dev", "--import-realm")
                .waitingFor(Wait.forHttp("/realms/themis-live/.well-known/openid-configuration")
                        .forStatusCode(200).withStartupTimeout(java.time.Duration.ofMinutes(2)));
        try {
            database.start();
            keycloak.start();
            String issuer = "http://" + keycloak.getHost() + ":" + keycloak.getMappedPort(8080)
                    + "/realms/themis-live";
            URI jwksUri = URI.create(issuer + "/protocol/openid-connect/certs");
            CanonicalJsonCodec json = new CanonicalJsonCodec();
            OidcJwtVerifier verifier = new OidcJwtVerifier(issuer, "themis-api", jwksUri,
                    HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(3)).build(), json,
                    Clock.systemUTC());
            String bootstrapEvidence = accessToken(issuer, "themis-live-bootstrap",
                    "themis-live-bootstrap-password");
            String userEvidence = accessToken(issuer, "themis-live-user", "themis-live-password");
            String administratorEvidence = accessToken(issuer, "themis-live-admin", "themis-live-admin-password");
            String agentEvidence = accessToken(issuer, "themis-live-agent", "themis-live-agent-password");
            String agentBEvidence = accessToken(issuer, "themis-live-agent-b", "themis-live-agent-b-password");
            String pythonEvidence = accessToken(issuer, "themis-live-python", "themis-live-python-password");
            return new KeycloakProviderFixture(network, database, keycloak, issuer, jwksUri, verifier,
                    bootstrapEvidence, userEvidence, administratorEvidence, agentEvidence, agentBEvidence,
                    pythonEvidence,
                    verifier.verify(bootstrapEvidence), verifier.verify(userEvidence),
                    verifier.verify(administratorEvidence), verifier.verify(agentEvidence),
                    verifier.verify(agentBEvidence), verifier.verify(pythonEvidence));
        } catch (Exception failure) {
            if (keycloak.isRunning()) {
                keycloak.stop();
            }
            if (database.isRunning()) {
                database.stop();
            }
            network.close();
            throw failure;
        }
    }

    /** Stops both identity service and its real database before releasing the isolated network. */
    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        if (server.isRunning()) {
            server.stop();
        }
        if (database.isRunning()) {
            database.stop();
        }
        network.close();
    }

    private static String accessToken(String issuer, String username, String password) throws Exception {
        String form = "grant_type=password&client_id=" + encode("themis-test")
                + "&client_secret=" + encode("themis-live-client-secret")
                + "&username=" + encode(username) + "&password=" + encode(password)
                + "&scope=" + encode("openid");
        HttpRequest request = HttpRequest.newBuilder(URI.create(issuer + "/protocol/openid-connect/token"))
                .timeout(java.time.Duration.ofSeconds(20)).header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build();
        HttpResponse<String> response = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).build()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Keycloak did not issue integration identity evidence; HTTP status "
                    + response.statusCode());
        }
        java.util.regex.Matcher token = java.util.regex.Pattern.compile("\\\"id_token\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"")
                .matcher(response.body());
        if (!token.find()) {
            throw new IllegalStateException("Keycloak response has no ID token");
        }
        return token.group(1);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}