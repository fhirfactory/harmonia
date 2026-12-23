/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Sole-writer custody for one producer. The deployment owns the private directory
 * and stable, producer-specific key. Never use these files as evidence of commit
 * or permission. Each authenticated replacement includes its occurrence and
 * schedule, so a crash cannot pair a new assertion with an old attempt count.
 */
final class ProtectedPending implements AutoCloseable {
    private final Path directory;
    private final SecretKey key;
    private final FileChannel owner;
    private final SecureRandom random = new SecureRandom();
    private final AuditParcelCodec codec = new AuditParcelCodec(Integer.MAX_VALUE - 64);

    /** A single immutable dispatch and the next permitted attempt, in UTC milliseconds. */
    record Entry(AuditSatellite.Submission request, long since, long next, long cycle, int attempt, int rounds) {
        /** The authenticated parcel supplies the only occurrence key. */
        UUID id() { return request.parcel().getIdentifier(); }
    }

    /** Reject shared custody, symlinks and broadly readable directories before loading work. */
    ProtectedPending(Path directory, SecretKey key) throws IOException {
        this.directory = directory;
        this.key = Objects.requireNonNull(key);
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)
                || !Files.getPosixFilePermissions(directory).equals(PosixFilePermissions.fromString("rwx------"))) {
            throw new IOException("Private producer custody required");
        }
        owner = FileChannel.open(directory.resolve(".owner"), StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
        try {
            if (owner.tryLock() == null) throw new IOException("Custody already active");
            cipher(Cipher.ENCRYPT_MODE, UUID.randomUUID(), random.generateSeed(12));
        } catch (IOException | RuntimeException failure) {
            owner.close();
            throw failure;
        }
    }

    /** Only atomic, completed replacements are candidates for dispatch. */
    List<UUID> ids() throws IOException {
        try (var files = Files.list(directory)) {
            return files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".pending"))
                    .map(n -> UUID.fromString(n.substring(0, n.length() - 8))).toList();
        }
    }

    /** Authenticate the format and file identity as well as all schedule and capture fields. */
    private Cipher cipher(int mode, UUID id, byte[] nonce) throws IOException {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(mode, key, new GCMParameterSpec(128, nonce));
            cipher.updateAAD(("Kleio.pending.v1/" + id).getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            return cipher;
        } catch (GeneralSecurityException invalid) {
            throw new IOException("Custody key unavailable", invalid);
        }
    }

    /** Decode only after authentication. Never treat a damaged entry as absent. */
    Entry read(UUID id) throws IOException {
        Path path = directory.resolve(id + ".pending");
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Missing custody");
        byte[] bytes = Files.readAllBytes(path);
        if (bytes.length < 28) throw new IOException("Incomplete custody");
        try {
            var plain = cipher(Cipher.DECRYPT_MODE, id, Arrays.copyOf(bytes, 12)).doFinal(bytes, 12, bytes.length - 12);
            var in = new DataInputStream(new ByteArrayInputStream(plain));
            long since = in.readLong(), next = in.readLong(), cycle = in.readLong();
            int attempt = in.readInt(), rounds = in.readInt();
            boolean importing = in.readBoolean();
            var fields = new String[9];
            for (int i = 0; i < fields.length; i++) fields[i] = in.readUTF();
            var parcel = codec.decode(in.readAllBytes());
            if (!id.equals(parcel.getIdentifier())) throw new IOException("Custody mismatch");
            return new Entry(new AuditSatellite.Submission(parcel, null, AuditPriority.MANDATORY,
                    AuditOperation.decode(fields), importing), since, next, cycle, attempt, rounds);
        } catch (GeneralSecurityException | RuntimeException invalid) {
            throw new IOException("Unverifiable custody", invalid);
        }
    }

    /** Force encrypted bytes before rename, then force the directory before permitting transmission. */
    void save(Entry entry) throws IOException {
        byte[] nonce = new byte[12];
        random.nextBytes(nonce);
        var encryption = cipher(Cipher.ENCRYPT_MODE, entry.id(), nonce);
        Path stage = Files.createTempFile(directory, ".writing", ".part",
                PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        try {
            try (var channel = FileChannel.open(stage, StandardOpenOption.WRITE)) {
                var target = java.nio.channels.Channels.newOutputStream(channel);
                target.write(nonce);
                writeEncrypted(entry, encryption, target);
                channel.force(true);
            }
            Files.move(stage, directory.resolve(entry.id() + ".pending"), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            sync();
        } finally {
            Files.deleteIfExists(stage);
        }
    }

    /**
     * Encrypt bounded chunks and finish authentication before forcing the stage.
     * The caller alone owns the channel. A failed update, tag or write leaves
     * the prior pending file untouched. Never expose partial plaintext on disk.
     */
    private void writeEncrypted(Entry entry, Cipher encryption, OutputStream target) throws IOException {
        var chunks = new OutputStream() {
            /** Route a single metadata octet through the same authenticated update path. */
            @Override public void write(int value) throws IOException {
                write(new byte[]{(byte) value}, 0, 1);
            }

            /** BufferedOutputStream can forward a whole large array in one call. Bound each cipher update here. */
            @Override public void write(byte[] data, int offset, int length) throws IOException {
                while (length > 0) {
                    int size = Math.min(65536, length);
                    byte[] sealed = encryption.update(data, offset, size);
                    if (sealed != null) target.write(sealed);
                    offset += size;
                    length -= size;
                }
            }
        };
        var out = new DataOutputStream(new BufferedOutputStream(chunks));
        out.writeLong(entry.since());
        out.writeLong(entry.next());
        out.writeLong(entry.cycle());
        out.writeInt(entry.attempt());
        out.writeInt(entry.rounds());
        out.writeBoolean(entry.request().journalImport());
        for (String field : entry.request().operation().fields()) out.writeUTF(field);
        codec.write(entry.request().parcel(), out);
        out.flush();
        try {
            target.write(encryption.doFinal());
        } catch (GeneralSecurityException invalid) {
            throw new IOException("Custody encryption failed", invalid);
        }
    }

    /** Called only after positive receipt verification. A crash before sync may cause exact replay. */
    void settle(UUID id) throws IOException {
        Files.deleteIfExists(directory.resolve(id + ".pending"));
        sync();
    }

    /** Persist changes to names as well as file contents. */
    private void sync() throws IOException {
        try (var channel = FileChannel.open(directory, StandardOpenOption.READ)) { channel.force(true); }
    }

    /** Release exclusive custody after workers stop. */
    @Override public void close() throws IOException { owner.close(); }
}
