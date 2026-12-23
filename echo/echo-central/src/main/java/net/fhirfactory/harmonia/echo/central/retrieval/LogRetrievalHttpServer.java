/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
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
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementFailureException;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;

/**
 * In-process Retrieval Policy Enforcement Point for the Grafana-facing API. It exchanges OAuth bearer evidence for a
 * Themis-issued Passport, obtains a local Themis decision and the Role retrieval scope bound to that decision, then
 * intersects untrusted client filters with the verified origin set and half-open historical interval. The service
 * independently checks every returned record before disclosure. Malformed input, denial, authority failure, an
 * authorised empty intersection, excessive query breadth and internal invariant failures have distinct outcomes;
 * tokens, PHI and arbitrary exception details are never returned to the caller.
 */
public final class LogRetrievalHttpServer implements AutoCloseable {
    private static final String PATH = "/api/v1/logevents";
    private static final int MAX_QUERY_LENGTH = 4_096;
    private static final int MAX_TOKEN_LENGTH = 16_384;
    private static final int MAX_ROLE_LENGTH = 128;
    private final InetSocketAddress bindAddress;
    private final Clock clock;
    private volatile HttpServer server;
    private final PassportAuthority passportAuthority;
    private final ThemisOperationGate themis;
    private final Duration operatorPassportLifetime;
    private final LogEventQueryRepository queryRepository;
    private final ThreadPoolExecutor requests;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /** Configures a deferred, bounded HTTP endpoint behind the host's trusted TLS ingress. */
    public LogRetrievalHttpServer(InetSocketAddress bindAddress, PassportAuthority passportAuthority,
                                  ThemisOperationGate themis, Duration operatorPassportLifetime) {
        this(bindAddress, passportAuthority, themis, operatorPassportLifetime,
                (query, scope) -> { throw new LogEventQueryException(); }, Clock.systemUTC());
    }

    /** Configures the deferred listener, read-only query path and trusted Passport clock. */
    public LogRetrievalHttpServer(InetSocketAddress bindAddress, PassportAuthority passportAuthority,
                                  ThemisOperationGate themis, Duration operatorPassportLifetime,
                                  LogEventQueryRepository queryRepository, Clock clock) {
        Objects.requireNonNull(bindAddress, "bindAddress");
        this.bindAddress = bindAddress;
        this.clock = Objects.requireNonNull(clock, "clock");
        this.passportAuthority = Objects.requireNonNull(passportAuthority, "passportAuthority");
        this.themis = Objects.requireNonNull(themis, "themis");
        this.operatorPassportLifetime = Objects.requireNonNull(operatorPassportLifetime,
                "operatorPassportLifetime");
        this.queryRepository = Objects.requireNonNull(queryRepository, "queryRepository");
        if (operatorPassportLifetime.isNegative() || operatorPassportLifetime.isZero()
                || operatorPassportLifetime.toSeconds() < 1) {
            throw new IllegalArgumentException("operatorPassportLifetime must be at least one second");
        }
        this.requests = new ThreadPoolExecutor(2, 8, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(64),
                daemonFactory(), new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /** Starts the in-process Retrieval endpoint once. */
    public synchronized void start() {
        if (closed.get() || !started.compareAndSet(false, true)) {
            throw new IllegalStateException("Log Retrieval API is already started or closed");
        }
        HttpServer listener = null;
        try {
            listener = HttpServer.create(bindAddress, 64);
            listener.setExecutor(requests);
            listener.createContext(PATH, this::handle);
            listener.start();
            server = listener;
        } catch (IOException | RuntimeException unavailable) {
            if (listener != null) {
                try {
                    listener.stop(0);
                } catch (RuntimeException alreadyStopped) {
                    // Preserve the safe startup outcome; the host owns any further lifecycle reporting.
                }
            }
            started.set(false);
            closed.set(true);
            requests.shutdownNow();
            throw new IllegalStateException("Log Retrieval API could not bind its configured internal endpoint");
        }
    }

    /** Returns the bound address so an existing internal Gateway can target this in-process endpoint. */
    public InetSocketAddress address() {
        HttpServer current = server;
        return current == null ? bindAddress : current.getAddress();
    }

    /** Stops accepting requests and bounds worker termination without exposing interrupted request details. */
    @Override
    public synchronized void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        HttpServer current = server;
        if (current != null) {
            current.stop(0);
        }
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

    /**
     * Enforces the Retrieval request sequence at the HTTP boundary: validates a bearer-authenticated, bodyless request,
     * obtains a Themis-bound operator Passport, checks a scoped local decision, then intersects filters before any
     * store access. The response mapping keeps malformed input, denial, missing authority, broad queries and internal
     * disclosure/invariant failures separate while returning fixed PHI-safe error codes only.
     */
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
            rejectForwardedIdentityHeaders(exchange);
            String bearer = bearerToken(exchange);
            String roleId = requestedRole(exchange);
            RequestedLogEventFilters requested = parseQuery(exchange.getRequestURI().getRawQuery());
            SignedPassport operatorPassport = issueOperatorPassport(bearer, roleId, exchange);
            if (operatorPassport == null) {
                return;
            }
            ThemisOperationGate.ScopedEvaluation decision = themis.evaluateScoped(operatorPassport,
                    AuthorisationDictionary.ECHO_RETRIEVAL_OPERATION);
            if (decision.result() == ThemisOperationGate.Result.DENIED) {
                sendError(exchange, 403, "OPERATOR_NOT_AUTHORISED");
                return;
            }
            if (decision.result() != ThemisOperationGate.Result.PERMITTED) {
                sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
                return;
            }
            var effectiveQuery = RetrievalScopeIntersection.intersect(decision.scope(), requested);
            if (effectiveQuery.isEmpty()) {
                sendJson(exchange, 200, LogEventJsonWriter.write(List.of()));
                return;
            }
            List<RetrievedLogEvent> events = queryRepository.query(effectiveQuery.orElseThrow(), decision.scope());
            sendJson(exchange, 200, LogEventJsonWriter.write(events));
        } catch (MissingBearerToken invalid) {
            exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer realm=\"harmonia-echo\"");
            sendError(exchange, 401, "BEARER_TOKEN_REQUIRED");
        } catch (MalformedRequest invalid) {
            sendError(exchange, 400, "INVALID_QUERY");
        } catch (LogEventDisclosureException unsafe) {
            sendError(exchange, 500, "SAFE_RESPONSE_VALIDATION_FAILED");
        } catch (LogEventQueryTooBroadException broad) {
            sendError(exchange, 422, "QUERY_TOO_BROAD");
        } catch (LogEventQueryException unavailable) {
            sendError(exchange, 503, "STORE_UNAVAILABLE");
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException internal) {
            sendError(exchange, 500, "RETRIEVAL_INTERNAL_FAILURE");
        } catch (RuntimeException unavailable) {
            sendError(exchange, 503, "RETRIEVAL_UNAVAILABLE");
        } finally {
            exchange.close();
        }
    }

    /**
     * Delegates OAuth evidence validation and Passport issuance to the established Themis Central service, then binds
     * the returned Passport to the explicitly requested Role and current validity interval. Provider denial is a
     * non-retryable 403; authority/service uncertainty is 503. No bearer token or exception detail is echoed.
     */
    private SignedPassport issueOperatorPassport(String bearer, String roleId, HttpExchange exchange)
            throws IOException {
        try {
            SignedPassport passport = passportAuthority.issue(bearer, roleId, operatorPassportLifetime);
            if (passport == null) {
                sendError(exchange, 503, "THEMIS_AUTHORITY_UNAVAILABLE");
                return null;
            }
            Passport claims = passport.passport();
            if (!roleId.equals(claims.selectedRoleId())) {
                sendError(exchange, 403, "OPERATOR_ROLE_MISMATCH");
                return null;
            }
            Instant now = clock.instant();
            if (!claims.expiresAt().isAfter(now)) {
                sendError(exchange, 403, "OPERATOR_PASSPORT_EXPIRED");
                return null;
            }
            if (claims.issuedAt().isAfter(now)) {
                sendError(exchange, 403, "OPERATOR_PASSPORT_NOT_YET_VALID");
                return null;
            }
            return passport;
        } catch (CentralAccessDeniedException denied) {
            sendError(exchange, 403, "OPERATOR_NOT_AUTHORISED");
            return null;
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

    /** Rejects bodies so the GET endpoint cannot acquire hidden caller-controlled selection or authority fields. */
    private static void rejectRequestBody(HttpExchange exchange) {
        String contentLength = exchange.getRequestHeaders().getFirst("Content-Length");
        String transferEncoding = exchange.getRequestHeaders().getFirst("Transfer-Encoding");
        if (transferEncoding != null || contentLength != null && !"0".equals(contentLength)) {
            throw new MalformedRequest();
        }
    }

    /** Rejects proxy identity assertions; authenticated identity comes only from the bearer token validated by Themis. */
    private static void rejectForwardedIdentityHeaders(HttpExchange exchange) {
        boolean forwarded = exchange.getRequestHeaders().keySet().stream().anyMatch(name -> {
            String header = name.toLowerCase(java.util.Locale.ROOT);
            return header.equals("forwarded") || header.startsWith("x-forwarded-")
                    || header.equals("x-real-ip") || header.equals("x-harmonia-identity")
                    || header.startsWith("x-authenticated-") || header.startsWith("x-auth-request-")
                    || header.equals("x-remote-user") || header.equals("x-user") || header.equals("x-identity")
                    || header.equals("remote-user");
        });
        if (forwarded) {
            throw new MalformedRequest();
        }
    }

    /** Requires exactly one bounded Bearer credential and never retains or logs it. */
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

    /** Reads the requested Role as a selector only; Themis must independently authorize the resulting Passport. */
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

    /**
     * Parses the strict allow-list of optional origin and complete ISO-8601 time filters. An empty origin textbox
     * value is normalized to an omitted optional filter; malformed non-empty UUIDs, partial intervals, duplicate,
     * unknown or overlong parameters become a safe client-input error.
     */
    private static RequestedLogEventFilters parseQuery(String rawQuery) {
        if (rawQuery != null && rawQuery.length() > MAX_QUERY_LENGTH) {
            throw new MalformedRequest();
        }
        Map<String, String> parameters = new HashMap<>();
        for (String pair : rawQuery == null || rawQuery.isEmpty() ? new String[0] : rawQuery.split("&", -1)) {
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
        String originValue = parameters.get("origin");
        UUID origin = originValue == null || originValue.isEmpty() ? null : parseOrigin(originValue);
        boolean hasFrom = parameters.containsKey("from");
        boolean hasTo = parameters.containsKey("to");
        if (hasFrom != hasTo) {
            throw new MalformedRequest();
        }
        Instant from = hasFrom ? parseInstant(parameters.get("from")) : null;
        Instant to = hasTo ? parseInstant(parameters.get("to")) : null;
        try {
            return new RequestedLogEventFilters(origin, from, to);
        } catch (IllegalArgumentException invalid) {
            throw new MalformedRequest();
        }
    }

    /** Converts one non-empty opaque UUIDv4 filter; malformed values cannot be treated as an absent filter. */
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

    /** Parses an absolute instant so browser-local dates cannot change the authorised historical boundary. */
    private static Instant parseInstant(String value) {
        try {
            return Instant.parse(value);
        } catch (DateTimeException invalid) {
            throw new MalformedRequest();
        }
    }

    /** Decodes one query component and maps malformed escaping to a safe request-syntax failure. */
    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException invalid) {
            throw new MalformedRequest();
        }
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