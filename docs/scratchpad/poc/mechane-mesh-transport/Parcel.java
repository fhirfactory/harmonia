import com.fasterxml.jackson.dataformat.cbor.CBORFactory;
import com.fasterxml.jackson.core.JsonToken;
import java.io.*;
import java.time.Instant;
import java.util.*;

/** Explicit R1 field mapping. Only synthetic messages and announcements are exercised.
 * The bridge reads the envelope and skips the opaque payload. */
record Parcel(String id, String source, String target, String kind, String topic, byte[] body) {
    static final CBORFactory CBOR = new CBORFactory();

    /** Parse one CBOR map. Reject shape and version mismatches before forwarding. */
    static Parcel read(byte[] bytes, boolean endpoint) throws IOException {
        var fields = new HashMap<String,String>();
        byte[] body = null;
        try (var p = CBOR.createParser(bytes)) {
            if (p.nextToken() != JsonToken.START_OBJECT) throw new IOException("map");
            while (p.nextToken() == JsonToken.FIELD_NAME) {
                String key = p.currentName();
                if (fields.containsKey(key)) throw new IOException("duplicate");
                JsonToken type = p.nextToken();
                if (key.equals("payload") && type == JsonToken.VALUE_EMBEDDED_OBJECT) {
                    if (endpoint) body = p.getBinaryValue();
                    fields.put(key, "");
                } else if (key.equals("parcelVersion") && type == JsonToken.VALUE_NUMBER_INT && p.getIntValue() == 1) {
                    fields.put(key, "1");
                } else if (key.equals("correlationId") && type == JsonToken.VALUE_NULL) {
                    fields.put(key, null);
                } else if (type == JsonToken.VALUE_STRING && !Set.of("parcelVersion","payload").contains(key)) {
                    fields.put(key, p.getText());
                } else throw new IOException("field type or version");
            }
            if (p.currentToken() != JsonToken.END_OBJECT || p.nextToken() != null) throw new IOException("boundary");
        }
        if (!fields.keySet().equals(Set.of("parcelVersion","parcelId","correlationId","source","target",
                "interactionType","interactionTopic","sendInstant","payloadType","payload"))) throw new IOException("keys");
        Instant.parse(fields.get("sendInstant"));
        return new Parcel(fields.get("parcelId"), fields.get("source"), fields.get("target"),
            fields.get("interactionType"), fields.get("interactionTopic"), body);
    }

    /** Only the Java peer creates a new reply. The bridge never re-encodes a parcel. */
    byte[] reply() throws IOException {
        var out = new ByteArrayOutputStream();
        try (var g = CBOR.createGenerator(out)) {
            g.writeStartObject();
            g.writeNumberField("parcelVersion", 1);
            g.writeStringField("parcelId", id + ":response");
            g.writeStringField("correlationId", id);
            g.writeStringField("source", target);
            g.writeStringField("target", source);
            g.writeStringField("interactionType", "MESSAGE_RESPONSE");
            g.writeStringField("interactionTopic", topic);
            g.writeStringField("sendInstant", Instant.now().toString());
            g.writeStringField("payloadType", "urn:binary");
            g.writeBinaryField("payload", body);
            g.writeEndObject();
        }
        return out.toByteArray();
    }
}
