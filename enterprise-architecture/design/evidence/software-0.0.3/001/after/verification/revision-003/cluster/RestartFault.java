/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Target exactly the child created by this test. Pause only after Central
 * returns a committed result and before the exchange can sign a receipt.
 * Keep the producer key in memory across the child process loss.
 */
final class RestartFault {
    /** Deterministic binary boundary case. The optional run exceeds the supplied frame size by one byte. */
    static byte[] content() {
        if (!"large".equals(System.getenv("KLEIO_WITNESS_SIZE"))) {
            return PostgreSqlAuditStoreTestFixtures.PAYLOAD;
        }
        byte[] bytes = new byte[8 * 1024 * 1024 + 1];
        new Random(15).nextBytes(bytes);
        return bytes;
    }

    private final SecretKey key;
    private final Path custody;
    private final Path barrier;

    /** Create a private per-run directory so no prior interrupted test can supply evidence. */
    RestartFault(Path directory) throws Exception {
        key = KeyGenerator.getInstance("AES").generateKey();
        custody = Files.createTempDirectory(directory, "original-");
        barrier = directory.resolve("before-reply");
    }

    /** Provision only the original sender with its own protected key, through its private pipe. */
    void provision(DataOutputStream out, int role) throws IOException {
        if (role == 2) out.writeUTF(Base64.getEncoder().encodeToString(key.getEncoded()));
        out.writeUTF(custody.toString());
    }

    /** The sender opens exactly the directory held by its predecessor. No new capture on recovery. */
    record Owner(SecretKey key, Path directory) {
        /** Never include protected material in diagnostic output. */
        @Override public String toString() { return "Synthetic custody"; }
    }

    /** A missing or unreadable original file fails the witness. */
    static Owner receive(DataInputStream in, int role) throws Exception {
        var key = role == 2 ? new SecretKeySpec(Base64.getDecoder().decode(in.readUTF()), "AES")
                : KeyGenerator.getInstance("AES").generateKey();
        var dir = Path.of(in.readUTF());
        return new Owner(key,role == 2 ? dir : Files.createTempDirectory(dir.getParent(), "other-"));
    }

    /** Pure fault barrier. No fabricated transport result or changed receipt. */
    static void pause(Path directory) {
        if (!enabled()) return;
        try {
            var marker = Files.createFile(directory.resolve("before-reply"));
            await(marker, false);
        } catch (Exception e) {
            throw new AssertionError("Unresolved reply barrier", e);
        }
    }

    /** Verify outstanding custody before releasing the reply to an absent peer. */
    void interrupt(Process sender, UUID occurrence) throws Exception {
        await(barrier, true);
        assertTrue(sender.isAlive());
        assertTrue(pending(occurrence));
        sender.destroyForcibly();
        assertTrue(sender.waitFor(5,TimeUnit.SECONDS));
        assertTrue(pending(occurrence));
        Files.delete(barrier);
        System.out.println("PASS producer process lost after commit before receipt with protected custody intact");
    }

    /** The named occurrence must be in the producer's protected store. */
    boolean pending(UUID occurrence) { return Files.isRegularFile(custody.resolve(occurrence + ".pending")); }

    /** Select the fault only in this explicit witness. */
    static boolean enabled() { return "restart".equals(System.getenv("KLEIO_WITNESS_FAULT")); }

    /** Bound both sides of the rendezvous. A missed barrier cannot prove a negative. */
    private static void await(Path marker, boolean expected) throws Exception {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (Files.exists(marker) != expected && end - System.nanoTime() > 0) Thread.sleep(10);
        assertEquals(expected,Files.exists(marker));
    }
}
