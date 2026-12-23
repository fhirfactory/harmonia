/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

/** Runnable process entry point for one independently launched Kybernetes CentralEngine member. */
public final class KybernetesCentralApplication {
    private KybernetesCentralApplication() {
    }

    /** Starts one CentralEngine from an absolute properties path and remains active until the process is stopped. */
    public static void main(String[] arguments) {
        if (arguments.length != 1) {
            System.err.println("KYBERNETES_CENTRAL_STATUS=CONFIGURATION_REQUIRED");
            System.err.println("Usage: KybernetesCentralApplication <absolute-properties-file>");
            System.exit(2);
            return;
        }
        KybernetesCentralAssembly.CentralRuntime runtime = null;
        try {
            Path configFile = Path.of(arguments[0]);
            if (!configFile.isAbsolute()) {
                throw new IllegalArgumentException("configuration path must be absolute");
            }
            KybernetesCentralConfiguration configuration = KybernetesCentralConfiguration.load(configFile);
            System.out.println("KYBERNETES_CENTRAL_STATUS=STARTING nodeId=" + configuration.engineSettings().nodeId());
            runtime = KybernetesCentralAssembly.launch(configuration);
            KybernetesCentralAssembly.CentralRuntime shutdownTarget = runtime;
            Runtime.getRuntime().addShutdownHook(new Thread(shutdownTarget::close,
                    "kybernetes-central-shutdown"));
            System.out.println("KYBERNETES_CENTRAL_STATUS=HTTP_LISTENING nodeId="
                    + configuration.engineSettings().nodeId());
            new CountDownLatch(1).await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception failure) {
            System.err.println("KYBERNETES_CENTRAL_STATUS=START_FAILED reason=" + failure.getClass().getSimpleName());
            System.exit(2);
        } finally {
            if (runtime != null) {
                runtime.close();
            }
        }
    }
}