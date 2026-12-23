/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.central.repository.RegistrationResult;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.repository.StateUpdateResult;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Bounded request parsing and privacy-safe HTTP response helpers shared by Kybernetes routes. */
final class KybernetesHttpSupport {
    private KybernetesHttpSupport() {
    }

    /** Decodes a bounded canonical JSON object with string property names. */
    static Map<String, Object> readJson(HttpExchange exchange, CanonicalJsonCodec codec, int maximumBytes)
            throws IOException {
        Object parsed = codec.decodeCanonical(readBounded(exchange, maximumBytes));
        if (!(parsed instanceof Map<?, ?> map)
                || map.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            throw new IllegalArgumentException("request document must be a JSON object");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> typed = (Map<String, Object>) map;
        return typed;
    }

    /** Reads one request body without trusting Content-Length or allocating beyond the endpoint bound. */
    static byte[] readBounded(HttpExchange exchange, int maximumBytes) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream(Math.min(maximumBytes, 4096));
        byte[] buffer = new byte[4096];
        int total = 0;
        int read;
        while ((read = exchange.getRequestBody().read(buffer)) != -1) {
            total += read;
            if (total > maximumBytes) {
                throw new RequestBodyTooLargeException();
            }
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    /** Parses a query string while rejecting malformed or repeated keys. */
    static Map<String, String> query(HttpExchange exchange) {
        Map<String, String> values = new LinkedHashMap<>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null || raw.isEmpty()) {
            return values;
        }
        for (String part : raw.split("&")) {
            int delimiter = part.indexOf('=');
            if (delimiter <= 0) {
                throw new IllegalArgumentException("query string is malformed");
            }
            String key = URLDecoder.decode(part.substring(0, delimiter), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(part.substring(delimiter + 1), StandardCharsets.UTF_8);
            if (values.putIfAbsent(key, value) != null) {
                throw new IllegalArgumentException("query parameter is duplicated");
            }
        }
        return values;
    }

    /** Rejects missing or unexpected JSON keys at each operation boundary. */
    static void requireExactKeys(Map<String, Object> input, Set<String> expected) {
        if (!input.keySet().equals(expected)) {
            throw new IllegalArgumentException("request fields do not match the operation schema");
        }
    }

    /** Decodes a JSON array containing only strings. */
    static List<String> strings(Object value) {
        if (!(value instanceof List<?> values) || values.stream().anyMatch(item -> !(item instanceof String))) {
            throw new IllegalArgumentException("string-list field is invalid");
        }
        return values.stream().map(String.class::cast).toList();
    }

    /** Reads one required string from a previously schema-checked map. */
    static String text(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("required text field is invalid");
        }
        return text;
    }

    /** Requires a positive integral JSON number with no fractional or overflowing representation. */
    static long positiveLong(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("required numeric field is invalid");
        }
        try {
            long parsed = new java.math.BigDecimal(number.toString()).longValueExact();
            if (parsed < 1) {
                throw new IllegalArgumentException("required numeric field is invalid");
            }
            return parsed;
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("required numeric field is invalid");
        }
    }

    /** Requires a non-negative integral JSON number with no fractional or overflowing representation. */
    static long nonNegativeLong(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("required numeric field is invalid");
        }
        try {
            long parsed = new BigDecimal(number.toString()).longValueExact();
            if (parsed < 0) {
                throw new IllegalArgumentException("required numeric field is invalid");
            }
            return parsed;
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("required numeric field is invalid");
        }
    }

    /** Parses a UUID operation header, rejecting absent values. */
    static UUID requiredUuidHeader(HttpExchange exchange, String name) {
        String value = singleHeader(exchange.getRequestHeaders(), name);
        if (value == null) {
            throw new IllegalArgumentException("required operation header is missing");
        }
        return UUID.fromString(value);
    }

    /** Parses a non-negative expected revision header. */
    static long requiredRevisionHeader(HttpExchange exchange, String name) {
        String value = singleHeader(exchange.getRequestHeaders(), name);
        if (value == null) {
            throw new IllegalArgumentException("required revision header is missing");
        }
        long parsed = Long.parseLong(value);
        if (parsed < 0) {
            throw new IllegalArgumentException("revision header is invalid");
        }
        return parsed;
    }

    /** Maps safe current-state write outcomes to explicit HTTP result classes. */
    static int updateStatus(StateUpdateResult result) {
        return switch (result.status()) {
            case ACCEPTED -> 200;
            case REJECTED -> 409;
            case UNRESOLVED -> 503;
        };
    }

    /** Builds a safe registration outcome with only the assigned instance identity. */
    static Map<String, Object> registrationDocument(RegistrationResult result) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("status", result.status().name());
        document.put("reasonCode", result.reasonCode());
        if (result.identity() != null) {
            document.put("instanceId", result.identity().reference().id().toString());
            document.put("incarnation", result.identity().incarnation());
        }
        return document;
    }

    /** Builds a bounded safe result for heartbeat and observation writes. */
    static Map<String, Object> updateDocument(StateUpdateResult result) {
        return Map.of("status", result.status().name(), "reasonCode", result.reasonCode());
    }

    /** Builds the bounded safe status representation shared by OAM and Agent polling. */
    static Map<String, Object> stateDocument(StateCacheSnapshot snapshot, String sourceCentralId) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("sourceCentralId", sourceCentralId);
        var authority = snapshot.source().authority();
        document.put("targetRevision", authority.targetRevision());
        document.put("targetId", authority.target() == null ? null : authority.target().targetId());
        document.put("readiness", snapshot.assessment().readiness().name());
        document.put("operationalStatus", snapshot.operationalStatus().name());
        document.put("controlState", authority.controlState().name());
        document.put("controlEpoch", authority.controlEpoch());
        document.put("stateEpoch", snapshot.source().currentState().stateEpoch());
        document.put("currentStateAuthoritative", snapshot.source().currentState().authoritative());
        document.put("recoveryVerified", false);
        document.put("readAt", snapshot.source().readAt().toString());
        document.put("validUntil", snapshot.source().currentState().validUntil().toString());
        List<Map<String, Object>> results = new java.util.ArrayList<>();
        snapshot.assessment().requirements().forEach(row -> {
            Map<String, Object> value = new LinkedHashMap<>();
            value.put("requirementId", row.requirementId());
            value.put("componentId", row.componentId());
            value.put("outcome", row.outcome().name());
            value.put("requiredInstances", row.requiredInstances());
            value.put("verifiedAvailableInstances", row.verifiedAvailableInstances());
            results.add(value);
        });
        document.put("requirements", results);
        List<Map<String, Object>> services = new java.util.ArrayList<>();
        snapshot.serviceAssessments().forEach(service -> {
            Map<String, Object> value = new LinkedHashMap<>();
            value.put("serviceId", service.serviceId());
            value.put("condition", service.condition().name());
            value.put("functionalMembers", service.functionalMembers());
            value.put("expectedMembers", service.expectedMembers());
            value.put("evidenceAuthoritative", service.authoritative());
            value.put("observerCount", service.observerIds().size());
            value.put("observedAt", service.observedAt().toString());
            value.put("validUntil", service.validUntil().toString());
            value.put("reasonCode", service.reasonCode());
            services.add(value);
        });
        document.put("essentialServices", services);
        return document;
    }

    /**
     * Builds the closed Agent state response from one status projection and its matching host-specific permission.
     * The grant is optional; recovery evidence is independent of permission issuance and never implies local
     * enforcement. The returned document has the same 16 distinct fields consumed by the Java HTTP participant.
     *
     * @param snapshot coherent Central state and service projection
     * @param sourceCentralId identity of the Central serving this read
     * @param participant exact registered Agent incarnation requested by the caller
     * @param grant optional grant issued to that exact participant
     * @param recoveryVerified whether the current operational recovery proof is verified
     * @return bounded CP-Mesh Agent-state document
     * @throws NullPointerException if a required argument is null
     * @throws IllegalArgumentException if the supplied grant is for a different participant
     */
    static Map<String, Object> agentStateDocument(StateCacheSnapshot snapshot, String sourceCentralId,
                                                  ComponentIdentity participant, PermissionGrant grant,
                                                  boolean recoveryVerified) {
        Objects.requireNonNull(participant, "participant");
        if (grant != null && !grant.participant().equals(participant)) {
            throw new IllegalArgumentException("permission grant does not match the requested participant");
        }
        Map<String, Object> document = new LinkedHashMap<>(stateDocument(snapshot, sourceCentralId));
        document.put("participantIncarnation", participant.incarnation());
        document.put("permissionGrant", grant == null ? null : grantDocument(grant));
        document.put("recoveryVerified", recoveryVerified);
        return document;
    }

    /** Serializes only the grant identity, scope and bounded target/control authority. */
    static Map<String, Object> grantDocument(PermissionGrant grant) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("grantId", grant.grantId().toString());
        document.put("solutionName", grant.participant().reference().solutionName());
        document.put("componentConcept", grant.participant().reference().concept().getCanonicalNameWithVersion());
        document.put("instanceId", grant.participant().reference().id().toString());
        document.put("incarnation", grant.participant().incarnation());
        document.put("scope", grant.scope().name());
        document.put("targetRevision", grant.targetRevision());
        document.put("controlEpoch", grant.controlEpoch());
        document.put("issuedAt", grant.issuedAt().toString());
        document.put("validUntil", grant.validUntil().toString());
        document.put("essentialDesignated", grant.essentialDesignated());
        return document;
    }

    /** Confirms the XML media type without accepting unrelated or ambiguous values. */
    static boolean isXml(String contentType) {
        return contentType != null && (contentType.equalsIgnoreCase("application/xml")
                || contentType.toLowerCase(java.util.Locale.ROOT).startsWith("application/xml;"));
    }

    /** Sends a non-sensitive error code as canonical JSON. */
    static void respondError(HttpExchange exchange, int status, String reason, CanonicalJsonCodec codec) {
        try {
            respondJson(exchange, status, Map.of("error", reason), codec);
        } catch (IOException ignored) {
            exchange.close();
        }
    }

    /** Sends a typed canonical JSON response. */
    static void respondJson(HttpExchange exchange, int status, Object document, CanonicalJsonCodec codec)
            throws IOException {
        respond(exchange, status, "application/json; charset=utf-8", codec.encode(document));
    }

    /** Sends a response with explicit content type and body. */
    static void respond(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.getResponseBody().flush();
    }

    /** Adds privacy-safe default headers before route handling. */
    static void setSafeHeaders(Headers headers) {
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("Cache-Control", "no-store");
    }

    /** Rejects wrong paths and methods before a handler can perform work. */
    static boolean requireRoute(HttpExchange exchange, String path, String method,
                                CanonicalJsonCodec codec) {
        if (!exchange.getRequestURI().getPath().equals(path)) {
            respondError(exchange, 404, "ROUTE_NOT_FOUND", codec);
            return false;
        }
        if (!exchange.getRequestMethod().equals(method)) {
            exchange.getResponseHeaders().set("Allow", "GET, POST");
            respondError(exchange, 405, "METHOD_NOT_ALLOWED", codec);
            return false;
        }
        return true;
    }

    /** Rejects paths that support more than one explicit HTTP method. */
    static boolean requirePath(HttpExchange exchange, String path, CanonicalJsonCodec codec) {
        if (!exchange.getRequestURI().getPath().equals(path)) {
            respondError(exchange, 404, "ROUTE_NOT_FOUND", codec);
            return false;
        }
        return true;
    }

    /** Reads a single header value and rejects duplicate header instances. */
    static String singleHeader(Headers headers, String name) {
        List<String> values = headers.get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        if (values.size() != 1) {
            throw new IllegalArgumentException("header cardinality is invalid");
        }
        return values.getFirst();
    }

    /** Raised once a streaming request exceeds its configured memory bound. */
    static final class RequestBodyTooLargeException extends IOException {
    }
}