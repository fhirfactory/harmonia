/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Provides bounded exclusive access to one mutable resource while keeping its lock and value private.
 *
 * <p>The owner transfers exclusive mutable ownership when installing a value and must not retain or
 * export mutable aliases. Read callbacks may return only scalars, deeply immutable snapshots, or
 * independent copies; callbacks must be short and synchronous, with no external waits or nested
 * lock dependencies. Java's type system cannot enforce these ownership rules.</p>
 *
 * <p>The timeout limits lock acquisition only. It does not cancel a callback, roll back a partial
 * update, provide fairness, or bound callback execution. Callback exceptions propagate unchanged;
 * the lock is released in all cases after successful acquisition.</p>
 *
 * @param <T> mutable resource type owned by this wrapper
 */
public final class ProtectedResource<T> {
    private static final Duration DEFAULT_TIMEOUT = Duration.ofMillis(1_000);

    /** Exclusive, non-fair lock; no caller-visible lock or alternate access path exists. */
    private final ReentrantLock lock = new ReentrantLock(false);
    /** Acquisition budget used only by operations without an explicit override. */
    private final Duration defaultTimeout;
    /** Current exclusively owned value, accessed only while {@link #lock} is held. */
    private T value;

    /**
     * Creates a wrapper with the standard one-second lock-acquisition budget.
     *
     * @param value initial non-null resource whose mutable aliases are relinquished by the caller
     * @throws NullPointerException if {@code value} is null
     */
    public ProtectedResource(T value) {
        this(value, DEFAULT_TIMEOUT);
    }

    /**
     * Creates a wrapper with an owner-selected default lock-acquisition budget.
     *
     * @param value initial non-null resource whose mutable aliases are relinquished by the caller
     * @param defaultTimeout non-negative default acquisition budget; zero requests an immediate attempt
     * @throws NullPointerException if {@code value} or {@code defaultTimeout} is null
     * @throws IllegalArgumentException if {@code defaultTimeout} is negative
     */
    public ProtectedResource(T value, Duration defaultTimeout) {
        this.value = Objects.requireNonNull(value, "value");
        this.defaultTimeout = requireNonNegative(defaultTimeout, "defaultTimeout");
    }

    /**
     * Applies one synchronous observation to the current resource under exclusive access.
     *
     * @param <R> safe result type
     * @param operation short observer that does not retain or export mutable reachable state
     * @return the callback result, computed before releasing the lock
     * @throws NullPointerException if {@code operation} is null
     * @throws ProtectedResourceTimeoutException if the default acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public <R> R read(Function<T, R> operation)
            throws ProtectedResourceTimeoutException, InterruptedException {
        return read(operation, defaultTimeout);
    }

    /**
     * Applies one synchronous observation using a per-call acquisition budget.
     *
     * @param <R> safe result type
     * @param operation short observer that does not retain or export mutable reachable state
     * @param timeout non-negative lock-acquisition budget
     * @return the callback result, computed before releasing the lock
     * @throws NullPointerException if {@code operation} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is negative
     * @throws ProtectedResourceTimeoutException if the acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public <R> R read(Function<T, R> operation, Duration timeout)
            throws ProtectedResourceTimeoutException, InterruptedException {
        Objects.requireNonNull(operation, "operation");
        acquire(timeout);
        try {
            return operation.apply(value);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Applies one synchronous compound mutation under exclusive access.
     *
     * @param operation short mutator; a thrown exception does not roll back changes already made
     * @throws NullPointerException if {@code operation} is null
     * @throws ProtectedResourceTimeoutException if the default acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public void update(Consumer<T> operation)
            throws ProtectedResourceTimeoutException, InterruptedException {
        update(operation, defaultTimeout);
    }

    /**
     * Applies one synchronous compound mutation using a per-call acquisition budget.
     *
     * @param operation short mutator; a thrown exception does not roll back changes already made
     * @param timeout non-negative lock-acquisition budget
     * @throws NullPointerException if {@code operation} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is negative
     * @throws ProtectedResourceTimeoutException if the acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public void update(Consumer<T> operation, Duration timeout)
            throws ProtectedResourceTimeoutException, InterruptedException {
        Objects.requireNonNull(operation, "operation");
        acquire(timeout);
        try {
            operation.accept(value);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Installs a complete replacement resource under exclusive access.
     *
     * <p>The caller relinquishes all mutable aliases to the replacement. Replacing with an object
     * that is also referenced elsewhere violates exclusive ownership even though this method can
     * only detect identity on the exchange operation.</p>
     *
     * @param replacement non-null resource to install
     * @throws NullPointerException if {@code replacement} is null
     * @throws ProtectedResourceTimeoutException if the default acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public void replace(T replacement)
            throws ProtectedResourceTimeoutException, InterruptedException {
        replace(replacement, defaultTimeout);
    }

    /**
     * Installs a complete replacement using a per-call acquisition budget.
     *
     * @param replacement non-null resource whose mutable aliases are relinquished by the caller
     * @param timeout non-negative lock-acquisition budget
     * @throws NullPointerException if {@code replacement} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is negative
     * @throws ProtectedResourceTimeoutException if the acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public void replace(T replacement, Duration timeout)
            throws ProtectedResourceTimeoutException, InterruptedException {
        Objects.requireNonNull(replacement, "replacement");
        acquire(timeout);
        try {
            value = replacement;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Atomically installs a disjoint replacement and returns the detached former value after unlock.
     *
     * @param replacement non-null resource with disjoint mutable ownership from the current value
     * @return the former resource, no longer owned by this wrapper
     * @throws NullPointerException if {@code replacement} is null
     * @throws IllegalArgumentException if replacement and current value are the same object
     * @throws ProtectedResourceTimeoutException if the default acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public T getAndReplace(T replacement)
            throws ProtectedResourceTimeoutException, InterruptedException {
        return getAndReplace(replacement, defaultTimeout);
    }

    /**
     * Atomically exchanges the resource using a per-call acquisition budget.
     *
     * @param replacement non-null resource with disjoint mutable ownership from the current value
     * @param timeout non-negative lock-acquisition budget
     * @return the detached former resource, returned after unlocking
     * @throws NullPointerException if {@code replacement} or {@code timeout} is null
     * @throws IllegalArgumentException if the references are identical or {@code timeout} is negative
     * @throws ProtectedResourceTimeoutException if the acquisition budget expires
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public T getAndReplace(T replacement, Duration timeout)
            throws ProtectedResourceTimeoutException, InterruptedException {
        Objects.requireNonNull(replacement, "replacement");
        acquire(timeout);
        try {
            if (value == replacement) {
                throw new IllegalArgumentException("Replacement must be a distinct object");
            }
            T detached = value;
            value = replacement;
            return detached;
        } finally {
            lock.unlock();
        }
    }

    /** Validates and acquires the private lock, leaving it held only on success. */
    private void acquire(Duration timeout) throws ProtectedResourceTimeoutException, InterruptedException {
        long timeoutNanos = toNanosSaturated(requireNonNegative(timeout, "timeout"));
        if (!lock.tryLock(timeoutNanos, TimeUnit.NANOSECONDS)) {
            throw new ProtectedResourceTimeoutException();
        }
    }

    /** Rejects a negative budget without changing wrapper state. */
    private static Duration requireNonNegative(Duration timeout, String name) {
        Objects.requireNonNull(timeout, name);
        if (timeout.isNegative()) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        return timeout;
    }

    /** Preserves nanosecond precision and caps positive values that exceed the lock API range. */
    private static long toNanosSaturated(Duration timeout) {
        try {
            return timeout.toNanos();
        } catch (ArithmeticException tooLarge) {
            return Long.MAX_VALUE;
        }
    }
}