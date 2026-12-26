/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jgroups.Message;
import org.jgroups.protocols.TP;
import org.jgroups.stack.MessageProcessingPolicy;
import org.jgroups.util.MessageBatch;

/**
 * Optional positive control. Hold one incoming multicast before stock submission, modelling a
 * preempted socket reader. Leave unicast departure traffic free to run. The fixture must release
 * the reader after closing the old channel.
 */
final class ReceiveBarrier implements MessageProcessingPolicy {
    private final MessageProcessingPolicy delegate;
    private final AtomicBoolean first = new AtomicBoolean(true);
    final CountDownLatch held = new CountDownLatch(1);
    final CountDownLatch release = new CountDownLatch(1);
    final CountDownLatch finished = new CountDownLatch(1);

    ReceiveBarrier(TP transport) {
        delegate = transport.msgProcessingPolicy();
        transport.msgProcessingPolicy(this);
    }

    private boolean pause(boolean multicast) {
        if (!multicast || !first.compareAndSet(true, false)) return false;
        held.countDown();
        try {
            if (!release.await(6, TimeUnit.SECONDS))
                throw new AssertionError("Reader release timeout");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError(interrupted);
        }
        return true;
    }

    /** Hold a single inbound multicast and preserve the original policy result. */
    @Override
    public boolean process(Message msg, boolean oob) {
        boolean delayed = pause(msg.getDest() == null);
        try {
            return delegate.process(msg, oob);
        } finally {
            if (delayed) finished.countDown();
        }
    }

    /** Handle bundled delivery under the same single-use gate. */
    @Override
    public boolean process(MessageBatch batch, boolean oob) {
        boolean delayed = pause(batch.dest() == null);
        try {
            return delegate.process(batch, oob);
        } finally {
            if (delayed) finished.countDown();
        }
    }

    /** Forward local traffic immediately. */
    @Override
    public boolean loopback(Message msg, boolean oob) {
        return delegate.loopback(msg, oob);
    }

    /** Forward local batches immediately. */
    @Override
    public boolean loopback(MessageBatch batch, boolean oob) {
        return delegate.loopback(batch, oob);
    }

    /** This wrapper is installed over an already initialised policy. */
    @Override
    public void init(TP transport) {
        throw new IllegalStateException("Already initialised");
    }

    /** Preserve the stock cleanup path. */
    @Override
    public void destroy() {
        delegate.destroy();
    }
}
