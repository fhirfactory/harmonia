/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.moirai;

import static java.util.concurrent.TimeUnit.*;
import static net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionStateEnum.*;
import static net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.fhirfactory.harmonia.mechane.foundation.datatypes.ExecutorObservation;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.ShutdownStepEnum;
import net.fhirfactory.harmonia.model.configuration.ExecutionConfiguration;
import net.fhirfactory.harmonia.model.configuration.MoiraiConfiguration.Pool;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Bounded concurrency tests using latches to control actual behaviour independently of Future state. */
@Timeout(12)
class MoiraiTest extends MoiraiFixture {
    private ExecutionConfiguration settings(ThreadCategoryEnum category) {
        return new ExecutionConfiguration(category, plant.getComponentInstance(), TASK, Optional.empty(), true);
    }

    private ExecutorObservation latest(ThreadCategoryEnum category) {
        return host.pools.stream().filter(p -> p.category() == category).toList().getLast();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void independentWorkersAndBoundedAdmission(boolean virtual) throws Exception {
        initialise(limits(!virtual, 1, 0), limits(virtual, 2, 1));
        plant.start();
        var arrived = new CountDownLatch(2);
        var release = new CountDownLatch(1);
        var cfg = settings(TRANSIENT_ACTIVITY);
        Callable<Boolean> block = () -> {
            arrived.countDown();
            assertTrue(release.await(4, SECONDS));
            return Thread.currentThread().isVirtual();
        };
        var first = access.submit(cfg, block);
        var second = access.submit(cfg, block);
        try {
            assertTrue(arrived.await(2, SECONDS));
            assertNotEquals(first.instance(), second.instance());
            assertEquals(TASK, first.instance().getParent());
            var live = access.inspect(first.instance()).orElseThrow();
            assertEquals(EXECUTING, live.state());
            assertEquals(cfg.owner(), live.owner());
            assertEquals(TASK, live.role());
            var queued = access.submit(cfg, () -> 77);
            assertEquals(AWAITING_EXECUTION, access.inspect(queued.instance()).orElseThrow().state());
            assertThrows(RejectedExecutionException.class, () -> access.submit(cfg, block));
            assertEquals(1, latest(TRANSIENT_ACTIVITY).rejected());
            assertEquals(2, latest(TRANSIENT_ACTIVITY).active());
            assertEquals(1, latest(TRANSIENT_ACTIVITY).pending());
            assertTrue(access.cancel(queued.instance()));
            assertTrue(queued.result().isCancelled());
            assertTrue(access.inspect(queued.instance()).isEmpty());
            var other = access.submit(settings(PRIMARY_SERVICES), () -> Thread.currentThread().isVirtual());
            assertEquals(!virtual, other.result().get(2, SECONDS));
            assertEquals(SUCCEEDED, access.inspect(other.instance()).orElseThrow().state());
        } finally {
            release.countDown();
        }
        assertEquals(virtual, first.result().get(2, SECONDS));
        assertEquals(virtual, second.result().get(2, SECONDS));
        assertTrue(access.inspect(first.instance()).isEmpty());
        assertEquals(3, latest(TRANSIENT_ACTIVITY).completed());
        var outcomes = host.samples.stream().filter(s -> s.category() == TRANSIENT_ACTIVITY
                && s.state() == SUCCEEDED).toList();
        assertEquals(2, outcomes.size());
        assertEquals(outcomes.getFirst().dimensions(), outcomes.getLast().dimensions());
        assertEquals(3, host.totals.get(outcomes.getFirst().dimensions()));
        for (var sample : outcomes) {
            assertEquals(plant.getComponentInstance(), sample.plant());
            assertNotNull(sample.submitted());
            assertNotNull(sample.started());
            assertNotNull(sample.completed());
            assertTrue(sample.elapsed().isPositive());
        }
    }

    @Test
    void localBootstrapAndExplicitPrimaryRestart() throws Exception {
        initialise(limits(false, 1, 1), limits(false, 1, 1));
        host.unavailable = true;
        var starts = new AtomicInteger();
        var id = access.register(settings(PRIMARY_SERVICES), starts::incrementAndGet);
        assertEquals(REGISTERED, access.inspect(id).orElseThrow().state());
        assertEquals(0, starts.get());
        access.start(id).result().get(2, SECONDS);
        assertEquals(1, starts.get());
        assertThrows(IllegalStateException.class, () -> access.start(id));
        plant.operational();
        access.start(id).result().get(2, SECONDS);
        assertEquals(2, starts.get());
        access.deregister(id);
        assertTrue(access.inspect(id).isEmpty());
        assertTrue(host.decisions.isEmpty());
    }

    @Test
    void credentialsRejectImpersonationAndRequireFreshCrossOwnerDecisions() throws Exception {
        start();
        Worker outsider = new Worker(new Host());
        outsider.initialise();
        assertThrows(SecurityException.class, () -> outsider.bind(management));
        outsider.shutdown();
        Worker other = new Worker(host);
        assertThrows(IllegalStateException.class, () -> other.bind(management));
        assertThrows(SecurityException.class, () -> management.forComponent(null));
        other.initialise();
        var foreign = other.bind(management);
        var cfg = settings(PRIMARY_SERVICES);
        assertThrows(SecurityException.class, () -> foreign.submit(cfg, () -> 1));
        var id = access.register(cfg, () -> {});
        assertThrows(SecurityException.class, () -> foreign.inspect(id));
        assertThrows(SecurityException.class, () -> foreign.start(id));
        assertThrows(SecurityException.class, () -> foreign.cancel(id));
        assertThrows(SecurityException.class, () -> foreign.deregister(id));
        host.grant = true;
        host.unavailable = true;
        assertThrows(SecurityException.class, () -> foreign.inspect(id));
        host.unavailable = false;
        assertEquals(REGISTERED, foreign.inspect(id).orElseThrow().state());
        foreign.start(id).result().get(2, SECONDS);
        host.grant = false;
        assertThrows(SecurityException.class, () -> foreign.inspect(id));
        assertEquals(8, host.decisions.size());
        other.shutdown();
        assertThrows(SecurityException.class, () -> foreign.inspect(id));
        assertEquals(8, host.decisions.size());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void interruptionDoesNotReleaseCapacityUntilActualReturn(boolean timeout) throws Exception {
        initialise(limits(false, 1, 1), limits(true, 1, 0));
        plant.start();
        var entered = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var cfg = new ExecutionConfiguration(TRANSIENT_ACTIVITY, plant.getComponentInstance(), TASK,
                timeout ? Optional.of(Duration.ofMillis(100)) : Optional.empty(), true);
        var task = access.submit(cfg, () -> {
            entered.countDown();
            try {
                release.await(4, SECONDS);
            } catch (InterruptedException expected) {
                interrupted.countDown();
                assertTrue(release.await(4, SECONDS));
            }
            return 42;
        });
        try {
            assertTrue(entered.await(2, SECONDS));
            assertFalse(task.result().cancel(true));
            if (!timeout) assertTrue(access.cancel(task.instance()));
            assertTrue(interrupted.await(2, SECONDS));
            var observed = access.inspect(task.instance()).orElseThrow();
            assertEquals(CANCELLATION_REQUESTED, observed.state());
            assertEquals(timeout, observed.timedOut());
            assertFalse(task.result().isDone());
            assertThrows(RejectedExecutionException.class, () -> access.submit(cfg, () -> 123));
            assertEquals(1, latest(TRANSIENT_ACTIVITY).active());
        } finally {
            release.countDown();
        }
        assertThrows(CancellationException.class, () -> task.result().get(2, SECONDS));
        assertTrue(access.inspect(task.instance()).isEmpty());
        assertEquals(timeout ? 1 : 0, latest(TRANSIENT_ACTIVITY).timedOut());
        assertEquals(1, latest(TRANSIENT_ACTIVITY).cancelled());
    }

    @Test
    void delayedTasksAreBoundedAndFailureIsObservable() throws Exception {
        start();
        var cfg = settings(TRANSIENT_ACTIVITY);
        long begin = System.nanoTime();
        var result = access.schedule(cfg, System::nanoTime, Duration.ofMillis(80));
        assertTrue(result.result().get(2, SECONDS) - begin >= MILLISECONDS.toNanos(80));
        var pending = access.schedule(cfg, () -> 33, Duration.ofHours(1));
        assertThrows(RejectedExecutionException.class, () -> access.schedule(cfg, () -> 1, Duration.ofHours(1)));
        assertTrue(access.cancel(pending.instance()));
        var problem = new IllegalArgumentException("private");
        var failed = access.submit(cfg, () -> { throw problem; });
        assertSame(problem, assertThrows(ExecutionException.class, () -> failed.result().get(2, SECONDS)).getCause());
        assertEquals(1, latest(TRANSIENT_ACTIVITY).failed());
        assertTrue(access.inspect(failed.instance()).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> access.scheduleAtFixedRate(cfg, () -> {}, Duration.ZERO, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class,
                () -> access.scheduleWithFixedDelay(cfg, () -> {}, Duration.ZERO, Duration.ofSeconds(1)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void recurringCadenceUsesActualInvocationCompletionAndNeverOverlaps(boolean fixedRate) throws Exception {
        initialise(limits(true, 2, 1), limits(false, 1, 1));
        plant.start();
        var cfg = settings(PRIMARY_SERVICES);
        var count = new AtomicInteger();
        var running = new AtomicInteger();
        var max = new AtomicInteger();
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var second = new CountDownLatch(1);
        var end = new AtomicLong();
        var next = new AtomicLong();
        Duration period = Duration.ofMillis(300);
        Runnable work = () -> {
            max.accumulateAndGet(running.incrementAndGet(), Math::max);
            try {
                if (count.incrementAndGet() == 1) {
                    entered.countDown();
                    assertTrue(release.await(3, SECONDS));
                    end.set(System.nanoTime());
                } else {
                    next.set(System.nanoTime());
                    second.countDown();
                    throw new IllegalStateException("halt series");
                }
            } catch (InterruptedException interrupted) {
                throw new AssertionError(interrupted);
            } finally {
                running.decrementAndGet();
            }
        };
        var task = fixedRate ? access.scheduleAtFixedRate(cfg, work, Duration.ZERO, period)
                : access.scheduleWithFixedDelay(cfg, work, Duration.ZERO, period);
        try {
            assertTrue(entered.await(2, SECONDS));
            assertFalse(second.await(400, MILLISECONDS));
            assertThrows(RejectedExecutionException.class, () -> access.schedule(cfg, () -> 1, Duration.ofHours(1)));
        } finally {
            release.countDown();
        }
        assertThrows(ExecutionException.class, () -> task.result().get(2, SECONDS));
        assertEquals(1, max.get());
        assertEquals(2, count.get());
        assertEquals(FAILED, access.inspect(task.instance()).orElseThrow().state());
        assertEquals(fixedRate, next.get() - end.get() < period.toNanos());
        var delayed = access.scheduleWithFixedDelay(cfg, work, Duration.ofHours(1), period);
        assertTrue(access.cancel(delayed.instance()));
        assertEquals(CANCELLED, access.inspect(delayed.instance()).orElseThrow().state());
    }

    @Test
    void ordinaryStopRetainsServicesAndDoesNotRestartThemAutomatically() throws Exception {
        start();
        plant.operational();
        var count = new AtomicInteger();
        var service = access.schedule(settings(PRIMARY_SERVICES), count::incrementAndGet, Duration.ofMillis(10));
        assertEquals(1, service.result().get(2, SECONDS));
        var pending = access.schedule(settings(TRANSIENT_ACTIVITY), () -> 2, Duration.ofHours(1));
        plant.stop();
        assertTrue(pending.result().isCancelled());
        assertThrows(RejectedExecutionException.class, () -> access.submit(settings(TRANSIENT_ACTIVITY), () -> 1));
        plant.start();
        assertEquals(1, count.get());
        assertEquals(2, access.start(service.instance()).result().get(2, SECONDS));
        assertEquals(3, access.submit(settings(TRANSIENT_ACTIVITY), () -> 3).result().get(2, SECONDS));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shutdownDetachesMetricsDrainsTransientsThenAlwaysAttemptsPrimary(boolean stubborn) throws Exception {
        var pool = new Pool(false, 1, 1, Duration.ofMillis(120), Duration.ofMillis(200), true);
        initialise(pool, pool);
        plant.start();
        var both = new CountDownLatch(2);
        var release = new CountDownLatch(1);
        var transientCfg = settings(TRANSIENT_ACTIVITY);
        var primary = access.submit(settings(PRIMARY_SERVICES), () -> {
            both.countDown();
            try {
                release.await(4, SECONDS);
            } catch (InterruptedException expected) {
                host.events.add("primary.cancel");
            }
            return 1;
        });
        var transientTask = access.submit(transientCfg, () -> {
            both.countDown();
            try {
                release.await(4, SECONDS);
            } catch (InterruptedException expected) {
                host.events.add("activity.cancel");
                try {
                    access.submit(transientCfg, () -> 2);
                } catch (RejectedExecutionException rejected) {
                    host.events.add("activity.rejected");
                }
                if (stubborn) release.await(4, SECONDS);
            }
            return 2;
        });
        try {
            assertTrue(both.await(2, SECONDS));
            if (stubborn) {
                assertThrows(IllegalStateException.class, plant::shutdown);
                assertEquals(LifecycleStateEnum.FAILED, plant.getLifecycleState());
                assertFalse(transientTask.result().isDone());
                assertEquals(List.of(ShutdownStepEnum.MOIRAI), plant.getUnconfirmedShutdownSteps());
                assertTrue(host.events.contains("local.MOIRAI"));
            } else {
                plant.shutdown();
                assertTrue(transientTask.result().isCancelled());
            }
            assertTrue(primary.result().isCancelled());
            assertTrue(host.events.contains("activity.rejected"));
            assertTrue(host.events.contains("metrics.close"));
            assertTrue(host.events.indexOf("primary.cancel") < host.events.indexOf("mesh.close"));
            assertTrue(host.events.indexOf("mesh.close") < host.events.lastIndexOf("withdraw"));
            assertTrue(host.events.indexOf("metrics.close") < host.events.indexOf("activity.cancel"));
            assertTrue(host.events.indexOf("activity.cancel") < host.events.indexOf("primary.cancel"));
            assertEquals(0, host.late.get());
            assertTrue(host.decisions.isEmpty());
        } finally {
            release.countDown();
        }
        assertThrows(CancellationException.class, () -> transientTask.result().get(2, SECONDS));
        assertEquals(0, host.late.get());
    }

    @Test
    void invalidSettingsNeverReachExecution() {
        start();
        var owner = plant.getComponentInstance();
        assertThrows(NullPointerException.class, () -> new ExecutionConfiguration(null, owner, TASK, Optional.empty(), true));
        assertThrows(NullPointerException.class, () -> new ExecutionConfiguration(PRIMARY_SERVICES, null, TASK, Optional.empty(), true));
        assertThrows(NullPointerException.class, () -> new ExecutionConfiguration(PRIMARY_SERVICES, owner, null, Optional.empty(), true));
        assertThrows(IllegalArgumentException.class, () -> new ExecutionConfiguration(PRIMARY_SERVICES, owner, TASK,
                Optional.of(Duration.ZERO), true));
        assertThrows(IllegalArgumentException.class, () -> limits(true, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> limits(false, 1, -1));
        assertThrows(IllegalArgumentException.class, () -> access.register(settings(TRANSIENT_ACTIVITY), () -> {}));
        assertThrows(IllegalArgumentException.class, () -> access.scheduleAtFixedRate(settings(PRIMARY_SERVICES),
                () -> {}, Duration.ZERO, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> access.schedule(settings(PRIMARY_SERVICES),
                () -> {}, Duration.ofNanos(-1)));
    }

    @Test
    void withdrawnOwnerCannotDispatchQueuedWork() throws Exception {
        start();
        var worker = new Worker(host);
        worker.initialise();
        var bound = worker.bind(management);
        var cfg = new ExecutionConfiguration(TRANSIENT_ACTIVITY, worker.getComponentInstance(), TASK,
                Optional.empty(), true);
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var blocker = access.submit(settings(TRANSIENT_ACTIVITY), () -> {
            entered.countDown();
            return release.await(3, SECONDS);
        });
        var invoked = new AtomicInteger();
        assertTrue(entered.await(2, SECONDS));
        var queued = bound.submit(cfg, invoked::incrementAndGet);
        try {
            worker.shutdown();
            assertThrows(SecurityException.class, () -> bound.submit(cfg, () -> 7));
        } finally {
            release.countDown();
        }
        assertTrue(blocker.result().get(2, SECONDS));
        assertThrows(CancellationException.class, () -> queued.result().get(2, SECONDS));
        assertEquals(0, invoked.get());
    }

    @Test
    void recurringCancellationIncludesDispatchedWorkAndPreservesPrimaryRegistration() throws Exception {
        start();
        var first = new CountDownLatch(1);
        var interrupted = new CountDownLatch(1);
        var work = access.scheduleAtFixedRate(settings(PRIMARY_SERVICES), () -> {
            first.countDown();
            try {
                new CountDownLatch(1).await(3, SECONDS);
            } catch (InterruptedException expected) {
                interrupted.countDown();
            }
        }, Duration.ZERO, Duration.ofMillis(20));
        assertTrue(first.await(2, SECONDS));
        assertThrows(IllegalStateException.class, () -> access.deregister(work.instance()));
        assertThrows(IllegalStateException.class, () -> access.start(work.instance()));
        assertTrue(access.cancel(work.instance()));
        assertTrue(interrupted.await(2, SECONDS));
        assertThrows(CancellationException.class, () -> work.result().get(2, SECONDS));
        assertEquals(CANCELLED, access.inspect(work.instance()).orElseThrow().state());
        access.deregister(work.instance());
    }

    @Test
    void disabledInstrumentationDoesNotPublishExecutionIdentities() throws Exception {
        initialise(new Pool(false, 1, 1, Duration.ZERO, Duration.ofSeconds(1), false), limits(true, 1, 1));
        plant.start();
        var cfg = new ExecutionConfiguration(TRANSIENT_ACTIVITY, plant.getComponentInstance(), TASK,
                Optional.empty(), false);
        access.submit(cfg, () -> 1).result().get(2, SECONDS);
        access.submit(settings(PRIMARY_SERVICES), () -> 2).result().get(2, SECONDS);
        assertTrue(host.samples.isEmpty());
        assertEquals(1, latest(TRANSIENT_ACTIVITY).completed());
        assertTrue(host.pools.stream().noneMatch(p -> p.category() == PRIMARY_SERVICES));
    }

    @Test
    void failedMetricsAdmissionCannotStrandExecutionOrPreventOrderedRelease() throws Exception {
        start();
        host.rejectMetrics = true;
        var task = access.submit(settings(TRANSIENT_ACTIVITY), () -> 7);
        assertEquals(7, task.result().get(2, SECONDS));
        assertTrue(access.inspect(task.instance()).isEmpty());
        assertThrows(IllegalStateException.class, plant::shutdown);
        assertEquals(List.of(ShutdownStepEnum.METRICS), plant.getUnconfirmedShutdownSteps());
        assertTrue(host.brokerClosed);
        assertEquals(0, host.late.get());
        assertTrue(host.events.contains("local.METRICS"));
    }

    @Test
    void gracefulDrainCompletesAdmittedWorkButDoesNotRunDelayedWork() throws Exception {
        var pool = new Pool(true, 1, 1, Duration.ofSeconds(2), Duration.ofSeconds(1), true);
        initialise(pool, pool);
        plant.start();
        var cfg = settings(TRANSIENT_ACTIVITY);
        var running = new CountDownLatch(1);
        var task = access.submit(cfg, () -> {
            running.countDown();
            assertTrue(host.brokerRelease.await(3, SECONDS));
            return 91;
        });
        assertTrue(running.await(2, SECONDS));
        var delayed = access.schedule(cfg, () -> 3, Duration.ofHours(1));
        plant.shutdown();
        assertEquals(91, task.result().get(1, SECONDS));
        assertTrue(delayed.result().isCancelled());
        assertEquals(0, host.late.get());
        assertEquals(LifecycleStateEnum.SHUTDOWN, plant.getLifecycleState());
    }

    @Test
    void behaviourCannotAssertManagedCancellationByThrowingCancellationException() {
        start();
        var thrown = new CancellationException();
        var task = access.submit(settings(TRANSIENT_ACTIVITY), () -> { throw thrown; });
        assertSame(thrown, assertThrows(ExecutionException.class, () -> task.result().get(2, SECONDS)).getCause());
        assertFalse(task.result().isCancelled());
        assertEquals(1, latest(TRANSIENT_ACTIVITY).failed());
        assertEquals(0, latest(TRANSIENT_ACTIVITY).cancelled());
    }
}
