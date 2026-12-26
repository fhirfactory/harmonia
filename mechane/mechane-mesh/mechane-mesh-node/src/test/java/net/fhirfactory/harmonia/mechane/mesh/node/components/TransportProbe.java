/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.components;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.transport.JGroupsChannel;
import org.jgroups.protocols.TUNNEL;

/**
 * Test-only observer for one retiring JGroups generation. Read exactly two known fields to avoid
 * exposing a mutable executor through a production API. Keep the stock rejection handler and
 * forward every rejection to it after recording the executor state.
 */
final class TransportProbe {
    private final TUNNEL transport;
    private final ThreadPoolExecutor pool;
    private final AtomicInteger running = new AtomicInteger();
    private final AtomicInteger closing = new AtomicInteger();

    private static TUNNEL tunnel(MeshNodeEndpoint endpoint) throws ReflectiveOperationException {
        var channel = MeshNodeEndpoint.class.getDeclaredField("channel");
        var tunnel = JGroupsChannel.class.getDeclaredField("transport");
        channel.setAccessible(true);
        tunnel.setAccessible(true);
        return (TUNNEL) tunnel.get(channel.get(endpoint));
    }

    static long reconnectInterval(MeshNodeEndpoint endpoint) throws ReflectiveOperationException {
        return tunnel(endpoint).getReconnectInterval();
    }

    TransportProbe(MeshNodeEndpoint endpoint) throws ReflectiveOperationException {
        transport = tunnel(endpoint);
        pool = (ThreadPoolExecutor) transport.getThreadPool().pool();
        var original = pool.getRejectedExecutionHandler();
        pool.setRejectedExecutionHandler(
                (task, executor) -> {
                    boolean stopped = executor.isShutdown();
                    (stopped ? closing : running).incrementAndGet();
                    System.err.printf(
                            "REJECT shutdown=%s terminated=%s size=%d active=%d peak=%d max=%d"
                                    + " task=%s%n",
                            stopped,
                            executor.isTerminated(),
                            executor.getPoolSize(),
                            executor.getActiveCount(),
                            executor.getLargestPoolSize(),
                            executor.getMaximumPoolSize(),
                            task.getClass().getName());
                    StackWalker.getInstance()
                            .forEach(
                                    frame ->
                                            System.err.println(
                                                    "FRAME "
                                                            + frame.getClassName()
                                                            + "."
                                                            + frame.getMethodName()));
                    original.rejectedExecution(task, executor);
                });
    }

    ReceiveBarrier delayOneReceive() {
        return new ReceiveBarrier(transport);
    }

    /** Read only after the next generation is serving traffic. */
    String sample() {
        return String.join(
                " ",
                Boolean.toString(pool.isTerminated()),
                Integer.toString(pool.getLargestPoolSize()),
                Integer.toString(pool.getMaximumPoolSize()),
                running.toString(),
                closing.toString(),
                Long.toString(transport.getNumRejectedMsgs()),
                Long.toString(transport.getAsyncExecutor().numRejected()));
    }
}
