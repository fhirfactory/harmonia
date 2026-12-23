/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Clock;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import static net.fhirfactory.harmonia.kybernetes.central.http.KybernetesHttpSupport.*;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.api.security.SignedPassportHeaderCodec;
import net.fhirfactory.harmonia.kybernetes.central.control.PermissionAuthority;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcCurrentStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcRegistrationLeaseReader;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcTargetRevisionStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.RegistrationResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.StateUpdateResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.TargetActivationResult;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCache;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetDocumentValidationException;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

/**
 * Bounded JDK HTTPS endpoints for Kybernetes OAM, CP-Mesh polling and Metrics. Every operation is Themis-authorised;
 * Agent operations additionally bind Passport identity to the claimed instance and current registration. Responses
 * contain safe status metadata, never raw exceptions, credentials, component object renderings or PHI. The server
 * bounds JSON/XML bodies, worker count and queue size; it provides no deployment launcher or external TLS provisioning.
 */
public final class KybernetesHttpApiServer implements AutoCloseable {
    private static final int MAX_JSON_BYTES = 64 * 1024;
    private static final int MAX_XML_BYTES = 1_048_576;
    private final HttpsServer server;
    private final ThreadPoolExecutor executor;
    private final JdbcTargetRevisionStore targets;
    private final String centralNodeId;
    private final ControlPlaneSnapshotReader snapshotReader;
    private final StateCache stateCache;
    private final KybernetesThemisAuthorizer authorizer;
    private final PassportCodec passportCodec;
    private final CanonicalJsonCodec jsonCodec;
    private final BooleanSupplier startupPhase;
    private final KybernetesControlOamRoutes controlOamRoutes;
    private final KybernetesMetricsRoutes metricsRoutes;
    private final KybernetesServiceEvidenceRoutes serviceEvidenceRoutes;
    private final KybernetesAgentMeshRoutes agentMeshRoutes;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Creates bounded HTTP interfaces and registers only the accepted OAM, mesh and metrics routes.
     *
     * @param address configured bind address
     * @param httpsConfigurator deployment-provided TLS configuration
     * @param centralNodeId stable identity of this CentralEngine
     * @param targets authoritative target-revision store
     * @param currentState live registration and observation store
     * @param registrationLeaseReader exact current lease reader for service evidence
     * @param serviceEvidenceSource transient source for qualified service observations
     * @param snapshotReader coherent PostgreSQL source reader
     * @param stateCache per-Central disposable cache
     * @param permissionAuthority target-qualified host grant issuer
     * @param authorizer Themis policy enforcement point
     * @param passportCodec canonical Themis Passport claims codec
     * @param jsonCodec canonical JSON codec
     * @param agentIdentityBinding trusted mapping from authenticated Agent Passport to component identity
     * @param evidenceQualifier host-controlled source qualification for Agent observations
     * @param recoveryVerifier independent essential-service recovery proof
     * @param startupPhase current Central lifecycle startup predicate
     * @param controlOamRoutes Themis-governed global hold and verified recovery handlers
     * @param clock trusted timestamp source used for bounded operational metrics
     * @throws IOException if the local HTTP listener cannot be created
     * @throws NullPointerException if a required dependency is null
     * @throws IllegalArgumentException if the Central identity is malformed
     */
    public KybernetesHttpApiServer(InetSocketAddress address, HttpsConfigurator httpsConfigurator,
                                  String centralNodeId,
                                  JdbcTargetRevisionStore targets,
                                  JdbcCurrentStateStore currentState,
                                  JdbcRegistrationLeaseReader registrationLeaseReader,
                                  EssentialServiceEvidenceSource serviceEvidenceSource,
                                  ControlPlaneSnapshotReader snapshotReader, StateCache stateCache,
                                  PermissionAuthority permissionAuthority,
                                  KybernetesThemisAuthorizer authorizer,
                                  PassportCodec passportCodec, CanonicalJsonCodec jsonCodec,
                                  BiPredicate<SignedPassport, SoftwareComponentInstanceReference> agentIdentityBinding,
                                  ComponentEvidenceQualifier evidenceQualifier,
                                  ControlRecoveryVerifier recoveryVerifier,
                                  BooleanSupplier independentHaltActive,
                                  BooleanSupplier startupPhase,
                                  KybernetesControlOamRoutes controlOamRoutes,
                                  Clock clock) throws IOException {
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(httpsConfigurator, "httpsConfigurator");
        this.centralNodeId = requireCentralId(centralNodeId);
        this.targets = Objects.requireNonNull(targets, "targets");
        this.snapshotReader = Objects.requireNonNull(snapshotReader, "snapshotReader");
        this.stateCache = Objects.requireNonNull(stateCache, "stateCache");
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        this.passportCodec = Objects.requireNonNull(passportCodec, "passportCodec");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.startupPhase = Objects.requireNonNull(startupPhase, "startupPhase");
        this.controlOamRoutes = Objects.requireNonNull(controlOamRoutes, "controlOamRoutes");
        metricsRoutes = new KybernetesMetricsRoutes(this::authorize, this::freshSnapshot, jsonCodec, clock);
        serviceEvidenceRoutes = new KybernetesServiceEvidenceRoutes(this::authorize, agentIdentityBinding,
                registrationLeaseReader, serviceEvidenceSource, snapshotReader, jsonCodec);
        agentMeshRoutes = new KybernetesAgentMeshRoutes(centralNodeId, currentState, permissionAuthority,
                this::authorize, jsonCodec, agentIdentityBinding, evidenceQualifier, recoveryVerifier,
                this::freshSnapshot, independentHaltActive);
        HttpsServer httpsServer = HttpsServer.create(address, 64);
        httpsServer.setHttpsConfigurator(httpsConfigurator);
        server = httpsServer;
        executor = new ThreadPoolExecutor(4, 16, 30, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(256), daemonFactory(), new ThreadPoolExecutor.AbortPolicy());
        server.setExecutor(executor);
        server.createContext("/oam/v1/state", exchange -> serve(exchange, this::oamState));
        server.createContext("/oam/v1/target/rollback", exchange -> serve(exchange, this::rollbackTarget));
        server.createContext("/oam/v1/target", exchange -> serve(exchange, this::target));
        server.createContext("/oam/v1/control/hold", exchange -> serve(exchange, controlOamRoutes::hold));
        server.createContext("/oam/v1/control/recover", exchange -> serve(exchange, controlOamRoutes::recover));
        server.createContext("/mesh/v1/register", exchange -> serve(exchange, agentMeshRoutes::register));
        server.createContext("/mesh/v1/heartbeat", exchange -> serve(exchange, agentMeshRoutes::heartbeat));
        server.createContext("/mesh/v1/observation", exchange -> serve(exchange, agentMeshRoutes::observe));
        server.createContext("/mesh/v1/service-observation", exchange -> serve(exchange, serviceEvidenceRoutes::serviceObservation));
        server.createContext("/mesh/v1/deregister", exchange -> serve(exchange, agentMeshRoutes::deregister));
        server.createContext("/mesh/v1/state", exchange -> serve(exchange, agentMeshRoutes::agentState));
        server.createContext("/metrics", exchange -> serve(exchange, metricsRoutes::metrics));
    }

    /**
     * Starts the local OAM, CP-Mesh and Metrics HTTPS listener exactly once.
     *
     * @throws IllegalStateException if the server has already been closed
     */
    public void start() {
        if (closed.get()) {
            throw new IllegalStateException("HTTP API is closed");
        }
        if (started.compareAndSet(false, true)) {
            server.start();
        }
    }

    /** Stops HTTP acceptance and bounded request workers; repeated close calls have no effect. */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            if (started.get()) {
                server.stop(1);
            }
            executor.shutdownNow();
        }
    }

    /** Install the separately authorised observation route before opening the listener. */
    public void integrity(net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink sink,
                          net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfiguration config,
                          Clock clock, net.fhirfactory.harmonia.kybernetes.central.mesh.JGroupsCentralMesh mesh) {
        if (started.get() || closed.get()) throw new IllegalStateException("Mesh already active or closed");
        var receiver = new net.fhirfactory.harmonia.kybernetes.central.control.ThemisIntegrityReceiver(
                config, authorizer, sink, clock);
        mesh.installIntegrityHandler((credential, report) ->
                receiver.receive(SignedPassportHeaderCodec.decode(credential, passportCodec::decode), report));
        installIntegrityRoute(server, receiver, authorizer, passportCodec, jsonCodec);
    }

    /** Both the production listener and the isolated TLS contract check install this exact route. */
    static void installIntegrityRoute(HttpsServer server,
            net.fhirfactory.harmonia.kybernetes.central.control.ThemisIntegrityReceiver receiver,
            KybernetesThemisAuthorizer authorizer, PassportCodec passportCodec, CanonicalJsonCodec jsonCodec) {
        server.createContext(ThemisIntegrityReport.ROUTE, exchange -> serve(exchange, request -> {
            if (!requireRoute(request, ThemisIntegrityReport.ROUTE, "POST", jsonCodec)) return;
            var passport = authorize(request, KybernetesOperation.THEMIS_INTEGRITY_REPORT,
                    authorizer, passportCodec, jsonCodec);
            if (passport == null) return;
            var fields = KybernetesHttpSupport.readJson(request, jsonCodec, MAX_JSON_BYTES);
            try {
                var receipt = receiver.receive(passport, ThemisIntegrityReport.decode(fields));
                respondJson(request, 200, receipt, jsonCodec);
            } catch (SecurityException denied) {
                respondError(request, 403, "THEMIS_REPORT_UNVERIFIED", jsonCodec);
            } catch (IllegalStateException unresolved) {
                respondError(request, 503, "THEMIS_REPORT_UNRESOLVED", jsonCodec);
            }
        }, jsonCodec));
    }

    /** Serves the current state projection only after SYSTEM_STATE_READ is permitted by Themis. */
    private void oamState(HttpExchange exchange) throws Exception {
        if (!requireRoute(exchange, "/oam/v1/state", "GET", jsonCodec)) {
            return;
        }
        if (authorize(exchange, KybernetesOperation.SYSTEM_STATE_READ) == null) {
            return;
        }
        respondJson(exchange, 200, stateDocument(freshSnapshot(), centralNodeId), jsonCodec);
    }

    /** Reads or activates target XML; activation requires Themis, idempotency, expected revision and bounded XML. */
    private void target(HttpExchange exchange) throws Exception {
        if (!requirePath(exchange, "/oam/v1/target", jsonCodec)) {
            return;
        }
        if (exchange.getRequestMethod().equals("GET")) {
            if (authorize(exchange, KybernetesOperation.TARGET_READ) == null) {
                return;
            }
            respondJson(exchange, 200, stateDocument(freshSnapshot(), centralNodeId), jsonCodec);
            return;
        }
        if (!exchange.getRequestMethod().equals("POST")) {
            respondError(exchange, 405, "METHOD_NOT_ALLOWED", jsonCodec);
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.TARGET_ACTIVATE);
        if (passport == null) {
            return;
        }
        if (!isXml(singleHeader(exchange.getRequestHeaders(), "Content-Type"))) {
            respondError(exchange, 415, "XML_CONTENT_TYPE_REQUIRED", jsonCodec);
            return;
        }
        UUID operationId = requiredUuidHeader(exchange, "Idempotency-Key");
        long expectedRevision = requiredRevisionHeader(exchange, "X-Expected-Revision");
        byte[] xml = readBounded(exchange, MAX_XML_BYTES);
        TargetActivationResult result = targets.activate(operationId, expectedRevision,
                "passport-" + passport.passport().passportId(), xml);
        respondJson(exchange, statusCode(result.status()), activationDocument(result), jsonCodec);
    }

    /** Creates a new target revision from an explicitly selected prior revision; history is not overwritten. */
    private void rollbackTarget(HttpExchange exchange) throws Exception {
        if (!requireRoute(exchange, "/oam/v1/target/rollback", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.TARGET_ROLLBACK);
        if (passport == null) {
            return;
        }
        UUID operationId = requiredUuidHeader(exchange, "Idempotency-Key");
        long expectedRevision = requiredRevisionHeader(exchange, "X-Expected-Revision");
        Map<String, Object> input = readJson(exchange, jsonCodec, MAX_JSON_BYTES);
        requireExactKeys(input, Set.of("previousRevision"));
        long previousRevision = positiveLong(input.get("previousRevision"));
        TargetActivationResult result = targets.rollback(operationId, expectedRevision,
                previousRevision, "passport-" + passport.passport().passportId());
        respondJson(exchange, statusCode(result.status()), activationDocument(result), jsonCodec);
    }



    /** Reads and re-reconciles current PostgreSQL state; unavailable or stale sources are never served from cache. */
    private StateCacheSnapshot freshSnapshot() throws SQLException,
            TargetDocumentValidationException, UnavailableSnapshotException {
        var source = snapshotReader.read();
        if (!stateCache.refresh(source, startupPhase.getAsBoolean())) {
            throw new UnavailableSnapshotException();
        }
        return stateCache.current().orElseThrow(UnavailableSnapshotException::new);
    }

    /** Decodes the opaque Passport header and delegates identity/policy validation to the Themis PEP. */
    private SignedPassport authorize(HttpExchange exchange, KybernetesOperation operation) throws IOException {
        return authorize(exchange, operation, authorizer, passportCodec, jsonCodec);
    }

    /** Reject ambiguous credentials before decoding any protected operation body. */
    private static SignedPassport authorize(HttpExchange exchange, KybernetesOperation operation,
            KybernetesThemisAuthorizer authorizer, PassportCodec passportCodec, CanonicalJsonCodec jsonCodec)
            throws IOException {
        String header;
        try {
            header = singleHeader(exchange.getRequestHeaders(), "X-Harmonia-Passport");
        } catch (IllegalArgumentException duplicate) {
            respondError(exchange, 401, "PASSPORT_INVALID", jsonCodec);
            return null;
        }
        if (header == null) {
            respondError(exchange, 401, "PASSPORT_REQUIRED", jsonCodec);
            return null;
        }
        SignedPassport passport;
        try {
            passport = SignedPassportHeaderCodec.decode(header, passportCodec::decode);
        } catch (RuntimeException malformed) {
            respondError(exchange, 401, "PASSPORT_INVALID", jsonCodec);
            return null;
        }
        if (!authorizer.permits(passport, operation)) {
            respondError(exchange, 403, "THEMIS_DENIED", jsonCodec);
            return null;
        }
        return passport;
    }


    private static Map<String, Object> activationDocument(TargetActivationResult result) {
        Map<String, Object> document = new LinkedHashMap<>();
        document.put("operationId", result.operationId().toString());
        document.put("status", result.status().name());
        document.put("revision", result.revision());
        document.put("controlEpoch", result.controlEpoch());
        document.put("reasonCode", result.reasonCode());
        return document;
    }


    private static int statusCode(TargetActivationResult.Status status) {
        return switch (status) {
            case ACTIVATED -> 200;
            case REJECTED -> 409;
            case UNRESOLVED -> 503;
            case NOT_FOUND -> 404;
        };
    }



    /** Maps failures to safe HTTP classes without echoing exception text, then always releases the exchange. */
    private void serve(HttpExchange exchange, HttpHandler handler) {
        serve(exchange, handler, jsonCodec);
    }

    /** Share bounded error handling and diagnostic suppression with the reporting route. */
    private static void serve(HttpExchange exchange, HttpHandler handler, CanonicalJsonCodec jsonCodec) {
        setSafeHeaders(exchange.getResponseHeaders());
        try {
            handler.handle(exchange);
        } catch (RequestBodyTooLargeException failure) {
            respondError(exchange, 413, "REQUEST_TOO_LARGE", jsonCodec);
        } catch (TargetDocumentValidationException failure) {
            respondError(exchange, 400, "TARGET_DOCUMENT_INVALID", jsonCodec);
        } catch (UnavailableSnapshotException | SQLException failure) {
            respondError(exchange, 503, "AUTHORITATIVE_STATE_UNAVAILABLE", jsonCodec);
        } catch (IllegalArgumentException failure) {
            respondError(exchange, 400, "REQUEST_INVALID", jsonCodec);
        } catch (Exception failure) {
            respondError(exchange, 500, "REQUEST_FAILED", jsonCodec);
        } finally {
            exchange.close();
        }
    }

    /** Creates daemon request workers owned and stopped by this listener. */
    private static ThreadFactory daemonFactory() {
        return task -> {
            Thread thread = new Thread(task, "kybernetes-http-worker");
            thread.setDaemon(true);
            return thread;
        };
    }

    /** Enforces the same bounded Central identity grammar used by the mesh and wire contracts. */
    private static String requireCentralId(String value) {
        Objects.requireNonNull(value, "centralNodeId");
        if (!value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("centralNodeId is malformed");
        }
        return value;
    }

    /** Internal route adapter kept narrow so every exchange passes through the common safe response wrapper. */
    @FunctionalInterface
    private interface HttpHandler {
        /** Handle one bounded exchange under the common error wrapper. */
        void handle(HttpExchange exchange) throws Exception;
    }


    /** Safe marker for a missing or expired authority snapshot; response mapping never exposes source details. */
    private static final class UnavailableSnapshotException extends Exception {
    }
}