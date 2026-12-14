/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.ByteArrayOutputStream;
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
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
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
 * <p><b>Current producer incompatibility.</b> This consumer accepts exactly 14 top-level state fields. The current
 * Central producer emits 16, adding {@code operationalStatus} and {@code essentialServices}. The closed-shape check
 * rejects those otherwise valid responses as {@code STATE_RESPONSE_INVALID} and latches an integrity hold before any
 * grant or recovery result can be applied. This Java HTTP participant is therefore not currently interoperable with
 * the bundled producer.</p>
 */
public final class KybernetesHttpStateClient implements AgentControlClient {
    private static final int MAX_RESPONSE_BYTES = 64 * 1024;
    private final HttpClient client;
    private final URI centralBaseUri;
    private final Supplier<String> passportSupplier;
    private final CanonicalJsonCodec jsonCodec;
    private final Clock clock;
    private final Duration requestTimeout;

    /**
     * Binds an HTTP client to the configured HTTPS Central endpoint and renewable Passport source. Certificate and
     * hostname validation depend on the supplied client's TLS configuration; this constructor does not install a
     * trust store or create a credential.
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
     * an integrity denial, while Themis denial revokes local Themis authority. With the current producer, every state
     * response has two extra top-level fields and follows the malformed-authority path, so this poll cannot currently
     * install a real Central grant or convey recovery proof.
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
     * Validates the consumer's exact 14-field state response and applies its authority tuple before considering an
     * optional grant. The current Central producer sends two additional fields ({@code operationalStatus} and
     * {@code essentialServices}), so its response is rejected before this method can apply state.
     *
     * <p>With current authority and an active target, an expired grant returns {@code NO_GRANT / GRANT_EXPIRED}.
     * If the host rejects installation, the result is {@code UNVERIFIED / GRANT_REJECTED_BY_HOST}. Both retain
     * {@code authoritative=true} and set {@code recoveryVerified=false}.</p>
     *
     * <p>Successful installation and an accepted no-grant response both preserve the reported recovery proof.
     * While {@code SYSTEM_HALT} is latched the host rejects installation, so only the no-grant path can preserve
     * proof. An integrity hold alone allows installation. Clearing that hold discards the grant and the Agent
     * polls again for fresh permission.</p>
     */
    AgentStatePollResult applyState(Map<String, Object> response,
                                    ComponentIdentity self, HostProcessingGate gate, long pollSequence) {
        requireExactKeys(response, Set.of("sourceCentralId", "targetRevision", "targetId", "readiness", "controlState",
                "controlEpoch", "stateEpoch", "currentStateAuthoritative", "readAt", "validUntil",
                "requirements", "participantIncarnation", "permissionGrant", "recoveryVerified"));
        String sourceCentralId = text(response, "sourceCentralId");
        long epoch = positive(number(response.get("controlEpoch")));
        long stateEpoch = number(response.get("stateEpoch"));
        ControlState controlState = ControlState.valueOf(text(response, "controlState"));
        SystemReadiness readiness = SystemReadiness.valueOf(text(response, "readiness"));
        boolean reportedAuthoritative = Boolean.TRUE.equals(response.get("currentStateAuthoritative"));
        boolean reportedRecoveryVerified = Boolean.TRUE.equals(response.get("recoveryVerified"));
        Instant readAt = Instant.parse(text(response, "readAt"));
        Instant validUntil = Instant.parse(text(response, "validUntil"));
        Instant now = clock.instant();
        boolean freshAuthority = reportedAuthoritative && !readAt.isAfter(now) && validUntil.isAfter(now);
        if (stateEpoch < 0 || positive(number(response.get("participantIncarnation"))) != self.incarnation()) {
            gate.reportIntegrityFailure();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "STATE_IDENTITY_INVALID",
                    sourceCentralId, controlState, readiness, epoch, false, false, null);
        }
        Object revisionValue = response.get("targetRevision");
        if (revisionValue == null) {
            if (!gate.applyNoTarget(epoch, stateEpoch, controlState, freshAuthority, pollSequence)) {
                return pollResult(AgentStatePollResult.Status.UNVERIFIED,
                        freshAuthority ? "AUTHORITY_EPOCH_STALE" : "CURRENT_STATE_UNVERIFIED",
                        sourceCentralId, controlState, readiness, epoch, false, false, null);
            }
            gate.restoreThemisAuthority(true);
            return pollResult(AgentStatePollResult.Status.NO_TARGET, "NO_ACTIVE_TARGET", sourceCentralId,
                    controlState, readiness, epoch, true, false, validUntil);
        }
        long revision = positive(number(revisionValue));
        if (!freshAuthority) {
            gate.applyAuthority(revision, epoch, stateEpoch, controlState, false, pollSequence);
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "CURRENT_STATE_UNVERIFIED",
                    sourceCentralId, controlState, readiness, epoch, false, false, null);
        }
        if (!gate.applyAuthority(revision, epoch, stateEpoch, controlState, true, pollSequence)) {
            if (!gate.isLatestAuthorityPoll(pollSequence)) {
                return pollResult(AgentStatePollResult.Status.UNVERIFIED, "POLL_SUPERSEDED",
                        sourceCentralId, controlState, readiness, epoch, false, false, null);
            }
            gate.beginRejoin();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "AUTHORITY_EPOCH_STALE",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        gate.restoreThemisAuthority(true);
        Object grantValue = response.get("permissionGrant");
        if (grantValue == null) {
            if (!gate.withdrawGrant(pollSequence)) {
                return pollResult(AgentStatePollResult.Status.UNVERIFIED, "POLL_SUPERSEDED",
                        sourceCentralId, controlState, readiness, epoch, false, false, null);
            }
            return pollResult(AgentStatePollResult.Status.NO_GRANT, "NO_PERMISSION_GRANT",
                    sourceCentralId, controlState, readiness, epoch, true, reportedRecoveryVerified, validUntil);
        }
        if (!(grantValue instanceof Map<?, ?> map)
                || map.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            gate.reportIntegrityFailure();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "GRANT_SHAPE_INVALID",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> grantFields = (Map<String, Object>) map;
        requireExactKeys(grantFields, Set.of("grantId", "solutionName", "componentConcept", "instanceId",
                "incarnation", "scope", "targetRevision", "controlEpoch", "issuedAt", "validUntil",
                "essentialDesignated"));
        if (!(grantFields.get("essentialDesignated") instanceof Boolean essentialDesignated)) {
            gate.reportIntegrityFailure();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "GRANT_SHAPE_INVALID",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        if (!text(grantFields, "solutionName").equals(self.reference().solutionName())
                || !text(grantFields, "componentConcept").equals(self.reference().concept().getCanonicalNameWithVersion())
                || !text(grantFields, "instanceId").equals(self.reference().id().toString())
                || positive(number(grantFields.get("incarnation"))) != self.incarnation()
                || positive(number(grantFields.get("targetRevision"))) != revision
                || positive(number(grantFields.get("controlEpoch"))) != epoch) {
            gate.reportIntegrityFailure();
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "GRANT_IDENTITY_OR_EPOCH_MISMATCH",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        PermissionGrant grant = new PermissionGrant(UUID.fromString(text(grantFields, "grantId")), self,
                PermissionScope.valueOf(text(grantFields, "scope")), revision, epoch,
                Instant.parse(text(grantFields, "issuedAt")), Instant.parse(text(grantFields, "validUntil")),
                essentialDesignated);
        if (!grant.isCurrentAt(now, revision, epoch)) {
            return pollResult(AgentStatePollResult.Status.NO_GRANT, "GRANT_EXPIRED",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        if (!gate.installGrant(grant, stateEpoch, pollSequence)) {
            return pollResult(AgentStatePollResult.Status.UNVERIFIED, "GRANT_REJECTED_BY_HOST",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        return pollResult(AgentStatePollResult.Status.GRANT_INSTALLED, "GRANT_INSTALLED",
                sourceCentralId, controlState, readiness, epoch, true, reportedRecoveryVerified, validUntil);
    }

    /** Maps HTTP status and the bounded response code without treating server errors as confirmed rejection. */
    AgentUpdateResponse update(HttpReply reply) {
        if (reply.status() == 401 || reply.status() == 403) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.REJECTED, "THEMIS_DENIED");
        }
        if (reply.status() >= 500) {
            return new AgentUpdateResponse(AgentUpdateResponse.Status.UNRESOLVED, "REMOTE_OUTCOME_UNRESOLVED");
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
    private HttpReply post(String path, Map<String, Object> document) throws IOException, InterruptedException {
        byte[] body = jsonCodec.encode(document);
        if (body.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("CP-Mesh request exceeds its size bound");
        }
        HttpRequest request = HttpRequest.newBuilder(centralBaseUri.resolve(path)).timeout(requestTimeout)
                .header("X-Harmonia-Passport", currentPassport())
                .header("Content-Type", "application/json; charset=utf-8")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body)).build();
        return send(request);
    }

    /** Reads and closes the response stream while enforcing the global response-body bound. */
    private HttpReply send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream input = response.body()) {
            return new HttpReply(response.statusCode(), readBounded(input));
        }
    }

    /** Rejects oversized bodies before canonical JSON decoding can allocate an unbounded response tree. */
    private byte[] readBounded(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > MAX_RESPONSE_BYTES) {
                throw new IOException("CP_MESH_RESPONSE_TOO_LARGE");
            }
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    /** Decodes canonical JSON and requires a string-keyed object as the root protocol value. */
    private Map<String, Object> decodeObject(byte[] body) {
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
    private static String text(Map<String, Object> fields, String key) {
        Object value = fields.get(key);
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("CP-Mesh response text field is invalid");
        }
        return text;
    }

    /** Makes protocol evolution explicit: unknown or missing fields are not silently interpreted. */
    private static void requireExactKeys(Map<String, Object> fields, Set<String> expected) {
        if (!fields.keySet().equals(expected)) {
            throw new IllegalArgumentException("CP-Mesh response fields do not match the protocol schema");
        }
    }

    /** Converts JSON numbers exactly so epochs and incarnations are never truncated. */
    private static long number(Object value) {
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
    private static long positive(long value) {
        if (value < 1) {
            throw new IllegalArgumentException("CP-Mesh response version is invalid");
        }
        return value;
    }

    /** Returns only a bounded safe reason code and substitutes a generic unresolved result for malformed text. */
    private static String reason(Map<String, Object> fields) {
        Object value = fields.get("reasonCode");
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

    private static AgentStatePollResult pollResult(AgentStatePollResult.Status status, String reason,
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