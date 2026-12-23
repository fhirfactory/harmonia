/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.List;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Verifies member failure classification against real PostgreSQL server, authentication and TLS behavior. */
class PostgresMemberProbeLiveIT {
    private static final String DATABASE = "themis";
    private static final String USER = "themis";
    private static final String PASSWORD = "member-probe-live-password";

    @Test
    @DisplayName("THEMIS-REPO-0007: PostgreSQL probe withholds on rejected access and halts only on confirmed pair loss")
    void distinguishesLivePostgresAccessFailureAndPairLoss() throws Exception {
        PostgreSQLContainer plain = postgresContainer(false);
        PostgreSQLContainer tls = postgresContainer(true);
        try {
            plain.start();
            tls.start();

            DataSource plainDataSource = dataSource(plain, PASSWORD, "disable");
            DataSource tlsDataSource = dataSource(tls, PASSWORD, "require");
            assertEquals(PostgresMemberProbe.Result.REACHABLE, new PostgresMemberProbe(plainDataSource).probe());
            assertEquals(PostgresMemberProbe.Result.REACHABLE, new PostgresMemberProbe(tlsDataSource).probe());

            DataSource invalidPlainCredentials = dataSource(plain, "wrong-password", "disable");
            DataSource invalidTlsCredentials = dataSource(tls, "wrong-password", "require");
            assertEquals(PostgresMemberProbe.Result.AUTHENTICATION_FAILED,
                    new PostgresMemberProbe(invalidPlainCredentials).probe());
            assertEquals(PostgresMemberProbe.Result.AUTHENTICATION_FAILED,
                    new PostgresMemberProbe(invalidTlsCredentials).probe());
            assertEquals(PostgresMemberProbe.Result.CONNECTION_REJECTED,
                    new PostgresMemberProbe(dataSource(plain, PASSWORD, "require")).probe());
            assertEquals(PostgresMemberProbe.Result.TLS_FAILED,
                    new PostgresMemberProbe(dataSource(tls, PASSWORD, "verify-full")).probe());

            RepositoryAuthorityProbe rejectedAuthority = authorityProbe(invalidPlainCredentials,
                    List.of(invalidPlainCredentials, invalidTlsCredentials));
            assertEquals(CentralRepositoryHealth.UNAVAILABLE, rejectedAuthority.health());
            assertEquals(List.of(PostgresMemberProbe.Result.AUTHENTICATION_FAILED,
                    PostgresMemberProbe.Result.AUTHENTICATION_FAILED), rejectedAuthority.lastMemberResults());

            plain.stop();
            RepositoryAuthorityProbe oneUnavailable = authorityProbe(plainDataSource,
                    List.of(plainDataSource, tlsDataSource));
            assertEquals(CentralRepositoryHealth.UNAVAILABLE, oneUnavailable.health());
            assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.REACHABLE),
                    oneUnavailable.lastMemberResults());

            tls.stop();
            RepositoryAuthorityProbe pairUnavailable = authorityProbe(plainDataSource,
                    List.of(plainDataSource, tlsDataSource));
            assertEquals(CentralRepositoryHealth.HA_PAIR_LOST, pairUnavailable.health());
            assertEquals(List.of(PostgresMemberProbe.Result.UNREACHABLE, PostgresMemberProbe.Result.UNREACHABLE),
                    pairUnavailable.lastMemberResults());
        } finally {
            tls.stop();
            plain.stop();
        }
    }

    private static PostgreSQLContainer postgresContainer(boolean enableTls) {
        PostgreSQLContainer container = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withDatabaseName(DATABASE).withUsername(USER).withPassword(PASSWORD)
                .waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*\\n", 2)
                        .withStartupTimeout(Duration.ofMinutes(2)));
        return enableTls ? container.withCommand("postgres", "-c", "ssl=on", "-c",
                "ssl_cert_file=/etc/ssl/certs/ssl-cert-snakeoil.pem", "-c",
                "ssl_key_file=/etc/ssl/private/ssl-cert-snakeoil.key", "-c", "listen_addresses=*") : container;
    }

    private static DataSource dataSource(PostgreSQLContainer container, String password, String sslMode) {
        String url = "jdbc:postgresql://127.0.0.1:" + container.getMappedPort(5432) + "/" + DATABASE
                + "?connectTimeout=5&socketTimeout=10&sslmode=" + sslMode
                + ("verify-full".equals(sslMode) ? "&sslrootcert=/etc/ssl/certs/ca-certificates.crt" : "");
        return new DriverManagerDataSource(url, USER, password);
    }

    private static RepositoryAuthorityProbe authorityProbe(DataSource localEndpoint,
                                                             List<DataSource> memberEndpoints) {
        return new RepositoryAuthorityProbe(new JdbcPolicyRepositoryStore(localEndpoint),
                new PolicyRepositoryCodec(new CanonicalJsonCodec()), new PolicyValidator(),
                memberEndpoints.stream().map(PostgresMemberProbe::new).toList());
    }

}