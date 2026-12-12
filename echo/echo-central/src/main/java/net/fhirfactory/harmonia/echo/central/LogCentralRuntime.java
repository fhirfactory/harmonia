/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.transport.JGroupsLogCentralReceiver;

/**
 * In-process Log-Central lifecycle composition. Essential persistence and receipt start independently of the
 * operator-facing Themis management and Retrieval lifecycles; no new process or deployment boundary is introduced.
 */
public final class LogCentralRuntime implements AutoCloseable {
    private final Lifecycle persistence;
    private final Lifecycle receiver;
    private final ViewerFactory viewerFactory;
    private volatile Lifecycle viewer;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicBoolean retrievalAvailable = new AtomicBoolean();

    /**
     * Binds the existing essential and viewer services without making delivery depend on viewer startup.
     *
     * @param persistence bounded authoritative Logging write service
     * @param receiver secured dual-domain event receiver
     * @param viewerFactory lazily creates the operator-facing Themis and Retrieval services
     * @throws NullPointerException if a required lifecycle dependency is absent
     */
    public LogCentralRuntime(LogCentralPersistenceService persistence, JGroupsLogCentralReceiver receiver,
                             ViewerFactory viewerFactory) {
        this(lifecycle(Objects.requireNonNull(persistence, "persistence")::start, persistence::close),
                lifecycle(Objects.requireNonNull(receiver, "receiver")::start, receiver::close),
                viewerFactory);
    }

    /** Supplies essential and lazy viewer lifecycle collaborators for component verification. */
    public LogCentralRuntime(Lifecycle persistence, Lifecycle receiver, ViewerFactory viewerFactory) {
        this.persistence = Objects.requireNonNull(persistence, "persistence");
        this.receiver = Objects.requireNonNull(receiver, "receiver");
        this.viewerFactory = Objects.requireNonNull(viewerFactory, "viewerFactory");
    }

    /** Starts essential persistence/receipt first; viewer failure is isolated and does not stop admitted Logging. */
    public synchronized void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Log-Central runtime is already started or closed");
        }
        try {
            persistence.start();
            receiver.start();
        } catch (Exception unavailable) {
            closeSafely(receiver);
            closeSafely(persistence);
            closed.set(true);
            throw new IllegalStateException("Log-Central essential runtime could not start safely");
        }
        recoverRetrieval();
    }

    /** Reports whether the operator-facing Retrieval API and its Themis management dependency both started. */
    public boolean retrievalAvailable() {
        Lifecycle activeViewer = viewer;
        boolean available = started.get() && !closed.get() && activeViewer != null && activeViewer.functional();
        retrievalAvailable.set(available);
        return available;
    }

    /** Attempts to start or recover the optional viewer without interrupting essential receipt or persistence. */
    public synchronized boolean recoverRetrieval() {
        if (!started.get() || closed.get()) {
            return false;
        }
        Lifecycle activeViewer = viewer;
        if (activeViewer != null) {
            if (activeViewer.functional()) {
                retrievalAvailable.set(true);
                return true;
            }
            try {
                activeViewer.recover();
                boolean recovered = activeViewer.functional();
                retrievalAvailable.set(recovered);
                if (!recovered) {
                    reportViewerUnavailable(activeViewer.unavailableReasonCode());
                }
                return recovered;
            } catch (Exception unavailable) {
                retrievalAvailable.set(false);
                reportViewerUnavailable(activeViewer.unavailableReasonCode());
                return false;
            }
        }
        ViewerAttempt attempt;
        try {
            attempt = Objects.requireNonNull(viewerFactory.create(), "viewer attempt");
        } catch (Exception unavailable) {
            reportViewerUnavailable(ViewerAttempt.START_FAILED);
            return false;
        }
        if (attempt.lifecycle().isEmpty()) {
            reportViewerUnavailable(attempt.reasonCode());
            return false;
        }
        Lifecycle candidate = attempt.lifecycle().orElseThrow();
        try {
            candidate.start();
            viewer = candidate;
            boolean available = candidate.functional();
            retrievalAvailable.set(available);
            if (!available) {
                reportViewerUnavailable(candidate.unavailableReasonCode());
            }
            return available;
        } catch (Exception unavailable) {
            closeSafely(candidate);
            reportViewerUnavailable(candidate.unavailableReasonCode());
            return false;
        }
    }

    /** Stops Retrieval and new JGroups receipt before draining all admitted events to commit or evidenced loss. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        retrievalAvailable.set(false);
        boolean failed = viewer != null && !closeSafely(viewer);
        viewer = null;
        failed |= !closeSafely(receiver);
        failed |= !closeSafely(persistence);
        if (failed) {
            throw new IllegalStateException("Log-Central runtime cleanup did not complete safely");
        }
    }

    private static void reportViewerUnavailable(String reasonCode) {
        System.err.println("HARMONIA_ECHO_CENTRAL_VIEWER_UNAVAILABLE reason=" + reasonCode);
    }

    private static boolean closeSafely(AutoCloseable resource) {
        try {
            resource.close();
            return true;
        } catch (Exception unavailable) {
            // Cleanup details are not emitted; the caller records the aggregate lifecycle failure.
            return false;
        }
    }

    private static Lifecycle lifecycle(LifecycleOperation start, LifecycleOperation close) {
        return new Lifecycle() {
            @Override
            public void start() throws Exception {
                start.run();
            }

            @Override
            public void close() throws Exception {
                close.run();
            }
        };
    }

    @FunctionalInterface
    private interface LifecycleOperation {
        /** Runs one start or close operation while preserving its declared lifecycle failure. */
        void run() throws Exception;
    }

    /** Small host-lifecycle contract used to keep essential service state separate from viewer state. */
    public interface Lifecycle extends AutoCloseable {
        /** Starts one owned lifecycle component. */
        void start() throws Exception;

        /** Reports whether an already-started component can currently serve its optional viewer responsibility. */
        default boolean functional() {
            return true;
        }

        /** Refreshes a recoverable dependency without restarting already-running viewer services. */
        default void recover() throws Exception {
        }

        /** Returns one fixed operational reason when a previously started viewer becomes unavailable. */
        default String unavailableReasonCode() {
            return ViewerAttempt.START_FAILED;
        }

        /** Releases that component's owned resources. */
        @Override
        void close() throws Exception;
    }

    /** Builds viewer services on demand so their credentials and dependencies cannot block essential startup. */
    @FunctionalInterface
    public interface ViewerFactory {
        /** Creates one viewer lifecycle or returns a fixed unavailable outcome. */
        ViewerAttempt create() throws Exception;
    }

    /** Closed result type for an available viewer lifecycle or a fixed configuration-unavailable reason. */
    public record ViewerAttempt(Optional<Lifecycle> lifecycle, String reasonCode) {
        public static final String CONFIGURATION_UNAVAILABLE = "VIEWER_CONFIGURATION_UNAVAILABLE";
        public static final String READER_UNAVAILABLE = "VIEWER_READER_UNAVAILABLE";
        public static final String START_FAILED = "VIEWER_START_FAILED";
        private static final String AVAILABLE = "AVAILABLE";

        /** Rejects arbitrary reason text from entering operational diagnostics. */
        public ViewerAttempt {
            Objects.requireNonNull(lifecycle, "lifecycle");
            Objects.requireNonNull(reasonCode, "reasonCode");
            if (lifecycle.isPresent() != reasonCode.equals(AVAILABLE)
                    || !(reasonCode.equals(AVAILABLE) || reasonCode.equals(CONFIGURATION_UNAVAILABLE)
                    || reasonCode.equals(READER_UNAVAILABLE) || reasonCode.equals(START_FAILED))) {
                throw new IllegalArgumentException("viewer lifecycle outcome is invalid");
            }
        }

        /** Marks the optional viewer as ready for lifecycle start. */
        public static ViewerAttempt available(Lifecycle lifecycle) {
            return new ViewerAttempt(Optional.of(Objects.requireNonNull(lifecycle, "lifecycle")), AVAILABLE);
        }

        /** Reports an unavailable viewer using one of the two fixed diagnostic reason codes. */
        public static ViewerAttempt unavailable(String reasonCode) {
            if (!reasonCode.equals(CONFIGURATION_UNAVAILABLE) && !reasonCode.equals(READER_UNAVAILABLE)
                    && !reasonCode.equals(START_FAILED)) {
                throw new IllegalArgumentException("viewer unavailable reason is not permitted");
            }
            return new ViewerAttempt(Optional.empty(), reasonCode);
        }
    }
}