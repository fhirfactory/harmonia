/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import java.io.IOException;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.sql.DataSource;
import javax.net.ssl.SSLContext;
import net.fhirfactory.harmonia.kybernetes.central.KybernetesCentralEngine;
import net.fhirfactory.harmonia.kybernetes.central.control.CompositeRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.ThemisCauseResolutionVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.ThemisCentralReadinessProbe;
import net.fhirfactory.harmonia.kybernetes.central.http.ComponentEvidenceQualifier;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceRegistry;
import net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupport;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostLocalThemisSatellite;
import net.fhirfactory.harmonia.kybernetes.host.themis.ProvisionedAgentIdentityBinding;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.postgresql.ds.PGSimpleDataSource;

/** Wires one runnable CentralEngine to its host-local Themis Satellite and existing durable/recovery ports. */
public final class KybernetesCentralAssembly {
    private static final System.Logger LOGGER = System.getLogger(KybernetesCentralAssembly.class.getName());
    private KybernetesCentralAssembly() {
    }

    /**
     * Starts the CentralEngine after composing all deployment-provisioned resources and bound Themis clients.
     *
     * @param configuration validated process configuration
     * @return running engine and owned host resources
     * @throws Exception if required Themis, database, TLS or transport configuration cannot be composed
     */
    public static CentralRuntime launch(KybernetesCentralConfiguration configuration) throws Exception {
        Objects.requireNonNull(configuration, "configuration");
        Clock clock = Clock.systemUTC();
        TrustAnchors trustAnchors = KybernetesHostLaunchSupport.loadTrustAnchors(configuration.trustAnchorFiles());
        HostLocalThemisSatellite satellite = HostLocalThemisSatellite.overJGroups(configuration.satelliteSettings(),
                () -> trustAnchors, configuration.themisManagementClusterName(), configuration.satelliteTransport(),
                clock);
        ThemisManagementClients managementClients = null;
        KybernetesCentralEngine engine = null;
        try {
            satellite.start();
            managementClients = new ThemisManagementClients(configuration, satellite.passportCodec(),
                    satellite.jsonCodec());

            SSLContext tls = KybernetesHostLaunchSupport.serverTlsContext(configuration.httpsKeyStore(),
                    configuration.httpsKeyStoreType(), configuration.httpsKeyStorePasswordFile());
            DataSource writer = dataSource(configuration.writerDatabase().jdbcUrl(),
                    configuration.writerDatabase().username(), configuration.writerDatabase().passwordFile(),
                    "kybernetes-writer");
            Map<String, DataSource> postgresMembers = new HashMap<>();
            for (Map.Entry<String, KybernetesCentralConfiguration.PostgresMember> entry
                    : configuration.postgresMembers().entrySet()) {
                String memberId = entry.getKey();
                KybernetesCentralConfiguration.PostgresMember member = entry.getValue();
                postgresMembers.put(memberId, dataSource(member.jdbcUrl(), member.username(), member.passwordFile(),
                        "kybernetes-member-" + memberId));
            }

            EssentialServiceEvidenceRegistry serviceEvidence = new EssentialServiceEvidenceRegistry(
                    configuration.deploymentScope(), configuration.expectedServiceMembers(),
                    configuration.trustedServiceObservers(), configuration.maximumServiceEvidenceAge(),
                    new EssentialServiceAssessor(), clock);
            ProvisionedAgentIdentityBinding identityBinding = new ProvisionedAgentIdentityBinding(
                    configuration.agentIdentityBindings());
            ComponentEvidenceQualifier evidenceQualifier = (passport, identity, componentId, capabilities,
                    availability) -> qualifies(configuration, passport, componentId, capabilities, availability);
            ThemisIntegrityRestorationEvidence participation = ThemisIntegrityRestorationEvidence.of(satellite,
                    configuration.satelliteSettings(), clock);
            ThemisCentralReadinessProbe readiness = managementClients::readiness;
            ThemisCauseResolutionVerifier causeResolution = new ThemisCauseResolutionVerifier(readiness,
                    configuration.themisCentralIds(), participation, serviceEvidence, clock);

            engine = new KybernetesCentralEngine(configuration.engineSettings(), writer, tls,
                    configuration.meshTransport(), satellite.contextRegistry(), satellite.localAuthoriser(),
                    satellite.passportCodec(), satellite.jsonCodec(), identityBinding, evidenceQualifier,
                    postgresMembers, configuration.postgresMemberAddresses(), serviceEvidence,
                    (Function<JdbcControlStateStore, net.fhirfactory.harmonia.kybernetes.central.control
                            .ControlRecoveryVerifier>) controlStates -> new CompositeRecoveryVerifier(serviceEvidence,
                            participation, satellite::authorityState, controlStates::activeCauses, causeResolution,
                            clock), clock);
            engine.integrity(configuration);
            engine.start();
            return new CentralRuntime(engine, satellite, managementClients);
        } catch (Exception failure) {
            if (engine != null) {
                engine.close();
            }
            if (managementClients != null) {
                managementClients.close();
            }
            try {
                satellite.close();
            } catch (Exception shutdownFailure) {
                failure.addSuppressed(shutdownFailure);
            }
            throw failure;
        }
    }

    private static net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality qualifies(
            KybernetesCentralConfiguration configuration, SignedPassport passport, String componentId,
            java.util.List<String> capabilities,
            net.fhirfactory.harmonia.kybernetes.api.domain.Availability availability) {
        if (passport == null || passport.passport() == null || componentId == null || capabilities == null
                || availability == null) {
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_COMPONENT_EVIDENCE_INPUT_INVALID");
            return net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality.UNVERIFIED;
        }
        KybernetesCentralConfiguration.AgentProvisioning declared =
                configuration.agentProvisioning().get(passport.passport().identityId());
        if (declared == null || !declared.componentId().equals(componentId)) {
            LOGGER.log(System.Logger.Level.WARNING, declared == null
                    ? "KYBERNETES_COMPONENT_EVIDENCE_IDENTITY_UNPROVISIONED"
                    : "KYBERNETES_COMPONENT_EVIDENCE_COMPONENT_MISMATCH");
            return net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality.UNVERIFIED;
        }
        java.util.Set<String> claims = new java.util.HashSet<>(capabilities);
        if (claims.size() != capabilities.size() || !claims.equals(declared.capabilities())) {
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_COMPONENT_EVIDENCE_CAPABILITIES_MISMATCH");
            return net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality.UNVERIFIED;
        }
        return net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality.VERIFIED;
    }

    private static DataSource dataSource(String jdbcUrl, String username, java.nio.file.Path passwordFile,
                                         String applicationName) throws IOException {
        PGSimpleDataSource source = new PGSimpleDataSource();
        source.setURL(jdbcUrl);
        source.setUser(username);
        source.setPassword(KybernetesHostLaunchSupport.readProtectedText(passwordFile));
        source.setApplicationName(applicationName);
        source.setConnectTimeout(5);
        source.setSocketTimeout(10);
        source.setLoginTimeout(5);
        return source;
    }

    /** Running CentralEngine resources; Themis signals remain an existing in-process integration port. */
    public static final class CentralRuntime implements AutoCloseable {
        private final KybernetesCentralEngine engine;
        private final HostLocalThemisSatellite satellite;
        private final ThemisManagementClients managementClients;
        private final AtomicBoolean closed = new AtomicBoolean();

        private CentralRuntime(KybernetesCentralEngine engine, HostLocalThemisSatellite satellite,
                               ThemisManagementClients managementClients) {
            this.engine = engine;
            this.satellite = satellite;
            this.managementClients = managementClients;
        }

        /** Returns the running engine for supervised local process integrations. */
        public KybernetesCentralEngine engine() {
            return engine;
        }

        /** Returns the existing Themis-to-Kybernetes global-hold port for same-process composition. */
        public ControlSignalSink themisControlSink() {
            return engine.themisControlSink();
        }

        /** Stops listeners and Themis channels before blocking local Satellite authority. */
        @Override
        public void close() {
            if (!closed.compareAndSet(false, true)) {
                return;
            }
            engine.close();
            managementClients.close();
            try {
                satellite.close();
            } catch (Exception failure) {
                System.err.println("KYBERNETES_CENTRAL_STATUS=SATELLITE_SHUTDOWN_UNRESOLVED");
            }
        }
    }

    /** Lazily joins existing Themis management channels and queries only the addressed Central member. */
    private static final class ThemisManagementClients implements AutoCloseable {
        private final Map<String, ThemisManagementHolder> clients;
        private final Supplier<SignedPassport> passportSupplier;

        private ThemisManagementClients(KybernetesCentralConfiguration configuration, PassportCodec passportCodec,
                                        net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec jsonCodec) {
            PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(jsonCodec);
            CentralManagementMessageCodec codec = new CentralManagementMessageCodec(jsonCodec, repositoryCodec,
                    passportCodec);
            this.passportSupplier = () -> {
                try {
                    return KybernetesHostLaunchSupport.readSignedPassport(configuration.centralPassportFile(),
                            passportCodec);
                } catch (Exception unavailable) {
                    throw new IllegalStateException("CURRENT_THEMIS_PASSPORT_UNAVAILABLE");
                }
            };
            Map<String, ThemisManagementHolder> configured = new HashMap<>();
            configuration.themisManagementMembers().forEach((centralId, member) -> {
                JGroupsCentralManagementClient client = new JGroupsCentralManagementClient(
                        member.managementMemberId(), centralId, configuration.themisManagementClusterName(),
                        member.transport(), codec, member.requestTimeout());
                configured.put(centralId, new ThemisManagementHolder(client, passportSupplier));
            });
            this.clients = Map.copyOf(configured);
        }

        private CentralManagementStatusReport readiness(String centralId) throws Exception {
            ThemisManagementHolder client = clients.get(centralId);
            if (client == null) {
                throw new IllegalArgumentException("unconfigured Themis Central identity");
            }
            return client.readiness();
        }

        /** Release every owned management channel on shutdown. */
        @Override
        public void close() {
            clients.values().forEach(ThemisManagementHolder::close);
        }
    }

    /** Starts a channel on first use and retries a failed initial join on subsequent recovery checks. */
    private static final class ThemisManagementHolder {
        private final JGroupsCentralManagementClient client;
        private final Supplier<SignedPassport> passportSupplier;
        private boolean started;

        private ThemisManagementHolder(JGroupsCentralManagementClient client,
                                       Supplier<SignedPassport> passportSupplier) {
            this.client = client;
            this.passportSupplier = passportSupplier;
        }

        private synchronized CentralManagementStatusReport readiness() throws Exception {
            if (!started) {
                client.start();
                started = true;
            }
            return client.readiness(passportSupplier.get());
        }

        private synchronized void close() {
            client.close();
            started = false;
        }
    }
}