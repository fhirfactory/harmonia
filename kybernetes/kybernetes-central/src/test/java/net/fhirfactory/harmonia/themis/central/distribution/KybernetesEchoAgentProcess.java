/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationAuthoriser;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.central.LogCentralRuntime;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.persistence.PersistenceAttemptListener;
import net.fhirfactory.harmonia.echo.central.provenance.SatelliteSourceAttestationVerifier;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.echo.central.transport.CentralDomainChannelConfiguration;
import net.fhirfactory.harmonia.echo.central.transport.JGroupsLogCentralReceiver;
import net.fhirfactory.harmonia.echo.central.transport.LogCentralEventAdmission;
import net.fhirfactory.harmonia.echo.satellite.delivery.EventDeliveryService;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;
import net.fhirfactory.harmonia.echo.satellite.security.ThemisOperationAuthoriser;
import net.fhirfactory.harmonia.echo.satellite.transport.DomainChannelConfiguration;
import net.fhirfactory.harmonia.echo.satellite.transport.JGroupsEventSender;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.agent.AuditCaptureOutcomeObserver;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentApplication;
import net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentConfiguration;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentUpdateResponse;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.KybernetesEchoOperationalObserver;
import net.fhirfactory.harmonia.kybernetes.host.launch.KybernetesHostLaunchSupport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.postgresql.ds.PGSimpleDataSource;

/** Test-only host process that composes the production Agent, Echo sender and optional Log-Central receiver. */
public final class KybernetesEchoAgentProcess {
    private KybernetesEchoAgentProcess() {
    }

    /** Starts one host, polls its command file, and writes only bounded outcome facts to the result file. */
    public static void main(String[] arguments) {
        KybernetesAgentApplication.AgentRuntime runtime = null;
        EventDeliveryService delivery = null;
        LogCentralRuntime logCentral = null;
        Path readinessFile = null;
        Set<UUID> committedEvents = ConcurrentHashMap.newKeySet();
        AtomicBoolean running = new AtomicBoolean(true);
        String stage = "configuration";
        int exitCode = 0;
        try {
            if (arguments.length != 1 || !Path.of(arguments[0]).isAbsolute()) {
                throw new IllegalArgumentException("absolute Agent configuration is required");
            }
            stage = "agent-properties-load";
            Properties properties = KybernetesHostLaunchSupport.loadProperties(Path.of(arguments[0]));
            stage = "agent-configuration-validation";
            KybernetesAgentConfiguration configuration = KybernetesAgentConfiguration.load(Path.of(arguments[0]));
            stage = "agent-launch";
            runtime = KybernetesAgentApplication.launch(configuration);
            KybernetesAgentApplication.AgentRuntime activeRuntime = runtime;
            Clock clock = Clock.systemUTC();
            Path auditAcknowledgementFile = KybernetesHostLaunchSupport.absolutePath(properties,
                    "test.auditAcknowledgementFile");
            String auditCaptureMemberId = KybernetesHostLaunchSupport.required(properties,
                    "test.auditCaptureMemberId");
            AuditCaptureOutcomeObserver auditCaptureObserver = KybernetesAuditCaptureObservation.observer(
                    runtime, configuration.componentId(), auditCaptureMemberId, clock);
            AtomicReference<String> lastAuditOccurrenceId = new AtomicReference<>();
            stage = "echo-transport";
            LogWireCodec codec = new LogWireCodec();
            UUID senderNodeId = UUID.fromString(KybernetesHostLaunchSupport.required(properties, "echo.sender.nodeId"));
            PrivateKey senderKey = privateKey(properties, "echo.sender.privateKeyFile");
            TrustAnchors centralKeys = trustAnchors(properties, "echo.central.");
            Set<UUID> centralIds = uuidSet(KybernetesHostLaunchSupport.identifiers(properties, "echo.centralIds"));
            EnumMap<DeliveryDomain, DomainChannelConfiguration> senderChannels = senderChannels(properties);
            LogEventValidator validator = new StructuredLogEventValidator(senderNodeId);
            var infrastructureOperations = KybernetesLiveAgentProcessingPolicy.infrastructureOperations();
            EchoOperationAuthoriser authoriser = operationId -> {
                SignedPassport passport = activeRuntime.echoPassportSupplier().orElseThrow().get();
                new ThemisOperationAuthoriser(activeRuntime.localThemisAuthoriser(), passport, infrastructureOperations,
                        clock).requirePermit(operationId);
            };
            stage = "echo-sender-construction";
            JGroupsEventSender sender = new JGroupsEventSender(senderNodeId, senderChannels, codec, senderKey,
                    centralKeys);
            stage = "echo-delivery-construction";
            delivery = new EventDeliveryService(validator, authoriser, sender, centralIds, 32, 32,
                    Duration.ofMillis(100), Duration.ofSeconds(5),
                    runtime.echoOperationalObserver().orElseThrow());

            if (Boolean.parseBoolean(KybernetesHostLaunchSupport.required(properties,
                    "test.echo.receiverEnabled"))) {
                stage = "log-central-startup";
                logCentral = startLogCentral(properties, runtime, codec, clock, committedEvents);
            }
            stage = "echo-delivery-startup";
            delivery.start();
            Path commandFile = KybernetesHostLaunchSupport.absolutePath(properties, "test.commandFile");
            Path resultFile = KybernetesHostLaunchSupport.absolutePath(properties, "test.resultFile");
            readinessFile = KybernetesHostLaunchSupport.absolutePath(properties, "agent.readinessFile");
            writeResult(resultFile, "HOST_STATUS=RUNNING RECEIVER=" + (logCentral != null));
            EventDeliveryService activeDelivery = delivery;
            AtomicBoolean active = running;
            long nextReadinessRefresh = 0;
            while (active.get()) {
                if (System.nanoTime() >= nextReadinessRefresh) {
                    String readiness = activeRuntime.agent().lifecycleStatus().equals("RUNNING")
                            && activeDelivery != null && logCentral != null ? "AVAILABLE" : "UNKNOWN";
                    Files.writeString(readinessFile, readiness, StandardOpenOption.WRITE,
                            StandardOpenOption.TRUNCATE_EXISTING);
                    nextReadinessRefresh = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
                }
                String command = takeCommand(commandFile);
                if (command == null) {
                    Thread.sleep(25);
                    continue;
                }
                if (command.equals("STOP")) {
                    writeReadiness(readinessFile, "UNKNOWN");
                    active.set(false);
                } else if (command.equals("RESTART_LOG_CENTRAL")) {
                    if (logCentral != null) {
                        logCentral.close();
                    }
                    logCentral = startLogCentral(properties, activeRuntime, codec, clock, committedEvents);
                    writeResult(resultFile, "LOG_CENTRAL=RESTARTED");
                } else {
                    writeResult(resultFile, execute(command, activeDelivery, activeRuntime, senderNodeId, clock,
                            authoriser, infrastructureOperations, committedEvents, auditCaptureObserver,
                            auditAcknowledgementFile, lastAuditOccurrenceId));
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            System.err.println("KYBERNETES_ECHO_AGENT_STATUS=FAILED stage=" + stage + " reason="
                    + failure.getClass().getSimpleName() + " detail=" + safeDetail(failure.getMessage()));
            exitCode = 2;
        } finally {
            if (readinessFile != null) {
                try {
                    writeReadiness(readinessFile, "UNKNOWN");
                } catch (IOException unresolved) {
                    System.err.println("KYBERNETES_ECHO_AGENT_STATUS=READINESS_WITHDRAWAL_UNRESOLVED");
                }
            }
            if (delivery != null) {
                delivery.close();
            }
            if (logCentral != null) {
                try {
                    logCentral.close();
                } catch (RuntimeException unresolved) {
                    System.err.println("KYBERNETES_ECHO_AGENT_STATUS=LOG_CENTRAL_SHUTDOWN_UNRESOLVED");
                }
            }
            if (runtime != null) {
                runtime.close();
            }
        }
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static String execute(String command, EventDeliveryService delivery,
                                  KybernetesAgentApplication.AgentRuntime runtime,
                                  UUID senderNodeId, Clock clock, EchoOperationAuthoriser authoriser,
                                  InfrastructureOperationCatalogue infrastructureOperations,
                                  Set<UUID> committedEvents, AuditCaptureOutcomeObserver auditCaptureObserver,
                                  Path auditAcknowledgementFile, AtomicReference<String> lastAuditOccurrenceId)
            throws InterruptedException {
        if (command.startsWith("ASYNC_DELIVERY_CONFIRMED=")) {
            UUID eventId;
            try {
                eventId = UUID.fromString(command.substring("ASYNC_DELIVERY_CONFIRMED=".length()));
            } catch (IllegalArgumentException malformed) {
                return "ASYNC_DELIVERY_CONFIRMED=REJECTED";
            }
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (!committedEvents.contains(eventId) && System.nanoTime() < deadline) {
                Thread.sleep(25);
            }
            if (!committedEvents.contains(eventId)) {
                return "ASYNC_DELIVERY_CONFIRMED=UNRESOLVED";
            }
            ((KybernetesEchoOperationalObserver) runtime.echoOperationalObserver().orElseThrow())
                    .observe(new EchoOperationalObservation(
                            net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath
                                    .ASYNCHRONOUS_ADMISSION, DeliveryOutcome.ACCEPTED));
            return "ASYNC_DELIVERY_CONFIRMED=CONFIRMED eventId=" + eventId;
        }
        if (command.equals("AUDIT_CAPTURE_OBSERVE")) {
            return KybernetesAuditCaptureObservation.report(auditCaptureObserver, auditAcknowledgementFile,
                    lastAuditOccurrenceId, clock);
        }
        if (command.equals("AGENT_STATUS")) {
            String observation = runtime.agent().lastObservationResult()
                    .map(result -> result.status().name() + ":" + result.reasonCode()).orElse("NO_RESULT");
            String permission = runtime.agent().lastPollResult()
                    .map(result -> result.status().name() + ":" + result.reasonCode() + "@" + result.sourceCentralId()
                            + " epoch=" + result.controlEpoch() + " authority=" + result.authoritative()
                            + " validUntil=" + result.validUntil()).orElse("NO_RESULT");
            String localAvailability = runtime.agent().lastLocalHealthStatus()
                    .map(status -> status.availability().name()).orElse("NO_RESULT");
            return "AGENT_STATUS=lifecycle=" + runtime.agent().lifecycleStatus()
                    + " observation=" + observation + " permission=" + permission
                    + " localAvailability=" + localAvailability
                    + " grantScope=" + runtime.agent().currentGrantScope();
        }
        return switch (command) {
            case "SYNC" -> deliver(delivery, runtime, senderNodeId, clock, LogSeverity.ERROR);
            case "ASYNC" -> deliver(delivery, runtime, senderNodeId, clock, LogSeverity.INFO);
            case "SERVICE_PROBE_SYNC" -> probeDelivery(delivery, senderNodeId, clock, LogSeverity.ERROR);
            case "SERVICE_PROBE_ASYNC" -> probeDelivery(delivery, senderNodeId, clock, LogSeverity.INFO);
            case "NORMAL_ADMISSION" -> {
                var decision = runtime.agent().admit(ProcessingWorkClass.NORMAL);
                yield "NORMAL_ADMISSION=" + (decision.permitted() ? "PERMITTED" : "DENIED")
                        + " reason=" + decision.reasonCode();
            }
            case "MESH_STATUS" -> "MESH_NOTICE_COUNT=" + runtime.acceptedMeshNoticeCount();
            case "ECHO_REPORT_STATUS" -> echoReportStatistics(runtime);
            case "ECHO_PEP_DIAGNOSTIC" -> {
                var request = infrastructureOperations.request(
                        net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                                .ECHO_SYNC_ADMISSION_OPERATION,
                        UUID.randomUUID(), clock.instant(), "Harmonia.Echo");
                var decision = runtime.localThemisAuthoriser().authorise(
                        runtime.echoPassportSupplier().orElseThrow().get(), request);
                yield "ECHO_PEP=" + decision.outcome().name() + " reason=" + decision.reason().name();
            }
            case "ECHO_DENIAL_PROBE" -> {
                try {
                    authoriser.requirePermit(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                            .ECHO_SYNC_ADMISSION_OPERATION);
                    yield "ECHO_OPERATION=PERMITTED";
                } catch (EchoOperationDeniedException denied) {
                    yield "ECHO_OPERATION=DENIED";
                }
            }
            default -> "COMMAND=REJECTED";
        };
    }

    private static String deliver(EventDeliveryService delivery, KybernetesAgentApplication.AgentRuntime runtime,
                                  UUID senderNodeId, Clock clock, LogSeverity severity) {
        var processing = runtime.agent().admit(ProcessingWorkClass.NORMAL);
        String path = severity == LogSeverity.ERROR ? "SYNC" : "ASYNC";
        if (!processing.permitted()) {
            return path + "=DENIED reason=" + processing.reasonCode();
        }
        return forward(delivery, senderNodeId, clock, severity, path,
                "processing=ADMITTED workClass=NORMAL workId=" + UUID.randomUUID());
    }

    /** Exercises actual Echo delivery as a test-only functional probe, not as protected application work. */
    private static String probeDelivery(EventDeliveryService delivery, UUID senderNodeId, Clock clock,
                                        LogSeverity severity) {
        String path = severity == LogSeverity.ERROR ? "SERVICE_PROBE_SYNC" : "SERVICE_PROBE_ASYNC";
        return forward(delivery, senderNodeId, clock, severity, path, "processing=SERVICE_PROBE");
    }

    private static String forward(EventDeliveryService delivery, UUID senderNodeId, Clock clock,
                                  LogSeverity severity, String path, String processing) {
        try {
            LogEventFactory factory = new LogEventFactory(senderNodeId, clock);
            var event = factory.create(severity, LogComponent.APPLICATION,
                    LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
            DeliveryOutcome outcome = delivery.forward(event);
            return path + "=" + outcome.name() + " " + processing + " eventId=" + event.eventId();
        } catch (EchoOperationDeniedException denied) {
            return path + "=DENIED reason=THEMIS_DENIED";
        } catch (RuntimeException unavailable) {
            return path + "=UNRESOLVED reason=DELIVERY_UNRESOLVED";
        }
    }

    private static String echoReportStatistics(KybernetesAgentApplication.AgentRuntime runtime) {
        var statistics = ((KybernetesEchoOperationalObserver)
                runtime.echoOperationalObserver().orElseThrow()).statistics();
        return "ECHO_REPORT_STATS=accepted:" + statistics.accepted() + ",rejected:" + statistics.rejected()
                + ",unresolved:" + statistics.unresolved() + ",failed:" + statistics.failures()
                + ",dropped:" + statistics.dropped()
                + ",pending:" + statistics.pendingPaths();
    }

    private static LogCentralRuntime startLogCentral(Properties properties,
                                                      KybernetesAgentApplication.AgentRuntime agent,
                                                      LogWireCodec codec, Clock clock,
                                                      Set<UUID> committedEvents) throws Exception {
        DataSource dataSource = persistenceDataSource(properties);
        KybernetesEchoOperationalObserver observer = (KybernetesEchoOperationalObserver)
                agent.echoOperationalObserver().orElseThrow();
        PersistenceAttemptListener attemptListener = attempt -> {
            if (attempt.outcome() == DeliveryOutcome.COMMITTED) {
                committedEvents.add(attempt.eventId());
                observer.observe(new EchoOperationalObservation(
                        net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath.PERSISTENCE,
                        attempt.outcome()));
            }
        };
        LogCentralPersistenceService persistence = new LogCentralPersistenceService(dataSource, 64, 8, 1,
                Duration.ofMillis(100), clock, attemptListener, (evidence, currentState) -> Optional.empty());
        InfrastructureOperationCatalogue operations = KybernetesLiveAgentProcessingPolicy.infrastructureOperations();
        ThemisOperationGate themis = new ThemisOperationGate(agent.localThemisAuthoriser(), operations, clock);
        SignedPassport centralPassport = KybernetesHostLaunchSupport.readSignedPassport(
                KybernetesHostLaunchSupport.absolutePath(properties, "echo.receiver.passportFile"),
                new PassportCodec(new CanonicalJsonCodec()));
        TrustAnchors senderKeys = trustAnchors(properties, "echo.satellite.");
        SatelliteSourceAttestationVerifier sourceVerifier = new SatelliteSourceAttestationVerifier(senderKeys, codec);
        LogCentralEventAdmission admission = new LogCentralEventAdmission(persistence, themis, centralPassport,
                sourceVerifier);
        UUID receiverNodeId = UUID.fromString(KybernetesHostLaunchSupport.required(properties,
                "echo.receiver.nodeId"));
        PrivateKey receiverKey = privateKey(properties, "echo.receiver.privateKeyFile");
        JGroupsLogCentralReceiver receiver = new JGroupsLogCentralReceiver(receiverNodeId,
                receiverChannels(properties), codec, clock, receiverKey, senderKeys, admission);
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver,
                () -> LogCentralRuntime.ViewerAttempt.unavailable(
                        LogCentralRuntime.ViewerAttempt.CONFIGURATION_UNAVAILABLE));
        runtime.start();
        return runtime;
    }

    private static EnumMap<DeliveryDomain, DomainChannelConfiguration> senderChannels(Properties properties)
            throws IOException {
        EnumMap<DeliveryDomain, DomainChannelConfiguration> channels = new EnumMap<>(DeliveryDomain.class);
        channels.put(DeliveryDomain.SYNCHRONOUS, new DomainChannelConfiguration(
                KybernetesHostLaunchSupport.transport(properties, "echo.sender.synchronous.transport"),
                KybernetesHostLaunchSupport.required(properties, "echo.sender.synchronous.clusterName")));
        channels.put(DeliveryDomain.ASYNCHRONOUS, new DomainChannelConfiguration(
                KybernetesHostLaunchSupport.transport(properties, "echo.sender.asynchronous.transport"),
                KybernetesHostLaunchSupport.required(properties, "echo.sender.asynchronous.clusterName")));
        return channels;
    }

    private static EnumMap<DeliveryDomain, CentralDomainChannelConfiguration> receiverChannels(Properties properties)
            throws IOException {
        EnumMap<DeliveryDomain, CentralDomainChannelConfiguration> channels = new EnumMap<>(DeliveryDomain.class);
        channels.put(DeliveryDomain.SYNCHRONOUS, new CentralDomainChannelConfiguration(
                KybernetesHostLaunchSupport.transport(properties, "echo.receiver.synchronous.transport"),
                KybernetesHostLaunchSupport.required(properties, "echo.receiver.synchronous.clusterName")));
        channels.put(DeliveryDomain.ASYNCHRONOUS, new CentralDomainChannelConfiguration(
                KybernetesHostLaunchSupport.transport(properties, "echo.receiver.asynchronous.transport"),
                KybernetesHostLaunchSupport.required(properties, "echo.receiver.asynchronous.clusterName")));
        return channels;
    }

    private static TrustAnchors trustAnchors(Properties properties, String prefix) throws Exception {
        Map<String, Path> keyFiles = new HashMap<>();
        String suffix = ".publicKeyFile";
        for (String key : properties.stringPropertyNames()) {
            if (key.startsWith(prefix) && key.endsWith(suffix)) {
                String keyId = key.substring(prefix.length(), key.length() - suffix.length());
                keyFiles.put(keyId, KybernetesHostLaunchSupport.absolutePath(properties, key));
            }
        }
        return KybernetesHostLaunchSupport.loadTrustAnchors(keyFiles);
    }

    private static Set<UUID> uuidSet(List<String> values) {
        return values.stream().map(UUID::fromString).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static PrivateKey privateKey(Properties properties, String property) throws Exception {
        byte[] encoded = Base64.getDecoder().decode(KybernetesHostLaunchSupport.readProtectedText(
                KybernetesHostLaunchSupport.absolutePath(properties, property)));
        try {
            return KeyFactory.getInstance("Ed25519").generatePrivate(new PKCS8EncodedKeySpec(encoded));
        } finally {
            Arrays.fill(encoded, (byte) 0);
        }
    }

    private static DataSource persistenceDataSource(Properties properties) throws IOException {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(KybernetesHostLaunchSupport.required(properties, "echo.persistence.jdbcUrl"));
        dataSource.setUser(KybernetesHostLaunchSupport.required(properties, "echo.persistence.username"));
        dataSource.setPassword(KybernetesHostLaunchSupport.readProtectedText(
                KybernetesHostLaunchSupport.absolutePath(properties, "echo.persistence.passwordFile")));
        dataSource.setApplicationName("kybernetes-echo-live-test");
        dataSource.setConnectTimeout(5);
        dataSource.setSocketTimeout(10);
        dataSource.setLoginTimeout(5);
        return dataSource;
    }

    private static String takeCommand(Path commandFile) throws IOException {
        if (!Files.isRegularFile(commandFile, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }
        String command = Files.readString(commandFile).strip();
        if (command.isEmpty()) {
            return null;
        }
        Files.writeString(commandFile, "");
        return command;
    }

    private static void writeResult(Path resultFile, String result) throws IOException {
        Files.writeString(resultFile, result + System.lineSeparator(), java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND);
    }

    private static void writeReadiness(Path readinessFile, String status) throws IOException {
        Files.writeString(readinessFile, status, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static String safeDetail(String message) {
        return message != null && message.length() <= 96 && message.matches("[A-Z0-9_]+")
                ? message : "DETAIL_REDACTED_OR_UNAVAILABLE";
    }
}