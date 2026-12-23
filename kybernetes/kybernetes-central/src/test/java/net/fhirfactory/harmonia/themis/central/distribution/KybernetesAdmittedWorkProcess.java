/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.kybernetes.agent.AuditCaptureOutcomeObserver;
import net.fhirfactory.harmonia.kybernetes.agent.control.ProcessingWorkClass;
import net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentApplication;
import net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentConfiguration;

/** Test-only command process that records a distinct side effect only after the production host PEP permits work. */
public final class KybernetesAdmittedWorkProcess {
    private KybernetesAdmittedWorkProcess() {
    }

    /** Starts a real configured Agent and executes bounded, independently observable command work. */
    public static void main(String[] arguments) {
        KybernetesAgentApplication.AgentRuntime runtime = null;
        Path readinessFile = null;
        int exitCode = 0;
        try {
            if (arguments.length != 1) {
                throw new IllegalArgumentException("absolute Agent configuration is required");
            }
            Path configurationPath = Path.of(arguments[0]);
            if (!configurationPath.isAbsolute()) {
                throw new IllegalArgumentException("Agent configuration path must be absolute");
            }
            Properties properties = new Properties();
            try (var input = Files.newInputStream(configurationPath)) {
                properties.load(input);
            }
            Path commandFile = Path.of(required(properties, "test.commandFile"));
            Path resultFile = Path.of(required(properties, "test.resultFile"));
            Path workEffects = Path.of(required(properties, "test.workResultFile"));
            readinessFile = Path.of(required(properties, "agent.readinessFile"));
            runtime = KybernetesAgentApplication.launch(KybernetesAgentConfiguration.load(configurationPath));
            Clock clock = Clock.systemUTC();
            Path auditAcknowledgementFile = Path.of(required(properties, "test.auditAcknowledgementFile"));
            AuditCaptureOutcomeObserver auditCaptureObserver = KybernetesAuditCaptureObservation.observer(runtime,
                    required(properties, "agent.componentId"), required(properties, "test.auditCaptureMemberId"),
                    clock);
            AtomicReference<String> lastAuditOccurrenceId = new AtomicReference<>();
            System.out.println("KYBERNETES_AGENT_STATUS=" + runtime.agent().lifecycleStatus());
            long nextReadinessRefresh = 0;
            while (true) {
                if (System.nanoTime() >= nextReadinessRefresh) {
                    writeReadiness(readinessFile, runtime.agent().lifecycleStatus().equals("RUNNING")
                            ? "AVAILABLE" : "UNKNOWN");
                    nextReadinessRefresh = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
                }
                String command = takeCommand(commandFile);
                if (command == null) {
                    Thread.sleep(25);
                } else if (command.equals("STOP")) {
                    append(resultFile, "PROCESS_STATUS=STOPPING");
                    break;
                } else if (command.equals("NORMAL_WORK")) {
                    append(resultFile, admittedWork(runtime, workEffects, ProcessingWorkClass.NORMAL));
                } else if (command.equals("INGRESS_WORK")) {
                    append(resultFile, admittedWork(runtime, workEffects, ProcessingWorkClass.INGRESS));
                } else if (command.equals("AUDIT_CAPTURE_OBSERVE")) {
                    append(resultFile, KybernetesAuditCaptureObservation.report(auditCaptureObserver,
                            auditAcknowledgementFile, lastAuditOccurrenceId, clock));
                } else if (command.equals("AGENT_STATUS")) {
                    append(resultFile, agentStatus(runtime));
                } else {
                    append(resultFile, "COMMAND=REJECTED");
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            System.err.println("KYBERNETES_WORK_PROCESS_STATUS=FAILED reason="
                    + failure.getClass().getSimpleName());
            exitCode = 2;
        } finally {
            if (readinessFile != null) {
                try {
                    writeReadiness(readinessFile, "UNKNOWN");
                } catch (Exception unavailable) {
                    System.err.println("KYBERNETES_WORK_PROCESS_READINESS=UNRESOLVED");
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

    private static String admittedWork(KybernetesAgentApplication.AgentRuntime runtime, Path effects,
                                       ProcessingWorkClass workClass) throws Exception {
        var decision = runtime.agent().admit(workClass);
        if (!decision.permitted()) {
            return "WORK=DENIED workClass=" + workClass.name() + " reason=" + decision.reasonCode();
        }
        String workId = UUID.randomUUID().toString();
        append(effects, workId);
        return "WORK=COMPLETED workClass=" + workClass.name() + " workId=" + workId
                + " count=" + Files.readAllLines(effects).size();
    }

    private static String takeCommand(Path commandFile) throws Exception {
        if (!Files.exists(commandFile)) {
            return null;
        }
        String command = Files.readString(commandFile).trim();
        Files.deleteIfExists(commandFile);
        return command.isEmpty() ? null : command;
    }

    private static void append(Path file, String value) throws Exception {
        Files.writeString(file, value + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static void writeReadiness(Path file, String availability) throws Exception {
        Files.writeString(file, availability, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static String agentStatus(KybernetesAgentApplication.AgentRuntime runtime) {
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
                + " localAvailability=" + localAvailability + " grantScope=" + runtime.agent().currentGrantScope();
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("required test property is missing");
        }
        return value;
    }
}