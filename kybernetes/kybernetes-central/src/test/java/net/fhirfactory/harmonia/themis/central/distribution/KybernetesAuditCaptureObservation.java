/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;
import net.fhirfactory.harmonia.kybernetes.agent.AuditCaptureOutcomeObserver;
import net.fhirfactory.harmonia.kybernetes.agent.launch.KybernetesAgentApplication;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentStatePollResult;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.AgentUpdateResponse;

/** Test-only adapter that reports a recent confirmed fixture capture through the existing Agent evidence route. */
final class KybernetesAuditCaptureObservation {
    private static final Duration MAXIMUM_RECEIPT_AGE = Duration.ofSeconds(8);

    private KybernetesAuditCaptureObservation() {
    }

    /** Binds one configured test member to the current registered Agent and its authenticated HTTPS reporter. */
    static AuditCaptureOutcomeObserver observer(KybernetesAgentApplication.AgentRuntime runtime,
                                                String componentId, String memberId, Clock clock) {
        LongSupplier decisionEpoch = () -> runtime.agent().lastPollResult()
                .filter(AgentStatePollResult::authoritative)
                .map(AgentStatePollResult::controlEpoch).orElse(0L);
        return new AuditCaptureOutcomeObserver(runtime.agent().identity().orElseThrow(), componentId,
                "harmonia-live-test", memberId, clock, Duration.ofSeconds(8), decisionEpoch,
                (identity, registeredComponent, observation) -> runtime.serviceObservationClient()
                        .reportServiceObservation(identity, registeredComponent, observation).status()
                        == AgentUpdateResponse.Status.ACCEPTED);
    }

    /** Reports one newly observed, fresh fixture receipt; absence or staleness remains unresolved, never positive. */
    static String report(AuditCaptureOutcomeObserver observer, Path acknowledgementFile,
                         AtomicReference<String> lastOccurrenceId, Clock clock) {
        Receipt receipt = latestConfirmed(acknowledgementFile);
        if (receipt == null) {
            return "AUDIT_CAPTURE=UNRESOLVED reason=NO_CONFIRMED_RECEIPT";
        }
        if (receipt.occurrenceId().equals(lastOccurrenceId.get())) {
            return "AUDIT_CAPTURE=UNRESOLVED reason=NO_NEW_RECEIPT";
        }
        Instant now = clock.instant();
        Duration age = Duration.between(receipt.observedAt(), now);
        if (age.isNegative() || age.compareTo(MAXIMUM_RECEIPT_AGE) > 0) {
            return "AUDIT_CAPTURE=UNRESOLVED reason=RECEIPT_STALE";
        }
        boolean captured = observer.capture(() -> true);
        if (captured && observer.lastObservationAccepted()) {
            lastOccurrenceId.set(receipt.occurrenceId());
            return "AUDIT_CAPTURE=ACCEPTED occurrenceId=" + receipt.occurrenceId();
        }
        return "AUDIT_CAPTURE=UNRESOLVED reason=OBSERVATION_NOT_ACCEPTED";
    }

    private static Receipt latestConfirmed(Path acknowledgementFile) {
        if (!Files.isRegularFile(acknowledgementFile)) {
            return null;
        }
        try {
            return Files.readAllLines(acknowledgementFile).stream()
                    .filter(line -> line.startsWith("CONFIRMED "))
                    .map(KybernetesAuditCaptureObservation::parse)
                    .filter(receipt -> receipt != null)
                    .max((left, right) -> left.observedAt().compareTo(right.observedAt())).orElse(null);
        } catch (IOException unavailable) {
            return null;
        }
    }

    private static Receipt parse(String line) {
        try {
            return new Receipt(field(line, "occurrenceId"), Instant.parse(field(line, "observedAt")));
        } catch (RuntimeException malformed) {
            return null;
        }
    }

    private static String field(String line, String name) {
        String prefix = name + "=";
        for (String token : line.split(" ")) {
            if (token.startsWith(prefix)) {
                return token.substring(prefix.length());
            }
        }
        throw new IllegalArgumentException("capture receipt field is absent");
    }

    private record Receipt(String occurrenceId, Instant observedAt) {
    }
}