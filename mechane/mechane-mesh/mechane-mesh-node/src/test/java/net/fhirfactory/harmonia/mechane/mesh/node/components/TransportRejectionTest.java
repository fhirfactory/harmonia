/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.jgroups.util.ThreadPool;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Positive controls for the two meanings of JGRP000053. Use isolated stock pools, never the pool
 * serving live traffic. Both tests deliberately cause one warning.
 */
class TransportRejectionTest {
    @Test
    void capacityRejectionWhileWorkerIsBusy() throws Exception {
        var pool = new ThreadPool().setMaxThreads(1);
        var busy = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        pool.init();
        try {
            assertTrue(
                    pool.execute(
                            () -> {
                                busy.countDown();
                                try {
                                    release.await(5, TimeUnit.SECONDS);
                                } catch (InterruptedException stopping) {
                                    Thread.currentThread().interrupt();
                                }
                            }));
            assertTrue(busy.await(2, TimeUnit.SECONDS));
            assertFalse(pool.execute(() -> fail("Unexpected delivery")));
            assertFalse(pool.isShutdown());
            assertEquals(1, pool.getThreadPoolSizeActive());
            assertEquals(1, pool.numberOfRejectedMessages());
        } finally {
            release.countDown();
            pool.destroy();
        }
    }

    @Test
    void lateSubmissionAfterCleanTermination() throws Exception {
        var pool = new ThreadPool();
        pool.init();
        var executor = (ThreadPoolExecutor) pool.pool();
        var ran = new CountDownLatch(1);
        try {
            assertTrue(pool.execute(ran::countDown));
            assertTrue(ran.await(2, TimeUnit.SECONDS));
        } finally {
            pool.destroy();
        }
        assertTrue(executor.isTerminated());
        assertEquals(1, executor.getLargestPoolSize());
        assertFalse(pool.execute(() -> fail("Unexpected delivery")));
        assertEquals(0, pool.getThreadPoolSize());
        assertEquals(1, pool.numberOfRejectedMessages());
    }
}
