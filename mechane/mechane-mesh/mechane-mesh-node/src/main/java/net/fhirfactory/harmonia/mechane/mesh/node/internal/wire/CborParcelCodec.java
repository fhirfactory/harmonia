/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.wire;

import com.fasterxml.jackson.dataformat.cbor.CBORFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fhirfactory.harmonia.model.configuration.MeshLimits.Frames;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;

import static com.fasterxml.jackson.core.JsonToken.END_OBJECT;
import static com.fasterxml.jackson.core.JsonToken.FIELD_NAME;
import static com.fasterxml.jackson.core.JsonToken.START_OBJECT;
import static com.fasterxml.jackson.core.JsonToken.VALUE_EMBEDDED_OBJECT;
import static com.fasterxml.jackson.core.JsonToken.VALUE_NULL;
import static com.fasterxml.jackson.core.JsonToken.VALUE_NUMBER_INT;
import static com.fasterxml.jackson.core.JsonToken.VALUE_STRING;

/**
 * Explicit CBOR map binding. Accept any field order, reject aliases, trailing data and coercion.
 */
public final class CborParcelCodec {
    private static final CBORFactory CBOR = new CBORFactory();
    private static final Set<String> KEYS =
            Set.of(
                    "parcelId",
                    "correlationId",
                    "sourceId",
                    "targetId",
                    "bridgeWebSocketId",
                    "bridgeJGroupsId",
                    "interactionType",
                    "interactionTopic",
                    "sendInstant",
                    "expiryInstant",
                    "payloadType");

    private CborParcelCodec() {}

    /**
     * Encode without interpreting the payload.
     *
     * @param p validated envelope
     * @return one bounded CBOR map
     * @throws IOException on encoding failure or size overflow
     */
    public static byte[] encode(MechaneMeshParcel p) throws IOException {
        return encode(p, Frames.STANDARD);
    }

    /** Encode the map against its configured crossing budget.
     * @param p complete map including any crossing
     * @param limits configured encoded budgets
     * @return one transport frame
     * @throws IOException if the selected budget is exceeded */
    public static byte[] encode(MechaneMeshParcel p, Frames limits) throws IOException {
        var out = new ByteArrayOutputStream();
        try (var g = CBOR.createGenerator(out)) {
            g.writeStartObject();
            g.writeNumberField("parcelVersion", p.parcelVersion());
            g.writeStringField("parcelId", p.parcelId().getCanonicalNameWithVersion());
            g.writeStringField(
                    "correlationId",
                    p.correlationId() == null
                            ? null
                            : p.correlationId().getCanonicalNameWithVersion());
            g.writeStringField("sourceId", p.sourceId().getCanonicalNameWithVersion());
            g.writeStringField("targetId", p.targetId().getCanonicalNameWithVersion());
            if (p.bridgeWebSocketId() != null)
                g.writeStringField(
                        "bridgeWebSocketId", p.bridgeWebSocketId().getCanonicalNameWithVersion());
            if (p.bridgeJGroupsId() != null)
                g.writeStringField(
                        "bridgeJGroupsId", p.bridgeJGroupsId().getCanonicalNameWithVersion());
            g.writeStringField("interactionType", p.interactionType().name());
            g.writeStringField(
                    "interactionTopic", p.interactionTopic().getCanonicalNameWithVersion());
            g.writeStringField("sendInstant", p.sendInstant().toString());
            g.writeStringField("expiryInstant", p.expiryInstant().toString());
            g.writeStringField("payloadType", p.payloadType().getCanonicalNameWithVersion());
            g.writeBinaryField("payload", p.payload());
            g.writeEndObject();
        }
        check(out.size() <= (p.bridgeWebSocketId() == null ? limits.parcel() : limits.frame()));
        return out.toByteArray();
    }

    private static void check(boolean valid) throws IOException {
        if (!valid) throw new IOException("Invalid Mesh CBOR");
    }

    /**
     * Decode without object binding or disclosing raw parser errors.
     *
     * @param wire complete transport slice
     * @return validated parcel
     * @throws IOException if framing, types or semantic checks fail
     */
    public static MechaneMeshParcel decode(byte[] wire) throws IOException {
        return decode(wire, Frames.STANDARD);
    }

    /** Check the transport ceiling before parsing the CBOR map.
     * @param wire bounded transport frame
     * @param limits configured encoded budgets
     * @return validated parcel
     * @throws IOException on malformed or excessive data */
    public static MechaneMeshParcel decode(byte[] wire, Frames limits) throws IOException {
        check(wire.length <= limits.frame());
        try (var r = CBOR.createParser(wire)) {
            check(r.nextToken() == START_OBJECT && r.getCurrentTag() < 0);
            var fields = new HashMap<String, String>();
            var seen = new HashSet<String>();
            byte[] bytes = null;
            int version = 0;
            while (r.nextToken() != END_OBJECT) {
                check(r.currentToken() == FIELD_NAME);
                String key = r.currentName();
                check(seen.add(key));
                var token = r.nextToken();
                check(r.getCurrentTag() < 0);
                if (key.equals("parcelVersion")) {
                    check(token == VALUE_NUMBER_INT);
                    version = r.getIntValue();
                } else if (key.equals("payload")) {
                    check(token == VALUE_EMBEDDED_OBJECT);
                    bytes = r.getBinaryValue();
                } else if (!key.equals("correlationId") || token != VALUE_NULL) {
                    check(KEYS.contains(key) && token == VALUE_STRING);
                    fields.put(key, r.getText());
                }
            }
            check(seen.contains("correlationId") && r.nextToken() == null);
            check(fields.containsKey("bridgeWebSocketId") || wire.length <= limits.parcel());
            return new MechaneMeshParcel(
                    version,
                    topic(fields, "parcelId"),
                    topic(fields, "correlationId"),
                    topic(fields, "sourceId"),
                    topic(fields, "targetId"),
                    topic(fields, "bridgeWebSocketId"),
                    topic(fields, "bridgeJGroupsId"),
                    MechaneMeshInteractionTypeEnum.valueOf(fields.get("interactionType")),
                    topic(fields, "interactionTopic"),
                    instant(fields.get("sendInstant")),
                    instant(fields.get("expiryInstant")),
                    topic(fields, "payloadType"),
                    bytes);
        } catch (IOException | RuntimeException invalid) {
            throw new IOException("Malformed Mesh envelope");
        }
    }

    private static Topic topic(Map<String, String> fields, String key) {
        return fields.containsKey(key) ? Topic.fromCanonicalNameWithVersion(fields.get(key)) : null;
    }

    private static Instant instant(String value) throws IOException {
        check(value.endsWith("Z"));
        return Instant.parse(value);
    }
}
