/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObserver;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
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
    void synchronousCallerWaitingForPermitAtShutdownReturnsUnconfirmed() throws Exception {
        CountDownLatch bothCallsAuthorised = new CountDownLatch(2);
        EventDeliveryService delivery = start(operationId -> bothCallsAuthorised.countDown(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(80));
        callers = Executors.newFixedThreadPool(2);

        Future<DeliveryOutcome> active = callers.submit(() -> delivery.forward(event(LogSeverity.ERROR)));
        SentEvent activeSent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(activeSent);
        Future<DeliveryOutcome> waiting = callers.submit(() -> delivery.forward(event(LogSeverity.WARN)));
        assertTrue(bothCallsAuthorised.await(1, TimeUnit.SECONDS));
        assertThrows(TimeoutException.class, () -> waiting.get(40, TimeUnit.MILLISECONDS));

        delivery.close();

        assertEquals(DeliveryOutcome.UNCONFIRMED, active.get(2, TimeUnit.SECONDS));
        assertEquals(DeliveryOutcome.UNCONFIRMED, waiting.get(2, TimeUnit.SECONDS));
    }

    @Test
    void validCorrelatedAcknowledgementDuringShutdownGraceStillCompletesSuccessfully() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofSeconds(2));
        callers = Executors.newFixedThreadPool(2);
        Future<DeliveryOutcome> result = callers.submit(() -> delivery.forward(event(LogSeverity.ERROR)));
        SentEvent sent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(sent);
        CountDownLatch closeInvoked = new CountDownLatch(1);
        AtomicReference<Thread> shutdownThread = new AtomicReference<>();
        Future<?> shutdown = callers.submit(() -> {
            shutdownThread.set(Thread.currentThread());
            closeInvoked.countDown();
            delivery.close();
        });
        assertTrue(closeInvoked.await(1, TimeUnit.SECONDS));
        awaitThreadState(shutdownThread.get(), Thread.State.TIMED_WAITING, Duration.ofSeconds(1));

        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);

        assertEquals(DeliveryOutcome.ACCEPTED, result.get(1, TimeUnit.SECONDS));
        shutdown.get(1, TimeUnit.SECONDS);
    }

    @Test
    void interruptedPermitWaiterReturnsUnconfirmedAndRestoresInterruptionAfterGrace() throws Exception {
        CountDownLatch bothCallsAuthorised = new CountDownLatch(2);
        EventDeliveryService delivery = start(operationId -> bothCallsAuthorised.countDown(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(100));
        callers = Executors.newFixedThreadPool(2);
        Future<DeliveryOutcome> active = callers.submit(() -> delivery.forward(event(LogSeverity.ERROR)));
        assertNotNull(transport.sent.poll(2, TimeUnit.SECONDS));
        AtomicReference<Thread> waitingThread = new AtomicReference<>();
        AtomicBoolean interruptionRestored = new AtomicBoolean();
        Future<DeliveryOutcome> waiting = callers.submit(() -> {
            waitingThread.set(Thread.currentThread());
            DeliveryOutcome outcome = delivery.forward(event(LogSeverity.WARN));
            interruptionRestored.set(Thread.currentThread().isInterrupted());
            return outcome;
        });
        assertTrue(bothCallsAuthorised.await(1, TimeUnit.SECONDS));
        assertThrows(TimeoutException.class, () -> waiting.get(40, TimeUnit.MILLISECONDS));
        waitingThread.get().interrupt();

        delivery.close();

        assertEquals(DeliveryOutcome.UNCONFIRMED, active.get(1, TimeUnit.SECONDS));
        assertEquals(DeliveryOutcome.UNCONFIRMED, waiting.get(1, TimeUnit.SECONDS));
        assertTrue(interruptionRestored.get());
    }

    @Test
    void interruptedOutstandingCallRemainsPendingUntilShutdownGraceExpires() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(100));
        callers = Executors.newSingleThreadExecutor();
        AtomicReference<Thread> callerThread = new AtomicReference<>();
        AtomicBoolean interruptionRestored = new AtomicBoolean();
        Future<DeliveryOutcome> result = callers.submit(() -> {
            callerThread.set(Thread.currentThread());
            DeliveryOutcome outcome = delivery.forward(event(LogSeverity.ERROR));
            interruptionRestored.set(Thread.currentThread().isInterrupted());
            return outcome;
        });
        assertNotNull(transport.sent.poll(2, TimeUnit.SECONDS));
        callerThread.get().interrupt();
        assertThrows(TimeoutException.class, () -> result.get(30, TimeUnit.MILLISECONDS));

        delivery.close();

        assertEquals(DeliveryOutcome.UNCONFIRMED, result.get(1, TimeUnit.SECONDS));
        assertTrue(interruptionRestored.get());
    }

    @Test
    void ordinaryInterruptedWaitContinuesPastGraceLengthUntilCorrelatedAck() throws Exception {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(50));
        callers = Executors.newSingleThreadExecutor();
        AtomicReference<Thread> callerThread = new AtomicReference<>();
        AtomicBoolean interruptionRestored = new AtomicBoolean();
        Future<DeliveryOutcome> result = callers.submit(() -> {
            callerThread.set(Thread.currentThread());
            DeliveryOutcome outcome = delivery.forward(event(LogSeverity.WARN));
            interruptionRestored.set(Thread.currentThread().isInterrupted());
            return outcome;
        });
        SentEvent sent = transport.sent.poll(2, TimeUnit.SECONDS);
        assertNotNull(sent);
        callerThread.get().interrupt();
        assertThrows(TimeoutException.class, () -> result.get(150, TimeUnit.MILLISECONDS));

        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);

        assertEquals(DeliveryOutcome.ACCEPTED, result.get(1, TimeUnit.SECONDS));
        assertTrue(interruptionRestored.get());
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
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
        assertThrows(IllegalArgumentException.class, () -> delivery.forward(restored));
        assertEquals(0, delivery.pendingCount());
        assertEquals(0, transport.sent.size());
    }

    @Test
    void satelliteAdmissionRejectsImplausiblyFutureEventTime() {
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(60));
        LogEvent future = new LogEventFactory(NODE_ID,
                Clock.fixed(Instant.now().plus(Duration.ofDays(2)), ZoneOffset.UTC)).create(LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertThrows(IllegalArgumentException.class, () -> delivery.forward(future));
        assertEquals(0, delivery.pendingCount());
        assertTrue(transport.sent.isEmpty());
    }

    @Test
    void satelliteAdmissionRejectsRestoredClinicalIdentifierBeforeAuthorizationOrTransport() {
        ListBackedAuthoriser authoriser = new ListBackedAuthoriser();
        EventDeliveryService delivery = start(authoriser, 1, 1, Duration.ofMillis(20), Duration.ofMillis(60));
        UUID unsafeEventId = UUID.fromString("00000000-0000-4000-8000-009876543210");
        LogEvent unsafeEvent = LogEventFactory.restoreTrusted(unsafeEventId, NODE_ID, NOW, LogSeverity.INFO,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        IllegalArgumentException eventFailure = assertThrows(IllegalArgumentException.class,
                () -> delivery.forward(unsafeEvent));

        assertFalse(eventFailure.getMessage().contains(unsafeEventId.toString()));
        assertTrue(authoriser.operations.isEmpty());
        assertEquals(0, delivery.pendingCount());
        assertTrue(transport.sent.isEmpty());
    }

    @Test
    void operationalObserverReceivesOnlyTypedOutcomeAndCannotChangeDeliveryResult() throws Exception {
        BlockingQueue<EchoOperationalObservation> observations = new LinkedBlockingQueue<>();
        EventDeliveryService delivery = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(100), observations::add);

        assertEquals(DeliveryOutcome.PENDING, delivery.forward(event(LogSeverity.INFO)));
        assertEquals(new EchoOperationalObservation(EchoOperationalPath.ASYNCHRONOUS_ADMISSION,
                DeliveryOutcome.PENDING), observations.poll(2, TimeUnit.SECONDS));

        callers = Executors.newSingleThreadExecutor();
        Future<DeliveryOutcome> synchronous = callers.submit(() -> delivery.forward(event(LogSeverity.WARN)));
        SentEvent sent = takeDomain(DeliveryDomain.SYNCHRONOUS);
        transport.acknowledge(sent, DeliveryDomain.SYNCHRONOUS, DeliveryDomain.SYNCHRONOUS,
                CENTRAL_ID, CENTRAL_ID);

        assertEquals(DeliveryOutcome.ACCEPTED, synchronous.get(2, TimeUnit.SECONDS));
        assertEquals(new EchoOperationalObservation(EchoOperationalPath.SYNCHRONOUS_DELIVERY,
                DeliveryOutcome.ACCEPTED), observations.poll(2, TimeUnit.SECONDS));

        EchoOperationalObserver failingObserver = observation -> {
            throw new IllegalStateException("observer failure");
        };
        EventDeliveryService withFailure = start(new ListBackedAuthoriser(), 1, 1,
                Duration.ofMillis(20), Duration.ofMillis(100), failingObserver);
        assertEquals(DeliveryOutcome.PENDING, withFailure.forward(event(LogSeverity.INFO)));
        assertEquals(1, withFailure.statistics().operationalObserverFailures());
    }

    private EventDeliveryService start(EchoOperationAuthoriser authoriser,
                                       int syncCapacity, int asyncCapacity, Duration retryInterval,
                                       Duration shutdownGrace) {
        return start(authoriser, syncCapacity, asyncCapacity, retryInterval, shutdownGrace,
                EchoOperationalObserver.NO_OP);
    }

    private EventDeliveryService start(EchoOperationAuthoriser authoriser,
                                       int syncCapacity, int asyncCapacity, Duration retryInterval,
                                       Duration shutdownGrace, EchoOperationalObserver operationalObserver) {
        EventDeliveryService delivery = new EventDeliveryService(new StructuredLogEventValidator(NODE_ID),
                authoriser, transport, Set.of(CENTRAL_ID), syncCapacity, asyncCapacity, retryInterval, shutdownGrace,
                operationalObserver);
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

    private static void awaitThreadState(Thread thread, Thread.State expected, Duration timeout)
            throws InterruptedException, TimeoutException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (thread.getState() == expected) {
                return;
            }
            TimeUnit.MILLISECONDS.sleep(1);
        }
        throw new TimeoutException("shutdown thread did not reach the expected lifecycle state");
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