/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.journal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
/** Validates protected durable append, replay, restart, tamper detection and key custody. */
class FileOccurrenceJournalTest {
    private static final byte[] JOURNAL_KEY = new byte[32];

    @Test
    @DisplayName("THEMIS-JOURNAL-0001 Intact journal preserves source occurrences after reopen")
    void journalReplaysOriginalOccurrencesAfterAServiceRestart(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        Occurrence first = occurrence("BOOTSTRAP_LOAD");
        Occurrence second = occurrence("RECOVERY_COMPLETE");
        FileOccurrenceJournal writer = new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec());

        writer.append(first);
        writer.append(second);
        List<Occurrence> replayed = new FileOccurrenceJournal(journalPath, JOURNAL_KEY,
                new CanonicalJsonCodec()).replay();

        assertEquals(List.of(first, second), replayed);
    }

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.01 Reopen with an incorrect key")
    void journalFailsClosedOnAnIncorrectHmacKey(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).append(occurrence("LOAD"));
        byte[] wrongKey = new byte[32];
        wrongKey[0] = 1;

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, wrongKey, new CanonicalJsonCodec()).replay());
    }

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.02 Reopen a journal containing a mutated record")
    void journalFailsClosedOnTampering(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).append(occurrence("LOAD"));
        byte[] bytes = Files.readAllBytes(journalPath);
        int payloadIndex = new String(bytes, java.nio.charset.StandardCharsets.UTF_8).indexOf("payload");
        bytes[payloadIndex + 12] ^= 0x01;
        Files.write(journalPath, bytes);

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).replay());
    }

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.03 Reopen a journal containing a truncated record")
    void journalRejectsAnIncompleteFinalWrite(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).append(occurrence("LOAD"));
        byte[] bytes = Files.readAllBytes(journalPath);
        Files.write(journalPath, java.util.Arrays.copyOf(bytes, bytes.length - 1));

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).replay());
    }

    @Test
    @DisplayName("THEMIS-JOURNAL-0001.04 Reject a custody path with unsupported permissions")
    void journalRejectsUnsupportedDirectoryPermissions(@TempDir Path directory) throws Exception {
        Path protectedDirectory = Files.createDirectory(directory.resolve("protected"));
        Files.setPosixFilePermissions(protectedDirectory, EnumSet.of(PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE, PosixFilePermission.GROUP_READ));
        Path journalPath = protectedDirectory.resolve("themis-occurrences.jsonl");

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec())
                        .append(occurrence("LOAD")));
    }

    private static Occurrence occurrence(String outcome) {
        return new Occurrence(UUID.randomUUID(), Instant.parse("2026-01-01T00:00:00Z"),
                "opaque-identity", "bootstrap.recovery", outcome);
    }

    @Test
    void protectedSourceAndCaptureTimeSurviveReopenWithoutUpgradingLegacyFacts(@TempDir Path directory)
            throws Exception {
        var path = directory.resolve("protected/source.jsonl");
        var custody = new FileOccurrenceJournal(path, JOURNAL_KEY, new CanonicalJsonCodec());
        var legacy = occurrence("LEGACY");
        custody.append(legacy);
        var component = net.fhirfactory.harmonia.model.core.naming.Topic.builder()
                .addEntry("Component", "Central", "1").build();
        var origin = new net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference(
                "Synthetic", component, UUID.randomUUID());
        var time = Instant.parse("2026-01-01T12:13:14.123456789Z");
        var source = new SourceJournal(custody, origin, java.time.Clock.fixed(time, java.time.ZoneOffset.UTC));
        var event = occurrence("RECOVERY");
        var stamped = source.appendForCapture(event);
        assertEquals(event.originalTime(), stamped.originalTime());
        assertEquals(time, stamped.capturedAt());
        assertEquals(origin, stamped.origin());
        assertThrows(JournalException.class, () -> source.append(stamped));
        assertEquals(List.of(legacy, stamped),
                new FileOccurrenceJournal(path, JOURNAL_KEY, new CanonicalJsonCodec()).replay());
    }
}
