/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core.transport;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import org.jgroups.Address;

/**
 * Ordered unicast framing inside authenticated capture messages. No caller-declared
 * length induces allocation. A partial transfer never reaches the parcel decoder.
 * Each part repeats the exact request digest so fragments from separate attempts
 * cannot be combined even when the occurrence and content are identical.
 */
final class AuditFrames {
    static final int HEADER = 32 + Integer.BYTES * 2;
    private final int payload;
    private final int streams;
    private final long memory;
    private final long idle;
    private final long transfer;
    private final Map<Key, Partial> pending = new HashMap<>();
    /** Only a complete opening frame can receive a correlated pressure response. */
    static final class Full extends Exception { }

    private long retained;
    private int processing;

    /** The decoder and provider still hold the body after reassembly. Release only on actual exit. */
    synchronized void release(byte[] complete) {
        retained -= complete.length;
        processing--;
    }

    AuditFrames(AuditTiming profile) {
        this(profile, 1);
    }

    /** Partition ingress credits using fixed provisioned membership, independent of live view size. */
    AuditFrames(AuditTiming profile, int members) {
        if (members < 1 || members > profile.values().get("central.streams")) {
            throw new IllegalArgumentException("Invalid ingress share");
        }
        payload = Math.toIntExact(profile.bytes("transport.frame")) - HEADER;
        streams = profile.values().get("central.streams") / members;
        memory = (profile.bytes("central.ingressMemory") - profile.bytes("central.overhead")) / members;
        idle = profile.duration("transport.frameIdle").toNanos();
        transfer = profile.duration("transport.transfer").toNanos();
    }

    /** Produce one bounded body at a time. The sender signs the header and fragment together. */
    byte[] part(byte[] request, byte[] digest, int offset) {
        int count = Math.min(payload, request.length - offset);
        return ByteBuffer.allocate(HEADER + count).put(digest).putInt(request.length).putInt(offset)
                .put(request, offset, count).array();
    }

    int payload() { return payload; }

    /** A changed signer, source or digest cannot continue another transfer. */
    private record Key(UUID signer, Address address, String digest) { }

    /** Tracks contiguous chunks and elapsed transfer time independently for one authenticated request. */
    private static final class Partial {
        final long start;
        long last;
        final java.util.List<byte[]> chunks = new java.util.ArrayList<>();
        final int total;
        int received;

        Partial(long now, int total) {
            start = last = now;
            this.total = total;
        }
    }

    /** Discard stale reservations before admission, even when a peer has disappeared. */
    synchronized void expire(long now) {
        pending.values().removeIf(p -> {
            if (now - p.start < transfer && now - p.last < idle) {
                return false;
            }
            retained -= 2L * p.total;
            return true;
        });
    }

    /** Require exact contiguous offsets, full intermediate frames and a verified final digest. */
    synchronized byte[] accept(ProtectedAuditChannel.Frame frame, long now) throws Exception {
        expire(now);
        var input = ByteBuffer.wrap(frame.body());
        if (input.remaining() <= HEADER) {
            return null;
        }
        byte[] digest = new byte[32];
        input.get(digest);
        var key = new Key(frame.signer(), frame.address(), java.util.HexFormat.of().formatHex(digest));
        int total = input.getInt();
        int offset = input.getInt();
        var partial = pending.remove(key);
        if (partial != null) {
            retained -= 2L * partial.total;
        } else if (offset == 0 && total > 0 && input.remaining() == Math.min(total, payload)) {
            // A new transfer must fit alongside every previously reserved transfer.
            // Reserve credit, never an array sized by an unverified declaration.
            if (pending.size() + processing >= streams || 2L * total > memory - retained) throw new Full();
            partial = new Partial(now, total);
        }
        if (partial == null || partial.total != total || offset != partial.received || offset >= total
                || input.remaining() != Math.min(total - offset, payload)) {
            return null;
        }
        partial.last = now;
        partial.received += input.remaining();
        if (partial.received < total) {
            partial.chunks.add(Arrays.copyOfRange(frame.body(), HEADER, frame.body().length));
            pending.put(key, partial);
            retained += 2L * partial.total;
            return null;
        }
        var complete = ByteBuffer.allocate(total);
        partial.chunks.forEach(complete::put);
        complete.put(input);
        if (!MessageDigest.isEqual(digest, MessageDigest.getInstance("SHA-256").digest(complete.array()))) {
            return null;
        }
        processing++;
        retained += total;
        return complete.array();
    }
}
