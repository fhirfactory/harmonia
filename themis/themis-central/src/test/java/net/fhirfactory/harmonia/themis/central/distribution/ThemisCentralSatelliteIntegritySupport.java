/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.net.URI;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.identity.OidcJwtVerifier;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import net.fhirfactory.harmonia.themis.satellite.distribution.JGroupsSatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;

/** Controlled disposable-PostgreSQL integrity probes for Central/Satellite recovery integration tests. */
final class ThemisCentralSatelliteIntegritySupport {
    private static final AtomicInteger NEXT_JGROUPS_TEST_PORT = new AtomicInteger(22_000);
    private ThemisCentralSatelliteIntegritySupport() {
    }

    static int reservePort(Set<Integer> reserved) throws IOException {
        while (true) {
            int candidate = NEXT_JGROUPS_TEST_PORT.getAndIncrement();
            if (candidate > 23_999) {
                throw new IOException("bounded Satellite test port range is exhausted");
            }
            if (!reserved.add(candidate)) {
                continue;
            }
            try (ServerSocket socket = new ServerSocket(candidate)) {
                return candidate;
            } catch (IOException alreadyBound) {
                reserved.remove(candidate);
            }
        }
    }

    static void assertSatelliteUnavailableWhenLiveKeycloakIsDown(
            KeycloakProviderFixture keycloak, ThemisCentralSatelliteSupport.DataSourceFixture fixture,
            String satelliteNodeId, String clusterName, int centralPort, int satellitePort,
            Path transportStore, String transportPassword, CentralHeartbeatSigner heartbeatSigner,
            VerifiedIdentity satelliteIdentity) throws Exception {
        keycloak.close();
        List<String> initialHosts = List.of("127.0.0.1[" + centralPort + "]");
        List<String> allowedHosts = List.of("127.0.0.1/" + centralPort, "127.0.0.1/" + satellitePort);
        JGroupsTransportConfiguration centralTransport = new JGroupsTransportConfiguration("127.0.0.1",
                centralPort, initialHosts, allowedHosts, transportStore.toString(), "JCEKS", transportPassword,
                "themis-test");
        JGroupsTransportConfiguration satelliteTransport = new JGroupsTransportConfiguration("127.0.0.1",
                satellitePort, initialHosts, allowedHosts, transportStore.toString(), "JCEKS", transportPassword,
                "themis-test");
        OidcJwtVerifier offlineProvider = new OidcJwtVerifier(keycloak.issuer, "themis-api", keycloak.jwksUri,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build(), new CanonicalJsonCodec(),
                Clock.systemUTC());
        AtomicInteger providerLookups = new AtomicInteger();
        IdentityEvidenceVerifier unavailableIdentity = evidence -> {
            providerLookups.incrementAndGet();
            return offlineProvider.verify(evidence);
        };
        CentralOperationalGate gate = new CentralOperationalGate(fixture.bootstrapAuthority, () -> true, true);
        if (!gate.completeStartup()) {
            throw new IllegalStateException("isolated identity-outage Central did not complete local startup");
        }
        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(new CanonicalJsonCodec(), fixture.repositoryCodec,
                        fixture.validator));
        CentralOperationPolicy operationPolicy = new CentralOperationPolicy(catalogue, fixture.validator,
                Clock.systemUTC(), "central-identity-down", Set.of(satelliteNodeId));
        SatelliteControlAuthorizer verifierAuthorizer = new PolicyBasedSatelliteControlAuthorizer(
                fixture.eligibility, operationPolicy, Map.of(satelliteNodeId,
                satelliteIdentity.identityId()));
        JGroupsCentralNode central = new JGroupsCentralNode("central-identity-down", clusterName,
                centralTransport, fixture.wireCodec, unavailableIdentity, verifierAuthorizer,
                fixture.repositoryCodec, fixture.validator, fixture.snapshotReader, fixture.snapshotSigner,
                heartbeatSigner, Clock.systemUTC(), Duration.ofMillis(500), gate, null);
        SatelliteAgent satellite = null;
        try {
            central.start();
            SatelliteAuthorityState state = new SatelliteAuthorityState(Set.of("central-identity-down"),
                    Duration.ofSeconds(10), Clock.systemUTC());
            CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(() -> fixture.trustAnchors,
                    fixture.heartbeatCodec, fixture.signatures, Clock.systemUTC(), Duration.ofSeconds(10),
                    Duration.ofSeconds(5));
            CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(
                    () -> fixture.trustAnchors, fixture.repositoryCodec, fixture.validator, fixture.signatures);
            JGroupsSatelliteControlChannel channel = new JGroupsSatelliteControlChannel(satelliteNodeId,
                    clusterName, satelliteTransport, fixture.wireCodec);
            satellite = new SatelliteAgent(satelliteNodeId, keycloak.userEvidence, channel, state,
                    heartbeatVerifier, snapshotVerifier, fixture.localAuthoriser(state), Duration.ofMillis(250));
            satellite.start();
            ThemisCentralSatelliteSupport.await(
                    () -> providerLookups.get() > 0 && state.state() == AuthorityState.UNREGISTERED,
                    Duration.ofSeconds(10), "registration denial while the live OIDC provider is unavailable");
            if (state.activeAuthority().isPresent()) {
                throw new IllegalStateException("Satellite established authority without live identity verification");
            }
        } finally {
            if (satellite != null) {
                satellite.close();
            }
            central.close();
        }
    }

    static CentralRepositoryHealth repositoryAuthorityHealth(
            ThemisCentralSatelliteSupport.DataSourceFixture fixture) {
        try {
            var stored = fixture.store.current().orElse(null);
            if (stored == null) {
                return CentralRepositoryHealth.UNAVAILABLE;
            }
            PolicyRepositoryContent content = fixture.repositoryCodec.decode(stored.canonicalContent());
            return fixture.validator.validate(content).valid()
                    && fixture.repositoryCodec.sha256(content).equals(stored.revision().contentSha256())
                    ? CentralRepositoryHealth.AVAILABLE : CentralRepositoryHealth.INTEGRITY_FAILURE;
        } catch (RuntimeException unavailableOrCorrupt) {
            return hasSqlFailure(unavailableOrCorrupt)
                    ? CentralRepositoryHealth.UNAVAILABLE : CentralRepositoryHealth.INTEGRITY_FAILURE;
        }
    }

    private static boolean hasSqlFailure(Throwable failure) {
        for (Throwable cause = failure; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof java.sql.SQLException) {
                return true;
            }
        }
        return false;
    }

    static void replaceCommittedRepositoryBytes(DataSource dataSource, long revision, byte[] canonicalContent)
            throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(
                     "UPDATE themis_policy_revision SET canonical_content = ? WHERE revision_number = ?")) {
            statement.setBytes(1, canonicalContent);
            statement.setLong(2, revision);
            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException("test authority mutation did not identify one repository revision");
            }
        }
    }

    static CentralGates operationalGates(ThemisCentralSatelliteSupport.DataSourceFixture fixture) {
        AtomicInteger globalHoldRequests = new AtomicInteger();
        AtomicReference<String> lastGlobalHoldReason = new AtomicReference<>();
        net.fhirfactory.harmonia.themis.central.control.ControlSignalSink controlSignals = (signal, reason) -> {
            if (signal == ControlSignal.HOLD_GLOBAL) {
                globalHoldRequests.incrementAndGet();
                lastGlobalHoldReason.set(reason);
            }
        };
        java.util.function.Supplier<CentralRepositoryHealth> repositoryProbe =
                () -> repositoryAuthorityHealth(fixture);
        return new CentralGates(new CentralOperationalGate(fixture.bootstrapAuthority, () -> true,
                        true, repositoryProbe, controlSignals),
                new CentralOperationalGate(fixture.bootstrapAuthority, () -> true,
                        true, repositoryProbe, controlSignals), globalHoldRequests, lastGlobalHoldReason);
    }

    record CentralGates(CentralOperationalGate first, CentralOperationalGate second,
                        AtomicInteger globalHoldRequests, AtomicReference<String> lastGlobalHoldReason) {
    }

    static final class TracingSatelliteControlChannel implements SatelliteControlChannel {
        private final SatelliteControlChannel delegate;
        private final AtomicInteger acceptedRegistrations = new AtomicInteger();
        private final AtomicInteger rejectedRegistrations = new AtomicInteger();
        private final AtomicInteger heartbeats = new AtomicInteger();
        private final AtomicInteger snapshots = new AtomicInteger();
        private final AtomicInteger failures = new AtomicInteger();
        private final AtomicReference<String> lastEvent = new AtomicReference<>("no-control-events");

        TracingSatelliteControlChannel(SatelliteControlChannel delegate) {
            this.delegate = delegate;
        }

        @Override
        public void start(Listener listener) throws Exception {
            delegate.start(new Listener() {
                @Override
                public void registrationResult(String satelliteNodeId, boolean accepted,
                                               SignedCentralHeartbeat heartbeat, SignedSnapshot snapshot) {
                    (accepted ? acceptedRegistrations : rejectedRegistrations).incrementAndGet();
                    lastEvent.set("registrationResult accepted=" + accepted);
                    listener.registrationResult(satelliteNodeId, accepted, heartbeat, snapshot);
                }

                @Override
                public void heartbeat(SignedCentralHeartbeat heartbeat) {
                    heartbeats.incrementAndGet();
                    lastEvent.set("heartbeat central=" + heartbeat.heartbeat().centralNodeId()
                            + " revision=" + heartbeat.heartbeat().repositoryRevision().number()
                            + " sequence=" + heartbeat.heartbeat().revocationSequence());
                    listener.heartbeat(heartbeat);
                }

                @Override
                public void snapshot(SignedSnapshot snapshot) {
                    snapshots.incrementAndGet();
                    lastEvent.set("snapshot revision=" + snapshot.revision().number());
                    listener.snapshot(snapshot);
                }

                @Override
                public void transportFailure(String safeReasonCode) {
                    failures.incrementAndGet();
                    lastEvent.set("transportFailure reason=" + safeReasonCode);
                    listener.transportFailure(safeReasonCode);
                }
            });
        }

        @Override
        public void register(String satelliteNodeId, String identityEvidence) {
            delegate.register(satelliteNodeId, identityEvidence);
        }

        @Override
        public void poll(String satelliteNodeId, RepositoryRevision knownRevision) {
            delegate.poll(satelliteNodeId, knownRevision);
        }

        @Override
        public void close() throws Exception {
            delegate.close();
        }

        String summary() {
            return "registrations=" + acceptedRegistrations.get() + "/" + rejectedRegistrations.get()
                    + ", heartbeats=" + heartbeats.get() + ", snapshots=" + snapshots.get()
                    + ", failures=" + failures.get() + ", last=" + lastEvent.get();
        }
    }
}