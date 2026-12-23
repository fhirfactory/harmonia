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
 * Protected control-mesh HALT/CLEAR directive; permission restoration still requires a fresh host poll.
 * This transport representation carries control authority only. It is not a processing grant. The record validates
 * epoch ranges but does not compare directive ordering; HostProcessingGate applies local halt-epoch checks, while
 * issuance-age, sequence freshness, replay protection across restart and transport replay guarantees are not
 * established by this type.
 *
 * @param directiveId unique control-frame identity
 * @param deploymentScope deployment this directive restricts
 * @param sourceCentralId claimed Central source identity, which the transport must authenticate
 * @param action typed halt or verified-clear action
 * @param haltEpoch sender-provided halt-latch identity compared against local receiver state
 * @param controlEpoch source durable control epoch
 * @param stateEpoch source Current-State epoch
 * @param issuedAt source issue time; this record does not validate its age or sequence freshness
 * @param reasonCode bounded non-sensitive reason
 */
public record ControlDirective(UUID directiveId, String deploymentScope, String sourceCentralId,
                               Action action, long haltEpoch, long controlEpoch, long stateEpoch,
                               Instant issuedAt, String reasonCode) {
    /** Typed independent SYSTEM_HALT and verified-recovery control actions. */
    public enum Action {
        /** Restricts the deployment while database-independent pair-loss control is in force. */
        SYSTEM_HALT,
        /** Announces verified halt recovery; Agents still require current readiness and a separate fresh grant. */
        SYSTEM_HALT_CLEAR
    }

    /**
     * Validates identity/scope syntax, epoch ranges and bounded safe diagnostic reason. It does not authenticate the
     * sender or compare epochs against receiver state for monotonic ordering.
     *
     * @throws NullPointerException if a required field is null
     * @throws IllegalArgumentException if identity, scope, epoch, or reason-code syntax is invalid
     */
    public ControlDirective {
        Objects.requireNonNull(directiveId, "directiveId");
        Objects.requireNonNull(deploymentScope, "deploymentScope");
        Objects.requireNonNull(sourceCentralId, "sourceCentralId");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(issuedAt, "issuedAt");
        Objects.requireNonNull(reasonCode, "reasonCode");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || !sourceCentralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || haltEpoch < 1 || controlEpoch < 1 || stateEpoch < 0
                || !reasonCode.matches("[A-Z][A-Z0-9_]{0,63}")) {
            throw new IllegalArgumentException("control directive is malformed");
        }
    }

    /**
     * Produces the exact canonical-codec-supported control directive representation. The immutable map prevents a
     * transport adapter from changing a directive after its epochs and reason have been validated.
     *
     * @return unmodifiable wire-field map containing only the version-one directive fields
     */
    public Map<String, Object> toWireMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("protocolVersion", 1);
        values.put("directiveType", "CONTROL");
        values.put("directiveId", directiveId.toString());
        values.put("deploymentScope", deploymentScope);
        values.put("sourceCentralId", sourceCentralId);
        values.put("action", action.name());
        values.put("haltEpoch", haltEpoch);
        values.put("controlEpoch", controlEpoch);
        values.put("stateEpoch", stateEpoch);
        values.put("issuedAt", issuedAt.toString());
        values.put("reasonCode", reasonCode);
        return Collections.unmodifiableMap(values);
    }

    /**
     * Decodes the closed wire shape; unknown fields or protocol versions fail closed rather than being silently
     * ignored as potentially meaningful control data.
     *
     * @param values decoded JSON object fields
     * @return validated control directive
     * @throws NullPointerException if {@code values} is null
     * @throws IllegalArgumentException if the field set, types, protocol version, or values are invalid
     */
    public static ControlDirective fromWireMap(Map<String, Object> values) {
        Objects.requireNonNull(values, "values");
        if (!values.keySet().equals(java.util.Set.of("protocolVersion", "directiveType", "directiveId",
                "deploymentScope", "sourceCentralId", "action", "haltEpoch", "controlEpoch", "stateEpoch",
                "issuedAt", "reasonCode"))
                || integer(values.get("protocolVersion")) != 1 || !"CONTROL".equals(text(values.get("directiveType")))) {
            throw new IllegalArgumentException("control directive wire shape is invalid");
        }
        return new ControlDirective(UUID.fromString(text(values.get("directiveId"))),
                text(values.get("deploymentScope")), text(values.get("sourceCentralId")),
                Action.valueOf(text(values.get("action"))), number(values.get("haltEpoch")),
                number(values.get("controlEpoch")), number(values.get("stateEpoch")),
                Instant.parse(text(values.get("issuedAt"))), text(values.get("reasonCode")));
    }

    /** Requires an integral JSON number for protocol-version fields instead of accepting truncation. */
    private static long integer(Object value) {
        return number(value);
    }

    /** Converts a numeric tree value exactly; fractional and overflowing values are rejected. */
    private static long number(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("control directive numeric field is invalid");
        }
        try {
            return new java.math.BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("control directive numeric field is invalid");
        }
    }

    /** Rejects non-text values before they can be interpreted as sender-controlled control identifiers. */
    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("control directive text field is invalid");
        }
        return text;
    }
}