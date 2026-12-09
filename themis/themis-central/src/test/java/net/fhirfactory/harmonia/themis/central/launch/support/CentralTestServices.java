/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.launch.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.TimeUnit;

import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import java.util.concurrent.CountDownLatch;

/** Test-only provider for explicit, recorded local authority ports in separate-process integration scenarios. */
public final class CentralTestServices implements MandatoryAuditCapture, ProcessingPermissionSource,
        ControlSignalSink {
    /** Test fixture confirms its controlled audit capture boundary. */
    @Override
    public boolean captureConfirmed(Occurrence occurrence) {
        String blockedOperationId = System.getProperty("themis.test.post-commit-audit-operation-id");
        String operationIdFile = System.getProperty("themis.test.post-commit-audit-operation-file");
        if ((blockedOperationId == null || blockedOperationId.isBlank()) && operationIdFile != null
                && Files.isRegularFile(Path.of(operationIdFile))) {
            try {
                blockedOperationId = Files.readString(Path.of(operationIdFile)).strip();
            } catch (IOException unavailable) {
                return false;
            }
        }
        if (occurrence != null && blockedOperationId != null
                && occurrence.outcomeCode().equals("POLICY_REPOSITORY_LOAD_COMMITTED")
                && occurrence.context().startsWith(blockedOperationId + ":")) {
            System.out.println("THEMIS_TEST_POST_COMMIT_AUDIT_BARRIER operationId=" + blockedOperationId);
            try {
                new CountDownLatch(1).await(60, TimeUnit.SECONDS);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return occurrence != null;
    }

    /** Test fixture supplies explicit local permission or a controlled withheld-state scenario. */
    @Override
    public boolean mayProcess() {
        return Boolean.parseBoolean(System.getProperty("themis.test.processing-permission", "true"));
    }

    /** Test fixture records no control action outside the process boundary. */
    @Override
    public void request(ControlSignal signal, String reasonCode) {
        if (signal == null || reasonCode == null || reasonCode.isBlank()) {
            throw new IllegalArgumentException("test control request is malformed");
        }
        String path = System.getProperty("themis.test.control-signal-file");
        if (path != null && !path.isBlank()) {
            try {
                Files.writeString(Path.of(path), signal.name() + " " + reasonCode + System.lineSeparator(),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException failure) {
                throw new IllegalStateException("test control-signal evidence cannot be persisted", failure);
            }
        }
    }
}