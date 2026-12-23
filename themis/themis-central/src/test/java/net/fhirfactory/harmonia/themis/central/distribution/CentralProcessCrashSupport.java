/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.management.JGroupsCentralManagementClient;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;

/** Bounded separate-process shutdown while a real repository operation awaits its post-commit evidence result. */
final class CentralProcessCrashSupport {
    private CentralProcessCrashSupport() {
    }

    /**
     * Holds a load after durable commit, requests graceful process shutdown, and requires the client to observe
     * an unresolved response rather than an invented success.
     *
     * @param process Central child process under shutdown
     * @param log process-local safe status/audit marker stream
     * @param client authorized manager channel to that Central
     * @param content complete candidate repository
     * @param operationId stable operation identity used for later reconciliation
     * @param expectedCurrentRevision expected durable head before the in-flight operation
     * @param administrator current signed manager Passport
     */
    static void stopAfterCommittedLoad(Process process, Path log, JGroupsCentralManagementClient client,
                                       PolicyRepositoryContent content, UUID operationId,
                                       long expectedCurrentRevision, SignedPassport administrator) throws Exception {
        Path barrier = log.resolveSibling(log.getFileName() + ".audit-operation-id");
        CentralProcessHaSupport.writeProtected(barrier, operationId.toString());
        FutureTask<RepositoryRevision> inFlight = new FutureTask<>(() ->
                client.load(content, operationId, expectedCurrentRevision, administrator));
        new Thread(inFlight, "central-graceful-in-flight-load").start();
        CentralProcessHaSupport.awaitStatus(process, log,
                "THEMIS_TEST_POST_COMMIT_AUDIT_BARRIER operationId=" + operationId, 30);

        process.destroy();
        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Central did not drain within the bounded graceful-shutdown interval");
        }
        ExecutionException unresolved = assertThrows(ExecutionException.class,
                () -> inFlight.get(25, TimeUnit.SECONDS));
        assertFalse(unresolved.getCause() instanceof CentralManagementFailureException,
                "the server must not report a policy or validation failure after it was terminated");
        String failure = unresolved.getCause() == null ? "" : String.valueOf(unresolved.getCause().getMessage());
        assertTrue(failure.toLowerCase(java.util.Locale.ROOT).contains("timeout")
                        || failure.toLowerCase(java.util.Locale.ROOT).contains("unresolved"),
                "the missing response must remain a transport uncertainty; result=" + failure);
    }
}