/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Single-writer protected correspondence for one Themis service instance.
 * Deployment provides a dedicated private persistent directory and stable key.
 * The original observation and resulting epoch occupy one atomic record. An
 * acknowledged record is retained for inspection under the owner's retention
 * controls. Missing mounts, corruption or competing writers block activation.
 */
public final class IntegrityCustody implements AutoCloseable {
    private final Path directory;
    private final SecretKey key;
    private final FileChannel owner;
    private final SecureRandom random = new SecureRandom();
    private final CanonicalJsonCodec codec = new CanonicalJsonCodec();
    private final Map<UUID,ThemisIntegrityReport> pending = new LinkedHashMap<>();

    /** Authenticate every existing record before permitting any reporting activity. */
    public IntegrityCustody(Path directory, SecretKey key) throws IOException {
        this.directory = directory;
        this.key = Objects.requireNonNull(key);
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || !Files.getPosixFilePermissions(directory).equals(PosixFilePermissions.fromString("rwx------")))
            throw new IOException("Private signal directory required");
        owner = FileChannel.open(directory.resolve(".owner"), StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
        try (var files = Files.newDirectoryStream(directory)) {
            if (owner.tryLock() == null) throw new IOException("Signal custody busy");
            for (var file : files) {
                String name = file.getFileName().toString();
                if (name.equals(".owner") || name.startsWith(".writing-") && name.endsWith(".part")) continue;
                UUID id = UUID.fromString(name);
                if (!id.toString().equals(name)) throw new IOException("Invalid signal name");
                var entry = read(id);
                if (entry.epoch == 0) pending.put(id, entry.report);
            }
        } catch (Exception failure) {
            owner.close();
            throw new IOException("Unverified integrity custody");
        }
    }

    /** Outstanding observations retain original validity. Never refresh by reopening. */
    public synchronized List<ThemisIntegrityReport> outstanding() {
        if (!owner.isOpen()) throw new IllegalStateException("Closed integrity custody");
        return List.copyOf(pending.values());
    }

    /** A local health probe may still refer to a report completed by concurrent reconciliation. */
    synchronized Optional<ThemisIntegrityReport> original(UUID id) {
        try {
            if (!owner.isOpen()) throw new IOException();
            if (!pending.containsKey(id) && Files.notExists(directory.resolve(id.toString()), LinkOption.NOFOLLOW_LINKS))
                return Optional.empty();
            return Optional.of(read(id).report);
        } catch (Exception failure) {
            throw new IllegalStateException("Unverified original integrity observation");
        }
    }

    /** An existing occurrence cannot acquire a new condition, source, observation time or scope. */
    public synchronized long retain(ThemisIntegrityReport report) {
        try {
            if (!owner.isOpen()) throw new IOException();
            UUID id = report.occurrence();
            if (!Files.notExists(directory.resolve(id.toString()), LinkOption.NOFOLLOW_LINKS)) {
                var existing = read(id);
                if (!existing.report.fields().equals(report.fields())) throw new IOException();
                sync();
                if (existing.epoch == 0) pending.put(id, report);
                else pending.remove(id);
                return existing.epoch;
            }
            if (pending.containsKey(id)) throw new IOException();
            write(report, 0, 0, 0);
            pending.put(id, report);
            return 0;
        } catch (Exception failure) {
            throw new IllegalStateException("Integrity report custody unresolved");
        }
    }

    /** Called only after verifying a protected, exactly correlated acknowledgement. */
    synchronized void handled(ThemisIntegrityReport report, long epoch) {
        try {
            if (!owner.isOpen() || epoch <= 0 || !pending.containsKey(report.occurrence())) throw new IOException();
            var stored = read(report.occurrence());
            if (stored.epoch != 0 || !stored.report.fields().equals(report.fields())) throw new IOException();
            write(report, epoch, stored.next, stored.attempt);
            pending.remove(report.occurrence());
            deadlines.remove(report.occurrence());
        } catch (Exception failure) {
            throw new IllegalStateException("Integrity receipt custody unresolved");
        }
    }

    /** Bind each sealed record to its name and purpose, with fresh randomness for every replacement. */
    private Cipher cipher(int mode, UUID id, byte[] nonce) throws Exception {
        var cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(128, nonce));
        cipher.updateAAD(("kybernetes.themis-integrity.report/" + id).getBytes(StandardCharsets.US_ASCII));
        return cipher;
    }

    /** Protected outcome and pre-dispatch retry reservation for one original. */
    private record Entry(ThemisIntegrityReport report, long epoch, long next, int attempt) { }

    private final Map<UUID,Long> deadlines = new HashMap<>();

    /** Reserve a bounded retry before dispatch. UTC bridges process loss only. A live deadline is monotonic. */
    synchronized boolean reserve(ThemisIntegrityReport report, long now,
            net.fhirfactory.harmonia.kleio.core.AuditTiming profile) {
        UUID id = report.occurrence();
        try {
            if (!owner.isOpen() || !pending.containsKey(id)) throw new IOException();
            var stored = read(id);
            if (stored.epoch != 0 || !stored.report.fields().equals(report.fields())) throw new IOException();
            long tick = System.nanoTime();
            if (stored.attempt > 0) {
                long due = deadlines.computeIfAbsent(id, ignored -> tick + java.util.concurrent.TimeUnit.MILLISECONDS
                        .toNanos(Math.max(0, Math.subtractExact(stored.next, now))));
                if (tick - due < 0) return false;
            }
            var values = profile.values();
            int limit = values.get("agent.attempts");
            boolean rest = stored.attempt >= limit;
            String prefix = rest ? "agent.cycle" : "agent.retry";
            long delay = values.get(prefix + "Initial");
            int exponent = rest ? stored.attempt - limit : stored.attempt;
            for (int i = 0; i < exponent; i++)
                delay = Math.min(values.get(prefix + "Cap"), delay * values.get(prefix + "Factor"));
            delay += java.util.concurrent.ThreadLocalRandom.current().nextLong(1L + values.get(prefix + "Jitter"));
            write(report, 0, Math.addExact(now, delay), Math.min(63, stored.attempt + 1));
            deadlines.put(id, tick + java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(delay));
            return true;
        } catch (Exception failure) {
            throw new IllegalStateException("Integrity retry reservation unresolved");
        }
    }

    /** Reject truncated, foreign, oversized or non-canonical records before use. */
    private Entry read(UUID id) throws Exception {
        try (var file = Files.newInputStream(directory.resolve(id.toString()), LinkOption.NOFOLLOW_LINKS)) {
            byte[] nonce = file.readNBytes(12);
            byte[] body = file.readNBytes(65537);
            if (body.length > 65536 || nonce.length != 12) throw new IOException();
            Object data = codec.decodeCanonical(cipher(Cipher.DECRYPT_MODE,id,nonce).doFinal(body));
            if (!(data instanceof Map<?,?> row) || !row.keySet().equals(Set.of("report","epoch"))
                    && !row.keySet().equals(Set.of("report","epoch","next","attempt"))
                    || !(row.get("report") instanceof Map<?,?> fields)) throw new IOException();
            var report = ThemisIntegrityReport.decode(fields);
            long epoch = Long.parseLong((String) row.get("epoch"));
            if (!id.equals(report.occurrence()) || epoch < 0) throw new IOException();
            // Earlier protected records had no retry reservation. Preserve their original observation and epoch.
            int attempt = row.containsKey("attempt") ? Integer.parseInt((String) row.get("attempt")) : 0;
            long next = row.containsKey("next") ? Long.parseLong((String) row.get("next")) : 0;
            if (attempt < 0 || attempt > 63) throw new IOException();
            return new Entry(report, epoch, next, attempt);
        }
    }

    /** Force the ciphertext and directory entry before authorising transmission or discharge. */
    private void write(ThemisIntegrityReport report, long epoch, long next, int attempt) throws Exception {
        var id = report.occurrence();
        byte[] nonce = new byte[12];
        random.nextBytes(nonce);
        byte[] plain = codec.encode(Map.of("report",report.fields(),"epoch",Long.toString(epoch),
                "next",Long.toString(next),"attempt",Integer.toString(attempt)));
        byte[] sealed = cipher(Cipher.ENCRYPT_MODE,id,nonce).doFinal(plain);
        if (sealed.length > 65536) throw new IOException();
        var stage = Files.createTempFile(directory,".writing-", ".part",
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        try {
            try (var channel = FileChannel.open(stage, StandardOpenOption.WRITE)) {
                ByteBuffer bytes = ByteBuffer.allocate(nonce.length + sealed.length).put(nonce).put(sealed).flip();
                while (bytes.hasRemaining()) if (channel.write(bytes) <= 0) throw new IOException();
                channel.force(true);
            }
            Files.move(stage,directory.resolve(id.toString()),StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            sync();
        } finally {
            Files.deleteIfExists(stage);
        }
    }

    private void sync() throws IOException {
        try (var folder = FileChannel.open(directory, StandardOpenOption.READ)) { folder.force(true); }
    }

    /** Release exclusive ownership without deleting unresolved evidence. */
    @Override public synchronized void close() throws IOException { owner.close(); }
}
