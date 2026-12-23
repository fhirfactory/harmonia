/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.distribution.factory;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlMessage;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
/**
 * Bounded canonical JSON wire codec shared by Central and Satellite transport adapters. It maps the closed
 * message vocabulary to exact field sets, preserves revision and signed-envelope bytes, and rejects unknown
 * fields or malformed values rather than accepting ambiguous protocol messages. JSON/Base64 framing provides
 * transport representation only; cryptographic trust is verified by separate Core services.
 */
public final class SatelliteControlMessageCodec {
    private final CanonicalJsonCodec json;
    private final CentralHeartbeatCodec heartbeatCodec;

    /**
     * Composes canonical JSON and heartbeat codecs so nested heartbeat values use their governed representation.
     *
     * @param json canonical JSON encoder/decoder
     * @param heartbeatCodec canonical heartbeat payload codec
     * @throws NullPointerException if either codec is {@code null}
     */
    public SatelliteControlMessageCodec(CanonicalJsonCodec json, CentralHeartbeatCodec heartbeatCodec) {
        this.json = Objects.requireNonNull(json, "json");
        this.heartbeatCodec = Objects.requireNonNull(heartbeatCodec, "heartbeatCodec");
    }

    /**
     * Serializes one supported control message to canonical JSON bytes, preserving nested signed data as Base64url.
     *
     * @param message closed control message to encode
     * @return canonical UTF-8 JSON bytes suitable for the transport adapter
     * @throws NullPointerException if message is {@code null}
     * @throws IllegalArgumentException if the message subtype is unsupported
     */
    public byte[] encode(SatelliteControlMessage message) {
        Objects.requireNonNull(message, "message");
        Map<String, Object> fields = new LinkedHashMap<>();
        if (message instanceof SatelliteControlMessage.Register register) {
            fields.put("type", "REGISTER");
            fields.put("satelliteNodeId", register.satelliteNodeId());
            fields.put("identityEvidence", register.identityEvidence());
        } else if (message instanceof SatelliteControlMessage.Poll poll) {
            fields.put("type", "POLL");
            fields.put("satelliteNodeId", poll.satelliteNodeId());
            fields.put("knownRevisionNumber", poll.knownRevision() == null ? 0 : poll.knownRevision().number());
            fields.put("knownRevisionSha256", poll.knownRevision() == null ? null : poll.knownRevision().contentSha256());
        } else if (message instanceof SatelliteControlMessage.RegistrationResult result) {
            fields.put("type", "REGISTRATION_RESULT");
            fields.put("satelliteNodeId", result.satelliteNodeId());
            fields.put("accepted", result.accepted());
            fields.put("heartbeat", result.heartbeat() == null ? null : encodeHeartbeat(result.heartbeat()));
            fields.put("snapshot", result.snapshot() == null ? null : encodeSnapshot(result.snapshot()));
            fields.put("reasonCode", result.reasonCode());
        } else if (message instanceof SatelliteControlMessage.Heartbeat heartbeat) {
            fields.put("type", "HEARTBEAT");
            fields.put("heartbeat", encodeHeartbeat(heartbeat.heartbeat()));
        } else if (message instanceof SatelliteControlMessage.Snapshot snapshot) {
            fields.put("type", "SNAPSHOT");
            fields.put("snapshot", encodeSnapshot(snapshot.snapshot()));
        } else if (message instanceof SatelliteControlMessage.Failure failure) {
            fields.put("type", "FAILURE");
            fields.put("reasonCode", failure.safeReasonCode());
        } else {
            throw new IllegalArgumentException("unsupported control message");
        }
        return json.encode(fields);
    }

    /**
     * Decodes canonical bytes only when their fields exactly match the selected message type and values satisfy
     * their bounded data contracts.
     *
     * @param bytes canonical JSON message received from the transport
     * @return reconstructed typed control message, still requiring authority verification where signed
     * @throws IllegalArgumentException if bytes are non-canonical, malformed, oversized or contain unknown fields
     */
    public SatelliteControlMessage decode(byte[] bytes) {
        Map<String, Object> fields = asObject(json.decodeCanonical(bytes));
        return switch (text(fields.get("type"))) {
            case "REGISTER" -> {
                requireKeys(fields, "type", "satelliteNodeId", "identityEvidence");
                yield new SatelliteControlMessage.Register(text(fields.get("satelliteNodeId")),
                        text(fields.get("identityEvidence")));
            }
            case "POLL" -> {
                requireKeys(fields, "type", "satelliteNodeId", "knownRevisionNumber", "knownRevisionSha256");
                long number = longValue(fields.get("knownRevisionNumber"));
                String digest = nullableText(fields.get("knownRevisionSha256"));
                if (number == 0) {
                    if (digest != null) {
                        throw new IllegalArgumentException("empty revision must not include a digest");
                    }
                    yield new SatelliteControlMessage.Poll(text(fields.get("satelliteNodeId")), null);
                }
                yield new SatelliteControlMessage.Poll(text(fields.get("satelliteNodeId")),
                        new RepositoryRevision(number, digest));
            }
            case "REGISTRATION_RESULT" -> {
                requireKeys(fields, "type", "satelliteNodeId", "accepted", "heartbeat", "snapshot", "reasonCode");
                yield new SatelliteControlMessage.RegistrationResult(text(fields.get("satelliteNodeId")),
                        bool(fields.get("accepted")), nullableHeartbeat(fields.get("heartbeat")),
                        nullableSnapshot(fields.get("snapshot")), nullableText(fields.get("reasonCode")));
            }
            case "HEARTBEAT" -> {
                requireKeys(fields, "type", "heartbeat");
                yield new SatelliteControlMessage.Heartbeat(decodeHeartbeat(fields.get("heartbeat")));
            }
            case "SNAPSHOT" -> {
                requireKeys(fields, "type", "snapshot");
                yield new SatelliteControlMessage.Snapshot(decodeSnapshot(fields.get("snapshot")));
            }
            case "FAILURE" -> {
                requireKeys(fields, "type", "reasonCode");
                yield new SatelliteControlMessage.Failure(text(fields.get("reasonCode")));
            }
            default -> throw new IllegalArgumentException("unknown satellite control message type");
        };
    }

    private Map<String, Object> encodeHeartbeat(SignedCentralHeartbeat heartbeat) {
        return Map.of("keyId", heartbeat.keyId(), "payload", encodeBytes(heartbeat.canonicalPayload()),
                "signature", encodeBytes(heartbeat.signature()));
    }

    private SignedCentralHeartbeat decodeHeartbeat(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "keyId", "payload", "signature");
        byte[] payload = decodeBytes(text(fields.get("payload")));
        CentralAuthorityHeartbeat heartbeat = heartbeatCodec.decode(payload);
        return new SignedCentralHeartbeat(heartbeat, text(fields.get("keyId")), payload,
                decodeBytes(text(fields.get("signature"))));
    }

    private Object encodeSnapshot(SignedSnapshot snapshot) {
        return Map.of("revisionNumber", snapshot.revision().number(),
                "contentSha256", snapshot.revision().contentSha256(), "keyId", snapshot.keyId(),
                "content", encodeBytes(snapshot.canonicalContent()), "signature", encodeBytes(snapshot.signature()));
    }

    private SignedSnapshot decodeSnapshot(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "revisionNumber", "contentSha256", "keyId", "content", "signature");
        byte[] content = decodeBytes(text(fields.get("content")));
        return new SignedSnapshot(new RepositoryRevision(longValue(fields.get("revisionNumber")),
                text(fields.get("contentSha256"))), text(fields.get("keyId")), content,
                decodeBytes(text(fields.get("signature"))));
    }

    private SignedCentralHeartbeat nullableHeartbeat(Object value) {
        return value == null ? null : decodeHeartbeat(value);
    }

    private SignedSnapshot nullableSnapshot(Object value) {
        return value == null ? null : decodeSnapshot(value);
    }

    private static String encodeBytes(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Bounds Base64 expansion before allocating decoded payload data from an untrusted peer. */
    private static byte[] decodeBytes(String value) {
        if (value.length() > 11 * 1024 * 1024) {
            throw new IllegalArgumentException("encoded control payload exceeds its configured bound");
        }
        return Base64.getUrlDecoder().decode(value);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("control message is not an object");
        }
        return (Map<String, Object>) map;
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("control text field is invalid");
        }
        return text;
    }

    private static String nullableText(Object value) {
        return value == null ? null : text(value);
    }

    private static boolean bool(Object value) {
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("control boolean field is invalid");
        }
        return result;
    }

    private static long longValue(Object value) {
        if (!(value instanceof BigDecimal number)) {
            throw new IllegalArgumentException("control revision field is invalid");
        }
        return number.longValueExact();
    }

    private static void requireKeys(Map<String, Object> fields, String... keys) {
        if (fields.size() != keys.length || !fields.keySet().containsAll(List.of(keys))) {
            throw new IllegalArgumentException("control message has missing or unknown fields");
        }
    }
}