/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.frameworks.concurrent;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Provides bounded, exclusive access to one mutable resource while keeping its lock and value private.
 *
 * <p><strong>Framework-enforced guarantees:</strong> operations made through this wrapper serialize
 * on its private, non-fair lock. Non-null resources and timeouts of at least 100 ms are required. The
 * timeout applies only to lock acquisition; after successful acquisition the lock is released even
 * if a callback throws. The wrapper does not clone or otherwise inspect a resource graph.</p>
 *
 * <p><strong>Caller ownership obligations:</strong> all access to a shared resource and its reachable
 * mutable state must use this same wrapper. On construction or replacement, the caller must transfer
 * exclusive ownership of the complete mutable object graph and must not retain or use mutable
 * aliases. The wrapper cannot detect aliases held elsewhere or shared nested mutable objects. For
 * {@link #getAndReplace(Object)} the replacement's mutable state must also be disjoint from the
 * currently held value; checking that the two root references differ does not establish disjointness.</p>
 *
 * <p>Callbacks are caller code and these restrictions are not enforced by the wrapper: keep them
 * short and synchronous; do not block, wait for other work, perform external I/O, re-enter this
 * wrapper, or acquire locks that may create nested lock dependencies. A read callback must not retain
 * or export mutable references and may return only scalars, deeply immutable snapshots, or independent
 * copies. An update callback must not retain or export the supplied mutable resource or references
 * reachable from it. The timeout does not cancel or bound a callback, roll back a partial update, or
 * provide lock fairness. Callback exceptions propagate unchanged, and changes made before an
 * exception are not rolled back.</p>
 *
 * <p>For example, independently allocated {@link java.nio.ByteBuffer} instances have disjoint
 * backing storage and can be exchanged as follows. Do not use a duplicate, slice, or other view that
 * shares mutable storage with the currently held buffer.</p>
 *
 * <pre>{@code
 * void rotate(ProtectedResource<java.nio.ByteBuffer> current)
 *         throws ProtectedResourceTimeoutException, InterruptedException {
 *     java.nio.ByteBuffer retired = current.getAndReplace(
 *             java.nio.ByteBuffer.allocate(4096));
 *     // current owns the new allocation; retired is detached and may be used here.
 * }
 * }</pre>
 *
 * @param <T> mutable resource type owned by this wrapper
 */
public final class ProtectedResource<T> {
    /** Smallest permitted acquisition budget, including explicit overrides. */
    public static final Duration MINIMUM_DURATION = Duration.ofMillis(100);
    /** Standard acquisition budget when the owner supplies none. */
    public static final Duration DEFAULT_DURATION = Duration.ofMillis(1_000);

    /** Exclusive, non-fair lock; no caller-visible lock or alternate access path exists. */
    private final ReentrantLock lock = new ReentrantLock(false);
    /** Acquisition budget used only by operations without an explicit override. */
    private final Duration defaultTimeout;
    /** Current exclusively owned value, accessed only while {@link #lock} is held. */
    private T value;

    /**
     * Creates a wrapper with the standard one-second lock-acquisition budget.
     *
     * @param value initial non-null resource; the caller must relinquish every mutable alias to its
     *     reachable object graph
     * @throws NullPointerException if {@code value} is null
     */
    public ProtectedResource(T value) {
        this(value, DEFAULT_DURATION);
    }

    /**
     * Creates a wrapper with an owner-selected default lock-acquisition budget.
     *
     * @param value initial non-null resource; the caller must relinquish every mutable alias to its
     *     reachable object graph
     * @param defaultTimeout default lock-acquisition budget of at least 100 ms
     * @throws NullPointerException if {@code value} or {@code defaultTimeout} is null
     * @throws IllegalArgumentException if {@code defaultTimeout} is below {@link #MINIMUM_DURATION}
     */
    public ProtectedResource(T value, Duration defaultTimeout) {
        this.value = Objects.requireNonNull(value, "value");
        this.defaultTimeout = requireBudget(defaultTimeout, "defaultTimeout");
    }

    /**
     * Applies one synchronous observation to the current resource under exclusive access.
     *
     * <p>The callback is not invoked if lock acquisition fails or is interrupted. Its unchecked
     * exception, if any, propagates unchanged; the lock is released after it returns or throws.</p>
     *
     * @param <R> safe result type
     * @param operation short observer that does not retain or export mutable reachable state; its
     *     result must be a scalar, deeply immutable snapshot, or independent copy
     * @return the callback result, computed before releasing the lock; may be null
     * @throws NullPointerException if {@code operation} is null
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the default
     *     budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock; the
     *     callback is not invoked
     */
    public <R> R read(Function<T, R> operation)
            throws ProtectedResourceTimeoutException, InterruptedException {
        return read(operation, defaultTimeout);
    }

    /**
     * Applies one synchronous observation using a per-call acquisition budget.
     *
     * <p>The callback is not invoked if lock acquisition fails or is interrupted. Its unchecked
     * exception, if any, propagates unchanged; the lock is released after it returns or throws.</p>
     *
     * @param <R> safe result type
     * @param operation short observer that does not retain or export mutable reachable state; its
     *     result must be a scalar, deeply immutable snapshot, or independent copy
     * @param timeout lock-acquisition budget of at least 100 ms
     * @return the callback result, computed before releasing the lock; may be null
     * @throws NullPointerException if {@code operation} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is below {@link #MINIMUM_DURATION}
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock; the
     *     callback is not invoked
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
     * <p>The callback is not invoked if lock acquisition fails or is interrupted. Its unchecked
     * exception, if any, propagates unchanged; changes made before it throws are not rolled back, but
     * the lock is released.</p>
     *
     * @param operation short mutator that does not retain or export the resource or mutable state
     *     reachable from it; a thrown exception does not roll back changes already made
     * @throws NullPointerException if {@code operation} is null
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the default
     *     budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock; the
     *     callback is not invoked
     */
    public void update(Consumer<T> operation)
            throws ProtectedResourceTimeoutException, InterruptedException {
        update(operation, defaultTimeout);
    }

    /**
     * Applies one synchronous compound mutation using a per-call acquisition budget.
     *
     * <p>The callback is not invoked if lock acquisition fails or is interrupted. Its unchecked
     * exception, if any, propagates unchanged; changes made before it throws are not rolled back, but
     * the lock is released.</p>
     *
     * @param operation short mutator that does not retain or export the resource or mutable state
     *     reachable from it; a thrown exception does not roll back changes already made
     * @param timeout lock-acquisition budget of at least 100 ms
     * @throws NullPointerException if {@code operation} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is below {@link #MINIMUM_DURATION}
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock; the
     *     callback is not invoked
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
     * <p>The caller must relinquish all mutable aliases to the replacement and its reachable mutable
     * state. This method does not clone or detect aliases. The previous value is detached but is not
     * returned or automatically disposed.</p>
     *
     * @param replacement non-null resource whose mutable ownership is transferred to this wrapper
     * @throws NullPointerException if {@code replacement} is null
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the default
     *     budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public void replace(T replacement)
            throws ProtectedResourceTimeoutException, InterruptedException {
        replace(replacement, defaultTimeout);
    }

    /**
     * Installs a complete replacement using a per-call acquisition budget.
     *
     * <p>The caller must relinquish all mutable aliases to the replacement and its reachable mutable
     * state. This method does not clone or detect aliases. The previous value is detached but is not
     * returned or automatically disposed.</p>
     *
     * @param replacement non-null resource whose mutable ownership is transferred to this wrapper
     * @param timeout lock-acquisition budget of at least 100 ms
     * @throws NullPointerException if {@code replacement} or {@code timeout} is null
     * @throws IllegalArgumentException if {@code timeout} is below {@link #MINIMUM_DURATION}
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the budget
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
     * Exchanges the current value for a disjoint replacement and returns the detached former value.
     *
     * <p>The caller must ensure that the replacement has no mutable state in common with the current
     * value and relinquish all mutable aliases to the replacement. The framework checks only that
     * the root references are not identical; it cannot detect shared nested objects or storage. The
     * returned former value belongs to the caller after this method returns.</p>
     *
     * @param replacement non-null resource with disjoint mutable ownership from the current value;
     *     the caller transfers its mutable ownership to this wrapper
     * @return the former resource, detached and returned after the lock is released
     * @throws NullPointerException if {@code replacement} is null
     * @throws IllegalArgumentException if replacement and current value are the same object
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the default
     *     budget
     * @throws InterruptedException if this thread is interrupted while acquiring the lock
     */
    public T getAndReplace(T replacement)
            throws ProtectedResourceTimeoutException, InterruptedException {
        return getAndReplace(replacement, defaultTimeout);
    }

    /**
     * Exchanges the resource using a per-call lock-acquisition budget.
     *
     * <p>The caller must ensure that the replacement has no mutable state in common with the current
     * value and relinquish all mutable aliases to the replacement. The framework checks only that
     * the root references are not identical; it cannot detect shared nested objects or storage. If
     * acquisition succeeds but the root references are identical, the exception is thrown without
     * changing the installed value. The returned former value belongs to the caller after this method
     * returns.</p>
     *
     * @param replacement non-null resource with disjoint mutable ownership from the current value;
     *     the caller transfers its mutable ownership to this wrapper
     * @param timeout lock-acquisition budget of at least 100 ms
     * @return the detached former resource, returned after unlocking
     * @throws NullPointerException if {@code replacement} or {@code timeout} is null
     * @throws IllegalArgumentException if the references are identical after successful acquisition
     *     or {@code timeout} is below {@link #MINIMUM_DURATION}
     * @throws ProtectedResourceTimeoutException if the lock cannot be acquired within the budget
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
        long timeoutNanos = toNanosSaturated(requireBudget(timeout, "timeout"));
        if (!lock.tryLock(timeoutNanos, TimeUnit.NANOSECONDS)) {
            throw new ProtectedResourceTimeoutException();
        }
    }

    /** Rejects an undersized budget without changing wrapper state. */
    private static Duration requireBudget(Duration timeout, String name) {
        Objects.requireNonNull(timeout, name);
        if (timeout.compareTo(MINIMUM_DURATION) < 0) {
            throw new IllegalArgumentException(name + " must be at least 100 ms");
        }
        return timeout;
    }

    /** Preserves nanosecond precision and caps positive values that exceed the lock API range. */
    static long toNanosSaturated(Duration timeout) {
        try {
            return timeout.toNanos();
        } catch (ArithmeticException tooLarge) {
            return Long.MAX_VALUE;
        }
    }
}