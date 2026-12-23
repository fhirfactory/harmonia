/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Non-authoritative cache-invalidation notification. Recipients must reread the
 * current PostgreSQL writer; notice fields never grant permission or establish status.
 * A notice can be missed or reordered, so it is only a prompt to refresh, not a replication mechanism.
 *
 * @param noticeId unique invalidation-frame identity
 * @param sourceCentralId authenticated Central source
 * @param targetRevision currently active target revision, if any
 * @param stateEpoch Current-State epoch represented by the notice
 * @param controlEpoch control decision epoch represented by the notice
 * @param issuedAt source issue time
 * @param reasonCode bounded non-sensitive change category
 */
public record StateChangeNotice(UUID noticeId, String sourceCentralId, Long targetRevision,
                                long stateEpoch, long controlEpoch, Instant issuedAt, String reasonCode) {
    /**
     * Validates the bounded identity and monotonic versions carried by the notice.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if an identifier, epoch, revision, or reason code is invalid
     */
    public StateChangeNotice {
        Objects.requireNonNull(noticeId, "noticeId");
        Objects.requireNonNull(sourceCentralId, "sourceCentralId");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!sourceCentralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || targetRevision != null && targetRevision < 1 || stateEpoch < 0 || controlEpoch < 1
                || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("state-change notice is malformed");
        }
    }

    /**
     * Converts this safe invalidation value into a canonical-codec-supported JSON tree.
     *
     * @return unmodifiable map containing the exact version-one notice fields
     */
    public Map<String, Object> toWireMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("protocolVersion", 1);
        values.put("noticeId", noticeId.toString());
        values.put("sourceCentralId", sourceCentralId);
        values.put("targetRevision", targetRevision);
        values.put("stateEpoch", stateEpoch);
        values.put("controlEpoch", controlEpoch);
        values.put("issuedAt", issuedAt.toString());
        values.put("reasonCode", reasonCode);
        return Collections.unmodifiableMap(values);
    }

    /**
     * Decodes the exact closed wire shape and rejects unknown or mistyped fields. Closed decoding prevents a peer
     * from assigning new authority to an extension this implementation does not understand.
     *
     * @param values decoded JSON object fields
     * @return validated cache-invalidation notice
     * @throws NullPointerException if {@code values} is null
     * @throws IllegalArgumentException if the field set, types, protocol version, or values are invalid
     */
    public static StateChangeNotice fromWireMap(Map<String, Object> values) {
        Objects.requireNonNull(values, "values");
        if (!values.keySet().equals(java.util.Set.of("protocolVersion", "noticeId", "sourceCentralId",
                "targetRevision", "stateEpoch", "controlEpoch", "issuedAt", "reasonCode"))
                || integer(values.get("protocolVersion")) != 1) {
            throw new IllegalArgumentException("state-change notice wire shape is invalid");
        }
        Object revision = values.get("targetRevision");
        Long targetRevision = revision == null ? null : number(revision);
        return new StateChangeNotice(UUID.fromString(text(values.get("noticeId"))),
                text(values.get("sourceCentralId")), targetRevision,
                number(values.get("stateEpoch")), number(values.get("controlEpoch")),
                Instant.parse(text(values.get("issuedAt"))), text(values.get("reasonCode")));
    }

    /** Requires an exact integral representation for the protocol version. */
    private static long integer(Object value) {
        return number(value);
    }

    /** Rejects non-numeric, fractional, and out-of-range values instead of truncating epochs or revisions. */
    private static long number(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("state-change notice numeric field is invalid");
        }
        try {
            return new java.math.BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("state-change notice numeric field is invalid");
        }
    }

    /** Rejects non-text values before they can become protocol identities or reason codes. */
    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("state-change notice text field is invalid");
        }
        return text;
    }
}