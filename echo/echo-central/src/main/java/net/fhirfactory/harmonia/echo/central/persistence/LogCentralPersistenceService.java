/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventTimePrecision;
import net.fhirfactory.harmonia.echo.api.privacy.OpaqueIdentifierPolicy;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;

/**
 * Bounded Log-Central responsibility queue and concurrent JDBC batch writer. It ACKs only after admission to this
 * capacity-accounted queue, holds permits through commit or independently confirmed loss, and preserves uncertain
 * transaction attempts separately from later replay outcomes.
 */
public final class LogCentralPersistenceService implements AutoCloseable {
    private static final int MAX_CAPACITY = 65_536;
    private static final int MAX_WRITERS = 32;
    private final DataSource dataSource;
    private final BlockingQueue<PendingWrite> queue;
    private final ConcurrentMap<UUID, PendingWrite> accepted = new ConcurrentHashMap<>();
    private final Semaphore capacity;
    private final LossDispositionGate dispositionGate;
    private final int batchSize;
    private final int writerCount;
    private final Duration retryDelay;
    private final Clock clock;
    private final PersistenceAttemptListener attemptListener;
    private final PermanentLossCoordinator permanentLossCoordinator;
    private final AtomicBoolean accepting = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicLong connectionCloseFailures = new AtomicLong();
    private final AtomicLong attemptObserverFailures = new AtomicLong();
    private final EnumMap<DeliveryOutcome, AtomicLong> observedOutcomes = new EnumMap<>(DeliveryOutcome.class);
    private final Object lifecycleMonitor = new Object();
    private volatile ThreadPoolExecutor writers;

    /**
     * Configures a separately bounded Log-Persistence path using the host's least-privilege writer DataSource.
     *
     * @param dataSource writer credential for the governed Logging table
     * @param capacity maximum accepted and uncommitted events, including worker batches
     * @param batchSize maximum events per JDBC transaction
     * @param writerCount number of concurrent batch transactions
     * @param retryDelay bounded delay between unsuccessful persistence attempts
     * @param clock trusted timestamp source for transaction observations
     * @param attemptListener safe observer for distinct persistence outcomes
     * @param lossEvidenceVerifier independent recovery witness required before confirmed loss
     * @throws IllegalArgumentException if any configured capacity or duration is invalid
     */
    public LogCentralPersistenceService(DataSource dataSource, int capacity, int batchSize, int writerCount,
                                        Duration retryDelay, Clock clock,
                                        PersistenceAttemptListener attemptListener,
                                        LossEvidenceVerifier lossEvidenceVerifier) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        this.retryDelay = Objects.requireNonNull(retryDelay, "retryDelay");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.attemptListener = Objects.requireNonNull(attemptListener, "attemptListener");
        this.permanentLossCoordinator = new PermanentLossCoordinator(
                Objects.requireNonNull(lossEvidenceVerifier, "lossEvidenceVerifier"), this.attemptListener,
                new EssentialLossReportConsoleChannel(), new BoundedLossReportRegister(256), this.clock);
        for (DeliveryOutcome outcome : DeliveryOutcome.values()) {
            observedOutcomes.put(outcome, new AtomicLong());
        }
        if (capacity < 1 || capacity > MAX_CAPACITY || batchSize < 1 || batchSize > capacity
                || writerCount < 1 || writerCount > MAX_WRITERS || retryDelay.compareTo(Duration.ofMillis(1)) < 0
                || retryDelay.compareTo(Duration.ofMinutes(5)) > 0) {
            throw new IllegalArgumentException("Log-Persistence bounds are outside the supported range");
        }
        this.queue = new ArrayBlockingQueue<>(capacity, true);
        this.capacity = new Semaphore(capacity, true);
        this.dispositionGate = new LossDispositionGate(accepted, queue, this.capacity, lifecycleMonitor);
        this.batchSize = batchSize;
        this.writerCount = writerCount;
    }

    /** Starts exactly the configured number of fixed writer loops once. */
    public synchronized void start() {
        synchronized (lifecycleMonitor) {
            if (accepting.get() || writers != null || closed.get()) {
                throw new IllegalStateException("Log-Persistence service is already started or stopped");
            }
            accepting.set(true);
        }
        ThreadPoolExecutor executor = new ThreadPoolExecutor(writerCount, writerCount, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(writerCount), daemonFactory(), new ThreadPoolExecutor.AbortPolicy());
        writers = executor;
        try {
            for (int index = 0; index < writerCount; index++) {
                executor.execute(this::writerLoop);
            }
        } catch (RuntimeException unavailable) {
            accepting.set(false);
            executor.shutdownNow();
            writers = null;
            throw new IllegalStateException("Log-Persistence workers could not be started");
        }
    }

    /**
     * Admits one event only when its duplicate-active state or a bounded capacity permit establishes Central ownership.
     *
     * @param event already validated and Themis-authorised event from a secured JGroups participant
     * @return true if this event is already owned or was newly admitted; false if capacity or shutdown prevents acceptance
     */
    public boolean admit(LogEvent event, LogEventSourceAttestation sourceAttestation) {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(sourceAttestation, "sourceAttestation");
        if (!accepting.get() || closed.get() || sourceAttestation.domain() != event.severity().deliveryDomain()
                || !sourceAttestation.signerNodeId().equals(event.originatingNodeId())
                || !LogEventTimePrecision.isMicrosecondAligned(event.occurredAt())
                || !OpaqueIdentifierPolicy.isSafe(event.eventId())
                || !OpaqueIdentifierPolicy.isSafe(event.originatingNodeId())
                || event.eventId().equals(event.originatingNodeId())) {
            return false;
        }
        PendingWrite existing = accepted.get(event.eventId());
        if (existing != null) {
            return existing.event.equals(event);
        }
        if (!capacity.tryAcquire()) {
            return false;
        }
        boolean transferred = false;
        try {
            synchronized (lifecycleMonitor) {
                if (!accepting.get()) {
                    return false;
                }
                PendingWrite candidate = new PendingWrite(event, sourceAttestation);
                existing = accepted.putIfAbsent(event.eventId(), candidate);
                if (existing != null) {
                    return existing.event.equals(event);
                }
                if (!queue.offer(candidate)) {
                    accepted.remove(event.eventId(), candidate);
                    return false;
                }
                transferred = true;
            }
            return true;
        } finally {
            if (!transferred) {
                capacity.release();
            }
        }
    }

    /** Returns the number of admitted events still awaiting durable commit or qualified loss disposition. */
    public int pendingCount() {
        return accepted.size();
    }

    /** Returns a bounded live snapshot for one pending event, preserving all observed outcomes during its active work. */
    public Optional<PersistenceEventStatus> status(UUID eventId) {
        PendingWrite write = accepted.get(Objects.requireNonNull(eventId, "eventId"));
        return write == null ? Optional.empty() : Optional.of(write.snapshot());
    }

    /** Returns bounded aggregate outcome and capacity observations without event or exception content. */
    public PersistenceStatistics statistics() {
        EnumMap<DeliveryOutcome, Long> outcomes = new EnumMap<>(DeliveryOutcome.class);
        observedOutcomes.forEach((outcome, count) -> outcomes.put(outcome, count.get()));
        return new PersistenceStatistics(accepted.size(), capacity.availablePermits(), Map.copyOf(outcomes),
                attemptObserverFailures.get(), connectionCloseFailures.get());
    }
    /** Returns the bounded register of qualified PHI-safe permanent-loss evidence. */
    public List<LossReport> lossReports() { return permanentLossCoordinator.reports(); }

    /**
     * Releases a pending event only after an independent verifier establishes permanent irrecoverability.
     *
     * @param evidence opaque reference and observation for the exact accepted event
     * @return true only when evidence was verified and the event was still pending
     */
    public boolean confirmPermanentLoss(LossEvidence evidence) {
        Objects.requireNonNull(evidence, "evidence");
        PendingWrite write = accepted.get(evidence.eventId());
        if (write == null) {
            return false;
        }
        PersistenceEventStatus currentState;
        Boolean removedFromQueue = dispositionGate.claimExplicit(write);
        if (removedFromQueue == null) {
            return false;
        }
        synchronized (write) {
            currentState = write.snapshot();
        }
        LossDisposition disposition = permanentLossCoordinator.confirm(
                evidence, currentState, false, write.latestObservedAt());
        if (disposition == null) {
            dispositionGate.abandonExplicit(write, removedFromQueue);
            return false;
        }
        PersistenceAttempt confirmed = dispositionGate.recordTerminalLoss(write, disposition);
        if (confirmed == null) {
            return false;
        }
        notifyAttempt(confirmed);
        release(write);
        return true;
    }
    /** Stops new acceptance and drains all owned work; it does not discard an event to bound shutdown time. */
    @Override
    public synchronized void close() {
        synchronized (lifecycleMonitor) {
            if (!closed.compareAndSet(false, true)) {
                return;
            }
            accepting.set(false);
        }
        boolean interrupted = false;
        synchronized (lifecycleMonitor) {
            while (!accepted.isEmpty()) {
                try {
                    lifecycleMonitor.wait();
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
        }
        ThreadPoolExecutor executor = writers;
        if (executor != null) {
            executor.shutdown();
            while (!executor.isTerminated()) {
                try {
                    executor.awaitTermination(100, TimeUnit.MILLISECONDS);
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void writerLoop() {
        while (accepting.get() || !accepted.isEmpty()) {
            PendingWrite first;
            try {
                first = queue.poll(100, TimeUnit.MILLISECONDS);
            } catch (InterruptedException stopped) {
                if (!accepting.get() && accepted.isEmpty()) {
                    return;
                }
                continue;
            }
            if (first == null || !claim(first)) {
                continue;
            }
            List<PendingWrite> batch = new ArrayList<>(batchSize);
            batch.add(first);
            List<PendingWrite> drained = new ArrayList<>(batchSize - 1);
            queue.drainTo(drained, batchSize - 1);
            for (PendingWrite next : drained) {
                if (claim(next)) {
                    batch.add(next);
                }
            }
            persistBatch(batch);
        }
    }

    private void persistBatch(List<PendingWrite> batch) {
        UUID transactionId = UUID.randomUUID();
        DeliveryOutcome outcome = writeBatch(transactionId, batch);
        List<PersistenceAttempt> reports = batch.stream()
                .map(write -> write.record(transactionId, outcome, clock.instant()))
                .toList();
        reports.forEach(this::notifyAttempt);
        if (outcome == DeliveryOutcome.COMMITTED) {
            batch.forEach(write -> permanentLossCoordinator.forgetUnemitted(write.event.eventId()));
            batch.forEach(this::release);
            return;
        }
        batch.forEach(write -> {
            reconcilePotentialLoss(write);
        });
        pauseBeforeRetry();
        batch.forEach(this::enqueueForRetry);
    }

    private void reconcilePotentialLoss(PendingWrite write) {
        PersistenceEventStatus currentState;
        synchronized (write) {
            if (write.terminal || accepted.get(write.event.eventId()) != write) {
                return;
            }
            currentState = write.snapshot();
        }
        LossDisposition disposition = null;
        try {
            LossEvidence evidence = new LossEvidence(write.event.eventId(),
                    OpaqueIdentifierPolicy.generateDistinctFrom(write.event.eventId()), clock.instant());
            disposition = permanentLossCoordinator.confirm(evidence, currentState, true, write.latestObservedAt());
        } catch (RuntimeException unavailable) {
            // Evidence-generation or reconciliation failure retains responsibility and follows the retry path.
        }
        if (disposition != null) {
            PersistenceAttempt confirmed = dispositionGate.recordTerminalLoss(write, disposition);
            if (confirmed == null) {
                return;
            }
            notifyAttempt(confirmed);
            release(write);
            return;
        }
        synchronized (write) {
            if (!write.terminal) {
                write.processing = false;
            }
            write.notifyAll();
        }
    }

    private DeliveryOutcome writeBatch(UUID transactionId, List<PendingWrite> batch) {
        Connection connection = null;
        boolean transactionStarted = false;
        boolean commitAttempted = false;
        boolean commitConfirmed = false;
        DeliveryOutcome outcome;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            transactionStarted = true;
            LogEventJdbcBatch.write(connection, batch);
            commitAttempted = true;
            connection.commit();
            commitConfirmed = true;
            outcome = DeliveryOutcome.COMMITTED;
        } catch (SQLException | RuntimeException unavailable) {
            if (commitConfirmed) {
                outcome = DeliveryOutcome.COMMITTED;
            } else if (commitAttempted) {
                outcome = DeliveryOutcome.INDETERMINATE;
            } else if (!transactionStarted) {
                outcome = DeliveryOutcome.PENDING;
            } else {
                outcome = rollback(connection);
            }
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException | RuntimeException unavailable) {
                    connectionCloseFailures.incrementAndGet();
                }
            }
        }
        return outcome;
    }


    private static DeliveryOutcome rollback(Connection connection) {
        try {
            connection.rollback();
            return DeliveryOutcome.ROLLED_BACK;
        } catch (SQLException unresolved) {
            return DeliveryOutcome.INDETERMINATE;
        }
    }

    private void release(PendingWrite write) {
        dispositionGate.release(write);
    }

    private boolean claim(PendingWrite write) {
        boolean interrupted = false;
        boolean claimed = false;
        synchronized (write) {
            while (write.processing && !write.terminal) {
                try {
                    write.wait();
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
            if (!write.terminal && accepted.get(write.event.eventId()) == write) {
                write.processing = true;
                claimed = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        return claimed;
    }

    /** Enqueues a retry while holding the PendingWrite monitor so loss confirmation cannot race ownership. */
    private void enqueueWhileLocked(PendingWrite write) {
        boolean interrupted = false;
        while (true) {
            try {
                queue.put(write);
                break;
            } catch (InterruptedException stopped) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void enqueueForRetry(PendingWrite write) {
        boolean interrupted = false;
        synchronized (write) {
            while (write.processing && !write.terminal) {
                try {
                    write.wait();
                } catch (InterruptedException stopped) {
                    interrupted = true;
                }
            }
            if (!write.terminal && accepted.get(write.event.eventId()) == write) {
                write.processing = true;
                enqueueWhileLocked(write);
                write.processing = false;
                write.notifyAll();
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void pauseBeforeRetry() {
        if (retryDelay.isZero()) {
            return;
        }
        boolean interrupted = false;
        long remaining = retryDelay.toNanos();
        long start = System.nanoTime();
        while (remaining > 0) {
            try {
                TimeUnit.NANOSECONDS.sleep(remaining);
            } catch (InterruptedException stopped) {
                interrupted = true;
            }
            remaining = retryDelay.toNanos() - (System.nanoTime() - start);
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private void notifyAttempt(PersistenceAttempt attempt) {
        observedOutcomes.get(attempt.outcome()).incrementAndGet();
        try {
            attemptListener.onAttempt(attempt);
        } catch (RuntimeException unavailable) {
            // An optional diagnostic observer cannot alter persistence truth or event responsibility.
            attemptObserverFailures.incrementAndGet();
        }
    }

    private static ThreadFactory daemonFactory() {
        AtomicInteger sequence = new AtomicInteger();
        return task -> {
            Thread thread = new Thread(task, "harmonia-echo-jdbc-" + sequence.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        };
    }

}
