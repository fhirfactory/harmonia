/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.retrieval.LogRetrievalHttpServer;
import net.fhirfactory.harmonia.echo.central.transport.JGroupsLogCentralReceiver;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;

/**
 * In-process Log-Central lifecycle composition. It owns no new process boundary; the host starts the existing Themis
 * management client first and retains its lifecycle until Retrieval has stopped accepting operator requests.
 */
public final class LogCentralRuntime implements AutoCloseable {
    private final LogCentralPersistenceService persistence;
    private final JGroupsLogCentralReceiver receiver;
    private final JGroupsCentralManagementClient themisManagement;
    private final LogRetrievalHttpServer retrieval;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /** Binds the persistence, dual-domain receiver and in-process Retrieval API into one Central lifecycle. */
    public LogCentralRuntime(LogCentralPersistenceService persistence, JGroupsLogCentralReceiver receiver,
                             JGroupsCentralManagementClient themisManagement, LogRetrievalHttpServer retrieval) {
        this.persistence = Objects.requireNonNull(persistence, "persistence");
        this.receiver = Objects.requireNonNull(receiver, "receiver");
        this.themisManagement = Objects.requireNonNull(themisManagement, "themisManagement");
        this.retrieval = Objects.requireNonNull(retrieval, "retrieval");
    }

    /** Starts bounded persistence before event receipt, then starts the independent viewer endpoint. */
    public synchronized void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Log-Central runtime is already started or closed");
        }
        try {
            persistence.start();
            receiver.start();
            themisManagement.start();
            retrieval.start();
        } catch (Exception unavailable) {
            closeSafely(retrieval);
            closeSafely(themisManagement);
            closeSafely(receiver);
            closeSafely(persistence);
            closed.set(true);
            throw new IllegalStateException("Log-Central runtime could not start safely");
        }
    }

    /** Stops Retrieval and new JGroups receipt before draining all admitted events to commit or evidenced loss. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        boolean failed = !closeSafely(retrieval);
        failed |= !closeSafely(themisManagement);
        failed |= !closeSafely(receiver);
        failed |= !closeSafely(persistence);
        if (failed) {
            throw new IllegalStateException("Log-Central runtime cleanup did not complete safely");
        }
    }

    private static boolean closeSafely(AutoCloseable resource) {
        try {
            resource.close();
            return true;
        } catch (Exception unavailable) {
            // The original startup boundary remains the reported failure; cleanup details are not emitted here.
            return false;
        }
    }
}