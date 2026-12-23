/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Original Themis observation for either protected mesh binding. Only confirmed
 * authoritative repository integrity conditions are reportable here. Neither
 * an operator command nor a request for SYSTEM_HALT can be represented.
 */
public record ThemisIntegrityReport(UUID occurrence, SoftwareComponentInstanceReference origin,
        String node, String deployment, String reason, UUID evidence, Instant observed, Instant expires) {
    public static final String ROUTE = "/mesh/v1/themis-integrity";

    /** The evidence reference must resolve independently in the reporter's protected custody. */
    public ThemisIntegrityReport {
        Objects.requireNonNull(occurrence);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(evidence);
        if (!node.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !deployment.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !("THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE".equals(reason)
                || "THEMIS_REPOSITORY_INTEGRITY_FAILURE".equals(reason)) || !observed.isBefore(expires)) {
            throw new IllegalArgumentException("Invalid Themis integrity observation");
        }
    }

    /** Clock disagreement consumes headroom. Neither re-delivery nor a later local clock extends validity. */
    public boolean current(Instant now, Duration skew, Duration lifetime) {
        return !skew.isNegative() && !observed.isAfter(now.plus(skew))
                && !expires.isAfter(observed.plus(lifetime)) && now.plus(skew).isBefore(expires);
    }

    /** Closed transport schema. Authority and the destination are separately verified by the mesh. */
    public Map<String,Object> fields() {
        return Map.of("occurrence", occurrence.toString(), "origin", origin.toCanonicalString(),
                "node", node, "deployment", deployment, "reason", reason, "evidence", evidence.toString(),
                "observed", observed.toString(), "expires", expires.toString());
    }

    /** Reject ambiguous spellings and extra fields before comparing or recording a report. */
    public static ThemisIntegrityReport decode(Map<?,?> fields) {
        var report = new ThemisIntegrityReport(UUID.fromString((String) fields.get("occurrence")),
                SoftwareComponentInstanceReference.fromCanonicalString((String) fields.get("origin")),
                (String) fields.get("node"), (String) fields.get("deployment"), (String) fields.get("reason"),
                UUID.fromString((String) fields.get("evidence")), Instant.parse((String) fields.get("observed")),
                Instant.parse((String) fields.get("expires")));
        if (!report.fields().equals(fields)) throw new IllegalArgumentException("Noncanonical integrity report");
        return report;
    }

    /** Bind the complete original report and authenticated service principal, independent of credential renewal. */
    public String attribution(String identity) {
        if (identity == null || identity.isBlank()) throw new SecurityException("Unidentified reporter");
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            var values = new java.util.TreeMap<>(fields());
            values.put("identity", identity);
            values.forEach((key, value) -> {
                byte[] bytes = ((String) value).getBytes(StandardCharsets.UTF_8);
                digest.update(key.getBytes(StandardCharsets.US_ASCII));
                digest.update(java.nio.ByteBuffer.allocate(4).putInt(bytes.length).array());
                digest.update(bytes);
            });
            return "themis:" + origin.id() + ":" + HexFormat.of().formatHex(digest.digest());
        } catch (java.security.NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("Integrity binding unavailable");
        }
    }

    /** The resulting control epoch refers to the original handling, even after recovery. */
    public Map<String,Object> receipt(String identity, long epoch) {
        if (epoch < 1) throw new IllegalArgumentException("Invalid handling epoch");
        return Map.of("occurrence", occurrence.toString(), "binding", attribution(identity),
                "outcome", "APPLIED", "epoch", Long.toString(epoch));
    }

    /** Verify all fields including canonical epoch before settling delivery custody. */
    public long verify(String identity, Map<?,?> response) {
        if (!(response.get("epoch") instanceof String value)) throw new SecurityException("Missing handling epoch");
        long epoch = Long.parseLong(value);
        if (!receipt(identity, epoch).equals(response)) throw new SecurityException("Uncorrelated handling outcome");
        return epoch;
    }

    /** Keep evidence references and deployment identifiers out of diagnostics. */
    @Override public String toString() { return "Protected Themis integrity observation"; }
}
