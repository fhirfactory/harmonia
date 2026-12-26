/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.assertNoFailure;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.awaitLockWait;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.join;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.startHolder;
import static net.fhirfactory.harmonia.frameworks.concurrent.ProtectedResourceTestSupport.startWorker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies ordinary operations, timeout budgets, validation and callback failure semantics. */
class ProtectedResourceContractTest {

    @Test
    @DisplayName("CALLIOPE-PR-0001.01")
    void calliopePR0001_01_readObservesWithoutChangingTheResource() throws Exception {
        ProtectedResource<List<Integer>> resource = new ProtectedResource<>(new ArrayList<>(List.of(2, 3)));
        AtomicInteger callbackCalls = new AtomicInteger();

        assertEquals(5, resource.read(values -> {
            callbackCalls.incrementAndGet();
            return values.stream().mapToInt(Integer::intValue).sum();
        }).intValue());
        assertEquals(List.of(2, 3), resource.read(List::copyOf));
        assertEquals(1, callbackCalls.get());
    }

    @Test
    @DisplayName("CALLIOPE-PR-0001.02")
    void calliopePR0001_02_readCanReturnADeeplyImmutableSnapshot() throws Exception {
        List<List<Integer>> initial = new ArrayList<>();
        initial.add(new ArrayList<>(List.of(3)));
        ProtectedResource<List<List<Integer>>> resource = new ProtectedResource<>(initial);

        List<List<Integer>> snapshot = resource.read(value -> value.stream().map(List::copyOf).toList());
        resource.update(value -> value.get(0).set(0, 9));

        assertEquals(List.of(List.of(3)), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.get(0).add(4));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(List.of(4)));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0002.01")
    void calliopePR0002_01_updateAndReplacementUseExclusiveAccess() throws Exception {
        ProtectedResource<List<Integer>> resource = new ProtectedResource<>(new ArrayList<>(List.of(2)));
        resource.update(values -> values.add(4));
        assertEquals(List.of(2, 4), resource.read(List::copyOf));

        resource.replace(new ArrayList<>(List.of(8)), Duration.ofSeconds(1));
        assertEquals(List.of(8), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0005.01")
    void calliopePR0005_01_defaultAcquisitionBudgetIsOneSecond() throws Exception {
        verifyAcquisition(new ProtectedResource<>(new Object()), null, 1000);
    }

    @Test
    @DisplayName("CALLIOPE-PR-0005.02")
    void customDefault() throws Exception {
        verifyAcquisition(new ProtectedResource<>(new Object(), Duration.ofMillis(500)), null, 500);
    }

    @Test
    @DisplayName("CALLIOPE-PR-0006.01")
    void shorterOverridePreservesFullDefault() throws Exception {
        verifyAcquisition(new ProtectedResource<>(new Object()), Duration.ofMillis(500), 1000);
    }

    @Test
    @DisplayName("CALLIOPE-PR-0006.02")
    void longerOverridePreservesFullDefault() throws Exception {
        verifyAcquisition(new ProtectedResource<>(new Object()), Duration.ofMillis(2000), 1000);
    }

    /** Keep the same holder through both attempts so neither can succeed by chance. */
    private static void verifyAcquisition(ProtectedResource<Object> resource, Duration override,
            long defaultMillis) throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread holder = startHolder(resource, new CountDownLatch(1), release, failure);
        try {
            if (override != null) {
                long start = System.nanoTime();
                assertThrows(ProtectedResourceTimeoutException.class,
                        () -> resource.read(Object::hashCode, override));
                assertElapsed(start, override.toMillis());
            }
            long start = System.nanoTime();
            assertThrows(ProtectedResourceTimeoutException.class, () -> resource.read(Object::hashCode));
            assertElapsed(start, defaultMillis);
        } finally {
            release.countDown();
            join(holder);
        }
        assertNoFailure(failure);
    }

    private static void assertElapsed(long start, long expected) {
        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) / 100 * 100;
        assertTrue(millis >= expected && millis <= expected + 500, "elapsed ms " + millis);
    }

    @Test
    @DisplayName("CALLIOPE-PR-0007.01")
    void calliopePR0007_01_updateExceptionPropagatesAndUnlocksForAnotherWorker() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>());
        RuntimeException marker = new IllegalStateException("test marker");

        assertSame(marker, assertThrows(RuntimeException.class,
                () -> resource.update(values -> {
                    values.add("partial");
                    throw marker;
                })));
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread replacement = startWorker(() -> resource.replace(new ArrayList<>(List.of("new"))), failure);
        join(replacement);
        assertNoFailure(failure);
        assertEquals(List.of("new"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0007.02")
    void calliopePR0007_02_readExceptionPropagatesAndUnlocksForAnotherWorker() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        RuntimeException marker = new IllegalArgumentException("read marker");

        assertSame(marker, assertThrows(RuntimeException.class, () -> resource.read(values -> {
            throw marker;
        })));
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread update = startWorker(() -> resource.update(values -> values.add("B")), failure);
        join(update);
        assertNoFailure(failure);
        assertEquals(List.of("A", "B"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0011.01")
    void calliopePR0011_01_aliasesReferToTheSameStableWrapper() throws Exception {
        ProtectedResource<List<String>> first = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        ProtectedResource<List<String>> second = first;

        first.replace(new ArrayList<>(List.of("B")));
        List<String> detached = second.getAndReplace(new ArrayList<>(List.of("C")));

        assertSame(first, second);
        assertEquals(List.of("B"), detached);
        assertEquals(List.of("C"), first.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0012.01")
    void calliopePR0012_01_allFourOperationsTimeOutWithoutCallbackOrExchange() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Throwable> holderFailure = new AtomicReference<>();
        AtomicInteger callbackCalls = new AtomicInteger();
        AtomicReference<List<String>> exchanged = new AtomicReference<>();
        Thread holder = startHolder(resource, entered, release, holderFailure);
        try {
            Duration timeout = ProtectedResource.MINIMUM_DURATION;
            assertThrows(ProtectedResourceTimeoutException.class,
                    () -> resource.read(values -> {
                        callbackCalls.incrementAndGet();
                        return List.copyOf(values);
                    }, timeout));
            assertThrows(ProtectedResourceTimeoutException.class,
                    () -> resource.update(values -> callbackCalls.incrementAndGet(), timeout));
            assertThrows(ProtectedResourceTimeoutException.class,
                    () -> resource.replace(new ArrayList<>(List.of("B")), timeout));
            assertThrows(ProtectedResourceTimeoutException.class,
                    () -> exchanged.set(resource.getAndReplace(new ArrayList<>(List.of("B")), timeout)));
            assertEquals(0, callbackCalls.get());
            assertNull(exchanged.get());
        } finally {
            release.countDown();
            join(holder);
        }
        assertNoFailure(holderFailure);
        assertEquals(List.of("A"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0014.01")
    void calliopePR0014_01_negativeConstructorBudgetIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProtectedResource<>(new Object(), Duration.ofNanos(-1)));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0014.02")
    void calliopePR0014_02_negativePerCallBudgetsAreRejectedBeforeMutation() throws Exception {
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        AtomicInteger callbackCalls = new AtomicInteger();
        Duration negative = Duration.ofNanos(-1);

        assertThrows(IllegalArgumentException.class, () -> resource.read(values -> {
            callbackCalls.incrementAndGet();
            return values.size();
        }, negative));
        assertThrows(IllegalArgumentException.class,
                () -> resource.update(values -> callbackCalls.incrementAndGet(), negative));
        assertThrows(IllegalArgumentException.class,
                () -> resource.replace(new ArrayList<>(List.of("B")), negative));
        assertThrows(IllegalArgumentException.class,
                () -> resource.getAndReplace(new ArrayList<>(List.of("B")), negative));

        assertEquals(0, callbackCalls.get());
        assertEquals(List.of("A"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0014.03")
    void calliopePR0014_03_nullArgumentsAreRejectedBeforeWaitingOrMutation() throws Exception {
        assertThrows(NullPointerException.class, () -> new ProtectedResource<>(null));
        assertThrows(NullPointerException.class, () -> new ProtectedResource<>(new Object(), null));
        ProtectedResource<List<String>> resource = new ProtectedResource<>(new ArrayList<>(List.of("A")));
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Throwable> holderFailure = new AtomicReference<>();
        Thread holder = startHolder(resource, entered, release, holderFailure);
        try {
            Duration positive = Duration.ofSeconds(1);
            assertThrows(NullPointerException.class, () -> resource.read(null));
            assertThrows(NullPointerException.class, () -> resource.update(null));
            assertThrows(NullPointerException.class, () -> resource.read(null, positive));
            assertThrows(NullPointerException.class, () -> resource.update(null, positive));
            assertThrows(NullPointerException.class, () -> resource.read(List::size, null));
            assertThrows(NullPointerException.class, () -> resource.update(values -> { }, null));
            assertThrows(NullPointerException.class, () -> resource.replace(null));
            assertThrows(NullPointerException.class, () -> resource.replace(null, positive));
            assertThrows(NullPointerException.class, () -> resource.replace(new ArrayList<>(), null));
            assertThrows(NullPointerException.class, () -> resource.getAndReplace(null));
            assertThrows(NullPointerException.class, () -> resource.getAndReplace(null, positive));
            assertThrows(NullPointerException.class, () -> resource.getAndReplace(new ArrayList<>(), null));
        } finally {
            release.countDown();
            join(holder);
        }
        assertNoFailure(holderFailure);
        assertEquals(List.of("A"), resource.read(List::copyOf));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0014.04")
    void calliopePR0014_04_longPositiveBudgetDoesNotOverflow() throws Exception {
        ProtectedResource<AtomicInteger> resource = new ProtectedResource<>(new AtomicInteger());
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch completed = new CountDownLatch(1);
        AtomicReference<Throwable> holderFailure = new AtomicReference<>();
        AtomicReference<Throwable> waiterFailure = new AtomicReference<>();
        Thread holder = startHolder(resource, entered, release, holderFailure);
        Thread waiter = null;
        try {
            waiter = startWorker(() -> {
                resource.update(AtomicInteger::incrementAndGet, Duration.ofSeconds(Long.MAX_VALUE));
                completed.countDown();
            }, waiterFailure);
            awaitLockWait(waiter);
        } finally {
            release.countDown();
            join(holder);
            if (waiter != null) {
                join(waiter);
            }
        }
        assertNoFailure(holderFailure);
        assertNoFailure(waiterFailure);
        assertEquals(0, completed.getCount());
        assertEquals(1, resource.read(AtomicInteger::get));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0015.01")
    void minimumIsInclusive() throws Exception {
        assertEquals(Duration.ofMillis(100), ProtectedResource.MINIMUM_DURATION);
        assertEquals(Duration.ofSeconds(1), ProtectedResource.DEFAULT_DURATION);
        ProtectedResource<Object> resource = new ProtectedResource<>(new Object(), ProtectedResource.MINIMUM_DURATION);
        resource.read(Object::hashCode, ProtectedResource.MINIMUM_DURATION);
        resource.replace(new Object());
    }

    @Test
    @DisplayName("CALLIOPE-PR-0015.02")
    void rejectUndersizedBudgetsBeforeAcquisition() {
        var resource = new ProtectedResource<>(new Object());
        for (Duration wait : List.of(Duration.ZERO, Duration.ofNanos(-1), Duration.ofNanos(99_999_999))) {
            assertThrows(IllegalArgumentException.class, () -> new ProtectedResource<>(new Object(), wait));
            assertThrows(IllegalArgumentException.class, () -> resource.read(Object::hashCode, wait));
            assertThrows(IllegalArgumentException.class, () -> resource.update(value -> {}, wait));
            assertThrows(IllegalArgumentException.class, () -> resource.replace(new Object(), wait));
            assertThrows(IllegalArgumentException.class, () -> resource.getAndReplace(new Object(), wait));
        }
    }

    @Test
    @DisplayName("CALLIOPE-PR-0015.03")
    void conversionPreservesNanosecondsAndSaturatesOnOverflow() {
        assertEquals(100_750_001L, ProtectedResource.toNanosSaturated(Duration.ofNanos(100_750_001)));
        assertEquals(Long.MAX_VALUE, ProtectedResource.toNanosSaturated(Duration.ofSeconds(Long.MAX_VALUE)));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0015.04")
    void calliopePR0015_04_minimumAttemptHonorsAnExistingInterrupt() throws Exception {
        ProtectedResource<AtomicInteger> resource = new ProtectedResource<>(new AtomicInteger());
        AtomicReference<Throwable> outcome = new AtomicReference<>();
        AtomicReference<Throwable> workerFailure = new AtomicReference<>();
        AtomicInteger callbackCalls = new AtomicInteger();
        Thread worker = startWorker(() -> {
            Thread.currentThread().interrupt();
            try {
                resource.update(value -> callbackCalls.incrementAndGet(), ProtectedResource.MINIMUM_DURATION);
            } catch (InterruptedException interrupted) {
                outcome.set(interrupted);
            } catch (ProtectedResourceTimeoutException otherFailure) {
                outcome.set(otherFailure);
            } finally {
                Thread.interrupted();
            }
        }, workerFailure);
        join(worker);
        assertNoFailure(workerFailure);
        assertInstanceOf(InterruptedException.class, outcome.get());
        assertEquals(0, callbackCalls.get());
        assertEquals(0, resource.read(AtomicInteger::get));
    }

    @Test
    @DisplayName("CALLIOPE-PR-0009.02")
    void calliopePR0009_02_exchangeRejectsIdentityAndTransfersDisjointOwnership() throws Exception {
        List<String> original = new ArrayList<>(List.of("A"));
        ProtectedResource<List<String>> resource = new ProtectedResource<>(original);

        assertThrows(IllegalArgumentException.class, () -> resource.getAndReplace(original));
        assertEquals(List.of("A"), resource.read(List::copyOf));
        List<String> detached = resource.getAndReplace(new ArrayList<>());
        detached.add("detached mutation");

        assertEquals(List.of("A", "detached mutation"), detached);
        assertEquals(List.of(), resource.read(List::copyOf));
    }
}