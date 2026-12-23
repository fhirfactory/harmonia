/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Semaphore;

/** Serializes explicit and automatic loss decisions with terminal record creation and capacity release. */
final class LossDispositionGate {
    private final ConcurrentMap<UUID, PendingWrite> accepted;
    private final BlockingQueue<PendingWrite> queue;
    private final Semaphore capacity;
    private final Object lifecycleMonitor;

    LossDispositionGate(ConcurrentMap<UUID, PendingWrite> accepted, BlockingQueue<PendingWrite> queue,
                        Semaphore capacity, Object lifecycleMonitor) {
        this.accepted = accepted;
        this.queue = queue;
        this.capacity = capacity;
        this.lifecycleMonitor = lifecycleMonitor;
    }

    /** Claims an idle pending event before independent explicit evidence verification begins. */
    Boolean claimExplicit(PendingWrite write) {
        synchronized (write) {
            if (write.terminal || write.processing || accepted.get(write.event.eventId()) != write) {
                return null;
            }
            write.processing = true;
            return queue.remove(write);
        }
    }

    /** Restores retry ownership after explicit evidence is unavailable or inconclusive. */
    void abandonExplicit(PendingWrite write, boolean removedFromQueue) {
        synchronized (write) {
            if (!write.terminal && accepted.get(write.event.eventId()) == write) {
                write.processing = false;
                if (removedFromQueue) {
                    enqueueWhileLocked(write);
                }
            }
            write.notifyAll();
        }
    }

    /** Records exactly one confirmed-loss attempt and closes competing disposition before releasing the claim. */
    PersistenceAttempt recordTerminalLoss(PendingWrite write, LossDisposition disposition) {
        synchronized (write) {
            if (write.terminal || !write.processing || accepted.get(write.event.eventId()) != write) {
                return null;
            }
            PersistenceAttempt attempt = write.record(disposition.report().reportId(),
                    net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome.CONFIRMED_LOSS,
                    disposition.terminalAt());
            write.terminal = true;
            write.processing = false;
            write.notifyAll();
            return attempt;
        }
    }

    /** Removes active ownership and releases its sole capacity permit once. */
    void release(PendingWrite write) {
        synchronized (write) {
            if (write.released) {
                return;
            }
            write.terminal = true;
            write.processing = false;
            write.released = true;
            write.notifyAll();
        }
        accepted.remove(write.event.eventId(), write);
        queue.remove(write);
        capacity.release();
        synchronized (lifecycleMonitor) {
            lifecycleMonitor.notifyAll();
        }
    }

    private void enqueueWhileLocked(PendingWrite write) {
        boolean interrupted = false;
        while (true) {
            try {
                queue.put(write);
                break;
            } catch (InterruptedException stopped) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}