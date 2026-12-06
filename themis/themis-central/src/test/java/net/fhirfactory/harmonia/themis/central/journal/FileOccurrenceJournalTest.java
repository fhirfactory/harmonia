/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.journal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Validates protected durable append, replay, restart, tamper detection and key custody. */
class FileOccurrenceJournalTest {
    private static final byte[] JOURNAL_KEY = new byte[32];

    @Test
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
    void journalFailsClosedOnTamperingAndAChangedHmacKey(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).append(occurrence("LOAD"));
        byte[] bytes = Files.readAllBytes(journalPath);
        int payloadIndex = new String(bytes, java.nio.charset.StandardCharsets.UTF_8).indexOf("payload");
        bytes[payloadIndex + 12] ^= 0x01;
        Files.write(journalPath, bytes);

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).replay());
        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, new byte[32], new CanonicalJsonCodec()).replay());
    }

    @Test
    void journalRejectsAnIncompleteFinalWrite(@TempDir Path directory) throws Exception {
        Path journalPath = directory.resolve("protected/themis-occurrences.jsonl");
        new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).append(occurrence("LOAD"));
        byte[] bytes = Files.readAllBytes(journalPath);
        Files.write(journalPath, java.util.Arrays.copyOf(bytes, bytes.length - 1));

        assertThrows(JournalException.class,
                () -> new FileOccurrenceJournal(journalPath, JOURNAL_KEY, new CanonicalJsonCodec()).replay());
    }

    private static Occurrence occurrence(String outcome) {
        return new Occurrence(UUID.randomUUID(), Instant.parse("2026-01-01T00:00:00Z"),
                "opaque-identity", "bootstrap.recovery", outcome);
    }
}