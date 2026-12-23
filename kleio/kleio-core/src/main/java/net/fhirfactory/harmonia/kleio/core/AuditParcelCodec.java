/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.TreeMap;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Canonical pre-establishment parcel frame for a protected transport. This codec
 * supplies no authentication. The configured frame limit bounds decoding before
 * any variable-length allocation. All integers are big endian, strings strict
 * UTF-8 with signed 32-bit byte lengths and -1 only for absent optional fields.
 */
public final class AuditParcelCodec {
    private static final int FORMAT = 0x4b415001;
    private final int maxBytes;

    /** Use the same positive frame budget on both peers. */
    public AuditParcelCodec(int maxBytes) {
        if (maxBytes < 1) {
            throw new IllegalArgumentException("Missing frame budget");
        }
        this.maxBytes = maxBytes;
    }

    /** Emit exactly one source assertion. There is no producer persistence-time field. */
    public byte[] encode(AuditParcel parcel) {
        var bytes = new ByteArrayOutputStream();
        try {
            write(parcel, bytes);
            return bytes.toByteArray();
        } catch (IOException | RuntimeException invalid) {
            throw malformed();
        }
    }

    /** Write KAP1 without closing the owner's stream. Count parcel bytes separately from any custody prefix. */
    void write(AuditParcel parcel, java.io.OutputStream target) throws IOException {
        if (parcel.getTimePersisted().isPresent()) {
            throw malformed();
        }
        var out = new DataOutputStream(target);
        out.writeInt(FORMAT);
        text(out, parcel.getIdentifier());
        text(out, parcel.getTimeCaptured());
        text(out, parcel.getOrigin().toCanonicalString());
        out.writeInt(parcel.getRouting().size());
        for (var hop : parcel.getRouting().entrySet()) {
            text(out, hop.getKey());
            text(out, hop.getValue().toCanonicalString());
        }
        text(out, parcel.getClassification().map(Topic::getCanonicalNameWithVersion).orElse(null));
        var memberships = parcel.getSecurityMetadata().getRequirements().stream()
                .map(Topic::getCanonicalNameWithVersion).sorted().toList();
        out.writeInt(memberships.size());
        for (var name : memberships) {
            text(out, name);
        }
        var info = parcel.getInformation();
        var box = info.getContainerMetadata();
        var data = info.getContentMetadata();
        text(out, box.getContainerConcept().getCanonicalNameWithVersion());
        text(out, box.getContainerSchema().getCanonicalNameWithVersion());
        text(out, box.getContainerMediaType());
        text(out, data.getContentConcept().getCanonicalNameWithVersion());
        text(out, data.getContentSchema().getCanonicalNameWithVersion());
        text(out, data.getContentMediaType());
        var detail = data.getContentDetail();
        text(out, detail.getSize().orElse(null));
        text(out, detail.getLanguage().orElse(null));
        text(out, detail.getHeight().orElse(null));
        text(out, detail.getWidth().orElse(null));
        text(out, detail.getFrames().orElse(null));
        text(out, detail.getDuration().orElse(null));
        text(out, detail.getPages().orElse(null));
        text(out, detail.getChecksum().orElse(null));
        text(out, detail.getChecksumAlgorithm().orElse(null));
        text(out, info.getAuditChecksum());
        var content = info.getContent();
        out.writeBoolean(content.isInline());
        if (content.isInline()) {
            int length = content.getInlineByteLength().orElseThrow();
            checkLength(length, out.size());
            out.writeInt(length);
            out.write(content.getData().orElseThrow());
        } else {
            text(out, content.getReference().orElseThrow());
        }
    }

    /**
     * Read only the fixed KAP1 UUID prefix for an authenticated negative admission response.
     * Never use this unverified identifier for authority, establishment or positive confirmation.
     * Require canonical width before allocating any text buffer.
     */
    public static UUID refusalIdentifier(ByteBuffer prefix) {
        if (prefix.remaining() < 44 || prefix.getInt() != FORMAT || prefix.getInt() != 36) throw malformed();
        byte[] raw = new byte[36];
        prefix.get(raw);
        String value = new String(raw, StandardCharsets.US_ASCII);
        UUID id = UUID.fromString(value);
        if (!id.toString().equals(value)) throw malformed();
        return id;
    }

    /** Reject ambiguous syntax before model conversion and require exact canonical re-encoding. */
    public AuditParcel decode(byte[] frame) {
        if (frame == null || frame.length > maxBytes) {
            throw malformed();
        }
        try (var in = new DataInputStream(new ByteArrayInputStream(frame))) {
            if (in.readInt() != FORMAT) {
                throw malformed();
            }
            var id = UUID.fromString(text(in));
            var captured = Instant.parse(text(in));
            var origin = SoftwareComponentInstanceReference.fromCanonicalString(text(in));
            var route = new TreeMap<Integer, SoftwareComponentInstanceReference>();
            int count = in.readInt();
            if (count < 0 || count > in.available() / 8) {
                throw malformed();
            }
            for (int index = 0; index < count; index++) {
                int key = Integer.parseInt(text(in));
                if (route.putIfAbsent(key, SoftwareComponentInstanceReference.fromCanonicalString(text(in))) != null) {
                    throw malformed();
                }
            }
            String classification = text(in);
            int memberships = in.readInt();
            if (memberships < 1 || memberships > 2) {
                throw malformed();
            }
            var topics = new ArrayList<Topic>();
            for (int i = 0; i < memberships; i++) {
                topics.add(Topic.fromCanonicalNameWithVersion(text(in)));
            }
            var security = AuditMembership.checked(topics);
            var info = information(in);
            var parcel = AuditParcel.captured(id, captured, origin, route, classification == null ? null
                    : Topic.fromCanonicalNameWithVersion(classification), security, info);
            if (in.available() != 0 || !Arrays.equals(encode(parcel), frame)) {
                throw malformed();
            }
            return parcel;
        } catch (IOException | RuntimeException invalid) {
            throw malformed();
        }
    }

    /** Read a single complete representation. Inline bytes never pass through a character decoder. */
    private static AuditParcelContent information(DataInputStream in) throws IOException {
        var box = ContainerMetadata.of(Topic.fromCanonicalNameWithVersion(text(in)),
                Topic.fromCanonicalNameWithVersion(text(in)), text(in));
        var concept = Topic.fromCanonicalNameWithVersion(text(in));
        var schema = Topic.fromCanonicalNameWithVersion(text(in));
        String media = text(in);
        var detail = ContentDetail.builder().size(number(in)).language(text(in)).height(number(in))
                .width(number(in)).frames(number(in));
        String duration = text(in);
        if (duration != null) {
            detail.duration(Duration.parse(duration));
        }
        detail.pages(number(in)).checksum(text(in), text(in));
        var metadata = ContentMetadata.of(concept, schema, media, detail.build());
        String checksum = text(in);
        var content = in.readBoolean() ? Content.inline(read(in, in.readInt())) : Content.reference(URI.create(text(in)));
        return AuditParcelContent.of(box, metadata, content, checksum);
    }

    /** Absence differs from a measured zero. */
    private static Long number(DataInputStream in) throws IOException {
        String value = text(in);
        return value == null ? null : Long.valueOf(value);
    }

    /** Reject malformed byte sequences without replacing evidence or echoing input. */
    private static String text(DataInputStream in) throws IOException {
        int size = in.readInt();
        return size == -1 ? null : StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(read(in, size))).toString();
    }

    /** The stream is memory-backed, so available is the exact remaining frame length. */
    private static byte[] read(DataInputStream in, int size) throws IOException {
        if (size < 0 || size > in.available()) {
            throw malformed();
        }
        return in.readNBytes(size);
    }

    /** Only pass canonical scalar values to this private encoder. */
    private void text(DataOutputStream out, Object value) throws IOException {
        if (value == null) {
            checkLength(0, out.size());
            out.writeInt(-1);
            return;
        }
        String scalar = value.toString();
        checkLength(scalar.length(), out.size());
        var data = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(scalar));
        checkLength(data.remaining(), out.size());
        out.writeInt(data.remaining());
        out.write(data.array(), data.position(), data.remaining());
    }

    /** Include framing overhead without overflowing a signed integer. */
    private void checkLength(int length, int written) {
        if ((long) written + Integer.BYTES + length > maxBytes) {
            throw malformed();
        }
    }

    /** Neither peer input nor parser diagnostics belong in operational logs. */
    private static IllegalArgumentException malformed() {
        return new IllegalArgumentException("Invalid audit parcel frame");
    }
}
