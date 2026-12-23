/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Closed protected-mesh frame containing one Central observer's direct database-member probe results.
 *
 * @param sourceCentralId authenticated Central observer identity
 * @param deploymentScope deployment whose pair is being probed
 * @param issuedAt batch publication time
 * @param memberEvidence exactly two distinct member observations attributed to this observer and scope
 */
public record PostgresProbeBatch(String sourceCentralId, String deploymentScope, Instant issuedAt,
                                 List<DatabaseMemberEvidence> memberEvidence) {
    /**
     * Validates observer attribution and duplicate member records before a batch can be broadcast.
     *
     * @throws NullPointerException if a required field or row is null
     * @throws IllegalArgumentException if attribution, pair coverage, or identity is invalid
     */
    public PostgresProbeBatch {
        Objects.requireNonNull(sourceCentralId, "sourceCentralId");
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(issuedAt, "issuedAt");
        memberEvidence = List.copyOf(Objects.requireNonNull(memberEvidence, "memberEvidence"));
        if (!sourceCentralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || memberEvidence.size() != 2 || memberEvidence.stream().anyMatch(row ->
                !row.observerId().equals(sourceCentralId) || !row.deploymentScope().equals(deploymentScope))
                || memberEvidence.stream().map(DatabaseMemberEvidence::memberId).distinct().count() != 2) {
            throw new IllegalArgumentException("PostgreSQL probe batch is malformed");
        }
    }

    /**
     * Encodes the closed safe wire representation for the protected JGroups mesh.
     *
     * @return immutable version-one map with member status and timestamps only
     */
    public Map<String, Object> toWireMap() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (DatabaseMemberEvidence evidence : memberEvidence) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("memberId", evidence.memberId());
            row.put("reachable", evidence.reachable());
            row.put("readFunctional", evidence.readFunctional());
            row.put("writeFunctional", evidence.writeFunctional());
            row.put("role", evidence.role().name());
            row.put("timeline", evidence.timeline());
            row.put("fenced", evidence.fenced());
            row.put("observedAt", evidence.observedAt().toString());
            row.put("validUntil", evidence.validUntil().toString());
            row.put("authoritative", evidence.authoritative());
            rows.add(Collections.unmodifiableMap(row));
        }
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("protocolVersion", 1);
        values.put("probeBatchType", "POSTGRES_MEMBER_PROBE");
        values.put("sourceCentralId", sourceCentralId);
        values.put("deploymentScope", deploymentScope);
        values.put("issuedAt", issuedAt.toString());
        values.put("memberEvidence", List.copyOf(rows));
        return Collections.unmodifiableMap(values);
    }

    /**
     * Decodes exactly the closed probe batch wire shape; malformed or unknown fields fail closed.
     *
     * @param values decoded JSON object
     * @return validated bounded batch
     * @throws NullPointerException if {@code values} is null
     * @throws IllegalArgumentException if the shape, types, timestamps, role, or batch constraints are invalid
     */
    public static PostgresProbeBatch fromWireMap(Map<String, Object> values) {
        Objects.requireNonNull(values, "values");
        if (!values.keySet().equals(java.util.Set.of("protocolVersion", "probeBatchType", "sourceCentralId",
                "deploymentScope", "issuedAt", "memberEvidence"))
                || number(values.get("protocolVersion")) != 1
                || !"POSTGRES_MEMBER_PROBE".equals(text(values.get("probeBatchType")))) {
            throw new IllegalArgumentException("PostgreSQL probe batch wire shape is invalid");
        }
        if (!(values.get("memberEvidence") instanceof List<?> rows)) {
            throw new IllegalArgumentException("PostgreSQL member evidence must be a list");
        }
        String source = text(values.get("sourceCentralId"));
        String scope = text(values.get("deploymentScope"));
        List<DatabaseMemberEvidence> evidence = rows.stream().map(row -> memberEvidence(row, source, scope)).toList();
        return new PostgresProbeBatch(source, scope, Instant.parse(text(values.get("issuedAt"))), evidence);
    }

    /** Decodes a row only after requiring exact closed field membership and primitive types. */
    private static DatabaseMemberEvidence memberEvidence(Object value, String source, String scope) {
        if (!(value instanceof Map<?, ?> raw) || raw.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            throw new IllegalArgumentException("PostgreSQL member evidence row is invalid");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> row = (Map<String, Object>) raw;
        if (!row.keySet().equals(java.util.Set.of("memberId", "reachable", "readFunctional", "writeFunctional",
                "role", "timeline", "fenced", "observedAt", "validUntil", "authoritative"))) {
            throw new IllegalArgumentException("PostgreSQL member evidence row has unknown fields");
        }
        return new DatabaseMemberEvidence(scope, text(row.get("memberId")), source,
                bool(row.get("reachable")), bool(row.get("readFunctional")), bool(row.get("writeFunctional")),
                DatabaseMemberRole.valueOf(text(row.get("role"))), number(row.get("timeline")),
                bool(row.get("fenced")), Instant.parse(text(row.get("observedAt"))),
                Instant.parse(text(row.get("validUntil"))), bool(row.get("authoritative")));
    }

    private static boolean bool(Object value) {
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("PostgreSQL member evidence flag is invalid");
        }
        return result;
    }

    /** Converts numeric JSON values exactly to avoid truncating timelines. */
    private static long number(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("PostgreSQL member evidence number is invalid");
        }
        try {
            return new java.math.BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("PostgreSQL member evidence number is invalid");
        }
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("PostgreSQL member evidence text is invalid");
        }
        return text;
    }
}