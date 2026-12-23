/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.central.LogCentralRuntime;

/** Runnable entry point for one Echo Central JVM configured by a protected deployment properties file. */
public final class LogCentralApplication {
    private LogCentralApplication() {
    }

    /** Loads one explicit configuration and holds the process until bounded runtime shutdown is requested. */
    public static void main(String[] arguments) {
        if (arguments == null || arguments.length != 1) {
            System.err.println("HARMONIA_ECHO_CENTRAL_STATUS=FAILED reason=CONFIGURATION_PATH_REQUIRED");
            System.exit(2);
            return;
        }
        AtomicReference<LogCentralRuntime> runtime = new AtomicReference<>();
        AtomicReference<LogCentralThemisServices> themis = new AtomicReference<>();
        AtomicBoolean stopping = new AtomicBoolean();
        Runnable shutdown = () -> closeOnce(runtime, themis, stopping);
        try {
            LogCentralConfiguration configuration = LogCentralConfiguration.load(Path.of(arguments[0]));
            LogCentralThemisProvider provider = exactlyOneThemisProvider();
            LogCentralThemisServices services = provider.start(configuration);
            themis.set(services);
            LogCentralRuntime assembled = LogCentralAssembly.assemble(configuration, services);
            runtime.set(assembled);
            assembled.start();
            Thread hook = new Thread(shutdown, "harmonia-echo-central-shutdown-" + configuration.centralNodeId());
            Runtime.getRuntime().addShutdownHook(hook);
            System.out.println("HARMONIA_ECHO_CENTRAL_STATUS=STARTED nodeId=" + configuration.centralNodeId()
                    + " retrievalAvailable=" + assembled.retrievalAvailable());
            ScheduledExecutorService recovery = Executors.newSingleThreadScheduledExecutor(task -> {
                Thread thread = new Thread(task, "harmonia-echo-central-viewer-recovery");
                thread.setDaemon(true);
                return thread;
            });
            recovery.scheduleWithFixedDelay(() -> {
                if (!assembled.retrievalAvailable()) {
                    assembled.recoverRetrieval();
                }
            }, 30, 30, TimeUnit.SECONDS);
            try {
                new CountDownLatch(1).await();
            } finally {
                recovery.shutdownNow();
            }
        } catch (InterruptedException stoppedNormally) {
            Thread.currentThread().interrupt();
            shutdown.run();
        } catch (Exception unavailable) {
            shutdown.run();
            System.err.println("HARMONIA_ECHO_CENTRAL_STATUS=FAILED causeType="
                    + unavailable.getClass().getSimpleName());
            System.exit(1);
        }
    }

    private static LogCentralThemisProvider exactlyOneThemisProvider() {
        List<LogCentralThemisProvider> providers = ServiceLoader.load(LogCentralThemisProvider.class)
                .stream().map(ServiceLoader.Provider::get).toList();
        if (providers.size() != 1) {
            throw new IllegalStateException("exactly one existing Themis runtime provider is required");
        }
        return providers.getFirst();
    }

    private static void closeOnce(AtomicReference<LogCentralRuntime> runtime,
                                  AtomicReference<LogCentralThemisServices> themis,
                                  AtomicBoolean stopping) {
        if (!stopping.compareAndSet(false, true)) {
            return;
        }
        LogCentralRuntime active = runtime.get();
        if (active != null) {
            try {
                active.close();
            } catch (RuntimeException unavailable) {
                // Lifecycle failure details are withheld from operational output.
            }
        }
        LogCentralThemisServices services = themis.get();
        if (services != null) {
            try {
                services.close();
            } catch (Exception unavailable) {
                // Lifecycle failure details are withheld from operational output.
            }
        }
    }
}