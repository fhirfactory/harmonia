/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.privacy.LogEventValidator;
import net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;

/**
 * In-process Grafana-facing Retrieval PEP. It forwards OAuth bearer evidence to the existing Themis Central
 * PassportService, locally authorises the resulting Passport, bounds the query and independently validates every
 * row before returning JSON. Tokens, SQL, errors and arbitrary diagnostic content are never echoed.
 */
public final class LogRetrievalHttpServer implements AutoCloseable {
    private static final String PATH = "/api/v1/logevents";
    private static final int MAX_QUERY_LENGTH = 4_096;
    private static final int MAX_TOKEN_LENGTH = 16_384;
    private static final int MAX_ROLE_LENGTH = 128;
    private final HttpServer server;
    private final PassportAuthority passportAuthority;
    private final ThemisOperationGate themis;
    private final LogEventQueryRepository queries;
    private final LogEventValidator disclosureValidator;
    private final Duration operatorPassportLifetime;
    private final ThreadPoolExecutor requests;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Configures a bounded in-process HTTP endpoint; the host must place it behind the existing trusted TLS ingress.
     *
     * @param bindAddress internal API bind address
     * @param passportAuthority existing Themis Central remote Passport lifecycle client
     * @param themis existing local Themis Satellite authorisation gate
     * @param queries independently credentialed read-only Logging query service
     * @param disclosureValidator independent Retrieval response privacy validator
     * @param operatorPassportLifetime short-lived operator Passport lifetime requested from Central
     * @throws IOException if the local HTTP listener cannot be created
     * @throws IllegalArgumentException if Passport lifetime is invalid
     */
    public LogRetrievalHttpServer(InetSocketAddress bindAddress, PassportAuthority passportAuthority,
                                  ThemisOperationGate themis, LogEventQueryRepository queries,
                                  LogEventValidator disclosureValidator, Duration operatorPassportLifetime)
            throws IOException {
        Objects.requireNonNull(bindAddress, "bindAddress");
        this.passportAuthority = Objects.requireNonNull(passportAuthority, "passportAuthority");
        this.themis = Objects.requireNonNull(themis, "themis");
        this.queries = Objects.requireNonNull(queries, "queries");
        this.disclosureValidator = Objects.requireNonNull(disclosureValidator, "disclosureValidator");
        this.operatorPassportLifetime = Objects.requireNonNull(operatorPassportLifetime,
                "operatorPassportLifetime");
        if (operatorPassportLifetime.isNegative() || operatorPassportLifetime.isZero()
                || operatorPassportLifetime.toSeconds() < 1) {
            throw new IllegalArgumentException("operatorPassportLifetime must be at least one second");
        }
        this.server = HttpServer.create(bindAddress, 64);
        this.requests = new ThreadPoolExecutor(2, 8, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(64),
                daemonFactory(), new ThreadPoolExecutor.CallerRunsPolicy());
        server.setExecutor(requests);
        server.createContext(PATH, this::handle);
    }

    /** Starts the in-process Retrieval endpoint once. */
    public synchronized void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Log Retrieval API is already started or closed");
        }
        server.start();
    }

    /** Returns the bound address so an existing internal Gateway can target this in-process endpoint. */
    public InetSocketAddress address() {
        return server.getAddress();
    }

    /** Stops accepting requests and bounds worker termination without exposing interrupted request details. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        server.stop(0);
        requests.shutdown();
        try {
            if (!requests.awaitTermination(2, TimeUnit.SECONDS)) {
                requests.shutdownNow();
            }
        } catch (InterruptedException stopped) {
            requests.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
            if (!PATH.equals(exchange.getRequestURI().getPath())) {
                sendError(exchange, 404, "NOT_FOUND");
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendError(exchange, 405, "METHOD_NOT_ALLOWED");
                return;
            }
            rejectRequestBody(exchange);
            String bearer = bearerToken(exchange);
            String roleId = requestedRole(exchange);
            LogEventQuery query = parseQuery(exchange.getRequestURI().getRawQuery());
            SignedPassport operatorPassport = issueOperatorPassport(bearer, roleId, exchange);
            if (operatorPassport == null) {
                return;
            }
            ThemisOperationGate.Result decision = themis.evaluate(operatorPassport,
                    AuthorisationDictionary.ECHO_RETRIEVAL_OPERATION);
            if (decision == ThemisOperationGate.Result.DENIED) {
                sendError(exchange, 403, "OPERATOR_NOT_AUTHORISED");
                return;
            }
            if (decision != ThemisOperationGate.Result.PERMITTED) {
                sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
                return;
            }
            List<LogEvent> events = queries.query(query);
            if (!allSafe(events)) {
                sendError(exchange, 503, "SAFE_RESPONSE_VALIDATION_FAILED");
                return;
            }
            sendJson(exchange, 200, eventJson(events));
        } catch (MissingBearerToken invalid) {
            exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer realm=\"harmonia-echo\"");
            sendError(exchange, 401, "BEARER_TOKEN_REQUIRED");
        } catch (MalformedRequest invalid) {
            sendError(exchange, 400, "INVALID_QUERY");
        } catch (IllegalArgumentException invalid) {
            sendError(exchange, 400, "INVALID_QUERY");
        } catch (LogEventQueryTooBroadException broad) {
            sendError(exchange, 413, "QUERY_RESULT_LIMIT_EXCEEDED");
        } catch (LogEventQueryException unavailable) {
            sendError(exchange, 503, "LOG_STORE_UNAVAILABLE");
        } catch (RuntimeException unavailable) {
            sendError(exchange, 503, "RETRIEVAL_UNAVAILABLE");
        } finally {
            exchange.close();
        }
    }

    private SignedPassport issueOperatorPassport(String bearer, String roleId, HttpExchange exchange)
            throws IOException {
        try {
            SignedPassport passport = passportAuthority.issue(bearer, roleId, operatorPassportLifetime);
            if (passport == null) {
                sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
                return null;
            }
            return passport;
        } catch (CentralManagementFailureException denied) {
            if (denied.safeReasonCode().contains("UNAVAILABLE")
                    || denied.safeReasonCode().contains("NOT_READY")) {
                sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
            } else {
                sendError(exchange, 403, "OPERATOR_NOT_AUTHORISED");
            }
            return null;
        } catch (RuntimeException unavailable) {
            sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
            return null;
        }
    }

    private static void rejectRequestBody(HttpExchange exchange) {
        String contentLength = exchange.getRequestHeaders().getFirst("Content-Length");
        String transferEncoding = exchange.getRequestHeaders().getFirst("Transfer-Encoding");
        if (transferEncoding != null || contentLength != null && !"0".equals(contentLength)) {
            throw new MalformedRequest();
        }
    }

    private static String bearerToken(HttpExchange exchange) {
        List<String> values = exchange.getRequestHeaders().get("Authorization");
        if (values == null || values.size() != 1) {
            throw new MissingBearerToken();
        }
        String value = values.getFirst();
        if (value == null || !value.startsWith("Bearer ")) {
            throw new MissingBearerToken();
        }
        String token = value.substring("Bearer ".length());
        if (token.isBlank() || token.length() > MAX_TOKEN_LENGTH || token.chars().anyMatch(Character::isWhitespace)) {
            throw new MissingBearerToken();
        }
        return token;
    }

    private static String requestedRole(HttpExchange exchange) {
        List<String> values = exchange.getRequestHeaders().get("X-Harmonia-Requested-Role");
        if (values == null || values.size() != 1) {
            throw new MalformedRequest();
        }
        String role = values.getFirst();
        if (role == null || role.length() > MAX_ROLE_LENGTH || !role.matches("role\\.[A-Za-z0-9._-]{1,120}")) {
            throw new MalformedRequest();
        }
        return role;
    }

    private static LogEventQuery parseQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isEmpty() || rawQuery.length() > MAX_QUERY_LENGTH) {
            throw new MalformedRequest();
        }
        Map<String, String> parameters = new HashMap<>();
        for (String pair : rawQuery.split("&", -1)) {
            int separator = pair.indexOf('=');
            if (separator <= 0 || separator != pair.lastIndexOf('=')) {
                throw new MalformedRequest();
            }
            String key = decode(pair.substring(0, separator));
            String value = decode(pair.substring(separator + 1));
            if (!List.of("origin", "from", "to").contains(key) || parameters.putIfAbsent(key, value) != null) {
                throw new MalformedRequest();
            }
        }
        UUID origin = parameters.containsKey("origin") ? parseOrigin(parameters.get("origin")) : null;
        boolean hasFrom = parameters.containsKey("from");
        boolean hasTo = parameters.containsKey("to");
        if (hasFrom != hasTo) {
            throw new MalformedRequest();
        }
        Instant from = hasFrom ? parseInstant(parameters.get("from")) : null;
        Instant to = hasTo ? parseInstant(parameters.get("to")) : null;
        try {
            return new LogEventQuery(origin, from, to);
        } catch (IllegalArgumentException invalid) {
            throw new MalformedRequest();
        }
    }

    private static UUID parseOrigin(String value) {
        try {
            UUID origin = UUID.fromString(value);
            if (origin.version() != 4) {
                throw new MalformedRequest();
            }
            return origin;
        } catch (IllegalArgumentException invalid) {
            throw new MalformedRequest();
        }
    }

    private static Instant parseInstant(String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeException invalid) {
            throw new MalformedRequest();
        }
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException invalid) {
            throw new MalformedRequest();
        }
    }

    private boolean allSafe(List<LogEvent> events) {
        for (LogEvent event : events) {
            try {
                PrivacyValidation validation = disclosureValidator.validate(event);
                if (validation == null || !validation.safe()) {
                    return false;
                }
            } catch (RuntimeException unavailable) {
                return false;
            }
        }
        return true;
    }

    private static String eventJson(List<LogEvent> events) {
        StringBuilder json = new StringBuilder("{\"events\":[");
        for (int index = 0; index < events.size(); index++) {
            LogEvent event = events.get(index);
            if (index != 0) {
                json.append(',');
            }
            json.append("{\"eventId\":\"").append(event.eventId())
                    .append("\",\"originatingNodeId\":\"").append(event.originatingNodeId())
                    .append("\",\"occurredAt\":\"").append(event.occurredAt())
                    .append("\",\"severity\":\"").append(event.severity().name())
                    .append("\",\"component\":\"").append(event.component().name())
                    .append("\",\"operation\":\"").append(event.operation().name())
                    .append("\",\"classification\":\"").append(event.classification().name())
                    .append("\",\"correlationId\":\"").append(event.correlationId()).append("\"}");
        }
        return json.append("]}").toString();
    }

    private static void sendError(HttpExchange exchange, int status, String code) throws IOException {
        sendJson(exchange, status, "{\"error\":\"" + code + "\"}");
    }

    private static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static ThreadFactory daemonFactory() {
        return task -> {
            Thread thread = new Thread(task, "harmonia-echo-retrieval");
            thread.setDaemon(true);
            return thread;
        };
    }

    private static final class MalformedRequest extends RuntimeException {
    }

    private static final class MissingBearerToken extends RuntimeException {
    }
}