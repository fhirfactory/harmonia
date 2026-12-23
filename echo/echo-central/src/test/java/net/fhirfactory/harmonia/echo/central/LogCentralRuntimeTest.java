/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import org.junit.jupiter.api.Test;

/** Proves viewer startup isolation from essential Log-Central persistence and receipt lifecycles. */
class LogCentralRuntimeTest {
    @Test
    void themisViewerStartupFailureLeavesEssentialLoggingActiveAndUsesSafeDiagnostic() {
        RecordingLifecycle persistence = new RecordingLifecycle();
        RecordingLifecycle receiver = new RecordingLifecycle();
        RecordingLifecycle themis = new RecordingLifecycle(new IllegalStateException("SYNTHETIC_MRN_MARKER"));
        RecordingLifecycle retrieval = new RecordingLifecycle();
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver, () -> viewer(themis, retrieval));
        ByteArrayOutputStream diagnostic = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(diagnostic, true, StandardCharsets.UTF_8));

        try {
            runtime.start();

            assertTrue(persistence.started);
            assertTrue(receiver.started);
            assertEquals(1, themis.startCount);
            assertEquals(0, retrieval.startCount);
            assertEquals(0, persistence.closeCount);
            assertEquals(0, receiver.closeCount);
            assertFalse(runtime.retrievalAvailable());
            assertTrue(diagnostic.toString(StandardCharsets.UTF_8)
                    .contains("HARMONIA_ECHO_CENTRAL_VIEWER_UNAVAILABLE"));
            assertFalse(diagnostic.toString(StandardCharsets.UTF_8).contains("SYNTHETIC_MRN_MARKER"));
        } finally {
            try {
                runtime.close();
            } finally {
                System.setErr(originalError);
            }
        }

        assertEquals(1, persistence.closeCount);
        assertEquals(1, receiver.closeCount);
    }

    @Test
    void retrievalBindFailureLeavesEssentialLoggingActive() {
        RecordingLifecycle persistence = new RecordingLifecycle();
        RecordingLifecycle receiver = new RecordingLifecycle();
        RecordingLifecycle themis = new RecordingLifecycle();
        RecordingLifecycle retrieval = new RecordingLifecycle(new IllegalStateException("synthetic bind failure"));
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver, () -> viewer(themis, retrieval));

        runtime.start();

        assertTrue(persistence.started);
        assertTrue(receiver.started);
        assertEquals(1, themis.closeCount);
        assertEquals(1, retrieval.closeCount);
        assertEquals(0, persistence.closeCount);
        assertEquals(0, receiver.closeCount);
        assertFalse(runtime.retrievalAvailable());

        runtime.close();

        assertEquals(1, persistence.closeCount);
        assertEquals(1, receiver.closeCount);
    }

    @Test
    void essentialReceiverFailureStillAbortsCentralStartup() {
        RecordingLifecycle persistence = new RecordingLifecycle();
        RecordingLifecycle receiver = new RecordingLifecycle(new IllegalStateException("receiver unavailable"));
        RecordingLifecycle themis = new RecordingLifecycle();
        RecordingLifecycle retrieval = new RecordingLifecycle();
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver, () -> viewer(themis, retrieval));

        assertThrows(IllegalStateException.class, runtime::start);

        assertEquals(1, persistence.closeCount);
        assertEquals(1, receiver.closeCount);
        assertEquals(0, themis.startCount);
        assertEquals(0, retrieval.startCount);
        assertFalse(runtime.retrievalAvailable());
    }

    @Test
    void recoveryStartsViewerOnceDependenciesBecomeAvailable() {
        RecordingLifecycle persistence = new RecordingLifecycle();
        RecordingLifecycle receiver = new RecordingLifecycle();
        RecordingLifecycle themis = new RecordingLifecycle();
        RecordingLifecycle retrieval = new RecordingLifecycle();
        AtomicBoolean dependenciesAvailable = new AtomicBoolean();
        AtomicInteger factoryCalls = new AtomicInteger();
        List<EchoOperationalObservation> observations = new ArrayList<>();
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver, () -> {
            factoryCalls.incrementAndGet();
            return dependenciesAvailable.get() ? viewer(themis, retrieval)
                    : LogCentralRuntime.ViewerAttempt.unavailable(
                            LogCentralRuntime.ViewerAttempt.CONFIGURATION_UNAVAILABLE);
        }, observations::add);

        runtime.start();
        assertTrue(persistence.started);
        assertTrue(receiver.started);
        assertFalse(runtime.retrievalAvailable());
        assertEquals(new EchoOperationalObservation(EchoOperationalPath.VIEWER_ADVISORY,
                DeliveryOutcome.UNCONFIRMED), observations.getFirst());
        dependenciesAvailable.set(true);

        assertTrue(runtime.recoverRetrieval());
        assertTrue(runtime.retrievalAvailable());
        assertEquals(new EchoOperationalObservation(EchoOperationalPath.VIEWER_ADVISORY,
                DeliveryOutcome.ACCEPTED), observations.getLast());
        assertEquals(1, themis.startCount);
        assertEquals(1, retrieval.startCount);
        assertTrue(runtime.recoverRetrieval());
        assertEquals(2, factoryCalls.get());

        runtime.close();
        assertEquals(1, persistence.closeCount);
        assertEquals(1, receiver.closeCount);
        assertEquals(1, themis.closeCount);
        assertEquals(1, retrieval.closeCount);
    }

    @Test
    void rejectedReaderRecoversInPlaceWithoutRestartingEssentialServices() {
        RecordingLifecycle persistence = new RecordingLifecycle();
        RecordingLifecycle receiver = new RecordingLifecycle();
        AtomicBoolean readerFunctional = new AtomicBoolean(true);
        AtomicInteger viewerStarts = new AtomicInteger();
        AtomicInteger recoveries = new AtomicInteger();
        AtomicInteger factoryCalls = new AtomicInteger();
        LogCentralRuntime runtime = new LogCentralRuntime(persistence, receiver, () -> {
            factoryCalls.incrementAndGet();
            return LogCentralRuntime.ViewerAttempt.available(new LogCentralRuntime.Lifecycle() {
                @Override
                public void start() {
                    viewerStarts.incrementAndGet();
                }

                @Override
                public boolean functional() {
                    return readerFunctional.get();
                }

                @Override
                public void recover() {
                    recoveries.incrementAndGet();
                    readerFunctional.set(true);
                }

                @Override
                public String unavailableReasonCode() {
                    return LogCentralRuntime.ViewerAttempt.READER_UNAVAILABLE;
                }

                @Override
                public void close() {
                }
            });
        });

        runtime.start();
        assertTrue(runtime.retrievalAvailable());
        readerFunctional.set(false);
        assertFalse(runtime.retrievalAvailable());

        assertTrue(runtime.recoverRetrieval());
        assertTrue(runtime.retrievalAvailable());
        assertEquals(1, viewerStarts.get());
        assertEquals(1, recoveries.get());
        assertEquals(1, factoryCalls.get());
        assertEquals(1, persistence.startCount);
        assertEquals(1, receiver.startCount);

        runtime.close();
        assertEquals(1, persistence.closeCount);
        assertEquals(1, receiver.closeCount);
    }

    private static LogCentralRuntime.ViewerAttempt viewer(RecordingLifecycle themis,
                                                          RecordingLifecycle retrieval) {
        return LogCentralRuntime.ViewerAttempt.available(new LogCentralRuntime.Lifecycle() {
            @Override
            public void start() throws Exception {
                themis.start();
                retrieval.start();
            }

            @Override
            public void close() {
                retrieval.close();
                themis.close();
            }
        });
    }

    private static final class RecordingLifecycle implements LogCentralRuntime.Lifecycle {
        private final RuntimeException failure;
        private int startCount;
        private int closeCount;
        private boolean started;

        private RecordingLifecycle() {
            this(null);
        }

        private RecordingLifecycle(RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public void start() {
            startCount++;
            if (failure != null) {
                throw failure;
            }
            started = true;
        }

        @Override
        public void close() {
            closeCount++;
        }
    }
}