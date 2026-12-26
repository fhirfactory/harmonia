/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionStateEnum.*;
import static net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum.PRIMARY_SERVICES;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionSubmission;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.model.configuration.MoiraiConfiguration.Pool;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;

/**
 * One independently bounded Java scheduler. Application behaviour runs directly
 * on its configured workers, so the JDK measures fixed delay from actual return
 * and maintains non-overlap and the original fixed-rate timeline. Admission
 * bounds the JDK delay queue before insertion. Each active invocation can arm
 * at most one independent deadline, even when every application worker is busy.
 *
 * <p>The category monitor serialises reservations, dispatch identity and outcomes.
 * Application code, policy evaluation and executor termination waits run outside it.
 * Cancelling a scheduled Future does not release a running reservation.</p>
 */
final class ExecutionPool {
    private final Topic plant;
    private final ThreadCategoryEnum category;
    private final Pool limits;
    private final Map<Topic, ManagedTask<?>> registrations;
    private final ExecutionMetrics metrics;
    private final ScheduledThreadPoolExecutor workers;
    private final ScheduledThreadPoolExecutor deadlines;
    private boolean accepting;
    private boolean closing;
    private int admitted;
    private int scheduled;
    private int active;
    private long completed;
    private long rejected;
    private long failed;
    private long cancelled;
    private long timedOut;

    ExecutionPool(Topic plant, ThreadCategoryEnum category, Pool limits,
                  Map<Topic, ManagedTask<?>> registrations, ExecutionMetrics metrics) {
        this.plant = plant;
        this.category = category;
        this.limits = limits;
        this.registrations = registrations;
        this.metrics = metrics;
        String prefix = "moirai-" + category + "-";
        ThreadFactory factory = limits.virtualThreads()
                ? Thread.ofVirtual().inheritInheritableThreadLocals(false).name(prefix, 0).factory()
                : Thread.ofPlatform().daemon(true).inheritInheritableThreadLocals(false).name(prefix, 0).factory();
        workers = new ScheduledThreadPoolExecutor(limits.concurrency(), factory);
        deadlines = new ScheduledThreadPoolExecutor(1, Thread.ofPlatform().daemon(true)
                .inheritInheritableThreadLocals(false).name(prefix + "timeout").factory());
        workers.setRemoveOnCancelPolicy(true);
        deadlines.setRemoveOnCancelPolicy(true);
        if (limits.metricsEnabled()) metrics.register(snapshot());
    }

    /** Enable explicit work only. Registration alone never causes execution. */
    synchronized void enable() {
        if (closing) throw new IllegalStateException("Execution category closed");
        accepting = true;
        report(null);
    }

    /** Retain an idle primary without occupying execution capacity. */
    synchronized void register(ManagedTask<?> task) {
        if (closing) throw reject();
        task.owner.instance();
        add(task);
        report(task);
    }

    /** Only an explicit primary registration publishes an idle REGISTERED observation. */
    private void add(ManagedTask<?> task) {
        if (registrations.putIfAbsent(task.instance, task) != null) {
            throw new IllegalStateException("Duplicate execution identity");
        }
    }

    /** Confirm membership under the same lock as deregistration and completion. */
    private void requireMember(ManagedTask<?> task) {
        if (registrations.get(task.instance) != task) throw new IllegalStateException("Execution unavailable");
    }

    synchronized ExecutionObservation inspect(ManagedTask<?> task) {
        requireMember(task);
        return task.sample(plant);
    }

    synchronized void deregister(ManagedTask<?> task) {
        requireMember(task);
        if (category != PRIMARY_SERVICES || task.live()) throw new IllegalStateException("Not an idle service");
        registrations.remove(task.instance, task);
    }

    /**
     * Reserve before dispatch. Recurring and delayed work also reserves a pending
     * slot, including between iterations. Rejected new submissions leave no entry.
     */
    synchronized <V> ExecutionSubmission<V> activate(ManagedTask<V> task, boolean fresh) {
        task.owner.instance();
        if (!fresh) {
            requireMember(task);
            if (category != PRIMARY_SERVICES || task.live()) throw new IllegalStateException("Service not idle");
            if (task.state != REGISTERED && !task.owner.permitsRestart()) {
                throw new IllegalStateException("Owner not operational for restart");
            }
        }
        if (!accepting || admitted >= limits.concurrency() + limits.pending()
                || (task.scheduled() && scheduled >= limits.pending())) throw reject();
        if (fresh) add(task);
        task.prepare();
        admitted++;
        if (task.scheduled()) scheduled++;
        var activation = task.result;
        Runnable invoke = () -> invoke(task, activation);
        try {
            if (task.interval == 0) {
                task.dispatch = workers.schedule(invoke, task.delay, TimeUnit.NANOSECONDS);
            } else if (task.fixedRate) {
                task.dispatch = workers.scheduleAtFixedRate(invoke, task.delay, task.interval, TimeUnit.NANOSECONDS);
            } else {
                task.dispatch = workers.scheduleWithFixedDelay(invoke, task.delay, task.interval, TimeUnit.NANOSECONDS);
            }
        } catch (RuntimeException | Error failure) {
            admitted--;
            if (task.scheduled()) scheduled--;
            if (fresh) registrations.remove(task.instance, task);
            task.state = FAILED;
            rejected++;
            report(null);
            throw failure;
        }
        report(task);
        return new ExecutionSubmission<>(task.instance, activation);
    }

    /** A callback already dequeued during cancellation must not claim a later start. */
    private <V> void invoke(ManagedTask<V> task, ManagedTask.Result<V> activation) {
        synchronized (this) {
            if (task.result != activation || task.state != AWAITING_EXECUTION) return;
            if ((!accepting && task.scheduled()) || !task.owner.isLive()) {
                cancel(task);
                return;
            }
            task.started = Instant.now();
            task.completed = null;
            task.startNanos = System.nanoTime();
            long invocation = ++task.invocation;
            task.state = EXECUTING;
            active++;
            if (task.settings.timeout().isPresent()) {
                task.deadline = deadlines.schedule(() -> expire(task, invocation),
                        task.settings.timeout().get().toNanos(), TimeUnit.NANOSECONDS);
            }
            report(task);
        }

        V value = null;
        Throwable failure = null;
        try {
            value = task.behaviour.call();
        } catch (Throwable thrown) {
            failure = thrown;
        }
        synchronized (this) {
            if (task.deadline != null) task.deadline.cancel(false);
            task.deadline = null;
            task.elapsed = System.nanoTime() - task.startNanos;
            active--;
            finish(task, value, failure);
        }
    }

    /** A stale timeout may already be waiting for the lock when its invocation finishes. */
    private synchronized void expire(ManagedTask<?> task, long invocation) {
        if (task.invocation != invocation || task.state != EXECUTING) return;
        task.timedOut = true;
        timedOut++;
        cancel(task);
    }

    /** Only pending work is known to have no running behaviour at cancellation. */
    synchronized boolean cancel(ManagedTask<?> task) {
        if (!task.live() || task.state == CANCELLATION_REQUESTED) return false;
        boolean executing = task.running();
        task.state = CANCELLATION_REQUESTED;
        task.dispatch.cancel(executing);
        if (executing) report(task);
        else finish(task, null, null);
        return true;
    }

    /** Publish the outcome before removing a transient registration and waking result readers. */
    private <V> void finish(ManagedTask<V> task, V value, Throwable failure) {
        task.completed = Instant.now();
        completed++;
        if (task.state == CANCELLATION_REQUESTED) {
            task.state = CANCELLED;
            cancelled++;
        } else if (failure != null) {
            task.state = FAILED;
            failed++;
        } else {
            task.state = SUCCEEDED;
        }
        boolean repeat = task.interval > 0 && task.state == SUCCEEDED && accepting;
        if (!repeat) {
            admitted--;
            if (task.scheduled()) scheduled--;
            if (task.interval > 0) task.dispatch.cancel(false);
            task.dispatch = null;
        }
        report(task);
        if (repeat) {
            task.state = AWAITING_EXECUTION;
            task.started = null;
            task.completed = null;
            task.elapsed = 0;
            return;
        }
        if (category != PRIMARY_SERVICES) registrations.remove(task.instance, task);
        if (task.state == CANCELLED) task.result.outcome.cancel(false);
        else if (failure != null) {
            // An application throwing CancellationException without a management request
            // is a failure. CompletableFuture otherwise classifies it as cancelled.
            task.result.outcome.completeExceptionally(failure instanceof java.util.concurrent.CancellationException
                    ? new java.util.concurrent.CompletionException(failure) : failure);
        }
        else task.result.outcome.complete(value);
        task.result = null;
        notifyAll();
    }

    private RejectedExecutionException reject() {
        rejected++;
        report(null);
        return new RejectedExecutionException("Category closed or capacity exhausted");
    }

    private ExecutorObservation snapshot() {
        return new ExecutorObservation(plant, category, limits.concurrency(), limits.pending(),
                active, admitted - active, completed, rejected, failed, cancelled, timedOut);
    }

    private void report(ManagedTask<?> task) {
        if (limits.metricsEnabled()) {
            metrics.publish(snapshot(), task != null && task.settings.metricsEnabled() ? task.sample(plant) : null);
        }
    }

    /** Work on a stable copy because pending cancellation removes transient entries. */
    private List<ManagedTask<?>> tasks() {
        return registrations.values().stream().filter(task -> task.pool == this).toList();
    }

    /** Close admission first, including queued schedules that could introduce new work. */
    synchronized void pause(boolean terminal) {
        accepting = false;
        closing |= terminal;
        for (var task : tasks()) {
            if (task.scheduled() && !task.running()) cancel(task);
        }
    }

    /** Drain one-off activities only. A primary service may run indefinitely without interruption. */
    void quiesce(boolean terminal) {
        boolean interrupted = false;
        synchronized (this) {
            if (category != PRIMARY_SERVICES) {
                try {
                    awaitIdle(limits.drainTimeout().toNanos());
                } catch (InterruptedException signal) {
                    interrupted = true;
                }
            }
            for (var task : tasks()) cancel(task);
            if (terminal) {
                workers.shutdown();
                deadlines.shutdownNow();
            }
        }
        boolean confirmed = false;
        try {
            long budget = limits.terminationTimeout().toNanos();
            if (terminal) {
                long start = System.nanoTime();
                confirmed = workers.awaitTermination(budget, TimeUnit.NANOSECONDS)
                        && deadlines.awaitTermination(Math.max(0, budget - (System.nanoTime() - start)),
                                TimeUnit.NANOSECONDS);
            } else {
                confirmed = awaitIdle(budget);
            }
        } catch (InterruptedException signal) {
            interrupted = true;
        } finally {
            if (interrupted) Thread.currentThread().interrupt();
        }
        if (!confirmed || interrupted) throw new IllegalStateException(category + " termination unconfirmed");
        if (terminal) tasks().forEach(task -> registrations.remove(task.instance, task));
    }

    /** Recheck the actual reservation count after each notification or spurious wakeup. */
    private synchronized boolean awaitIdle(long budget) throws InterruptedException {
        long start = System.nanoTime();
        long remaining = budget;
        while (admitted != 0 && remaining > 0) {
            TimeUnit.NANOSECONDS.timedWait(this, remaining);
            remaining = budget - (System.nanoTime() - start);
        }
        return admitted == 0;
    }
}
