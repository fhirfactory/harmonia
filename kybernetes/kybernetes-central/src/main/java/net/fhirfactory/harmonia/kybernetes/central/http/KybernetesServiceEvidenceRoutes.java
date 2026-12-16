/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.HttpExchange;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcRegistrationLeaseReader;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Payload-free service evidence intake under existing Agent observation authorization and registration. The route
 * checks the exact Agent binding and lease, binds mandatory-capture path/epoch to the current authoritative control
 * snapshot, then delegates to the transient evidence source; it does not create durable audit records.
 */
final class KybernetesServiceEvidenceRoutes {
    private final KybernetesMetricsRoutes.OperationAuthorizer authorizer;
    private final BiPredicate<SignedPassport, SoftwareComponentInstanceReference> agentIdentityBinding;
    private final JdbcRegistrationLeaseReader registrationLeaseReader;
    private final EssentialServiceEvidenceSource evidenceSource;
    private final ControlPlaneSnapshotReader snapshotReader;
    private final CanonicalJsonCodec jsonCodec;

    /** Binds existing Themis, Passport identity, registration lease and transient evidence boundaries. */
    KybernetesServiceEvidenceRoutes(KybernetesMetricsRoutes.OperationAuthorizer authorizer,
                                    BiPredicate<SignedPassport, SoftwareComponentInstanceReference> identityBinding,
                                    JdbcRegistrationLeaseReader registrationLeaseReader,
                                    EssentialServiceEvidenceSource evidenceSource,
                                    ControlPlaneSnapshotReader snapshotReader, CanonicalJsonCodec jsonCodec) {
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        this.agentIdentityBinding = Objects.requireNonNull(identityBinding, "identityBinding");
        this.registrationLeaseReader = Objects.requireNonNull(registrationLeaseReader, "registrationLeaseReader");
        this.evidenceSource = Objects.requireNonNull(evidenceSource, "evidenceSource");
        this.snapshotReader = Objects.requireNonNull(snapshotReader, "snapshotReader");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
    }

    /**
     * Accepts a service observation only for an authenticated current Agent incarnation and a bounded registration
     * lease. Echo remains the source of the functional outcome; this route does not infer a delivery result.
     */
    void serviceObservation(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/mesh/v1/service-observation", "POST", jsonCodec)) {
            return;
        }
        SignedPassport passport = authorizer.authorize(exchange, KybernetesOperation.AGENT_OBSERVATION);
        if (passport == null) {
            return;
        }
        Map<String, Object> input = KybernetesHttpSupport.readJson(exchange, jsonCodec, 64 * 1024);
        KybernetesHttpSupport.requireExactKeys(input, Set.of("solutionName", "componentConcept", "instanceId",
                "incarnation", "componentId", "serviceId", "deploymentScope", "memberId", "evidenceType",
                "functional", "observedAt", "validUntil", "capabilityPath", "decisionEpoch"));
        ComponentIdentity identity = identity(input);
        if (!agentIdentityBinding.test(passport, identity.reference())) {
            KybernetesHttpSupport.respondError(exchange, 403, "AGENT_IDENTITY_SCOPE_DENIED", jsonCodec);
            return;
        }
        String componentId = KybernetesHttpSupport.text(input, "componentId");
        if (!componentId.matches("[a-z][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("componentId is malformed");
        }
        var registrationLease = registrationLeaseReader.currentLeaseUntil(identity, componentId);
        if (registrationLease.isEmpty()) {
            KybernetesHttpSupport.respondError(exchange, 409, "REGISTRATION_NOT_CURRENT", jsonCodec);
            return;
        }
        Object functionalValue = input.get("functional");
        if (!(functionalValue instanceof Boolean functional)) {
            throw new IllegalArgumentException("functional must be Boolean");
        }
        ServiceMemberObservation observation = new ServiceMemberObservation(
                KybernetesHttpSupport.text(input, "serviceId"),
                KybernetesHttpSupport.text(input, "deploymentScope"),
                KybernetesHttpSupport.text(input, "memberId"),
                ServiceEvidenceType.valueOf(KybernetesHttpSupport.text(input, "evidenceType")), functional,
                Instant.parse(KybernetesHttpSupport.text(input, "observedAt")),
                Instant.parse(KybernetesHttpSupport.text(input, "validUntil")),
                KybernetesHttpSupport.text(input, "capabilityPath"),
                KybernetesHttpSupport.nonNegativeLong(input.get("decisionEpoch")));
        if (observation.validUntil().isAfter(registrationLease.orElseThrow())) {
            KybernetesHttpSupport.respondError(exchange, 409, "SERVICE_EVIDENCE_EXCEEDS_REGISTRATION", jsonCodec);
            return;
        }
        if (observation.evidenceType() == ServiceEvidenceType.AUDIT_CAPTURE_OUTCOME) {
            if (!EssentialServiceAssessor.AUDIT_CAPTURE.equals(observation.serviceId())
                    || !net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation
                    .MANDATORY_AUDIT_CAPTURE_PATH.equals(observation.capabilityPath())) {
                KybernetesHttpSupport.respondError(exchange, 400, "AUDIT_CAPTURE_EVIDENCE_SCOPE_INVALID", jsonCodec);
                return;
            }
            long currentControlEpoch;
            try {
                currentControlEpoch = snapshotReader.read().authority().controlEpoch();
            } catch (Exception unavailable) {
                KybernetesHttpSupport.respondError(exchange, 503, "CONTROL_DECISION_EPOCH_UNAVAILABLE", jsonCodec);
                return;
            }
            if (observation.decisionEpoch() != currentControlEpoch) {
                KybernetesHttpSupport.respondError(exchange, 409, "CONTROL_DECISION_EPOCH_MISMATCH", jsonCodec);
                return;
            }
        }
        if (!evidenceSource.record(passport.passport().identityId(), observation)) {
            KybernetesHttpSupport.respondError(exchange, 409, "SERVICE_OBSERVATION_REJECTED", jsonCodec);
            return;
        }
        KybernetesHttpSupport.respondJson(exchange, 202,
                Map.of("status", "ACCEPTED", "reasonCode", "SERVICE_OBSERVATION_ACCEPTED"), jsonCodec);
    }

    private static ComponentIdentity identity(Map<String, Object> input) {
        SoftwareComponentInstanceReference reference = new SoftwareComponentInstanceReference(
                KybernetesHttpSupport.text(input, "solutionName"),
                Topic.fromCanonicalNameWithVersion(KybernetesHttpSupport.text(input, "componentConcept")),
                UUID.fromString(KybernetesHttpSupport.text(input, "instanceId")));
        return new ComponentIdentity(reference, KybernetesHttpSupport.positiveLong(input.get("incarnation")));
    }
}