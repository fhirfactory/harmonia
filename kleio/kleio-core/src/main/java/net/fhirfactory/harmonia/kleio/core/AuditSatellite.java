/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;

/**
 * Local Kleio dispatch. Independent lanes isolate urgent work from optional
 * batching. Each caller waits only for its own occurrence within one budget.
 * No queue is durable. The original producer must retain unresolved assertions
 * for reconciliation after a timeout, shutdown or process failure.
 */
public final class AuditSatellite implements AuditAgent.Satellite, AutoCloseable {
    /** Immutable request. A source IU remains local for verification of trusted revision facts. */
    public record Submission(AuditParcel parcel, InformationUnit unit, AuditPriority priority, AuditOperation operation,
                             boolean journalImport) {
        /** A bound ordinary submission has no implicit permission to use journal import. */
        public Submission(AuditParcel parcel, InformationUnit unit, AuditPriority priority, AuditOperation operation) {
            this(parcel, unit, priority, operation, false);
        }

        /** Ordinary Agent submissions resolve the operation at the trusted host. */
        public Submission(AuditParcel parcel, InformationUnit unit, AuditPriority priority) {
            this(parcel, unit, priority, null);
        }

        /** Reject already established events and unbound journal imports before queue admission. */
        public Submission {
            if (journalImport && (operation == null || priority != AuditPriority.MANDATORY)) {
                throw new IllegalArgumentException("Missing journal operation");
            }
            Objects.requireNonNull(priority);
            Objects.requireNonNull(parcel);
            if (parcel.getTimePersisted().isPresent()) {
                throw new IllegalArgumentException("Already established submission");
            }
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit submission"; }
    }

    /**
     * Native protected exchange supplied by the host. Verify current permissions,
     * producer, responder and the full operation binding, including IU revision.
     * Return only authenticated results. Omitted replies remain indeterminate.
     */
    @FunctionalInterface
    public interface Exchange {
        /** Limit all transport activity to the remaining budget and honour interruption. */
        Map<UUID, AuditPersistenceResult> send(List<Submission> submissions, Duration remaining) throws Exception;

        /**
         * Local monotonic deadlines by occurrence. A legacy single-budget exchange must stop at the
         * earliest deadline. Streaming transports can continue serving later members independently.
         */
        default void deliverUntil(List<Submission> submissions, Map<UUID, Long> deadlines,
                                  Consumer<AuditPersistenceResult> completed) throws Exception {
            long now = System.nanoTime();
            long budget = deadlines.values().stream().mapToLong(end -> end - now).min().orElse(0);
            if (budget > 0) {
                deliver(submissions, Duration.ofNanos(budget), completed);
            }
        }

        /** Streaming exchanges settle individual members without waiting for an absent sibling. */
        default void deliver(List<Submission> submissions, Duration remaining,
                             Consumer<AuditPersistenceResult> completed) throws Exception {
            var results = send(submissions, remaining);
            results.forEach((id, result) -> {
                if (result != null && result.identifier().equals(id)) {
                    completed.accept(result);
                }
            });
        }
    }

    /** Positive bounded per-lane capacity and timing. Batch size one selects streaming. */
    public record Limits(int capacity, int batchSize, Duration flush, Duration deadline, Duration shutdownGrace,
                         Duration lowDelay, Duration idlePoll, long queueBytes, Duration prepare) {
        /** Explicit lane-only callers may spend at most their entire submission budget in preparation. */
        public Limits(int capacity, int batchSize, Duration flush, Duration deadline, Duration shutdownGrace,
                      Duration lowDelay, Duration idlePoll, long queueBytes) {
            this(capacity, batchSize, flush, deadline, shutdownGrace, lowDelay, idlePoll, queueBytes, deadline);
        }

        /** Explicit legacy lane settings share the supplied idle and memory limits. */
        public Limits(int capacity, int batchSize, Duration flush, Duration deadline, Duration shutdownGrace) {
            this(capacity, batchSize, flush, deadline, shutdownGrace, flush,
                    AuditTiming.supplied().duration("satellite.idlePoll"),
                    AuditTiming.supplied().bytes("satellite.queueBytes"));
        }

        /** Check queue and timing bounds before any lane can create workers or admit requests. */
        public Limits {
            if (prepare.isNegative() || prepare.isZero() || prepare.compareTo(deadline) > 0
                    || queueBytes < 1 || idlePoll.isNegative() || idlePoll.isZero()
                    || lowDelay.compareTo(flush) < 0 || lowDelay.compareTo(deadline) >= 0
                    || capacity < 1 || batchSize < 1 || batchSize > capacity || flush.isNegative()
                    || deadline.isNegative() || deadline.isZero() || flush.compareTo(deadline) >= 0
                    || shutdownGrace.isNegative() || shutdownGrace.compareTo(deadline) > 0
                    || deadline.compareTo(Duration.ofDays(1)) > 0) {
                throw new IllegalArgumentException("Invalid audit dispatch limits");
            }
        }
    }

    /** Deadlines are local monotonic values and must never be transmitted as wall-clock facts. */
    private record Pending(Submission submission, long expires, CompletableFuture<AuditPersistenceResult> reply) {
        long bytes() {
            return submission.parcel().getInformation().getContent().getInlineByteLength().orElse(0);
        }
        UUID id() { return submission.parcel().getIdentifier(); }
        long remaining() { return expires - System.nanoTime(); }

        /** Complete at most once. Late replies cannot change a timeout returned to the producer. */
        void uncertain() {
            reply.complete(AuditPersistenceResult.unresolved(id(),
                    AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN));
        }
    }

    // One direct handoff across lanes. A full queue never becomes an implicit content-size policy.
    private Thread direct;
    private long queuedBytes; // guarded by queues, shared by all lanes
    private final Limits limits;
    private final Exchange exchange;
    private final EnumMap<AuditPriority, ArrayBlockingQueue<Pending>> queues = new EnumMap<>(AuditPriority.class);
    private final List<Thread> workers = new ArrayList<>();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final java.util.Set<Pending> outstanding = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Start one independent local worker per priority after validating the shared configuration. */
    public AuditSatellite(Limits limits, Exchange exchange) {
        this.limits = Objects.requireNonNull(limits);
        this.exchange = Objects.requireNonNull(exchange);
        for (var priority : AuditPriority.values()) {
            var queue = new ArrayBlockingQueue<Pending>(limits.capacity());
            queues.put(priority, queue);
            Duration delay = switch (priority) {
                case LOW -> limits.lowDelay();
                case MEDIUM -> limits.flush();
                default -> Duration.ZERO;
            };
            workers.add(Thread.ofPlatform().daemon().name("kleio-" + priority)
                    .unstarted(() -> run(queue, delay)));
        }
        workers.forEach(Thread::start);
    }

    /** A full lane rejects before admission. Interrupted or timed-out callers cannot assume rollback. */
    @Override
    public AuditPersistenceResult submit(AuditParcel parcel, InformationUnit unit, AuditPriority priority) {
        return dispatchOne(new Submission(parcel, unit, priority));
    }

    /** Never start a new deadline after slow classification, encoding or owner resolution. */
    @Override public AuditPersistenceResult submitFrom(AuditParcel parcel, InformationUnit unit, AuditPriority priority,
                                                       boolean required, long started) {
        if (System.nanoTime() - started >= limits.prepare().toNanos()) {
            return AuditPersistenceResult.unresolved(parcel.getIdentifier(),
                    AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN);
        }
        return dispatchUntil(new Submission(parcel, unit, required ? AuditPriority.MANDATORY : priority),
                started + limits.deadline().toNanos());
    }

    /** Account for original port preparation even when the owner maintains its own journal. */
    public AuditPersistenceResult captureFrom(AuditParcel parcel, AuditOperation operation, boolean importing, long started) {
        if (System.nanoTime() - started >= limits.prepare().toNanos()) {
            return AuditPersistenceResult.unresolved(parcel.getIdentifier(),
                    AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN);
        }
        return dispatchUntil(new Submission(parcel, null, AuditPriority.MANDATORY,
                Objects.requireNonNull(operation), importing), started + limits.deadline().toNanos());
    }

    /** A mandatory owner can require its exact protected operation before any transmission. */
    public AuditPersistenceResult submitMandatory(AuditParcel parcel, AuditOperation operation) {
        return dispatchOne(new Submission(parcel, null, AuditPriority.MANDATORY, Objects.requireNonNull(operation)));
    }

    /** Journal imports require independent host grants at both ends, even during recovery. */
    public AuditPersistenceResult importJournal(AuditParcel parcel, AuditOperation operation) {
        return dispatchOne(new Submission(parcel, null, AuditPriority.MANDATORY, operation, true));
    }

    /** Use a single local budget for admission, transmission and correlated confirmation. */
    private AuditPersistenceResult dispatchOne(Submission request) {
        return dispatchUntil(request, System.nanoTime() + limits.deadline().toNanos());
    }

    /** Producer custody preparation and dispatch share the original monotonic deadline. */
    AuditPersistenceResult dispatchUntil(Submission request, long deadline) {
        var pending = new Pending(request, deadline, new CompletableFuture<>());
        if (pending.remaining() <= 0) {
            pending.uncertain();
            return pending.reply().join();
        }
        synchronized (queues) {
            if (closed.get()) {
                return AuditPersistenceResult.rejected(pending.id(), AuditPersistenceResult.FailureCode.DISPATCH_CLOSED);
            }
            outstanding.add(pending);
            if (pending.bytes() > limits.queueBytes() - queuedBytes && direct == null
                    && queues.get(request.priority()).isEmpty()
                    && (request.priority() == AuditPriority.MANDATORY || queues.get(AuditPriority.MANDATORY).isEmpty())) {
                direct = Thread.ofVirtual().name("kleio-direct").start(() -> direct(pending));
            } else if (pending.bytes() > limits.queueBytes() - queuedBytes
                    || !queues.get(request.priority()).offer(pending)) {
                outstanding.remove(pending);
                return AuditPersistenceResult.rejected(pending.id(), AuditPersistenceResult.FailureCode.DISPATCH_FULL);
            } else {
                queuedBytes += pending.bytes();
            }
        }
        try {
            return pending.reply().get(pending.remaining(), TimeUnit.NANOSECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.TimeoutException | java.util.concurrent.ExecutionException unavailable) {
            // An in-flight request may already have committed.
        } finally {
            synchronized (queues) {
                if (queues.get(request.priority()).remove(pending)) {
                    queuedBytes -= pending.bytes();
                }
            }
            outstanding.remove(pending);
        }
        pending.uncertain();
        return AuditPersistenceResult.unresolved(pending.id(), AuditPersistenceResult.FailureCode.COMMIT_OUTCOME_UNCERTAIN);
    }

    /** No queued-byte reservation is consumed. Retain the direct slot until the exchange actually exits. */
    private void direct(Pending item) {
        try {
            dispatch(List.of(item));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception unavailable) {
            // No positive outcome can be inferred from a transport failure.
        } finally {
            item.uncertain();
            synchronized (queues) { direct = null; }
        }
    }

    /** Charge only queued content. Exactly one dequeue, cancellation or drain releases each charge. */
    private Pending take(ArrayBlockingQueue<Pending> queue, long nanos) throws InterruptedException {
        var item = queue.poll(nanos, TimeUnit.NANOSECONDS);
        if (item != null) {
            synchronized (queues) {
                queuedBytes -= item.bytes();
            }
        }
        return item;
    }

    /** Form only same-priority batches. A failed exchange cannot kill the lane or confirm a sibling. */
    private void run(ArrayBlockingQueue<Pending> queue, Duration delay) {
        while (!closed.get() || !queue.isEmpty()) {
            var batch = new ArrayList<Pending>();
            try {
                var first = take(queue, limits.idlePoll().toNanos());
                if (first == null || first.reply().isDone()) {
                    continue;
                }
                batch.add(first);
                long flushAt = first.expires() - limits.deadline().toNanos() + delay.toNanos();
                while (!delay.isZero() && batch.size() < limits.batchSize() && !closed.get()) {
                    long wait = flushAt - System.nanoTime();
                    if (wait <= 0) {
                        break;
                    }
                    var next = take(queue, wait);
                    if (next == null) {
                        break;
                    }
                    batch.add(next);
                }
                dispatch(batch);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception unavailable) {
                // Never expose a peer exception or request data to diagnostics.
            } finally {
                batch.forEach(Pending::uncertain);
            }
        }
    }

    /** Recheck the stable UUID and exact assertion even when the exchange supplied a matching map key. */
    private void dispatch(List<Pending> batch) throws Exception {
        var active = batch.stream().filter(item -> !item.reply().isDone() && item.remaining() > 0).toList();
        if (active.isEmpty()) {
            return;
        }
        var deadlines = new java.util.HashMap<UUID, Long>();
        var indexed = new java.util.HashMap<UUID, Pending>();
        for (var item : active) {
            deadlines.put(item.id(), item.expires());
            if (indexed.putIfAbsent(item.id(), item) != null) {
                return; // A duplicate UUID cannot identify one batch member unambiguously.
            }
        }
        exchange.deliverUntil(active.stream().map(Pending::submission).toList(), Map.copyOf(deadlines), result -> {
            var item = indexed.get(result.identifier());
            if (item != null && item.remaining() > 0
                    && (result.status() != AuditPersistenceResult.Status.COMMITTED
                        || result.confirms(item.submission().parcel()))) {
                item.reply().complete(result);
            }
        });
    }

    /** Stop admission, allow one shared grace period, then settle all remaining waiters as uncertain. */
    @Override
    public void close() {
        synchronized (queues) {
            if (!closed.compareAndSet(false, true)) {
                return;
            }
        }
        long end = System.nanoTime() + limits.shutdownGrace().toNanos();
        synchronized (queues) {
            if (direct != null) workers.add(direct);
        }
        try {
            for (var worker : workers) {
                long left = end - System.nanoTime();
                if (left > 0) {
                    worker.join(Duration.ofNanos(left));
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            outstanding.forEach(Pending::uncertain);
            workers.forEach(Thread::interrupt);
            synchronized (queues) {
                for (var queue : queues.values()) {
                    Pending item;
                    while ((item = queue.poll()) != null) {
                        queuedBytes -= item.bytes();
                    }
                }
            }
        }
    }
}
