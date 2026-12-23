/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.HttpExchange;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.kybernetes.api.domain.Availability;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentObservation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.EvidenceQuality;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.PermissionAuthority;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcCurrentStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.RegistrationResult;
import net.fhirfactory.harmonia.kybernetes.central.repository.StateUpdateResult;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Themis-governed Agent registration, observation, lifecycle and authority-poll routes. The Passport must pass both
 * Themis policy and deployment identity binding before store access; client evidence quality is always reassigned by
 * the Central-side qualifier.
 */
final class KybernetesAgentMeshRoutes {
    private final String centralNodeId;
    private final JdbcCurrentStateStore currentState;
    private final PermissionAuthority permissionAuthority;
    private final KybernetesMetricsRoutes.OperationAuthorizer authorizer;
    private final CanonicalJsonCodec jsonCodec;
    private final BiPredicate<SignedPassport, SoftwareComponentInstanceReference> agentIdentityBinding;
    private final ComponentEvidenceQualifier evidenceQualifier;
    private final ControlRecoveryVerifier recoveryVerifier;
    private final KybernetesMetricsRoutes.SnapshotSupplier snapshotSupplier;
    private final BooleanSupplier independentHaltActive;

    /** Binds existing policy, identity, evidence, halt and fresh-snapshot boundaries. */
    KybernetesAgentMeshRoutes(String centralNodeId, JdbcCurrentStateStore currentState,
                              PermissionAuthority permissionAuthority,
                              KybernetesMetricsRoutes.OperationAuthorizer authorizer, CanonicalJsonCodec jsonCodec,
                              BiPredicate<SignedPassport, SoftwareComponentInstanceReference> agentIdentityBinding,
                              ComponentEvidenceQualifier evidenceQualifier, ControlRecoveryVerifier recoveryVerifier,
                              KybernetesMetricsRoutes.SnapshotSupplier snapshotSupplier,
                              BooleanSupplier independentHaltActive) {
        this.centralNodeId = Objects.requireNonNull(centralNodeId, "centralNodeId");
        this.currentState = Objects.requireNonNull(currentState, "currentState");
        this.permissionAuthority = Objects.requireNonNull(permissionAuthority, "permissionAuthority");
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.agentIdentityBinding = Objects.requireNonNull(agentIdentityBinding, "agentIdentityBinding");
        this.evidenceQualifier = Objects.requireNonNull(evidenceQualifier, "evidenceQualifier");
        this.recoveryVerifier = Objects.requireNonNull(recoveryVerifier, "recoveryVerifier");
        this.snapshotSupplier = Objects.requireNonNull(snapshotSupplier, "snapshotSupplier");
        this.independentHaltActive = Objects.requireNonNull(independentHaltActive, "independentHaltActive");
    }

    /** Registers the requested Calliope identity under the mapped Agent Passport. */
    void register(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/register", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.AGENT_REGISTER);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 64 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("operationId", "solutionName", "componentConcept",
                "instanceId", "componentId"));
        SoftwareComponentInstanceReference reference = reference(input);
        if (!agentIdentityBinding.test(passport, reference)) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        RegistrationResult result = currentState.register(UUID.fromString(KybernetesHttpSupport.text(input,
                "operationId")), reference, KybernetesHttpSupport.text(input, "componentId"));
        int status = result.status() == RegistrationResult.Status.ACCEPTED ? 200
                : result.status() == RegistrationResult.Status.REJECTED ? 409 : 503;
        KybernetesHttpSupport.respondJson(exchange, status, KybernetesHttpSupport.registrationDocument(result),
                jsonCodec);
    }

    /** Renews only the exact current registered incarnation. */
    void heartbeat(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/heartbeat", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.AGENT_HEARTBEAT);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 64 * 1024);
        KybernetesHttpSupport.requireExactKeys(input,
                Set.of("solutionName", "componentConcept", "instanceId", "incarnation"));
        ComponentIdentity identity = identity(input);
        if (!agentIdentityBinding.test(passport, identity.reference())) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        StateUpdateResult result = currentState.heartbeat(identity);
        KybernetesHttpSupport.respondJson(exchange, KybernetesHttpSupport.updateStatus(result),
                KybernetesHttpSupport.updateDocument(result), jsonCodec);
    }

    /**
     * Persists a bounded typed component observation after independent source qualification. Qualifier failure is
     * recorded as UNVERIFIED evidence instead of being elevated to verified availability.
     */
    void observe(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/observation", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.AGENT_OBSERVATION);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 64 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("solutionName", "componentConcept", "instanceId",
                "incarnation", "componentId", "capabilities", "availability", "observedAt", "validUntil"));
        ComponentIdentity identity = identity(input);
        if (!agentIdentityBinding.test(passport, identity.reference())) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        String componentId = KybernetesHttpSupport.text(input, "componentId");
        List<String> capabilities = KybernetesHttpSupport.strings(input.get("capabilities"));
        Availability availability = Availability.valueOf(KybernetesHttpSupport.text(input, "availability"));
        EvidenceQuality quality;
        try {
            quality = Objects.requireNonNull(evidenceQualifier.qualify(passport, identity, componentId,
                    capabilities, availability), "evidence quality");
        } catch (RuntimeException unavailable) {
            quality = EvidenceQuality.UNVERIFIED;
        }
        ComponentObservation observation = new ComponentObservation(identity, componentId,
                Set.copyOf(capabilities), availability, quality,
                Instant.parse(KybernetesHttpSupport.text(input, "observedAt")),
                Instant.parse(KybernetesHttpSupport.text(input, "validUntil")));
        StateUpdateResult result = currentState.observe(identity, observation);
        KybernetesHttpSupport.respondJson(exchange, KybernetesHttpSupport.updateStatus(result),
                KybernetesHttpSupport.updateDocument(result), jsonCodec);
    }

    /** Marks a current registered incarnation deregistered using an idempotent operation identity. */
    void deregister(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/deregister", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.AGENT_DEREGISTER);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 64 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("operationId", "solutionName", "componentConcept",
                "instanceId", "incarnation", "componentId"));
        ComponentIdentity identity = identity(input);
        if (!agentIdentityBinding.test(passport, identity.reference())) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        RegistrationResult result = currentState.deregister(UUID.fromString(KybernetesHttpSupport.text(input,
                "operationId")), identity, KybernetesHttpSupport.text(input, "componentId"));
        int status = result.status() == RegistrationResult.Status.ACCEPTED ? 200
                : result.status() == RegistrationResult.Status.REJECTED ? 409 : 503;
        KybernetesHttpSupport.respondJson(exchange, status, KybernetesHttpSupport.registrationDocument(result),
                jsonCodec);
    }

    /**
     * Issues only a fresh target/state-qualified permission grant to this mapped current Agent. The response includes
     * recovery verification separately from the grant; a recovered control state still requires an issued grant and
     * local gate checks before work resumes.
     */
    void agentState(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/state", "GET", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorize(exchange, KybernetesOperation.AGENT_STATE_READ);
        if (passport == null) {
            return;
        }
        Map<String, String> query = KybernetesHttpSupport.query(exchange);
        if (!query.keySet().equals(Set.of("solutionName", "componentConcept", "instanceId", "incarnation"))) {
            throw new IllegalArgumentException("agent identity query is incomplete");
        }
        ComponentIdentity identity = new ComponentIdentity(new SoftwareComponentInstanceReference(
                query.get("solutionName"), Topic.fromCanonicalNameWithVersion(query.get("componentConcept")),
                UUID.fromString(query.get("instanceId"))), Long.parseLong(query.get("incarnation")));
        if (!agentIdentityBinding.test(passport, identity.reference())) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        StateCacheSnapshot snapshot = snapshotSupplier.get();
        boolean pairLossHaltActive = independentHaltActive.getAsBoolean();
        PermissionGrant grant = permissionAuthority.issue(snapshot, identity, pairLossHaltActive)
                .orElse(null);
        boolean recoveryVerified = false;
        if (snapshot.operationalStatus() == net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus.OPERATIONAL
                && snapshot.source().authority().controlState() == ControlState.NONE && !pairLossHaltActive) {
            try {
                recoveryVerified = recoveryVerifier.isVerified(snapshot.source());
            } catch (RuntimeException unavailable) {
                recoveryVerified = false;
            }
        }
        Map<String, Object> response = KybernetesHttpSupport.agentStateDocument(snapshot, centralNodeId, identity,
                grant, recoveryVerified);
        KybernetesHttpSupport.respondJson(exchange, 200, response, jsonCodec);
    }

    private SignedPassport authorize(HttpExchange exchange, KybernetesOperation operation) throws Exception {
        return authorizer.authorize(exchange, operation);
    }

    private static ComponentIdentity identity(Map<String, Object> input) {
        return new ComponentIdentity(reference(input), KybernetesHttpSupport.positiveLong(input.get("incarnation")));
    }

    private static SoftwareComponentInstanceReference reference(Map<String, Object> input) {
        return new SoftwareComponentInstanceReference(KybernetesHttpSupport.text(input, "solutionName"),
                Topic.fromCanonicalNameWithVersion(KybernetesHttpSupport.text(input, "componentConcept")),
                UUID.fromString(KybernetesHttpSupport.text(input, "instanceId")));
    }
}