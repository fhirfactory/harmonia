/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.PublicKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import org.testcontainers.containers.GenericContainer;

/** Bounded child-process probes and safe result extraction for the distributed Kybernetes proof. */
final class KybernetesLiveProcessProbe {
    private KybernetesLiveProcessProbe() {
    }

    static PublicKey signingPublicKey(Path storeFile, String password) throws Exception {
        char[] chars = password.toCharArray();
        try {
            KeyStore store = KeyStore.getInstance("PKCS12");
            try (var input = Files.newInputStream(storeFile)) {
                store.load(input, chars);
            }
            return store.getCertificate("central-live-key").getPublicKey();
        } finally {
            java.util.Arrays.fill(chars, '\0');
        }
    }

    static Path writePassport(Path path, SignedPassport passport) throws IOException {
        return KybernetesDistributedTestSupport.protectedFile(path,
                net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec.encode(passport));
    }

    static String command(Path commandFile, Path resultFile, String value, String expectedPrefix,
                          Duration timeout) throws Exception {
        int initialLines = Files.exists(resultFile) ? Files.readAllLines(resultFile).size() : 0;
        Files.writeString(commandFile, value);
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (Files.exists(resultFile)) {
                List<String> lines = Files.readAllLines(resultFile);
                for (int index = initialLines; index < lines.size(); index++) {
                    String line = lines.get(index);
                    if (line.startsWith(expectedPrefix)) {
                        return line;
                    }
                }
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("bounded host command did not produce its expected outcome; safeResults="
                + safeResults(resultFile));
    }

    static String awaitEchoReports(Path commandFile, Path resultFile, Path agentLog) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        String latest = "ECHO_REPORT_STATS=accepted:0,rejected:0,unresolved:0,failed:0,dropped:0,pending:0";
        while (System.nanoTime() < deadline) {
            latest = command(commandFile, resultFile, "ECHO_REPORT_STATUS", "ECHO_REPORT_STATS=",
                    Duration.ofSeconds(5));
            if (reportCount(latest, "accepted") >= 3 && reportCount(latest, "rejected") == 0
                    && reportCount(latest, "unresolved") == 0 && reportCount(latest, "failed") == 0
                    && reportCount(latest, "dropped") == 0 && reportCount(latest, "pending") == 0) {
                return latest;
            }
            if (latest.matches(".*rejected:[1-9][0-9]*,.*")
                    || latest.matches(".*failed:[1-9][0-9]*,.*")
                    || latest.matches(".*dropped:[1-9][0-9]*,.*")) {
                throw new IllegalStateException("Echo evidence report was rejected or lost; " + latest
                        + "; safeReports=" + safeServiceReports(agentLog));
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("bounded Echo evidence reports were not all acknowledged; " + latest
                + "; safeReports=" + safeServiceReports(agentLog));
    }

    static UUID eventId(String outcome) {
        for (String token : outcome.split(" ")) {
            if (token.startsWith("eventId=")) {
                return UUID.fromString(token.substring("eventId=".length()));
            }
        }
        throw new IllegalArgumentException("Echo process result did not contain an event identity");
    }

    static PythonParticipantProcess startPython(Path directory,
                                                KybernetesDistributedProcessConfiguration.Ports ports,
                                                KybernetesDistributedTestSupport.TlsMaterial tls, Path passportFile,
                                                SoftwareComponentInstanceReference reference) throws Exception {
        Path log = directory.resolve("python-" + UUID.randomUUID() + ".log");
        Path repositoryRoot = repositoryRoot();
        List<String> command = new ArrayList<>(List.of("python3", "-B",
                repositoryRoot.resolve("kybernetes/participants/python/kybernetes_participant.py").toString(),
                "--central", "central-a=https://127.0.0.1:" + ports.get("central-a-https"),
                "--central", "central-b=https://127.0.0.1:" + ports.get("central-b-https"),
                "--passport-file", passportFile.toString(), "--ca-file", tls.certificate().toString(),
                "--solution-name", "Harmonia", "--component-concept", reference.concept()
                .getCanonicalNameWithVersion(), "--instance-id", reference.id().toString(),
                "--component-id", "python-echo-participant", "--capability", "echo-service", "--timeout", "0.4",
                "--interval", "0.5", "--observation-lifetime", "4"));
        Process process = new ProcessBuilder(command).directory(repositoryRoot.toFile()).redirectErrorStream(true)
                .redirectOutput(log.toFile()).start();
        return new PythonParticipantProcess(process, log);
    }

    static String awaitPythonStatus(PythonParticipantProcess participant, int afterLine,
                                    Predicate<String> expected, Duration timeout) throws Exception {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            List<String> statuses = pythonStatusLines(participant.log());
            for (int index = afterLine; index < statuses.size(); index++) {
                if (expected.test(statuses.get(index))) {
                    return statuses.get(index);
                }
            }
            if (!participant.process().isAlive()) {
                throw new IllegalStateException("Python participant exited before bounded status: "
                        + statuses.stream().skip(afterLine).collect(java.util.stream.Collectors.joining(" | ")));
            }
            Thread.sleep(100);
        }
        throw new IllegalStateException("Python participant status timed out: "
                + pythonStatusLines(participant.log()).stream().skip(afterLine)
                .collect(java.util.stream.Collectors.joining(" | ")));
    }

    static List<String> pythonStatusLines(Path log) throws IOException {
        if (!Files.exists(log)) {
            return List.of();
        }
        return Files.readAllLines(log).stream().filter(line -> line.startsWith("PARTICIPANT_STATUS=")).toList();
    }

    static PythonStop stopPython(PythonParticipantProcess participant) throws Exception {
        if (participant.process().isAlive()) {
            participant.process().destroy();
        }
        if (!participant.process().waitFor(10, TimeUnit.SECONDS)) {
            participant.process().destroyForcibly();
            if (!participant.process().waitFor(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Python participant did not terminate after bounded shutdown");
            }
        }
        return new PythonStop(participant.process().exitValue(),
                String.join("\n", pythonStatusLines(participant.log())));
    }

    static void stop(Process process) {
        try {
            CentralProcessHaSupport.stop(process);
        } catch (Exception unresolved) {
            System.err.println("KYBERNETES_LIVE_TEST_STATUS=CHILD_SHUTDOWN_UNRESOLVED");
        }
    }

    static void stop(GenericContainer<?> container) {
        try {
            if (container != null) {
                container.stop();
            }
        } catch (RuntimeException unresolved) {
            System.err.println("KYBERNETES_LIVE_TEST_STATUS=CONTAINER_SHUTDOWN_UNRESOLVED");
        }
    }

    private static String safeResults(Path resultFile) {
        try {
            List<String> lines = Files.readAllLines(resultFile);
            return lines.stream().skip(Math.max(0, lines.size() - 10))
                    .map(line -> line.substring(0, Math.min(line.length(), 160)))
                    .collect(java.util.stream.Collectors.joining(" | "));
        } catch (IOException unavailable) {
            return "HOST_RESULTS_UNAVAILABLE";
        }
    }

    static int reportCount(String statistics, String name) {
        String prefix = name + ":";
        int start = statistics.indexOf(prefix);
        if (start < 0) {
            return -1;
        }
        start += prefix.length();
        int end = statistics.indexOf(',', start);
        if (end < 0) {
            end = statistics.length();
        }
        try {
            return Integer.parseInt(statistics.substring(start, end));
        } catch (NumberFormatException invalid) {
            return -1;
        }
    }

    private static String safeServiceReports(Path agentLog) {
        try {
            return Files.readAllLines(agentLog).stream()
                    .filter(line -> line.startsWith("KYBERNETES_AGENT_SERVICE_OBSERVATION "))
                    .limit(8).map(line -> line.substring(0, Math.min(line.length(), 256)))
                    .collect(java.util.stream.Collectors.joining(" | "));
        } catch (IOException unavailable) {
            return "SERVICE_REPORT_DIAGNOSTICS_UNAVAILABLE";
        }
    }

    private static Path repositoryRoot() {
        Path candidate = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (candidate != null) {
            if (Files.isRegularFile(candidate.resolve("pom.xml"))
                    && Files.isDirectory(candidate.resolve("kybernetes/participants/python"))) {
                return candidate;
            }
            candidate = candidate.getParent();
        }
        throw new IllegalStateException("repository root with Python participant was not found");
    }

    /** Keep the participant process with its observation paths for bounded supervision. */
    record PythonParticipantProcess(Process process, Path log) {
    }

    /** Collect termination evidence from the participant independently of control-plane status. */
    record PythonStop(int exitCode, String statuses) {
    }
}