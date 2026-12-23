/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.heartbeat.factory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
/**
 * Canonical representation codec for complete Central currency heartbeats. It sorts revoked Passport IDs,
 * encodes exact repository revision and authority counters, and requires exact fields while decoding; this
 * ensures signature verification covers one stable representation rather than transport-specific object order.
 */
public final class CentralHeartbeatCodec {
    private final CanonicalJsonCodec json;

    /**
     * Installs the bounded canonical JSON codec used for heartbeat payloads.
     *
     * @param json canonical encoder/decoder
     * @throws NullPointerException if json is {@code null}
     */
    public CentralHeartbeatCodec(CanonicalJsonCodec json) {
        this.json = Objects.requireNonNull(json, "json");
    }

    /**
     * Produces deterministic canonical bytes for every authority field and a sorted revocation list.
     *
     * @param heartbeat complete Central state to serialize
     * @return canonical UTF-8 bytes that can be signed as a heartbeat-specific payload
     * @throws NullPointerException if heartbeat is {@code null}
     */
    public byte[] encode(CentralAuthorityHeartbeat heartbeat) {
        Objects.requireNonNull(heartbeat, "heartbeat");
        Map<String, Object> revision = Map.of("number", heartbeat.repositoryRevision().number(),
                "contentSha256", heartbeat.repositoryRevision().contentSha256());
        List<String> revoked = heartbeat.revokedPassportIds().stream().map(UUID::toString).sorted().toList();
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("centralNodeId", heartbeat.centralNodeId());
        fields.put("repositoryRevision", revision);
        fields.put("passportAuthorityEpoch", heartbeat.passportAuthorityEpoch());
        fields.put("revocationSequence", heartbeat.revocationSequence());
        fields.put("revokedPassportIds", revoked);
        fields.put("issuedAt", heartbeat.issuedAt().toString());
        return json.encode(fields);
    }

    /**
     * Reconstructs heartbeat state only from canonical bytes with the exact field schema and valid typed values.
     *
     * @param canonicalPayload signed or persisted canonical heartbeat representation
     * @return immutable heartbeat state with a deduplicated-free bounded revocation set
     * @throws IllegalArgumentException if encoding, schema, numeric, date-time or revocation values are malformed
     */
    public CentralAuthorityHeartbeat decode(byte[] canonicalPayload) {
        Map<String, Object> fields = asObject(json.decodeCanonical(canonicalPayload));
        requireKeys(fields, "centralNodeId", "repositoryRevision", "passportAuthorityEpoch",
                "revocationSequence", "revokedPassportIds", "issuedAt");
        Map<String, Object> revisionFields = asObject(fields.get("repositoryRevision"));
        requireKeys(revisionFields, "number", "contentSha256");
        RepositoryRevision revision = new RepositoryRevision(longValue(revisionFields.get("number")),
                text(revisionFields.get("contentSha256")));
        Set<UUID> revoked = new TreeSet<>();
        for (Object value : asList(fields.get("revokedPassportIds"))) {
            if (!revoked.add(UUID.fromString(text(value)))) {
                throw new IllegalArgumentException("heartbeat has a duplicate revoked Passport identifier");
            }
        }
        return new CentralAuthorityHeartbeat(text(fields.get("centralNodeId")), revision,
                longValue(fields.get("passportAuthorityEpoch")), longValue(fields.get("revocationSequence")),
                revoked, Instant.parse(text(fields.get("issuedAt"))));
    }

    private static long longValue(Object value) {
        if (!(value instanceof BigDecimal number)) {
            throw new IllegalArgumentException("heartbeat number is invalid");
        }
        return number.longValueExact();
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("heartbeat text field is invalid");
        }
        return text;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("heartbeat object is invalid");
        }
        return (Map<String, Object>) map;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        if (!(value instanceof List<?> list)) {
            throw new IllegalArgumentException("heartbeat array is invalid");
        }
        return (List<Object>) list;
    }

    private static void requireKeys(Map<String, Object> fields, String... keys) {
        if (fields.size() != keys.length || !fields.keySet().containsAll(List.of(keys))) {
            throw new IllegalArgumentException("heartbeat has missing or unknown fields");
        }
    }
}