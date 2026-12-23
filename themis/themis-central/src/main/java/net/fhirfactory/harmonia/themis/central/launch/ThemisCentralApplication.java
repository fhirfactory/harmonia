/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;

/** Production entry point for one independently configured Themis Central JVM. */
public final class ThemisCentralApplication {
    private ThemisCentralApplication() {
    }

    /**
     * Loads one explicit properties file, assembles Central, and holds the process until graceful JVM shutdown.
     *
     * @param arguments exactly one protected deployment configuration path
     */
    public static void main(String[] arguments) {
        if (arguments == null || arguments.length != 1) {
            System.err.println("THEMIS_CENTRAL_STATUS=FAILED reason=CONFIGURATION_PATH_REQUIRED");
            System.exit(2);
        }
        CentralRuntime runtime = null;
        try {
            CentralConfiguration configuration = CentralConfiguration.load(Path.of(arguments[0]));
            System.out.println("THEMIS_CENTRAL_STATUS=STARTING nodeId=" + configuration.centralNodeId());
            runtime = CentralAssembly.start(configuration);
            CentralRuntime activeRuntime = runtime;
            Runtime.getRuntime().addShutdownHook(new Thread(activeRuntime::close,
                    "themis-central-shutdown-" + configuration.centralNodeId()));
            System.out.println("THEMIS_CENTRAL_STATUS=" + runtime.status().status()
                    + " nodeId=" + runtime.centralNodeId());
            new CountDownLatch(1).await();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        } catch (Exception unavailable) {
            if (runtime != null) {
                runtime.close();
            }
            System.err.println("THEMIS_CENTRAL_STATUS=FAILED reason=STARTUP_AUTHORITY_UNAVAILABLE causeType="
                    + unavailable.getClass().getSimpleName() + " detail=" + safeStartupDetail(unavailable));
            System.exit(1);
        }
    }

    /** Redacts credential, identity and connection material before an operator-facing startup diagnostic. */
    private static String safeStartupDetail(Exception failure) {
        String message = failure.getMessage();
        String redacted = message == null || message.isBlank() ? "no-safe-detail"
                : message.replaceAll("(?i)jdbc:[^\\s,;]+", "jdbc:<redacted>")
                .replaceAll("(?i)(password|secret|token|credential)(=|\\s+)[^\\s,;]+", "$1$2<redacted>")
                .replaceAll("oidc:[0-9a-fA-F]{64}", "oidc:<redacted>")
                .replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "<redacted-email>")
                .replaceAll("(?i)(authorization|bearer)\\s+[^\\s,;]+", "$1 <redacted>")
                .replaceAll("[\\r\\n\\t]+", " ").strip();
        SQLException sqlFailure = findSqlFailure(failure);
        if (sqlFailure != null) {
            redacted += " sqlType=" + sqlFailure.getClass().getSimpleName()
                    + " sqlState=" + sqlFailure.getSQLState() + " vendorCode=" + sqlFailure.getErrorCode();
        }
        return redacted.length() <= 240 ? redacted : redacted.substring(0, 240);
    }

    private static SQLException findSqlFailure(Throwable failure) {
        for (Throwable cause = failure; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlFailure) {
                return sqlFailure;
            }
        }
        return null;
    }
}