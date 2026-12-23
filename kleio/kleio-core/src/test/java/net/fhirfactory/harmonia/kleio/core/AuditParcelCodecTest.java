/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.Test;

/** Independent byte fixtures and deliberate wire mutations for MODEL, CONTEXT and BYTES. */
class AuditParcelCodecTest {
    private static final byte[] B0 = {0, -1, -128, 65};
    private static final Topic TYPE = Topic.builder().addEntry("System", "Example", "1")
            .addEntry("Component", "Capture", "2").build();
    private static final SoftwareComponentInstanceReference A =
            new SoftwareComponentInstanceReference("System", TYPE, new UUID(0, 1));
    private static final SoftwareComponentInstanceReference B =
            new SoftwareComponentInstanceReference("system", TYPE, A.id());
    private final AuditParcelCodec codec = new AuditParcelCodec(8192);

    /** Build from mutable raw assignments and discard the source collection before encoding. */
    private static AuditParcel source(Content content, Map<Integer, SoftwareComponentInstanceReference> route) {
        var raw = new ArrayList<>(List.of(AuditParcel.auditCompartmentTopic(), AuditParcel.assuranceCompartmentTopic()));
        var security = AuditMembership.checked(raw);
        raw.clear();
        var box = ContainerMetadata.of(TYPE, TYPE, "application/octet-stream");
        var data = ContentMetadata.of(TYPE, TYPE, "application/octet-stream", ContentDetail.empty());
        return AuditParcel.captured(new UUID(0, 2), Instant.EPOCH, A, route, null, security,
                AuditParcelContent.of(box, data, content, AuditParcelContent.checksum(B0)));
    }

    @Test
    void roundTripBothCarriersWithOptionalClassificationAbsentAndRepeatedVersionedHops() {
        for (var carrier : List.of(Content.inline(B0), Content.reference(URI.create("urn:example:revision")))) {
            for (var parcel : List.of(source(carrier, Map.of()), source(carrier, Map.of(10, A, 2, A, 7, B)))) {
                var frame = codec.encode(parcel);
                var decoded = codec.decode(frame);
                assertEquals(parcel, decoded);
                assertEquals(parcel.hashCode(), decoded.hashCode());
                assertEquals(2, decoded.getSecurityMetadata().getRequirements().size());
                assertTrue(decoded.getTimePersisted().isEmpty());
                if (!decoded.getRouting().isEmpty()) {
                    assertEquals(List.of(A, B, A), List.copyOf(decoded.getRouting().values()));
                }
                assertEquals(decoded, new AuditParcelCodec(frame.length).decode(frame));
                assertThrows(IllegalArgumentException.class, () -> new AuditParcelCodec(frame.length - 1).decode(frame));
                assertThrows(IllegalArgumentException.class, () -> codec.encode(parcel.established(Instant.EPOCH, B)));
            }
        }
    }

    /** Skip a length-prefixed scalar independently of the production decoder. */
    private static void skip(ByteBuffer frame) {
        int size = frame.getInt();
        frame.position(frame.position() + size);
    }

    @Test
    void duplicateAndFractionalSequencesAreRejectedBeforeMapInsertion() {
        var original = codec.encode(source(Content.inline(B0), Map.of(100, A, 200, B)));
        var buffer = ByteBuffer.wrap(original).position(4);
        skip(buffer);
        skip(buffer);
        skip(buffer);
        assertEquals(2, buffer.getInt());
        skip(buffer);
        skip(buffer);
        assertEquals(3, buffer.getInt());
        for (var invalid : List.of("100", "1.5", "002")) {
            var changed = original.clone();
            ByteBuffer.wrap(changed).position(buffer.position()).put(invalid.getBytes(StandardCharsets.US_ASCII));
            assertThrows(IllegalArgumentException.class, () -> codec.decode(changed));
        }
    }

    @Test
    void rejectMissingIdentityTruncationDuplicateValueAndInvalidOctets() {
        var frame = codec.encode(source(Content.inline(B0), Map.of()));
        var extra = ByteBuffer.allocate(2 * frame.length).put(frame).put(frame).array();
        assertThrows(IllegalArgumentException.class, () -> codec.decode(extra));
        for (int length : List.of(-1, 0, Integer.MAX_VALUE)) {
            byte[] missing = ByteBuffer.wrap(frame.clone()).putInt(4, length).array();
            assertThrows(IllegalArgumentException.class, () -> codec.decode(missing));
        }
        var corrupt = frame.clone();
        corrupt[corrupt.length - 1] ^= 1;
        assertThrows(IllegalArgumentException.class, () -> codec.decode(corrupt));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(Arrays.copyOf(frame, frame.length - 1)));
    }

    @Test
    void checksumFollowsOnlyResolvedBytes() throws Exception {
        var sha = MessageDigest.getInstance("SHA-256");
        var text = "Aé\n";
        byte[] utf8 = {65, -61, -87, 10};
        byte[] latin = {65, -23, 10};
        assertArrayEquals(utf8, Content.inlineText(text).getData().orElseThrow());
        assertArrayEquals(latin, text.getBytes(StandardCharsets.ISO_8859_1));
        for (var bytes : List.of(utf8, latin, B0, new byte[]{0, -1, -128, 64})) {
            assertEquals("sha-256:" + HexFormat.of().formatHex(sha.digest(bytes)), AuditParcelContent.checksum(bytes));
        }
        var aliases = Map.of(URI.create("urn:example:a"), B0, URI.create("urn:example:b"), B0);
        for (var locator : aliases.keySet()) {
            var info = source(Content.reference(locator), Map.of()).getInformation();
            assertEquals("sha-256:" + HexFormat.of().formatHex(sha.digest(aliases.get(
                    info.getContent().getReference().orElseThrow()))), info.getAuditChecksum());
        }
    }

    @Test
    void contentEqualityAndChecksumAreIndependentOfRouteAndLocator() {
        var locator = Content.reference(URI.create("urn:example:immutable"));
        var one = source(locator, Map.of()).getInformation();
        var two = source(Content.reference(URI.create("urn:example:immutable")), Map.of(1, A)).getInformation();
        var changed = AuditParcelContent.of(one.getContainerMetadata(), one.getContentMetadata(),
                locator, AuditParcelContent.checksum(new byte[]{0, -1, -128, 64}));
        assertEquals(one, two);
        assertEquals(two, one);
        assertEquals(one.hashCode(), two.hashCode());
        assertEquals(1, new java.util.HashSet<>(List.of(one, two)).size());
        assertNotEquals(one, changed);
        assertNotEquals(changed, one);
    }

    @Test
    void byteAndRouteMutationsCannotChangeAHashKey() {
        byte[] input = B0.clone();
        var hops = new java.util.TreeMap<Integer, SoftwareComponentInstanceReference>();
        hops.put(1, A);
        var parcel = source(Content.inline(input), hops);
        var set = new java.util.HashSet<>(List.of(parcel));
        var expected = codec.encode(parcel);
        input[0] ^= 1;
        hops.clear();
        parcel.getInformation().getContent().getData().orElseThrow()[0] ^= 1;
        assertThrows(UnsupportedOperationException.class, () -> parcel.getRouting().clear());
        assertTrue(set.contains(codec.decode(expected)));
        assertArrayEquals(expected, codec.encode(parcel));
    }

    @Test
    void rejectSecondInformationBlockAndMissingCaptureTime() {
        var frame = codec.encode(source(Content.inline(B0), Map.of()));
        var cursor = ByteBuffer.wrap(frame).position(4);
        skip(cursor);
        var missing = ByteBuffer.wrap(frame.clone()).putInt(cursor.position(), -1).array();
        assertThrows(IllegalArgumentException.class, () -> codec.decode(missing));
        skip(cursor);
        skip(cursor);
        assertEquals(0, cursor.getInt());
        assertEquals(-1, cursor.getInt());
        assertEquals(2, cursor.getInt());
        skip(cursor);
        skip(cursor);
        var second = Arrays.copyOfRange(frame, cursor.position(), frame.length);
        var duplicate = ByteBuffer.allocate(frame.length + second.length).put(frame).put(second).array();
        assertThrows(IllegalArgumentException.class, () -> codec.decode(duplicate));
    }

    @Test
    void caseAndEachComponentEditionSurviveRoundTrip() {
        var other = Topic.builder().addEntry("System", "Example", "1")
                .addEntry("Component", "Capture", "3").build();
        var changed = new SoftwareComponentInstanceReference(A.solutionName(), other, A.id());
        var parcel = source(Content.inline(B0), Map.of(1, A, 2, B, 3, changed));
        var route = codec.decode(codec.encode(parcel)).getRouting();
        assertEquals(3, new java.util.HashSet<>(route.values()).size());
        assertEquals(A, route.get(1));
        assertEquals(B, route.get(2));
        assertEquals(changed.concept().getEntries(), route.get(3).concept().getEntries());
    }
}
