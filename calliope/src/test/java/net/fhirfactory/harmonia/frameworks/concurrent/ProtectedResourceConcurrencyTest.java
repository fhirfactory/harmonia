/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.assertNoFailure;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.await;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.awaitInsideCallback;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.awaitLockWait;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.join;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.startHolder;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.startWorker;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies exclusive-access, interruption, exchange and lock-isolation vectors. */
class ProtectedResourceConcurrencyTest {

    @Test
    @DisplayName("CALLIOPE-PR-0003.01")
    void calliopePR0003_01_serializesFiveHundredCompoundUpdatesPerWorker() throws Exception {
        ProtectedResource<int[]> resource = new ProtectedResource<>(new int[] {0});
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        List<Thread> workers = new ArrayList<>();
        try {
            for (int index = 0; index < 4; index++) {
                workers.add(startWorker(() -> {
                    ready.countDown();
                    awaitInsideCallback(start);
                    for (int update = 0; update < 500; update++) {
                        resource.update(value -> value[0]++);
                    }
                }, failure));
            }
            await(ready);
            start.countDown();
            for (Thread worker : workers) {
                join(worker);
            }
            assertNoFailure(failure);
            assertEquals(2_000, resource.read(value -> value[0]).intValue());
        } finally {
            start.countDown();
            for (Thread worker : workers) {
                if (worker.isAlive()) {
                    worker.interrupt();
                    join(worker);
                }
            }
        }
    }

    @Test
    @DisplayName("CALLIOPE-PR-0004.01")
    void calliopePR0004_01_readerCannotObserveHalfOfAnUpdate() throws Exception {
        ProtectedResource<int[]> resource = new ProtectedResource<>(new int[] {0, 0});
        CountDownLatch partial = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch readDone = new CountDownLatch(1);
        AtomicReference<int[]> observed = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread holder = startWorker(() -> resource.update(value -> {
            value[0] = 1;
            partial.countDown();
            awaitInsideCallback(release);
            value[1] = 1;
        }), failure);
        Thread reader = null;
        try {
            await(partial);
            reader = startWorker(() -> {
                observed.set(resource.read(int[]::clone));
                readDone.countDown();
            }, failure);
            awaitLockWait(reader);
            assertEquals(1, readDone.getCount(), "reader must remain queued until the holder releases");
        } finally {
            release.countDown();
            join(holder);
            if (reader != null) {
                join(reader);
            }
        }
        assertNoFailure(failure);
        assertArrayEquals(new int[] {1, 1}, observed.get());
    }

    @Test
    @DisplayName("CALLIOPE-PR-0008.01")
    void calliopePR0008_01_interruptionExitsQueuedUpdateWithoutCallingIt() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch callbackEntered = new CountDownLatch(1);
        AtomicReference<Throwable> holderFailure = new AtomicReference<>();
        AtomicReference<Throwable> workerFailure = new AtomicReference<>();
        AtomicReference<Throwable> outcome = new AtomicReference<>();
        Thread holder = startHolder(resource, entered, release, holderFailure);
        Thread contender = null;
        try {
            contender = startWorker(() -> {
                try {
                    resource.update(value -> callbackEntered.countDown(), Duration.ofSeconds(4));
                    outcome.set(new AssertionError("interrupted update unexpectedly completed"));
                } catch (InterruptedException interrupted) {
                    outcome.set(interrupted);
                } catch (ProtectedResourceTimeoutException timedOut) {
                    outcome.set(timedOut);
                }
            }, workerFailure);
            awaitLockWait(contender);
            contender.interrupt();
            join(contender);
        } finally {
            release.countDown();
            join(holder);
        }
        assertNoFailure(holderFailure);
        assertNoFailure(workerFailure);
        assertInstanceOf(InterruptedException.class, outcome.get());
        assertEquals(1, callbackEntered.getCount());
        assertEquals(List.of("A"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0009.01")
    void calliopePR0009_01_appendAndExchangeHaveOneLinearizedOutcome() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(
                new ArrayList<>(List.of("A")), Duration.ofSeconds(5));
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<List<String>> detached = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread append = startWorker(() -> {
            ready.countDown();
            awaitInsideCallback(start);
            resource.update(value -> value.add("B"));
        }, failure);
        Thread exchange = startWorker(() -> {
            ready.countDown();
            awaitInsideCallback(start);
            detached.set(resource.getAndReplace(new ArrayList<>()));
        }, failure);
        try {
            await(ready);
            start.countDown();
            join(append);
            join(exchange);
        } finally {
            start.countDown();
            if (append.isAlive()) {
                append.interrupt();
                join(append);
            }
            if (exchange.isAlive()) {
                exchange.interrupt();
                join(exchange);
            }
        }
        assertNoFailure(failure);
        List<String> current = resource.read(List::copyOf);
        List<String> old = detached.get();
        assertTrue((old.equals(List.of("A", "B")) && current.isEmpty())
                || (old.equals(List.of("A")) && current.equals(List.of("B"))),
                () -> "append/exchange produced detached=" + old + ", current=" + current);
    }

    @Test
    @DisplayName("CALLIOPE-PR-0010.01")
    void calliopePR0010_01_distinctResourcesProgressIndependently() throws Exception {
        ProtectedResource<List<String>> held = new ProtectedResource<>(new ArrayList<>(List.of("X")));
        ProtectedResource<List<String>> independent = new ProtectedResource<>(new ArrayList<>());
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch otherDone = new CountDownLatch(1);
        AtomicReference<Throwable> heldFailure = new AtomicReference<>();
        AtomicReference<Throwable> otherFailure = new AtomicReference<>();
        Thread holder = startHolder(held, entered, release, heldFailure);
        Thread other = null;
        try {
            other = startWorker(() -> {
                independent.update(value -> value.add("Y"));
                assertEquals(List.of("Y"), independent.read(List::copyOf));
                otherDone.countDown();
            }, otherFailure);
            await(otherDone);
        } finally {
            release.countDown();
            join(holder);
            if (other != null) {
                join(other);
            }
        }
        assertNoFailure(heldFailure);
        assertNoFailure(otherFailure);
        assertEquals(List.of("X"), held.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0013.01")
    void calliopePR0013_01_detachedValueCanBeProcessedAfterExchange() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        List<String> detached = resource.getAndReplace(new ArrayList<>(), Duration.ofSeconds(1));
        CountDownLatch processing = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread processor = startWorker(() -> {
            processing.countDown();
            awaitInsideCallback(resume);
            detached.add("processed");
        }, failure);

        try {
            await(processing);
            resource.update(current -> current.add("C"));
            assertEquals(List.of("C"), resource.read(List::copyOf));
        } finally {
            resume.countDown();
            join(processor);
        }
        assertNoFailure(failure);

        assertEquals(List.of("A", "processed"), detached);
        assertEquals(List.of("C"), resource.read(List::copyOf));
    }
}