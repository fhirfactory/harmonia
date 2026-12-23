/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Bounded HTTPS CP-Mesh client for registration, heartbeat, observation and Agent state polling. It transports the
 * current signed Passport to Central, where Themis remains responsible for identity verification and policy. State
 * responses are decoded as closed schemas and independently checked against the host incarnation, epochs, lease and
 * grant; notices from JGroups never substitute for this authority read. TLS trust is supplied by the injected
 * {@link HttpClient} configuration, while this class refuses non-HTTPS endpoints and bounds request/response bytes.
 *
 * <p>The Agent accepts the Central's exact 16-field Agent-state document. It validates the status enums and bounded
 * essential-service assessments as part of the closed protocol before applying authority or permission.</p>
 */
public final class KybernetesHttpStateClient implements AgentControlClient, AgentServiceObservationClient {
    private static final int MAX_RESPONSE_BYTES = 64 * 1024;
    private final HttpClient client;
    private final URI centralBaseUri;
    private final Supplier<String> passportSupplier;
    private final CanonicalJsonCodec jsonCodec;
    private final Clock clock;
    private final Duration requestTimeout;
    private final KybernetesHttpStateResponseDecoder stateResponseDecoder;

    /**
     * Binds an HTTP client to an HTTPS endpoint and renewable Passport source; certificate/hostname validation uses
     * the supplied client's TLS configuration, and this constructor neither installs trust nor creates credentials.
     *
     * @param client configured HTTPS client with bounded connection behavior
     * @param centralBaseUri Central base URI (HTTPS, with no user info or query)
     * @param passportSupplier current encoded Themis SignedPassport
     * @param jsonCodec canonical JSON codec shared with Themis wire contracts
     * @param clock trusted host clock for response freshness
     * @param requestTimeout per-request timeout
     * @throws NullPointerException if a dependency is null
     * @throws IllegalArgumentException if the endpoint or timeout is invalid
     */
    public KybernetesHttpStateClient(HttpClient client, URI centralBaseUri,
                                    Supplier<String> passportSupplier, CanonicalJsonCodec jsonCodec,
                                    Clock clock, Duration requestTimeout) {
        this.client = Objects.requireNonNull(client, "client");
        this.centralBaseUri = Objects.requireNonNull(centralBaseUri, "centralBaseUri");
        this.passportSupplier = Objects.requireNonNull(passportSupplier, "passportSupplier");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout");
        this.stateResponseDecoder = new KybernetesHttpStateResponseDecoder(clock);
        if (!"https".equalsIgnoreCase(centralBaseUri.getScheme()) || centralBaseUri.getHost() == null
                || centralBaseUri.getUserInfo() != null || centralBaseUri.getQuery() != null
                || requestTimeout.isZero() || requestTimeout.isNegative()) {
            throw new IllegalArgumentException("Central HTTPS endpoint or request timeout is invalid");
        }
    }

    /**
     * Requests a new or identity-preserving registration using a stable operation ID for safe retries.
     *
     * @param operationId idempotency key
     * @param reference canonical component-instance reference
     * @param componentId administrator-facing component identifier
     * @return accepted assigned incarnation, explicit rejection, or unresolved outcome
     * @throws NullPointerException if a required identity value is absent
     * @throws IllegalArgumentException if the component identifier or response contract is malformed
     * @throws IOException if the request or bounded response cannot be transported or decoded
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public AgentRegistrationResponse register(UUID operationId,
                                              net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference reference,
                                              String componentId) throws IOException, InterruptedException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("operationId", Objects.requireNonNull(operationId, "operationId").toString());
        body.put("solutionName", reference.solutionName());
        body.put("componentConcept", reference.concept().getCanonicalNameWithVersion());
        body.put("instanceId", reference.id().toString());
        body.put("componentId", requireIdentifier(componentId));
        HttpReply reply = post("/mesh/v1/register", body);
        if (reply.status() == 401 || reply.status() == 403) {
            return registration(AgentRegistrationResponse.Status.REJECTED, "THEMIS_DENIED");
        }
        if (reply.status() >= 500) {
            return registration(AgentRegistrationResponse.Status.UNRESOLVED, "REMOTE_OUTCOME_UNRESOLVED");
        }
        Map<String, Object> response = decodeObject(reply.body());
        AgentRegistrationResponse.Status status = status(AgentRegistrationResponse.Status.class, response);
        String reason = reason(response);
        if (status != AgentRegistrationResponse.Status.ACCEPTED || reply.status() != 200) {
            return new AgentRegistrationResponse(status == AgentRegistrationResponse.Status.ACCEPTED
                    ? AgentRegistrationResponse.Status.UNRESOLVED : status, null, reason);
        }
        UUID returnedId = UUID.fromString(text(response, "instanceId"));
        long incarnation = positive(number(response.get("incarnation")));
        if (!returnedId.equals(reference.id())) {
            return new AgentRegistrationResponse(AgentRegistrationResponse.Status.REJECTED, null,
                    "REGISTRATION_IDENTITY_MISMATCH");
        }
        return new AgentRegistrationResponse(status, new ComponentIdentity(reference, incarnation), reason);
    }

    /**
     * Renews an exact active registration; an unresolved outcome is not treated as a successful heartbeat.
     *
     * @param identity exact registered process incarnation
     * @return safe heartbeat outcome
     * @throws NullPointerException if {@code identity} is null
     * @throws IOException if the request or response fails
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public AgentUpdateResponse heartbeat(ComponentIdentity identity) throws IOException, InterruptedException {
        Map<String, Object> body = identityDocument(identity);
        return update(post("/mesh/v1/heartbeat", body));
    }

    /**
     * Sends a bounded observation; Central independently qualifies evidence and clamps its validity.
     *
     * @param identity exact registered process incarnation
     * @param observation typed local component evidence for that same identity
     * @return safe update outcome
     * @throws NullPointerException if an argument is null
     * @throws IllegalArgumentException if the observation belongs to another identity or the response is malformed
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public AgentUpdateResponse observe(ComponentIdentity identity, ComponentObservation observation)
            throws IOException, InterruptedException {
        Objects.requireNonNull(observation, "observation");
        if (!identity.equals(observation.identity())) {
            throw new IllegalArgumentException("observation identity differs from Agent identity");
        }
        Map<String, Object> body = identityDocument(identity);
        body.put("componentId", observation.componentId());
        body.put("capabilities", observation.capabilities().stream().sorted().toList());
        body.put("availability", observation.availability().name());
        body.put("observedAt", observation.observedAt().toString());
        body.put("validUntil", observation.validUntil().toString());
        return update(post("/mesh/v1/observation", body));
    }

    /**
     * Reports payload-free typed service evidence under the current Agent Passport and registration.
     *
     * @param identity exact registered process incarnation
     * @param componentId component reporting the evidence
     * @param observation safe functional-path evidence
     * @return safe update outcome
     * @throws NullPointerException if an argument is null
     * @throws IllegalArgumentException if the response does not match the closed update contract
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public AgentUpdateResponse reportServiceObservation(ComponentIdentity identity, String componentId,
                                                        ServiceMemberObservation observation)
            throws IOException, InterruptedException {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(componentId, "componentId");
        Objects.requireNonNull(observation, "observation");
        Map<String, Object> body = identityDocument(identity);
        body.put("componentId", componentId);
        body.put("serviceId", observation.serviceId());
        body.put("deploymentScope", observation.deploymentScope());
        body.put("memberId", observation.memberId());
        body.put("evidenceType", observation.evidenceType().name());
        body.put("functional", observation.functional());
        body.put("capabilityPath", observation.capabilityPath());
        body.put("decisionEpoch", observation.decisionEpoch());
        body.put("observedAt", observation.observedAt().toString());
        body.put("validUntil", observation.validUntil().toString());
        return update(post("/mesh/v1/service-observation", body));
    }

    /**
     * Deregisters the current process incarnation with an idempotent operation identity.
     *
     * @param operationId idempotency key for deregistration
     * @param identity exact process incarnation to remove
     * @param componentId registered component identifier
     * @return explicit response outcome; unresolved does not prove removal
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if response shape is invalid
     * @throws IOException if transport or response processing fails
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public AgentRegistrationResponse deregister(UUID operationId, ComponentIdentity identity,
                                                String componentId) throws IOException, InterruptedException {
        Map<String, Object> body = identityDocument(identity);
        body.put("operationId", operationId.toString());
        body.put("componentId", requireIdentifier(componentId));
        HttpReply reply = post("/mesh/v1/deregister", body);
        if (reply.status() == 401 || reply.status() == 403) {
            return registration(AgentRegistrationResponse.Status.REJECTED, "THEMIS_DENIED");
        }
        if (reply.status() >= 500) {
            return registration(AgentRegistrationResponse.Status.UNRESOLVED, "REMOTE_OUTCOME_UNRESOLVED");
        }
        Map<String, Object> response = decodeObject(reply.body());
        AgentRegistrationResponse.Status status = status(AgentRegistrationResponse.Status.class, response);
        if (status != AgentRegistrationResponse.Status.ACCEPTED || reply.status() != 200) {
            return new AgentRegistrationResponse(status == AgentRegistrationResponse.Status.ACCEPTED
                    ? AgentRegistrationResponse.Status.UNRESOLVED : status, null, reason(response));
        }
        return new AgentRegistrationResponse(status, identity, reason(response));
    }


    /**
     * Polls authoritative Central state and applies only a grant for this exact host identity and epochs. A failed
     * network read leaves any previously installed grant bounded by its original expiry; malformed authority latches
     * an integrity denial, while Themis denial revokes local Themis authority.
     *
     * @param self exact registered host incarnation
     * @param gate local permission enforcement state machine
     * @return safe result preserving authority, recovery, denial, unavailability and malformed-response distinctions
     * @throws NullPointerException if either argument is null
     */
    @Override
    public AgentStatePollResult pollAndApply(ComponentIdentity self, HostProcessingGate gate) {
        Objects.requireNonNull(self, "self");
        Objects.requireNonNull(gate, "gate");
        long pollSequence = gate.beginAuthorityPoll();
        try {
            URI uri = stateUri(self);
            HttpReply reply = send(HttpRequest.newBuilder(uri).timeout(requestTimeout)
                    .header("X-Harmonia-Passport", currentPassport()).header("Accept", "application/json")
                    .GET().build());
            if (reply.status() == 401 || reply.status() == 403) {
                gate.revokeThemisAuthority();
                return pollResult(AgentStatePollResult.Status.DENIED, "THEMIS_DENIED");
            }
            if (reply.status() == 409) {
                gate.markTransportLost();
                return pollResult(AgentStatePollResult.Status.UNVERIFIED, reason(decodeObject(reply.body())));
            }
            if (reply.status() != 200) {
                gate.markTransportLost();
                return pollResult(AgentStatePollResult.Status.UNAVAILABLE, "CENTRAL_STATE_UNAVAILABLE");
            }
            return applyState(decodeObject(reply.body()), self, gate, pollSequence);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            gate.markTransportLost();
            return pollResult(AgentStatePollResult.Status.UNAVAILABLE, "POLL_INTERRUPTED");
        } catch (RuntimeException invalid) {
            gate.reportIntegrityFailure();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "STATE_RESPONSE_INVALID");
        } catch (IOException unavailable) {
            gate.markTransportLost();
            return pollResult(AgentStatePollResult.Status.UNAVAILABLE, "POLL_UNAVAILABLE");
        }
    }

    /**
     * Validates the Central producer's exact 16-field Agent state response, including service evidence, before
     * applying its authority tuple or optional grant.
     *
     * <p>With current authority and an active target, an expired grant returns {@code NO_GRANT / GRANT_EXPIRED}.
     * If the host rejects installation, the result is {@code UNVERIFIED / GRANT_REJECTED_BY_HOST}. Both outcomes
     * retain the reported recovery proof because recovery evidence is independent of permission installation.</p>
     *
     * <p>Successful installation and an accepted no-grant response preserve the reported recovery proof. A host may
     * reject permission while still receiving valid recovery evidence; the Agent handles clearance and then polls
     * again for fresh permission.</p>
     */
    AgentStatePollResult applyState(Map<String, Object> response,
                                    ComponentIdentity self, HostProcessingGate gate, long pollSequence) {
        return stateResponseDecoder.applyState(response, self, gate, pollSequence);
    }


    /** Maps HTTP status and the bounded response code without treating server errors as confirmed rejection. */
    AgentUpdateResponse update(HttpReply reply) {
        if (reply.status() == 401 || reply.status() == 403) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED, "THEMIS_DENIED");
        }
        if (reply.status() >= 500) {
            String reasonCode;
            try {
                reasonCode = reason(decodeObject(reply.body()));
            } catch (RuntimeException malformedErrorBody) {
                reasonCode = "REMOTE_OUTCOME_UNRESOLVED";
            }
            return new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED, reasonCode);
        }
        if (reply.status() != 200 && reply.status() != 202) {
            if (reply.status() == 409) {
                return new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED,
                        reason(decodeObject(reply.body())));
            }
            return new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED, "REMOTE_REQUEST_REJECTED");
        }
        Map<String, Object> response = decodeObject(reply.body());
        AgentUpdateResponse.Status status = status(AgentUpdateResponse.Status.class, response);
        if ((reply.status() == 200 || reply.status() == 202)
                && status == AgentUpdateResponse.Status.ACCEPTED) {
            return new AgentUpdateResponse(status, reason(response));
        }
        return new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED, reason(response));
    }

    /** Encodes and sends a bounded JSON POST with the current Passport attached to the HTTPS request. */
    HttpReply post(String path, Map<String, Object> document) throws IOException, InterruptedException {
        return post(path, document, currentPassport());
    }

    /** Preserve the credential selected at the dispatch enforcement boundary across host renewal. */
    HttpReply post(String path, Map<String, Object> document, String passport) throws IOException, InterruptedException {
        byte[] body = jsonCodec.encode(document);
        if (body.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("CP-Mesh request exceeds its size bound");
        }
        HttpRequest request = HttpRequest.newBuilder(centralBaseUri.resolve(path)).timeout(requestTimeout)
                .header("X-Harmonia-Passport", passport)
                .header("Content-Type", "application/json; charset=utf-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body)).build();
        return send(request);
    }

    /** Reads and closes the response stream while enforcing the global response-body bound. */
    private HttpReply send(HttpRequest request) throws IOException, InterruptedException {
        long deadline = System.nanoTime() + requestTimeout.toNanos();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        long remaining = deadline - System.nanoTime();
        if (remaining <= 0) {
            try (InputStream ignored = response.body()) {
                throw new IOException("CP_MESH_RESPONSE_BODY_TIMEOUT");
            }
        }
        return new HttpReply(response.statusCode(), BoundedHttpResponseBodyReader.read(response.body(),
                Duration.ofNanos(remaining), MAX_RESPONSE_BYTES));
    }

    /** Test seam for the same bounded body-reader used by production requests. */
    static byte[] readBounded(InputStream input, Duration timeout) throws IOException, InterruptedException {
        return BoundedHttpResponseBodyReader.read(input, timeout, MAX_RESPONSE_BYTES);
    }

    /** Decodes canonical JSON and requires a string-keyed object as the root protocol value. */
    Map<String, Object> decodeObject(byte[] body) {
        Object decoded = jsonCodec.decodeCanonical(body);
        if (!(decoded instanceof Map<?, ?> map)
                || map.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            throw new IllegalArgumentException("CP-Mesh response is not a JSON object");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> typed = (Map<String, Object>) map;
        return typed;
    }

    /** Obtains the latest encoded credential without logging or caching it across renewal. */
    private String currentPassport() {
        String passport = Objects.requireNonNull(passportSupplier.get(), "current SignedPassport");
        if (passport.isBlank() || passport.length() > 128 * 1024) {
            throw new IllegalArgumentException("current SignedPassport is invalid");
        }
        return passport;
    }

    /** Builds an encoded query identifying the exact component incarnation whose state is requested. */
    private URI stateUri(ComponentIdentity identity) {
        String query = "solutionName=" + encode(identity.reference().solutionName())
                + "&componentConcept=" + encode(identity.reference().concept().getCanonicalNameWithVersion())
                + "&instanceId=" + identity.reference().id()
                + "&incarnation=" + identity.incarnation();
        return centralBaseUri.resolve("/mesh/v1/state?" + query);
    }

    /** Creates the common wire identity tuple used to bind updates to one process incarnation. */
    private static Map<String, Object> identityDocument(ComponentIdentity identity) {
        Objects.requireNonNull(identity, "identity");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("solutionName", identity.reference().solutionName());
        body.put("componentConcept", identity.reference().concept().getCanonicalNameWithVersion());
        body.put("instanceId", identity.reference().id().toString());
        body.put("incarnation", identity.incarnation());
        return body;
    }


    /** Requires a string-valued protocol field rather than coercing arbitrary JSON values. */
    static String text(Map<String, Object> fields, String key) {
        Object value = fields.get(key);
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("CP-Mesh response text field is invalid");
        }
        return text;
    }

    /** Makes protocol evolution explicit: unknown or missing fields are not silently interpreted. */
    static void requireExactKeys(Map<String, Object> fields, Set<String> expected) {
        if (!fields.keySet().equals(expected)) {
            throw new IllegalArgumentException("CP-Mesh response fields do not match the protocol schema");
        }
    }

    /** Converts JSON numbers exactly so epochs and incarnations are never truncated. */
    static long number(Object value) {
        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException("CP-Mesh response numeric field is invalid");
        }
        try {
            return new java.math.BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException invalid) {
            throw new IllegalArgumentException("CP-Mesh response numeric field is invalid");
        }
    }

    /** Requires a positive revision or incarnation from a protocol response. */
    static long positive(long value) {
        if (value < 1) {
            throw new IllegalArgumentException("CP-Mesh response version is invalid");
        }
        return value;
    }

    /** Returns only a bounded safe reason code and substitutes a generic unresolved result for malformed text. */
    private static String reason(Map<String, Object> fields) {
        Object value = fields.get("reasonCode");
        if (!(value instanceof String)) {
            value = fields.get("error");
        }
        return value instanceof String reason && reason.matches("[A-Z][A-Z0-9_]{0,63}")
                ? reason : "REMOTE_OUTCOME_UNRESOLVED";
    }
    /** Converts a closed status enum; unknown values fail response decoding rather than defaulting to success. */
    private static <E extends Enum<E>> E status(Class<E> type, Map<String, Object> fields) {
        return Enum.valueOf(type, text(fields, "status"));
    }

    /** Applies the component identifier grammar before any request is sent. */
    private static String requireIdentifier(String value) {
        Objects.requireNonNull(value, "componentId");
        if (!value.matches("[a-z][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("componentId is malformed");
        }
        return value;
    }

    /** URL-encodes UTF-8 query values to preserve canonical identity boundaries. */
    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static AgentStatePollResult pollResult(AgentStatePollResult.Status status, String reason) {
        return new AgentStatePollResult(status, reason);
    }

    static AgentStatePollResult pollResult(AgentStatePollResult.Status status, String reason,
                                           String sourceCentralId, ControlState controlState,
                                           SystemReadiness readiness, long controlEpoch,
                                           boolean authoritative, boolean recoveryVerified,
                                           Instant validUntil) {
        return new AgentStatePollResult(status, reason, sourceCentralId, controlState, readiness,
                controlEpoch, authoritative, recoveryVerified, validUntil);
    }

    private static AgentRegistrationResponse registration(AgentRegistrationResponse.Status status, String reason) {
        return new AgentRegistrationResponse(status, null, reason);
    }

    /**
     * Bounded HTTP status/body pair retained only for one response mapping operation.
     *
     * @param status HTTP response status
     * @param body response bytes already limited by {@link #readBounded(InputStream)}
     */
    record HttpReply(int status, byte[] body) {
    }
}