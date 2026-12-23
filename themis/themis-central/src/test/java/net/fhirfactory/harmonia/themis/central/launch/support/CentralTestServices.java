/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch.support;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.SourceJournal;

/** Test-only provider for explicit, recorded local authority ports in separate-process integration scenarios. */
public final class CentralTestServices implements SourceJournal.Identity, MandatoryAuditCapture, ProcessingPermissionSource,
        ControlSignalSink {
    /** Bind the synthetic node to the same original identity after process replacement. */
    @Override
    public SoftwareComponentInstanceReference authenticatedOrigin(String node) {
        if (node == null || node.isBlank()) {
            throw new IllegalArgumentException("Missing test node");
        }
        return new SoftwareComponentInstanceReference("Synthetic",
                Topic.builder().addEntry("Component", "ThemisCentral", "1").build(),
                UUID.nameUUIDFromBytes(node.getBytes(StandardCharsets.UTF_8)));
    }

    /** The recovery process alone receives a separate grant for this source's initial revision. */
    @Override
    public boolean importConfirmed(Occurrence occurrence) {
        String grant = System.getProperty("themis.test.bootstrap-import-source");
        if (grant == null || grant.isBlank() || occurrence == null || occurrence.capturedAt() == null
                || !authenticatedOrigin(grant).equals(occurrence.origin())
                || !occurrence.outcomeCode().equals("INITIAL_REPOSITORY_LOAD_COMMITTED_1")) {
            return false;
        }
        String operation = occurrence.occurrenceId().toString();
        return !isWithheld(operation, occurrence) && recordAuditOutcome("IMPORT_PERMITTED", operation, "1", occurrence)
                && recordAuditOutcome("CONFIRMED", operation, "1", occurrence);
    }

    /** Test fixture confirms its controlled audit capture boundary. */
    @Override
    public boolean captureConfirmed(Occurrence occurrence) {
        if (occurrence == null) {
            return false;
        }
        String operationId = correlatedOperationId(occurrence);
        String revision = correlatedRevision(occurrence);
        if (operationId != null && isWithheld(operationId, occurrence)) {
            recordAuditOutcome("WITHHELD", operationId, revision, occurrence);
            return false;
        }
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
        if (blockedOperationId != null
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
        return recordAuditOutcome("CONFIRMED", operationId, revision, occurrence);
    }

    /** Test fixture supplies explicit local permission or a controlled withheld-state scenario. */
    @Override
    public boolean mayProcess() {
        String permissionFile = System.getProperty("themis.test.processing-permission-file");
        if (permissionFile != null && !permissionFile.isBlank() && Files.isRegularFile(Path.of(permissionFile))) {
            try {
                return Boolean.parseBoolean(Files.readString(Path.of(permissionFile)).strip());
            } catch (IOException unavailable) {
                return false;
            }
        }
        return Boolean.parseBoolean(System.getProperty("themis.test.processing-permission", "true"));
    }

    /** Keeps the fixture's essential permission independent of its ordinary-processing decision. */
    @Override
    public boolean mayProcessEssential() {
        return Boolean.parseBoolean(System.getProperty("themis.test.essential-processing-permission",
                System.getProperty("themis.test.processing-permission", "true")));
    }

    private static String correlatedOperationId(Occurrence occurrence) {
        if (occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_COMMITTED_")
                || occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_RECONCILED_")) {
            return occurrence.occurrenceId().toString();
        }
        if (occurrence.outcomeCode().equals("POLICY_REPOSITORY_LOAD_COMMITTED")) {
            int separator = occurrence.context().lastIndexOf(':');
            if (separator > 0) {
                try {
                    return java.util.UUID.fromString(occurrence.context().substring(0, separator)).toString();
                } catch (IllegalArgumentException invalid) {
                    return null;
                }
            }
        }
        return null;
    }

    private static String correlatedRevision(Occurrence occurrence) {
        String value = occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_")
                ? occurrence.outcomeCode().substring(occurrence.outcomeCode().lastIndexOf('_') + 1)
                : occurrence.context().substring(occurrence.context().lastIndexOf(':') + 1);
        return value.matches("[1-9][0-9]{0,18}") ? value : "UNKNOWN";
    }

    private static boolean isWithheld(String operationId, Occurrence occurrence) {
        String path = System.getProperty("themis.test.audit-withhold-operation-id-file");
        if (path == null || path.isBlank() || !Files.exists(Path.of(path))) {
            return false;
        }
        try {
            return Files.readAllLines(Path.of(path)).stream().map(String::strip)
                    .anyMatch(value -> value.equals(operationId)
                            || (value.equals("BOOTSTRAP")
                            && occurrence.outcomeCode().startsWith("INITIAL_REPOSITORY_LOAD_")));
        } catch (IOException unavailable) {
            return true;
        }
    }

    private static boolean recordAuditOutcome(String outcome, String operationId, String revision,
                                              Occurrence occurrence) {
        String path = System.getProperty("themis.test.audit-acknowledgement-log-file");
        if (path == null || path.isBlank()) {
            return true;
        }
        String record = outcome + " operationId=" + operationId + " revision=" + revision
                + " occurrenceId=" + occurrence.occurrenceId() + " outcomeCode=" + occurrence.outcomeCode()
                + " observedAt=" + Instant.now()
                + System.lineSeparator();
        try {
            Files.writeString(Path.of(path), record, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException unavailable) {
            return false;
        }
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