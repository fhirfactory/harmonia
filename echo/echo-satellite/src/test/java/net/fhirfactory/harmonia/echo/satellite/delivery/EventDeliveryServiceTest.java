/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.satellite.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationAuthoriser;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.satellite.privacy.StructuredLogEventValidator;
import net.fhirfactory.harmonia.echo.satellite.transport.EventTransport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tests bounded admission, strict ACK correlation, domain isolation, authorization and shutdown uncertainty. */
class EventDeliveryServiceTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final TestTransport transport = new TestTransport();
    private final AtomicReference<EventDeliveryService> service = new AtomicReference<>();
    private ExecutorService callers;

    @AfterEach
    void tearDown() {
        transport.acknowledgeAll();
        EventDeliveryService current = service.getAndSet(null);
        if (current != null) {
            current.close();
        }
        if (callers != null) {
            callers.shutdownNow();
        }
    }

    @Test
    void synchronousCallWaitsForExactAcknowledgementFromAnAllowlistedCentral() throws Exception {
        ListBackedAuthoriser authoriser = new ListBackedAuthoriser();
        EventDeliveryService delivery = start(authoriser, 1, 1, Duration.ofMillis(20), Duration.ofMillis(100));
        callers = Executors.newSingleThreadExecutor();
        LogEvent event = event(LogSeverity.ERROR);

        Future<DeliveryOutcome> result = callers.submit(() -> delivery.forward(event));
        SentEvent sent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(sent);

        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        transport.acknowledge(sent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        transport.acknowledge(UUID.randomUUID(), sent, DeliveryDomain.SYNCHRONOUS,
                DeliveryDomain.SYNCHRONOUS, CENTRAL_ID, CENTRAL_ID);
        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                UUID.randomUUID(), UUID.randomUUID());
        assertThrows(TimeoutException.class, () -> result.get(40, TimeUnit.MILLISECONDS));

        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        assertEquals(DeliveryOutcome.ACCEPTED, result.get(2, TimeUnit.SECONDS));
        assertEquals(0, delivery.pendingCount());
        assertEquals("echoSyncAdmission", authoriser.operations.getFirst());
    }

    @Test
    void asyncCapacityBackpressuresItsOwnDomainWithoutStarvingSync() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(100));
        callers = Executors.newFixedThreadPool(2);
        LogEvent firstAsync = event(LogSeverity.INFO);
        assertEquals(DeliveryOutcome.PENDING, delivery.forward(firstAsync));
        SentEvent firstSent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(firstSent);

        Future<DeliveryOutcome> secondAsync = callers.submit(() -> delivery.forward(event(LogSeverity.DEBUG)));
        assertThrows(TimeoutException.class, () -> secondAsync.get(40, TimeUnit.MILLISECONDS));
        LogEvent synchronousEvent = event(LogSeverity.WARN);
        Future<DeliveryOutcome> synchronous = callers.submit(() -> delivery.forward(synchronousEvent));
        SentEvent synchronousSent = takeDomain(DeliveryDomain.SYNCHRONOUS);
        transport.acknowledge(synchronousSent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        assertEquals(DeliveryOutcome.ACCEPTED, synchronous.get(2, TimeUnit.SECONDS));

        transport.acknowledge(firstSent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        assertEquals(DeliveryOutcome.PENDING, secondAsync.get(2, TimeUnit.SECONDS));
        SentEvent secondSent = takeEventNot(firstSent.event.eventId());
        transport.acknowledge(secondSent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        assertEquals(0, delivery.pendingCount());
    }

    @Test
    void shutdownExpiryReturnsUnconfirmedAndNeverInventsAcceptance() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(60));
        callers = Executors.newSingleThreadExecutor();
        Future<DeliveryOutcome> result = callers.submit(() -> delivery.forward(event(LogSeverity.ERROR)));
        assertNotNull(transport.sent.poll(2, TimeUnit.SECONDS));

        delivery.close();

        assertEquals(DeliveryOutcome.UNCONFIRMED, result.get(2, TimeUnit.SECONDS));
        assertEquals(1, delivery.statistics().shutdownUnconfirmed());
        assertEquals(0, delivery.pendingCount());
    }

    @Test
    void orderlyShutdownWaitsForAcknowledgementOfAdmittedAsyncEvents() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(60));
        LogEvent event = event(LogSeverity.INFO);
        assertEquals(DeliveryOutcome.PENDING, delivery.forward(event));
        SentEvent sent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(sent);
        callers = Executors.newSingleThreadExecutor();

        Future<?> shutdown = callers.submit(delivery::close);

        assertThrows(TimeoutException.class, () -> shutdown.get(40, TimeUnit.MILLISECONDS));
        assertEquals(1, delivery.pendingCount());
        transport.acknowledge(sent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        shutdown.get(2, TimeUnit.SECONDS);
        assertEquals(0, delivery.pendingCount());
    }

    @Test
    void lateSyncAcknowledgementCannotRewriteExpiryWhileAsyncWorkDrains() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(60));
        LogEvent asynchronousEvent = event(LogSeverity.INFO);
        assertEquals(DeliveryOutcome.PENDING, delivery.forward(asynchronousEvent));
        SentEvent asynchronousSent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(asynchronousSent);
        callers = Executors.newFixedThreadPool(2);
        LogEvent synchronousEvent = event(LogSeverity.ERROR);
        Future<DeliveryOutcome> synchronous = callers.submit(() -> delivery.forward(synchronousEvent));
        SentEvent synchronousSent = takeDomain(DeliveryDomain.SYNCHRONOUS);
        Future<?> shutdown = callers.submit(delivery::close);

        assertEquals(DeliveryOutcome.UNCONFIRMED, synchronous.get(2, TimeUnit.SECONDS));
        transport.acknowledge(synchronousSent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        assertEquals(DeliveryOutcome.UNCONFIRMED, synchronous.get(2, TimeUnit.SECONDS));
        assertFalse(shutdown.isDone());

        transport.acknowledge(asynchronousSent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);
        shutdown.get(2, TimeUnit.SECONDS);
        assertEquals(0, delivery.pendingCount());
    }

    @Test
    void rechecksThemisAfterBackpressureBeforeAdmittingAnEvent() throws Exception {
        AtomicInteger evaluations = new AtomicInteger();
        CountDownLatch secondInitialEvaluation = new CountDownLatch(1);
        EventDeliveryService delivery = start(operationId -> {
            int evaluation = evaluations.incrementAndGet();
            if (evaluation == 2) {
                secondInitialEvaluation.countDown();
            }
            if (evaluation == 3) {
                throw new EchoOperationDeniedException();
            }
        }, 1, 1, Duration.ofMillis(20), Duration.ofMillis(100));
        callers = Executors.newSingleThreadExecutor();
        LogEvent first = event(LogSeverity.INFO);
        LogEvent secondEvent = event(LogSeverity.INFO);
        assertEquals(DeliveryOutcome.PENDING, delivery.forward(first));
        SentEvent firstSent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(firstSent);

        Future<DeliveryOutcome> second = callers.submit(() -> delivery.forward(secondEvent));
        if (!secondInitialEvaluation.await(1, TimeUnit.SECONDS)) {
            throw new TimeoutException("second operation did not reach Themis before backpressure");
        }
        assertThrows(TimeoutException.class, () -> second.get(40, TimeUnit.MILLISECONDS));
        transport.acknowledge(firstSent, DeliveryDomain.ASYNCHRONOUS, DeliveryDomain.ASYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);

        ExecutionException failure = assertThrows(ExecutionException.class, () -> second.get(2, TimeUnit.SECONDS));
        assertEquals(EchoOperationDeniedException.class, failure.getCause().getClass());
        assertEquals(0, delivery.pendingCount());
        assertFalse(transport.sent.stream().anyMatch(sent -> sent.event.eventId().equals(secondEvent.eventId())));
    }

    @Test
    void deniedThemisOperationAndForeignOriginNeverEnterTransport() {
        EventDeliveryService delivery = start(operationId -> {
            throw new EchoOperationDeniedException();
        }, 1, 1, Duration.ofMillis(20), Duration.ofMillis(60));

        assertThrows(EchoOperationDeniedException.class, () -> delivery.forward(event(LogSeverity.INFO)));
        assertThrows(IllegalArgumentException.class,
                () -> delivery.forward(event(LogSeverity.INFO, UUID.randomUUID())));
        LogEvent restored = LogEventFactory.restoreTrusted(UUID.randomUUID(), NODE_ID, NOW, LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT,
                UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> delivery.forward(restored));
        assertEquals(0, delivery.pendingCount());
        assertEquals(0, transport.sent.size());
    }

    private EventDeliveryService start(EchoOperationAuthoriser authoriser,
                                       int syncCapacity, int asyncCapacity, Duration retryInterval,
                                       Duration shutdownGrace) {
        EventDeliveryService delivery = new EventDeliveryService(new StructuredLogEventValidator(NODE_ID),
                authoriser, transport, Set.of(CENTRAL_ID), syncCapacity, asyncCapacity, retryInterval, shutdownGrace);
        service.set(delivery);
        delivery.start();
        return delivery;
    }

    private static LogEvent event(LogSeverity severity) {
        return event(severity, NODE_ID);
    }

    private static LogEvent event(LogSeverity severity, UUID originatingNodeId) {
        return new LogEventFactory(originatingNodeId,
                Clock.fixed(NOW, ZoneOffset.UTC)).create(severity, LogComponent.APPLICATION,
                LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private SentEvent takeDomain(DeliveryDomain domain) throws InterruptedException, TimeoutException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            SentEvent sent = transport.sent.poll(50, TimeUnit.MILLISECONDS);
            if (sent != null && sent.domain == domain) {
                return sent;
            }
        }
        throw new TimeoutException("expected delivery domain was not sent");
    }

    private SentEvent takeEventNot(UUID firstEventId) throws InterruptedException, TimeoutException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            SentEvent sent = transport.sent.poll(50, TimeUnit.MILLISECONDS);
            if (sent != null && !sent.event.eventId().equals(firstEventId)) {
                return sent;
            }
        }
        throw new TimeoutException("second async event was not sent");
    }

    private static final class TestTransport implements EventTransport {
        private final BlockingQueue<SentEvent> sent = new LinkedBlockingQueue<>();
        private final ConcurrentMap<UUID, SentEvent> outstanding = new ConcurrentHashMap<>();
        private volatile AcknowledgementListener listener;

        @Override
        public void start(AcknowledgementListener acknowledgementListener) {
            listener = acknowledgementListener;
        }

        @Override
        public void send(DeliveryDomain domain, LogEvent event) {
            SentEvent sentEvent = new SentEvent(domain, event);
            outstanding.put(event.eventId(), sentEvent);
            sent.add(sentEvent);
        }

        @Override
        public void close() {
            listener = null;
            outstanding.clear();
        }

        private void acknowledge(SentEvent sentEvent, DeliveryDomain receivedOn, DeliveryDomain acknowledgementDomain,
                                 UUID centralId, UUID transportIdentity) {
            acknowledge(sentEvent.event.eventId(), sentEvent, receivedOn, acknowledgementDomain,
                    centralId, transportIdentity);
        }

        private void acknowledge(UUID acknowledgementEventId, SentEvent sentEvent, DeliveryDomain receivedOn,
                                 DeliveryDomain acknowledgementDomain, UUID centralId, UUID transportIdentity) {
            AcknowledgementListener current = listener;
            if (current == null) {
                return;
            }
            current.onAcknowledgement(receivedOn, new ApplicationAcknowledgement(acknowledgementEventId,
                    acknowledgementDomain, centralId, NOW, DeliveryOutcome.ACCEPTED), transportIdentity);
            if (acknowledgementEventId.equals(sentEvent.event.eventId()) && receivedOn == sentEvent.domain
                    && acknowledgementDomain == sentEvent.domain
                    && CENTRAL_ID.equals(centralId) && CENTRAL_ID.equals(transportIdentity)) {
                outstanding.remove(sentEvent.event.eventId(), sentEvent);
            }
        }

        private void acknowledgeAll() {
            outstanding.values().forEach(sentEvent -> acknowledge(sentEvent, sentEvent.domain, sentEvent.domain,
                    CENTRAL_ID, CENTRAL_ID));
        }
    }

    private static final class ListBackedAuthoriser implements EchoOperationAuthoriser {
        private final java.util.concurrent.CopyOnWriteArrayList<String> operations =
                new java.util.concurrent.CopyOnWriteArrayList<>();

        @Override
        public void requirePermit(String operationId) {
            operations.add(operationId);
        }
    }

    private record SentEvent(DeliveryDomain domain, LogEvent event) {
    }
}