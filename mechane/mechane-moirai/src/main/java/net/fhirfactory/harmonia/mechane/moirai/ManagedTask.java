/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import static net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionStateEnum.*;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutionObservation;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionStateEnum;
import net.fhirfactory.harmonia.model.configuration.ExecutionConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;

/**
 * Owner and behaviour retained for a service lifetime or one transient submission.
 * Mutable fields belong to the category monitor. Each explicit start gets a new
 * result so cancellation of an earlier dispatch cannot affect its successor.
 */
final class ManagedTask<V> {
    final ExecutionPool pool;
    final ComponentCredential owner;
    final ExecutionConfiguration settings;
    final Topic instance;
    final Callable<V> behaviour;
    final long delay;
    final long interval;
    final boolean fixedRate;
    ExecutionStateEnum state = REGISTERED;
    Result<V> result;
    ScheduledFuture<?> dispatch;
    ScheduledFuture<?> deadline;
    Instant submitted;
    Instant started;
    Instant completed;
    long startNanos;
    long elapsed;
    long invocation;
    boolean timedOut;

    ManagedTask(ExecutionPool pool, ComponentCredential owner, ExecutionConfiguration settings,
                Callable<V> behaviour, long delay, long interval, boolean fixedRate) {
        this.pool = pool;
        this.owner = owner;
        this.settings = settings;
        this.instance = ComponentInstanceTopics.create(settings.role());
        this.behaviour = behaviour;
        this.delay = delay;
        this.interval = interval;
        this.fixedRate = fixedRate;
    }

    /** Delays and periodic re-enrolment need a bounded waiting reservation. */
    boolean scheduled() {
        return delay > 0 || interval > 0;
    }

    /** Includes a cancellation whose invocation has not returned yet. */
    boolean running() {
        return state == EXECUTING || state == CANCELLATION_REQUESTED;
    }

    /** A queued dispatch and a running invocation both hold capacity. */
    boolean live() {
        return state == AWAITING_EXECUTION || running();
    }

    /** Begin another activation without mutating any previous caller's result. */
    void prepare() {
        result = new Result<>();
        state = AWAITING_EXECUTION;
        submitted = Instant.now();
        started = null;
        completed = null;
        elapsed = 0;
        timedOut = false;
    }

    /** Capture timing without retaining application arguments, result or exception text. */
    ExecutionObservation sample(Topic plant) {
        long nanos = running() ? System.nanoTime() - startNanos : elapsed;
        return new ExecutionObservation(plant, settings.category(), settings.owner(), settings.role(),
                instance, state, submitted, started, completed, Duration.ofNanos(nanos), timedOut);
    }

    /**
     * Read-only completion. No dependent callbacks run inside the category monitor.
     * Only authenticated management can request cancellation of the underlying work.
     */
    static final class Result<V> implements Future<V> {
        final CompletableFuture<V> outcome = new CompletableFuture<>();

        @Override public boolean cancel(boolean interrupt) { return false; }
        @Override public boolean isCancelled() { return outcome.isCancelled(); }
        @Override public boolean isDone() { return outcome.isDone(); }
        @Override public V get() throws InterruptedException, ExecutionException { return outcome.get(); }

        @Override
        public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
            return outcome.get(timeout, unit);
        }
    }
}
