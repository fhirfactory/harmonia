/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Bounded worker and lock-observation helpers shared by the ProtectedResource vector tests. */
final class ProtectedResourceTestSupport {
    static final Duration HARNESS_TIMEOUT = Duration.ofSeconds(5);

    @FunctionalInterface
    interface WorkerAction {
        void run() throws Exception;
    }

    private ProtectedResourceTestSupport() {
    }

    static Thread startWorker(WorkerAction action, AtomicReference<Throwable> failure) {
        Thread worker = new Thread(() -> {
            try {
                action.run();
            } catch (Throwable problem) {
                failure.compareAndSet(null, problem);
            }
        });
        worker.start();
        return worker;
    }

    static <T> Thread startHolder(
            ProtectedResource<T> resource,
            CountDownLatch entered,
            CountDownLatch release,
            AtomicReference<Throwable> failure) {
        Thread holder = startWorker(() -> resource.update(value -> {
            entered.countDown();
            awaitInsideCallback(release);
        }), failure);
        await(entered);
        return holder;
    }

    static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(HARNESS_TIMEOUT.toNanos(), TimeUnit.NANOSECONDS),
                    "bounded latch wait expired");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("test worker was interrupted", interrupted);
        }
    }

    static void awaitInsideCallback(CountDownLatch latch) {
        try {
            if (!latch.await(HARNESS_TIMEOUT.toNanos(), TimeUnit.NANOSECONDS)) {
                throw new AssertionError("bounded callback release wait expired");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("resource holder was interrupted", interrupted);
        }
    }

    static void awaitLockWait(Thread worker) {
        long deadline = System.nanoTime() + HARNESS_TIMEOUT.toNanos();
        while (System.nanoTime() < deadline && worker.isAlive()) {
            Thread.State state = worker.getState();
            boolean queuedState = state == Thread.State.WAITING || state == Thread.State.TIMED_WAITING;
            if (queuedState && isWaitingInLockAcquisition(worker)) {
                return;
            }
            Thread.yield();
        }
        throw new AssertionError("worker did not demonstrate a bounded lock-acquisition wait");
    }

    private static boolean isWaitingInLockAcquisition(Thread worker) {
        for (StackTraceElement frame : worker.getStackTrace()) {
            String owner = frame.getClassName();
            if (owner.contains("AbstractQueuedSynchronizer") || owner.contains("ReentrantLock")) {
                return true;
            }
        }
        return false;
    }

    static void join(Thread worker) throws InterruptedException {
        worker.join(HARNESS_TIMEOUT.toMillis());
        assertFalse(worker.isAlive(), "worker did not finish within the test bound");
    }

    static void assertNoFailure(AtomicReference<Throwable> failure) {
        assertNull(failure.get(), () -> "unexpected worker failure: " + failure.get());
    }
}