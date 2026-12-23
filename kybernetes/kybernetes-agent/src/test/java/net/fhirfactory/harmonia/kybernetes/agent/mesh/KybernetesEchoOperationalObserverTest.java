/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Payload-free Echo outcome mapping and bounded observer failure tests. */
class KybernetesEchoOperationalObserverTest {
    private static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 persistence commit and rollback remain distinct")
    void persistenceOutcomesMapOnlyCommitToFunctionalEvidence() throws Exception {
        List<ServiceMemberObservation> reports = new CopyOnWriteArrayList<>();
        CountDownLatch delivered = new CountDownLatch(1);
        KybernetesEchoOperationalObserver observer = observer((identity, componentId, observation) -> {
            reports.add(observation);
            delivered.countDown();
            return KybernetesEchoOperationalObserver.ReportResult.ACCEPTED;
        });
        try {
            observer.observe(new EchoOperationalObservation(EchoOperationalPath.PERSISTENCE,
                    DeliveryOutcome.COMMITTED));
            assertTrue(delivered.await(2, TimeUnit.SECONDS));
            observer.observe(new EchoOperationalObservation(EchoOperationalPath.PERSISTENCE,
                    DeliveryOutcome.ROLLED_BACK));
            long secondDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (reports.size() < 2 && System.nanoTime() < secondDeadline) {
                Thread.sleep(5);
            }

            assertEquals(2, reports.size());
            assertTrue(reports.getFirst().functional());
            assertFalse(reports.getLast().functional());
            assertTrue(reports.stream().allMatch(report ->
                    report.evidenceType() == ServiceEvidenceType.ECHO_PERSISTENCE_COMMIT));
        } finally {
            observer.close();
        }
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 asynchronous admission is not delivery evidence")
    void pendingAsyncAdmissionDoesNotReportFunctionalDelivery() throws Exception {
        List<ServiceMemberObservation> reports = new CopyOnWriteArrayList<>();
        CountDownLatch delivered = new CountDownLatch(1);
        KybernetesEchoOperationalObserver observer = observer((identity, componentId, observation) -> {
            reports.add(observation);
            delivered.countDown();
            return KybernetesEchoOperationalObserver.ReportResult.ACCEPTED;
        });
        try {
            observer.observe(new EchoOperationalObservation(EchoOperationalPath.ASYNCHRONOUS_ADMISSION,
                    DeliveryOutcome.PENDING));

            assertTrue(delivered.await(2, TimeUnit.SECONDS));
            assertEquals(1, reports.size());
            assertFalse(reports.getFirst().functional());
        } finally {
            observer.close();
        }
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 adapter rejection is observable and does not include Echo payload")
    void rejectedReportIncrementsOnlyBoundedCounter() throws Exception {
        KybernetesEchoOperationalObserver observer = observer((identity, componentId, observation) ->
                KybernetesEchoOperationalObserver.ReportResult.REJECTED);
        try {
            observer.observe(new EchoOperationalObservation(EchoOperationalPath.SYNCHRONOUS_DELIVERY,
                    DeliveryOutcome.UNCONFIRMED));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (observer.statistics().rejected() == 0 && System.nanoTime() < deadline) {
                Thread.sleep(5);
            }

            assertEquals(1, observer.statistics().rejected());
            assertEquals(0, observer.statistics().failures());
        } finally {
            observer.close();
        }
    }

    @Test
    @DisplayName("KYBERNETES-SERVICE-0001 unresolved service reports retry while evidence remains current")
    void unresolvedReportRetriesBeforeEvidenceExpires() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        KybernetesEchoOperationalObserver observer = observer((identity, componentId, observation) ->
                attempts.incrementAndGet() == 1 ? KybernetesEchoOperationalObserver.ReportResult.UNRESOLVED
                        : KybernetesEchoOperationalObserver.ReportResult.ACCEPTED);
        try {
            observer.observe(new EchoOperationalObservation(EchoOperationalPath.SYNCHRONOUS_DELIVERY,
                    DeliveryOutcome.ACCEPTED));
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (observer.statistics().accepted() == 0 && System.nanoTime() < deadline) {
                Thread.sleep(5);
            }

            assertEquals(2, attempts.get());
            assertEquals(1, observer.statistics().accepted());
            assertEquals(1, observer.statistics().unresolved());
            assertEquals(0, observer.statistics().rejected());
            assertEquals(0, observer.statistics().failures());
        } finally {
            observer.close();
        }
    }


    private static KybernetesEchoOperationalObserver observer(
            KybernetesEchoOperationalObserver.ObservationReporter reporter) {
        var mappings = new EnumMap<EchoOperationalPath, KybernetesEchoOperationalObserver.EvidenceDescriptor>(
                EchoOperationalPath.class);
        mappings.put(EchoOperationalPath.PERSISTENCE,
                new KybernetesEchoOperationalObserver.EvidenceDescriptor("echo-persistence", "log-central-a",
                        ServiceEvidenceType.ECHO_PERSISTENCE_COMMIT));
        mappings.put(EchoOperationalPath.SYNCHRONOUS_DELIVERY,
                new KybernetesEchoOperationalObserver.EvidenceDescriptor("echo-sync", "satellite-a",
                        ServiceEvidenceType.ECHO_SYNC_ACK));
        mappings.put(EchoOperationalPath.ASYNCHRONOUS_ADMISSION,
                new KybernetesEchoOperationalObserver.EvidenceDescriptor("echo-async", "satellite-a",
                        ServiceEvidenceType.ECHO_ASYNC_ADMISSION));
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Echo"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174987")), 1);
        return new KybernetesEchoOperationalObserver("echo-central", "Harmonia", () -> identity, reporter,
                mappings, Duration.ofSeconds(5), 4, Clock.fixed(NOW, ZoneOffset.UTC));
    }
}