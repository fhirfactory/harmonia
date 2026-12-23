/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core.transport;

import static org.junit.jupiter.api.Assertions.*;
import java.security.MessageDigest;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import org.junit.jupiter.api.Test;

/** Exercise only authenticated order and reassembly. Signing is exercised by the live peers. */
class AuditFramesTest {
    /** Exhaust one provisioned stream, verify negative correlation and immediately reuse the released credit. */
    @Test void explicitOpeningRefusal() throws Exception {
        var profile = AuditTiming.supplied();
        var frames = new AuditFrames(profile, profile.values().get("central.streams"));
        var id = UUID.randomUUID();
        var nonce = UUID.randomUUID();
        byte[] request = java.nio.ByteBuffer.allocate(93)
                .putLong(nonce.getMostSignificantBits()).putLong(nonce.getLeastSignificantBits())
                .put(new byte[32]).put((byte) 0).putInt(0x4b415001).putInt(36)
                .put(id.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII)).array();
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(request);
        var frame = new ProtectedAuditChannel.Frame(org.jgroups.util.UUID.randomUUID(), UUID.randomUUID(),
                frames.part(request,digest,0));
        byte[] held = frames.accept(frame,0);
        assertArrayEquals(request,held);
        assertThrows(AuditFrames.Full.class,()->frames.accept(frame,1));
        var response = java.nio.ByteBuffer.wrap(JGroupsAuditExchange.refusal(frame));
        assertEquals(nonce,new UUID(response.getLong(),response.getLong()));
        assertEquals(id,new UUID(response.getLong(),response.getLong()));
        assertEquals(2,response.get());
        byte[] correlated = new byte[32];
        response.get(correlated);
        assertArrayEquals(digest,correlated);
        assertEquals(0,response.getLong());
        assertEquals(0,response.getInt());
        assertFalse(response.hasRemaining());
        frames.release(held);
        assertArrayEquals(request,frames.accept(frame,2));
        frames.release(request);
        frame.body()[AuditFrames.HEADER + 49] ^= 1;
        assertThrows(IllegalArgumentException.class,()->JGroupsAuditExchange.refusal(frame));
    }

    /** Only the original authenticated peer can complete an ordered, current transfer. */
    @Test void requireAllChunksSamePeerDigestOrderAndFreshness() throws Exception {
        var timing = AuditTiming.supplied();
        var frames = new AuditFrames(timing);
        var payload = new byte[frames.payload() + 1];
        payload[payload.length - 1] = 42;
        var digest = MessageDigest.getInstance("SHA-256").digest(payload);
        var address = org.jgroups.util.UUID.randomUUID();
        var id = UUID.randomUUID();
        var first = new ProtectedAuditChannel.Frame(address, id, frames.part(payload, digest, 0));
        var last = new ProtectedAuditChannel.Frame(address, id, frames.part(payload, digest, frames.payload()));
        assertNull(frames.accept(last, 0));
        assertNull(frames.accept(first, 1));
        assertNull(frames.accept(new ProtectedAuditChannel.Frame(address, UUID.randomUUID(), last.body()), 2));
        long expired = 1 + timing.duration("transport.frameIdle").toNanos();
        assertNull(frames.accept(last, expired));
        assertNull(frames.accept(first, expired + 1));
        assertArrayEquals(payload, frames.accept(last, expired + 2));
        assertNull(frames.accept(first, expired + 3));
        last.body()[last.body().length - 1] ^= 1;
        assertNull(frames.accept(last, expired + 4));
    }
}
