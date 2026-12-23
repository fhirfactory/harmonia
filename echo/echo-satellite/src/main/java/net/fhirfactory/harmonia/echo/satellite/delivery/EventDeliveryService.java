/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.delivery;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObserver;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationAuthoriser;
import net.fhirfactory.harmonia.echo.api.security.EchoOperationDeniedException;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.satellite.logging.LogEventForwarder;
import net.fhirfactory.harmonia.echo.satellite.transport.EventTransport;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;

/**
 * Bounded satellite admission and ACK gate. Async calls return only after local capacity admission; sync calls block
 * until an event-correlated ACK from an allowlisted Central, or return UNCONFIRMED after configured orderly shutdown.
 */
public final class EventDeliveryService implements LogEventForwarder, AutoCloseable {
    private static final long MAX_CAPACITY = 65_536;
    private final LogEventValidator validator;
    private final EchoOperationAuthoriser authoriser;
    private final EventTransport transport;
    private final Set<UUID> centralNodeIds;
    private final Semaphore synchronousPermits;
    private final Semaphore asynchronousPermits;
    private final Duration retryInterval;
    private final Duration shutdownGrace;
    private final EchoOperationalObserver operationalObserver;
    private final ConcurrentMap<UUID, PendingEvent> pending = new ConcurrentHashMap<>();
    private final Object pendingMonitor = new Object();
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closing = new AtomicBoolean();
    private volatile long synchronousShutdownDeadlineNanos;
    private final AtomicLong transmissionFailures = new AtomicLong();
    private final AtomicLong shutdownUnconfirmed = new AtomicLong();
    private final AtomicLong operationalObserverFailures = new AtomicLong();
    private final ScheduledExecutorService retryScheduler;
    private final ThreadPoolExecutor sendWorkers;

    /**
     * Configures independent bounded domains, explicit Central identities and bounded retry/shutdown intervals.
     *
     * @param validator independent satellite-admission privacy validator
     * @param authoriser existing Themis operation gate
     * @param transport protected dual-domain sender
     * @param centralNodeIds eligible Central UUIDv4 identities independently allowlisted after signed-ACK verification
     * @param synchronousCapacity maximum simultaneously retained synchronous events
     * @param asynchronousCapacity maximum simultaneously retained async queued/in-flight events
     * @param retryInterval retry scheduling interval for unacknowledged sends
     * @param shutdownGrace maximum wait before outstanding events become explicitly UNCONFIRMED
     * @throws IllegalArgumentException if any bound, identity set or interval is invalid
     */
    public EventDeliveryService(LogEventValidator validator, EchoOperationAuthoriser authoriser,
                                EventTransport transport, Set<UUID> centralNodeIds,
                                int synchronousCapacity, int asynchronousCapacity,
                                Duration retryInterval, Duration shutdownGrace) {
        this(validator, authoriser, transport, centralNodeIds, synchronousCapacity, asynchronousCapacity,
                retryInterval, shutdownGrace, EchoOperationalObserver.NO_OP);
    }

    /** Configures bounded delivery with a payload-free observer for established outcomes. */
    public EventDeliveryService(LogEventValidator validator, EchoOperationAuthoriser authoriser,
                                EventTransport transport, Set<UUID> centralNodeIds,
                                int synchronousCapacity, int asynchronousCapacity,
                                Duration retryInterval, Duration shutdownGrace,
                                EchoOperationalObserver operationalObserver) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.authoriser = Objects.requireNonNull(authoriser, "authoriser");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.centralNodeIds = Set.copyOf(Objects.requireNonNull(centralNodeIds, "centralNodeIds"));
        this.operationalObserver = Objects.requireNonNull(operationalObserver, "operationalObserver");
        this.retryInterval = positiveDuration(retryInterval, "retryInterval");
        this.shutdownGrace = positiveDuration(shutdownGrace, "shutdownGrace");
        validateCapacity(synchronousCapacity, "synchronousCapacity");
        validateCapacity(asynchronousCapacity, "asynchronousCapacity");
        if (synchronousCapacity + (long) asynchronousCapacity > MAX_CAPACITY || this.centralNodeIds.isEmpty()
                || this.centralNodeIds.stream().anyMatch(nodeId -> nodeId == null || nodeId.version() != 4)) {
            throw new IllegalArgumentException("Echo capacity or authenticated Central identity set is invalid");
        }
        this.synchronousPermits = new Semaphore(synchronousCapacity, true);
        this.asynchronousPermits = new Semaphore(asynchronousCapacity, true);
        int sendQueueCapacity = synchronousCapacity + asynchronousCapacity;
        this.retryScheduler = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(
                daemonFactory("harmonia-echo-retry"));
        this.sendWorkers = new ThreadPoolExecutor(2, 2, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(sendQueueCapacity), daemonFactory("harmonia-echo-send"),
                new ThreadPoolExecutor.AbortPolicy());
    }

    /** Starts secured channels and bounded retry scheduling once; failure remains a fail-closed startup error. */
    public synchronized void start() {
        if (started.get() || closing.get()) {
            throw new IllegalStateException("Echo delivery service is already started or closing");
        }
        try {
            transport.start(this::receiveAcknowledgement);
            retryScheduler.scheduleWithFixedDelay(this::retryPending, retryInterval.toMillis(),
                    retryInterval.toMillis(), TimeUnit.MILLISECONDS);
            started.set(true);
        } catch (RuntimeException unavailable) {
            transport.close();
            retryScheduler.shutdownNow();
            sendWorkers.shutdownNow();
            closing.set(true);
            throw new IllegalStateException("Echo protected transport could not be started");
        }
    }

    /**
     * Validates, authorises, retains and routes one event according to its fixed severity mapping.
     *
     * @param event source-constructed structured event
     * @return PENDING after asynchronous local admission, or ACCEPTED only after a correlated synchronous ACK
     * @throws EchoOperationDeniedException if Themis cannot establish the domain operation permit
     * @throws IllegalArgumentException if the satellite boundary rejects the event
     * @throws IllegalStateException if the service is not accepting events
     */
    @Override
    public DeliveryOutcome forward(LogEvent event) {
        Objects.requireNonNull(event, "event");
        if (!started.get() || closing.get()) {
            throw new IllegalStateException("Echo delivery service is not accepting events");
        }
        requireSafeEvent(event);
        DeliveryDomain domain = event.severity().deliveryDomain();
        String operationId = domain == DeliveryDomain.SYNCHRONOUS
                ? AuthorisationDictionary.ECHO_SYNC_ADMISSION_OPERATION
                : AuthorisationDictionary.ECHO_ASYNC_ADMISSION_OPERATION;
        authoriser.requirePermit(operationId);

        Semaphore permits = domain == DeliveryDomain.SYNCHRONOUS ? synchronousPermits : asynchronousPermits;
        Acquisition acquisition = acquire(permits, domain);
        if (!acquisition.acquired()) {
            shutdownUnconfirmed.incrementAndGet();
            if (acquisition.interrupted()) {
                Thread.currentThread().interrupt();
            }
            return reportOutcome(domain, DeliveryOutcome.UNCONFIRMED);
        }
        boolean interrupted = acquisition.interrupted();
        boolean ownershipTransferred = false;
        boolean permitReleased = false;
        try {
            if (closing.get()) {
                if (domain == DeliveryDomain.SYNCHRONOUS) {
                    permits.release();
                    permitReleased = true;
                    interrupted |= awaitShutdownDeadline();
                    shutdownUnconfirmed.incrementAndGet();
                    return reportOutcome(domain, DeliveryOutcome.UNCONFIRMED);
                }
                throw new IllegalStateException("Echo delivery service began shutdown before local admission");
            }
            if (acquisition.waited()) {
                authoriser.requirePermit(operationId);
            }
            PendingEvent candidate = new PendingEvent(event, domain);
            boolean admitted;
            synchronized (pendingMonitor) {
                admitted = !closing.get();
                if (admitted && pending.putIfAbsent(event.eventId(), candidate) != null) {
                    throw new IllegalArgumentException("Echo event identity is already pending");
                }
                ownershipTransferred = admitted;
            }
            if (!admitted) {
                if (domain == DeliveryDomain.SYNCHRONOUS) {
                    permits.release();
                    permitReleased = true;
                    interrupted |= awaitShutdownDeadline();
                    shutdownUnconfirmed.incrementAndGet();
                    return reportOutcome(domain, DeliveryOutcome.UNCONFIRMED);
                }
                throw new IllegalStateException("Echo delivery service began shutdown before local admission");
            }
            dispatch(candidate);
            if (domain == DeliveryDomain.ASYNCHRONOUS) {
                return reportOutcome(domain, DeliveryOutcome.PENDING);
            }
            return reportOutcome(domain, awaitAcknowledgement(candidate, interrupted));
        } finally {
            if (!ownershipTransferred && !permitReleased) {
                permits.release();
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Reports currently retained work; accepted ACKs and shutdown results are removed from bounded capacity. */
    public int pendingCount() {
        return pending.size();
    }

    /** Reports bounded operational counters without exposing event fields or exception details. */
    public DeliveryStatistics statistics() {
        return new DeliveryStatistics(pending.size(), transmissionFailures.get(), shutdownUnconfirmed.get(),
                synchronousPermits.availablePermits(), asynchronousPermits.availablePermits(),
                operationalObserverFailures.get());
    }

    private DeliveryOutcome reportOutcome(DeliveryDomain domain, DeliveryOutcome outcome) {
        EchoOperationalPath path = domain == DeliveryDomain.SYNCHRONOUS
                ? EchoOperationalPath.SYNCHRONOUS_DELIVERY : EchoOperationalPath.ASYNCHRONOUS_ADMISSION;
        try {
            operationalObserver.observe(new EchoOperationalObservation(path, outcome));
        } catch (RuntimeException unavailable) {
            operationalObserverFailures.incrementAndGet();
        }
        return outcome;
    }

    /**
     * Begins orderly shutdown. The bounded grace applies only to synchronous calls; already-admitted asynchronous
     * events remain owned and retried until valid ACK. Shutdown can therefore wait for asynchronous recovery.
     */
    @Override
    public void close() {
        long deadline;
        synchronized (pendingMonitor) {
            if (closing.get()) {
                return;
            }
            deadline = System.nanoTime() + shutdownGrace.toNanos();
            synchronousShutdownDeadlineNanos = deadline;
            closing.set(true);
        }
        boolean interrupted = false;
        synchronized (pendingMonitor) {
            while (hasPendingDomain(DeliveryDomain.SYNCHRONOUS)) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    break;
                }
                try {
                    TimeUnit.NANOSECONDS.timedWait(pendingMonitor, remaining);
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
        }
        pending.values().stream()
                .filter(event -> event.domain == DeliveryDomain.SYNCHRONOUS)
                .toList()
                .forEach(event -> complete(event, DeliveryOutcome.UNCONFIRMED));
        synchronized (pendingMonitor) {
            while (hasPendingDomain(DeliveryDomain.ASYNCHRONOUS)) {
                try {
                    pendingMonitor.wait();
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
        }
        retryScheduler.shutdownNow();
        sendWorkers.shutdownNow();
        try {
            transport.close();
        } catch (RuntimeException unavailable) {
            transmissionFailures.incrementAndGet();
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void requireSafeEvent(LogEvent event) {
        PrivacyValidation validation;
        try {
            validation = validator.validate(event);
        } catch (RuntimeException unavailable) {
            throw new IllegalArgumentException("Echo satellite privacy validation was unavailable");
        }
        if (validation == null || !validation.safe()) {
            throw new IllegalArgumentException("Echo satellite privacy validation rejected the event");
        }
        if (!event.sourceCreated()) {
            throw new IllegalArgumentException("satellite admission requires a source-factory LogEvent");
        }
    }

    private DeliveryOutcome awaitAcknowledgement(PendingEvent event, boolean interruptedBeforeWait) {
        boolean interrupted = interruptedBeforeWait;
        try {
            while (true) {
                try {
                    return event.synchronousResult.get();
                } catch (InterruptedException stopped) {
                    interrupted = true;
                } catch (ExecutionException unavailable) {
                    return DeliveryOutcome.UNCONFIRMED;
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void receiveAcknowledgement(DeliveryDomain receivedOn,
                                        net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement ack,
                                        UUID authenticatedCentralNodeId) {
        if (receivedOn == null || ack == null || authenticatedCentralNodeId == null
                || ack.domain() != receivedOn
                || !centralNodeIds.contains(authenticatedCentralNodeId)
                || !authenticatedCentralNodeId.equals(ack.receiverNodeId())
                || ack.outcome() != DeliveryOutcome.ACCEPTED) {
            return;
        }
        synchronized (pendingMonitor) {
            PendingEvent event = pending.get(ack.eventId());
            if (event == null || event.domain != receivedOn) {
                return;
            }
            if (event.domain == DeliveryDomain.SYNCHRONOUS && closing.get()
                    && System.nanoTime() >= synchronousShutdownDeadlineNanos) {
                complete(event, DeliveryOutcome.UNCONFIRMED);
                return;
            }
            complete(event, DeliveryOutcome.ACCEPTED);
        }
    }

    private void complete(PendingEvent event, DeliveryOutcome outcome) {
        if (!event.completed.compareAndSet(false, true)) {
            return;
        }
        pending.remove(event.event.eventId(), event);
        if (event.domain == DeliveryDomain.SYNCHRONOUS) {
            event.synchronousResult.complete(outcome);
        }
        (event.domain == DeliveryDomain.SYNCHRONOUS ? synchronousPermits : asynchronousPermits).release();
        if (outcome == DeliveryOutcome.UNCONFIRMED) {
            shutdownUnconfirmed.incrementAndGet();
        }
        synchronized (pendingMonitor) {
            pendingMonitor.notifyAll();
        }
    }

    private void retryPending() {
        pending.values().forEach(this::dispatch);
    }

    private boolean hasPendingDomain(DeliveryDomain domain) {
        return pending.values().stream().anyMatch(event -> event.domain == domain);
    }

    private void dispatch(PendingEvent event) {
        if (event.completed.get() || !event.sending.compareAndSet(false, true)) {
            return;
        }
        try {
            sendWorkers.execute(() -> {
                try {
                    transport.send(event.domain, event.event);
                } catch (RuntimeException unavailable) {
                    transmissionFailures.incrementAndGet();
                } finally {
                    event.sending.set(false);
                }
            });
        } catch (RejectedExecutionException saturated) {
            event.sending.set(false);
            transmissionFailures.incrementAndGet();
        }
    }

    private Acquisition acquire(Semaphore permits, DeliveryDomain domain) {
        boolean interrupted = false;
        boolean waited = false;
        try {
            if (permits.tryAcquire(0, TimeUnit.NANOSECONDS)) {
                return new Acquisition(false, false, true);
            }
        } catch (InterruptedException stopped) {
            interrupted = true;
        }
        while (true) {
            long waitNanos = TimeUnit.MILLISECONDS.toNanos(25);
            if (domain == DeliveryDomain.SYNCHRONOUS && closing.get()) {
                long remaining = synchronousShutdownDeadlineNanos - System.nanoTime();
                if (remaining <= 0) {
                    return new Acquisition(waited, interrupted, false);
                }
                waitNanos = Math.min(waitNanos, remaining);
            }
            try {
                if (permits.tryAcquire(waitNanos, TimeUnit.NANOSECONDS)) {
                    return new Acquisition(true, interrupted, true);
                }
                waited = true;
            } catch (InterruptedException stopped) {
                interrupted = true;
            }
        }
    }

    private boolean awaitShutdownDeadline() {
        boolean interrupted = false;
        while (true) {
            long remaining = synchronousShutdownDeadlineNanos - System.nanoTime();
            if (remaining <= 0) {
                return interrupted;
            }
            try {
                TimeUnit.NANOSECONDS.sleep(remaining);
            } catch (InterruptedException stopped) {
                interrupted = true;
            }
        }
    }

    private static Duration positiveDuration(Duration value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isZero() || value.isNegative() || value.toMillis() == 0) {
            throw new IllegalArgumentException(field + " must be at least one millisecond");
        }
        return value;
    }

    private static void validateCapacity(int value, String field) {
        if (value < 1 || value > MAX_CAPACITY) {
            throw new IllegalArgumentException(field + " is outside the configured bounded range");
        }
    }

    private static ThreadFactory daemonFactory(String prefix) {
        AtomicInteger sequence = new AtomicInteger();
        return runnable -> {
            Thread thread = new Thread(runnable, prefix + "-" + sequence.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
    }

    /** Bounded operational counters and capacity observations; no event or exception payload is retained. */
    public record DeliveryStatistics(int pendingEvents, long transmissionFailures, long shutdownUnconfirmed,
                                     int synchronousPermitsAvailable, int asynchronousPermitsAvailable,
                                     long operationalObserverFailures) {
    }

    private record Acquisition(boolean waited, boolean interrupted, boolean acquired) {
    }

    private static final class PendingEvent {
        private final LogEvent event;
        private final DeliveryDomain domain;
        private final CompletableFuture<DeliveryOutcome> synchronousResult;
        private final AtomicBoolean sending = new AtomicBoolean();
        private final AtomicBoolean completed = new AtomicBoolean();

        private PendingEvent(LogEvent event, DeliveryDomain domain) {
            this.event = event;
            this.domain = domain;
            this.synchronousResult = domain == DeliveryDomain.SYNCHRONOUS ? new CompletableFuture<>() : null;
        }
    }
}