/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.journal;

import java.io.IOException;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
/**
 * Protected append-only occurrence journal with file locking, sequence/hash
 * chaining, HMAC verification, owner-only permissions and forced writes.
 * This is Themis recovery source material, not Kleio AuditEvent capture.
 */
public final class FileOccurrenceJournal implements OccurrenceJournal {
    private static final long MAX_JOURNAL_BYTES = 64L * 1024 * 1024;
    private static final int MAX_RECORD_BYTES = 65_536;
    private static final int MAX_RECORDS = 100_000;
    private static final String ZERO_HASH = "0".repeat(64);
    private static final Set<PosixFilePermission> DIRECTORY_PERMISSIONS = Set.of(
            PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE);
    private static final Set<PosixFilePermission> FILE_PERMISSIONS = Set.of(
            PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
    private static final ConcurrentHashMap<Path, ReentrantLock> PROCESS_LOCKS = new ConcurrentHashMap<>();
    private final Path journalPath;
    private final byte[] hmacKey;
    private final CanonicalJsonCodec json;

    /**
     * Configures an owner-protected journal path, a cloned HMAC key and the bounded canonical record codec.
     *
     * @param journalPath deployment-protected append-only journal location
     * @param hmacKey external secret bytes used to authenticate each chained record
     * @param json bounded canonical JSON codec
     * @throws NullPointerException if a required argument is {@code null}
     * @throws IllegalArgumentException if the HMAC key is shorter than 32 bytes or longer than 128 bytes
     */
    public FileOccurrenceJournal(Path journalPath, byte[] hmacKey, CanonicalJsonCodec json) {
        this.journalPath = Objects.requireNonNull(journalPath, "journalPath").toAbsolutePath().normalize();
        this.hmacKey = Objects.requireNonNull(hmacKey, "hmacKey").clone();
        if (this.hmacKey.length < 32 || this.hmacKey.length > 128) {
            throw new IllegalArgumentException("journal HMAC key must contain 32 to 128 bytes");
        }
        this.json = Objects.requireNonNull(json, "json");
    }

    /**
     * Verifies the existing chain under process and OS file locks, appends the next sequence with HMAC and predecessor
     * hash, then forces the file before returning success. A capacity or integrity failure withholds the operation.
     *
     * @param occurrence attributable restricted-operation facts to preserve for later reconciliation
     * @throws JournalException if path protection, integrity, capacity, cryptography or durable write fails
     * @throws NullPointerException if occurrence is {@code null}
     */
    @Override
    public void append(Occurrence occurrence) throws JournalException {
        Objects.requireNonNull(occurrence, "occurrence");
        withExclusiveLock(() -> {
            try (FileChannel channel = openChannel()) {
                try (FileLock ignored = channel.lock()) {
                    JournalState current = verifyJournal(readBytes(channel));
                    long nextSequence = Math.addExact(current.sequence(), 1);
                    byte[] occurrenceBytes = encodeOccurrence(occurrence);
                    String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(occurrenceBytes);
                    Map<String, Object> authenticated = fields(nextSequence, current.headHash(), payload);
                    String mac = hmac(authenticated);
                    Map<String, Object> complete = new LinkedHashMap<>(authenticated);
                    complete.put("hmac", mac);
                    byte[] line = json.encode(complete);
                    if (line.length > MAX_RECORD_BYTES || current.sequence() >= MAX_RECORDS
                            || channel.size() + line.length + 1L > MAX_JOURNAL_BYTES) {
                        throw new JournalException("occurrence journal capacity bound is reached");
                    }
                    channel.position(channel.size());
                    ByteBuffer output = ByteBuffer.allocate(line.length + 1);
                    output.put(line).put((byte) '\n').flip();
                    while (output.hasRemaining()) {
                        if (channel.write(output) <= 0) {
                            throw new JournalException("Journal write made no progress");
                        }
                    }
                    channel.force(true);
                    return null;
                }
            } catch (JournalException failure) {
                throw failure;
            } catch (IOException | GeneralSecurityException failure) {
                throw new JournalException("occurrence journal append could not be completed", failure);
            }
        });
    }

    /**
     * Reads and verifies every record under both locks before returning an immutable replay list; any chain, HMAC or
     * canonical-encoding failure prevents partial replay.
     *
     * @return all source occurrences in original sequence order
     * @throws JournalException if the journal cannot be read or any record fails integrity validation
     */
    @Override
    public List<Occurrence> replay() throws JournalException {
        return withExclusiveLock(() -> {
            try (FileChannel channel = openChannel()) {
                try (FileLock ignored = channel.lock()) {
                    return verifyJournal(readBytes(channel)).occurrences();
                }
            } catch (JournalException failure) {
                throw failure;
            } catch (IOException | GeneralSecurityException failure) {
                throw new JournalException("occurrence journal replay could not establish integrity", failure);
            }
        });
    }

    private FileChannel openChannel() throws IOException, JournalException {
        Path parent = journalPath.getParent();
        if (parent == null) {
            throw new JournalException("occurrence journal has no protected parent directory");
        }
        if (!Files.exists(parent, LinkOption.NOFOLLOW_LINKS)) {
            Files.createDirectories(parent);
            setOwnerOnlyPermissions(parent, DIRECTORY_PERMISSIONS);
        }
        verifyOwnerOnly(parent, DIRECTORY_PERMISSIONS);
        if (Files.isSymbolicLink(journalPath)) {
            throw new JournalException("occurrence journal path must not be a symbolic link");
        }
        if (!Files.exists(journalPath, LinkOption.NOFOLLOW_LINKS)) {
            Files.createFile(journalPath, PosixFilePermissions.asFileAttribute(FILE_PERMISSIONS));
        }
        if (!Files.isRegularFile(journalPath, LinkOption.NOFOLLOW_LINKS)) {
            throw new JournalException("occurrence journal path is not a regular file");
        }
        verifyOwnerOnly(journalPath, FILE_PERMISSIONS);
        return FileChannel.open(journalPath, StandardOpenOption.READ, StandardOpenOption.WRITE,
                LinkOption.NOFOLLOW_LINKS);
    }

    private static void setOwnerOnlyPermissions(Path path, Set<PosixFilePermission> permissions)
            throws IOException, JournalException {
        try {
            Files.setPosixFilePermissions(path, permissions);
        } catch (UnsupportedOperationException unsupported) {
            throw new JournalException("owner-only POSIX permissions are required for the occurrence journal", unsupported);
        }
    }

    private static void verifyOwnerOnly(Path path, Set<PosixFilePermission> required)
            throws IOException, JournalException {
        try {
            Set<PosixFilePermission> actual = Files.getPosixFilePermissions(path, LinkOption.NOFOLLOW_LINKS);
            if (!actual.containsAll(required) || actual.stream().anyMatch(permission ->
                    permission.name().startsWith("GROUP_") || permission.name().startsWith("OTHERS_"))) {
                throw new JournalException("occurrence journal custody path must be owner-only");
            }
        } catch (UnsupportedOperationException unsupported) {
            throw new JournalException("owner-only POSIX permissions are required for the occurrence journal", unsupported);
        }
    }

    private static byte[] readBytes(FileChannel channel) throws IOException, JournalException {
        long size = channel.size();
        if (size > MAX_JOURNAL_BYTES) {
            throw new JournalException("occurrence journal exceeds its configured capacity");
        }
        ByteBuffer input = ByteBuffer.allocate((int) size);
        channel.position(0);
        while (input.hasRemaining()) {
            if (channel.read(input) < 0) {
                throw new JournalException("occurrence journal changed while being read");
            }
        }
        return input.array();
    }

    private JournalState verifyJournal(byte[] bytes) throws JournalException, GeneralSecurityException {
        if (bytes.length == 0) {
            return new JournalState(List.of(), 0, ZERO_HASH);
        }
        if (bytes[bytes.length - 1] != '\n') {
            throw new JournalException("occurrence journal ends with an incomplete record");
        }
        List<Occurrence> occurrences = new ArrayList<>();
        String previousHash = ZERO_HASH;
        long expectedSequence = 1;
        int start = 0;
        for (int index = 0; index < bytes.length; index++) {
            if (bytes[index] != '\n') {
                continue;
            }
            int recordLength = index - start;
            if (recordLength == 0 || recordLength > MAX_RECORD_BYTES || expectedSequence > MAX_RECORDS) {
                throw new JournalException("occurrence journal record violates size or sequence bounds");
            }
            byte[] line = java.util.Arrays.copyOfRange(bytes, start, index);
            Map<String, Object> record;
            try {
                record = asObject(json.decodeCanonical(line));
            } catch (RuntimeException invalid) {
                throw new JournalException("occurrence journal record encoding is invalid", invalid);
            }
            requireKeys(record, "sequence", "previousHash", "payload", "hmac");
            long sequence = longValue(record.get("sequence"));
            String recordedPrevious = text(record.get("previousHash"));
            String payload = text(record.get("payload"));
            String recordedMac = text(record.get("hmac"));
            if (sequence != expectedSequence || !previousHash.equals(recordedPrevious)
                    || payload == null || recordedMac == null || !recordedMac.matches("[0-9a-f]{64}")) {
                throw new JournalException("occurrence journal chain is inconsistent");
            }
            Map<String, Object> authenticated = fields(sequence, recordedPrevious, payload);
            if (!MessageDigest.isEqual(HexFormat.of().parseHex(recordedMac),
                    HexFormat.of().parseHex(hmac(authenticated)))) {
                throw new JournalException("occurrence journal authentication failed");
            }
            byte[] occurrenceBytes;
            try {
                occurrenceBytes = Base64.getUrlDecoder().decode(payload);
            } catch (IllegalArgumentException invalid) {
                throw new JournalException("occurrence journal payload encoding is invalid", invalid);
            }
            occurrences.add(decodeOccurrence(occurrenceBytes));
            previousHash = sha256(line);
            expectedSequence++;
            start = index + 1;
        }
        return new JournalState(List.copyOf(occurrences), expectedSequence - 1, previousHash);
    }

    private byte[] encodeOccurrence(Occurrence occurrence) {
        Map<String, Object> payload = new LinkedHashMap<>(Map.of("occurrenceId", occurrence.occurrenceId().toString(),
                "originalTime", occurrence.originalTime().toString(), "actorIdentity", occurrence.actorIdentity(),
                "context", occurrence.context(), "outcomeCode", occurrence.outcomeCode()));
        if (occurrence.origin() != null) {
            payload.put("origin", occurrence.origin().toCanonicalString());
            payload.put("capturedAt", occurrence.capturedAt().toString());
        }
        return json.encode(payload);
    }

    private Occurrence decodeOccurrence(byte[] bytes) throws JournalException {
        try {
            Map<String, Object> fields = asObject(json.decodeCanonical(bytes));
            boolean attributed = fields.containsKey("origin");
            if (attributed) {
                requireKeys(fields, "occurrenceId", "originalTime", "actorIdentity", "context", "outcomeCode",
                        "origin", "capturedAt");
            } else {
                requireKeys(fields, "occurrenceId", "originalTime", "actorIdentity", "context", "outcomeCode");
            }
            return new Occurrence(UUID.fromString(text(fields.get("occurrenceId"))),
                    java.time.Instant.parse(text(fields.get("originalTime"))), text(fields.get("actorIdentity")),
                    text(fields.get("context")), text(fields.get("outcomeCode")),
                    attributed ? SoftwareComponentInstanceReference.fromCanonicalString(text(fields.get("origin"))) : null,
                    attributed ? java.time.Instant.parse(text(fields.get("capturedAt"))) : null);
        } catch (RuntimeException invalid) {
            throw new JournalException("occurrence journal source record is invalid", invalid);
        }
    }

    private String hmac(Map<String, Object> values) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(hmacKey, "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(json.encode(values)));
    }

    private static Map<String, Object> fields(long sequence, String previousHash, String payload) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("sequence", sequence);
        values.put("previousHash", previousHash);
        values.put("payload", payload);
        return values;
    }

    private static String sha256(byte[] value) throws GeneralSecurityException {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
    }

    private <T> T withExclusiveLock(JournalOperation<T> operation) throws JournalException {
        ReentrantLock processLock = PROCESS_LOCKS.computeIfAbsent(journalPath, ignored -> new ReentrantLock());
        processLock.lock();
        try {
            return operation.run();
        } finally {
            processLock.unlock();
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(Object value) throws JournalException {
        if (!(value instanceof Map<?, ?> map)) {
            throw new JournalException("occurrence journal record is not an object");
        }
        return (Map<String, Object>) map;
    }

    private static void requireKeys(Map<String, Object> values, String... required) throws JournalException {
        if (values.size() != required.length || !values.keySet().containsAll(List.of(required))) {
            throw new JournalException("occurrence journal record has missing or unknown fields");
        }
    }

    private static long longValue(Object value) throws JournalException {
        if (!(value instanceof java.math.BigDecimal number)) {
            throw new JournalException("occurrence journal sequence is invalid");
        }
        try {
            return number.longValueExact();
        } catch (ArithmeticException invalid) {
            throw new JournalException("occurrence journal sequence is invalid", invalid);
        }
    }

    private static String text(Object value) throws JournalException {
        if (!(value instanceof String text)) {
            throw new JournalException("occurrence journal string field is invalid");
        }
        return text;
    }

    /** Retain the verified chain position for the next append under the same lock. */
    private record JournalState(List<Occurrence> occurrences, long sequence, String headHash) {
    }

    /** Run one protected journal operation under the process lock and release it even on failure. */
    @FunctionalInterface
    private interface JournalOperation<T> {
        /** Propagate custody failure without returning partially verified evidence. */
        T run() throws JournalException;
    }
}