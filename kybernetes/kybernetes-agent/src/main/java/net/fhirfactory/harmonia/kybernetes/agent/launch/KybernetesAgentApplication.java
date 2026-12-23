/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.launch;

import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.ServiceLoader;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import net.fhirfactory.harmonia.kybernetes.agent.AgentHealthProvider;
import net.fhirfactory.harmonia.kybernetes.agent.KybernetesAgent;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.agent.control.KybernetesAgentProcessingPolicy;
import net.fhirfactory.harmonia.kybernetes.agent.control.LocalProcessingReadiness;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingAuthorizer;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.control.ThemisProcessingAuthorizer;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentControlClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentServiceObservationClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.JGroupsAgentStateListener;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesEchoOperationalObserver;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesHttpStateClient;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.MultiCentralAgentControlClient;
import net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupport;
import net.fhirfactory.harmonia.kybernetes.host.themis.HostLocalThemisSatellite;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObserver;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;

/** Runnable process entry point for one independent Kybernetes Agent. */
public final class KybernetesAgentApplication {
    private KybernetesAgentApplication() {
    }

    /** Starts one Agent from an absolute properties path and remains active until the process is stopped. */
    public static void main(String[] arguments) {
        if (arguments.length != 1) {
            System.err.println("KYBERNETES_AGENT_STATUS=CONFIGURATION_REQUIRED");
            System.err.println("Usage: KybernetesAgentApplication <absolute-properties-file>");
            System.exit(2);
            return;
        }
        AgentRuntime runtime = null;
        try {
            Path configFile = Path.of(arguments[0]);
            if (!configFile.isAbsolute()) {
                throw new IllegalArgumentException("configuration path must be absolute");
            }
            KybernetesAgentConfiguration configuration = KybernetesAgentConfiguration.load(configFile);
            runtime = launch(configuration);
            AgentRuntime shutdownTarget = runtime;
            Runtime.getRuntime().addShutdownHook(new Thread(shutdownTarget::close, "kybernetes-agent-shutdown"));
            System.out.println("KYBERNETES_AGENT_STATUS=" + runtime.agent().lifecycleStatus()
                    + " nodeId=" + configuration.nodeId());
            new CountDownLatch(1).await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            System.err.println("KYBERNETES_AGENT_STATUS=START_FAILED reason=" + failure.getClass().getSimpleName());
            System.exit(2);
        } finally {
            if (runtime != null) {
                runtime.close();
            }
        }
    }

    /**
     * Composes the host-local Themis Satellite, HTTPS failover client, local processing gate and JGroups listener.
     *
     * @param configuration validated deployment configuration
     * @return started Agent and owned host resources
     * @throws Exception if a required host resource or initial registration cannot be established
     */
    public static AgentRuntime launch(KybernetesAgentConfiguration configuration) throws Exception {
        Clock clock = Clock.systemUTC();
        KybernetesAgentProcessingPolicy policy = processingPolicy();
        TrustAnchors trustAnchors = KybernetesHostLaunchSupport.loadTrustAnchors(configuration.trustAnchorFiles());
        HostLocalThemisSatellite satellite = HostLocalThemisSatellite.overJGroups(configuration.satelliteSettings(),
                () -> trustAnchors, configuration.themisClusterName(), configuration.themisTransport(), clock,
                policy == null ? null : policy.additionalRequestFacts());
        KybernetesAgent agent = null;
        try {
            if (policy != null) {
                policy.registerContexts(satellite.contextRegistry());
            }
            satellite.start();

            var passportCodec = new PassportCodec(satellite.jsonCodec());
            java.util.function.Supplier<SignedPassport> passportSupplier = () -> {
                try {
                    return KybernetesHostLaunchSupport.readSignedPassport(configuration.passportFile(), passportCodec);
                } catch (Exception unavailable) {
                    throw new IllegalStateException("CURRENT_PASSPORT_UNAVAILABLE");
                }
            };
            java.util.function.Supplier<SignedPassport> echoPassportSupplier = configuration.echoPassportFile() == null
                    ? null : () -> {
                        try {
                            return KybernetesHostLaunchSupport.readSignedPassport(
                                    configuration.echoPassportFile(), passportCodec);
                        } catch (Exception unavailable) {
                            throw new IllegalStateException("CURRENT_ECHO_PASSPORT_UNAVAILABLE");
                        }
                    };
            var tls = KybernetesHostLaunchSupport.clientTlsContext(configuration.tlsTrustStore(),
                    configuration.tlsTrustStoreType(), configuration.tlsTrustStorePasswordFile());
            HttpClient httpClient = HttpClient.newBuilder().sslContext(tls)
                    .connectTimeout(configuration.requestTimeout()).build();
            List<AgentControlClient> endpoints = configuration.centralEndpoints().stream()
                    .map(endpoint -> new KybernetesHttpStateClient(httpClient, endpoint.httpsBaseUri(),
                            () -> currentPassportHeader(configuration.passportFile()),
                            satellite.jsonCodec(), clock, configuration.requestTimeout()))
                    .map(client -> (AgentControlClient) client).toList();
            AgentControlClient controlClient = new MultiCentralAgentControlClient(endpoints);
            LocalProcessingReadiness localReadiness = workClass -> workClass == ProcessingWorkClass.ESSENTIAL
                    || hostAvailability(configuration, clock) == net.fhirfactory.harmonia.kybernetes.api.domain
                    .Availability.AVAILABLE;
            ProcessingAuthorizer processingAuthorizer = policy == null ? workClass -> false
                    : new ThemisProcessingAuthorizer(satellite.localAuthoriser(), passportSupplier,
                            workClass -> policy.request(workClass, clock.instant()));
            AgentHealthProvider healthProvider = () -> new AgentHealthProvider.LocalComponentStatus(
                    hostAvailability(configuration, clock),
                    configuration.capabilities());
            AtomicLong acceptedMeshNotices = new AtomicLong();

            agent = new KybernetesAgent(configuration.componentReference(), configuration.componentId(), controlClient,
                    healthProvider,
                    identity -> new HostProcessingGate(identity, clock, configuration.maximumGrantLifetime(),
                            localReadiness, processingAuthorizer),
                    pollTrigger -> new JGroupsAgentStateListener(configuration.nodeId(), configuration.clusterName(),
                            configuration.meshTransport(), configuration.centralIdsByAddress(),
                            satellite.jsonCodec(), ForkJoinPool.commonPool(), notice -> {
                                acceptedMeshNotices.incrementAndGet();
                                pollTrigger.accept(notice);
                            }),
                    clock, configuration.centralEngineIds(), configuration.centralHeartbeatTimeout(),
                    configuration.heartbeatInterval(), configuration.observationInterval(),
                    configuration.observationLifetime(), configuration.permissionPollInterval());
            agent.start();
            KybernetesAgent activeAgent = agent;
            KybernetesEchoOperationalObserver echoObserver = configuration.echoEvidenceMappings().isEmpty() ? null
                    : new KybernetesEchoOperationalObserver(configuration.componentId(),
                    configuration.deploymentScope(), () -> activeAgent.identity().orElse(null),
                    (identity, componentId, observation) -> {
                        try {
                            var response = ((AgentServiceObservationClient) controlClient)
                                    .reportServiceObservation(identity, componentId, observation);
                            var reportResult = switch (response.status()) {
                                case ACCEPTED -> KybernetesEchoOperationalObserver.ReportResult.ACCEPTED;
                                case REJECTED -> KybernetesEchoOperationalObserver.ReportResult.REJECTED;
                                case UNRESOLVED -> KybernetesEchoOperationalObserver.ReportResult.UNRESOLVED;
                            };
                            if (reportResult != KybernetesEchoOperationalObserver.ReportResult.ACCEPTED) {
                                System.err.println("KYBERNETES_AGENT_SERVICE_OBSERVATION status="
                                        + response.status().name() + " service=" + observation.serviceId()
                                        + " reason=" + safeReasonCode(response.reasonCode()));
                            }
                            return reportResult;
                        } catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            throw interrupted;
                        } catch (java.io.IOException unavailable) {
                            System.err.println("KYBERNETES_AGENT_SERVICE_OBSERVATION status=UNAVAILABLE service="
                                    + observation.serviceId() + " reason=HTTP_UNAVAILABLE");
                            return KybernetesEchoOperationalObserver.ReportResult.UNRESOLVED;
                        }
                    }, configuration.echoEvidenceMappings(), configuration.observationLifetime(),
                    configuration.echoEvidenceQueueCapacity(), clock);
            return new AgentRuntime(agent, satellite, controlClient, echoObserver, satellite.localAuthoriser(),
                    echoPassportSupplier, acceptedMeshNotices);
        } catch (Exception failure) {
            if (agent != null) {
                agent.close();
            }
            try {
                satellite.close();
            } catch (Exception closeFailure) {
                failure.addSuppressed(closeFailure);
            }
            throw failure;
        }
    }

    private static String currentPassportHeader(Path passportFile) {
        try {
            return KybernetesHostLaunchSupport.readProtectedText(passportFile);
        } catch (java.io.IOException unavailable) {
            throw new IllegalStateException("CURRENT_PASSPORT_UNAVAILABLE");
        }
    }

    private static String safeReasonCode(String reasonCode) {
        return reasonCode != null && reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")
                ? reasonCode : "UNRECOGNIZED";
    }

    /** Reads a bounded owner-only host readiness marker and treats stale or future timestamps as unknown. */
    private static net.fhirfactory.harmonia.kybernetes.api.domain.Availability hostAvailability(
            KybernetesAgentConfiguration configuration, Clock clock) {
        try {
            Path readinessFile = configuration.readinessFile();
            if (!Files.isRegularFile(readinessFile, LinkOption.NOFOLLOW_LINKS)) {
                return net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNKNOWN;
            }
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(readinessFile,
                    LinkOption.NOFOLLOW_LINKS);
            if (!permissions.contains(PosixFilePermission.OWNER_READ)
                    || permissions.stream().anyMatch(permission -> permission.name().startsWith("GROUP_")
                    || permission.name().startsWith("OTHERS_"))) {
                return net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNKNOWN;
            }
            Instant modifiedAt = Files.getLastModifiedTime(readinessFile, LinkOption.NOFOLLOW_LINKS).toInstant();
            Instant now = clock.instant();
            Duration age = Duration.between(modifiedAt, now);
            if (age.isNegative() || age.compareTo(configuration.readinessMaximumAge()) > 0) {
                return net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNKNOWN;
            }
            return switch (KybernetesHostLaunchSupport.readProtectedText(readinessFile)) {
                case "AVAILABLE" -> net.fhirfactory.harmonia.kybernetes.api.domain.Availability.AVAILABLE;
                case "UNAVAILABLE" -> net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNAVAILABLE;
                default -> net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNKNOWN;
            };
        } catch (java.io.IOException | UnsupportedOperationException failure) {
            return net.fhirfactory.harmonia.kybernetes.api.domain.Availability.UNKNOWN;
        }
    }

    private static KybernetesAgentProcessingPolicy processingPolicy() {
        List<KybernetesAgentProcessingPolicy> providers = ServiceLoader
                .load(KybernetesAgentProcessingPolicy.class).stream().map(ServiceLoader.Provider::get).toList();
        if (providers.size() > 1) {
            throw new IllegalStateException("MULTIPLE_HOST_PROCESSING_POLICIES");
        }
        return providers.isEmpty() ? null : providers.getFirst();
    }

    /** Owns the Agent and host Satellite in shutdown order and exposes safe Agent state to an embedding supervisor. */
    public static final class AgentRuntime implements AutoCloseable {
        private final KybernetesAgent agent;
        private final HostLocalThemisSatellite satellite;
        private final AgentControlClient controlClient;
        private final KybernetesEchoOperationalObserver echoObserver;
        private final LocalAuthoriser localAuthoriser;
        private final java.util.function.Supplier<SignedPassport> echoPassportSupplier;
        private final AtomicLong acceptedMeshNotices;
        private final java.util.concurrent.atomic.AtomicBoolean closed = new java.util.concurrent.atomic.AtomicBoolean();

        private AgentRuntime(KybernetesAgent agent, HostLocalThemisSatellite satellite,
                             AgentControlClient controlClient, KybernetesEchoOperationalObserver echoObserver,
                             LocalAuthoriser localAuthoriser,
                             java.util.function.Supplier<SignedPassport> echoPassportSupplier,
                             AtomicLong acceptedMeshNotices) {
            this.agent = agent;
            this.satellite = satellite;
            this.controlClient = controlClient;
            this.echoObserver = echoObserver;
            this.localAuthoriser = localAuthoriser;
            this.echoPassportSupplier = echoPassportSupplier;
            this.acceptedMeshNotices = acceptedMeshNotices;
        }

        /** Returns the running local Agent for its host-owned application integration. */
        public KybernetesAgent agent() {
            return agent;
        }

        /** Returns the multi-Central client only when the host needs typed functional-service reporting. */
        public AgentServiceObservationClient serviceObservationClient() {
            return (AgentServiceObservationClient) controlClient;
        }

        /**
         * Returns the configured observer to pass to the existing Echo runtime assembly; empty means no mapping was
         * provisioned and Echo outcomes must not be synthesized or reported from this host.
         */
        public Optional<EchoOperationalObserver> echoOperationalObserver() {
            return Optional.ofNullable(echoObserver);
        }

        /** Returns the existing local Themis PEP for host-owned operation adapters such as Echo. */
        public LocalAuthoriser localThemisAuthoriser() {
            return localAuthoriser;
        }

        /** Returns a supplier that re-reads the separately provisioned Echo service Passport for each action. */
        public Optional<java.util.function.Supplier<SignedPassport>> echoPassportSupplier() {
            return Optional.ofNullable(echoPassportSupplier);
        }

        /** Returns the number of source-validated CP-Mesh notices that reached the Agent poll trigger. */
        public long acceptedMeshNoticeCount() {
            return acceptedMeshNotices.get();
        }

        /** Stops the Agent before revoking its host-local Themis Satellite authority. */
        @Override
        public void close() {
            if (!closed.compareAndSet(false, true)) {
                return;
            }
            if (echoObserver != null) {
                try {
                    echoObserver.close();
                } catch (Exception failure) {
                    System.err.println("KYBERNETES_AGENT_STATUS=ECHO_OBSERVER_SHUTDOWN_UNRESOLVED");
                }
            }
            agent.close();
            try {
                satellite.close();
            } catch (Exception failure) {
                System.err.println("KYBERNETES_AGENT_STATUS=SATELLITE_SHUTDOWN_UNRESOLVED");
            }
        }
    }
}