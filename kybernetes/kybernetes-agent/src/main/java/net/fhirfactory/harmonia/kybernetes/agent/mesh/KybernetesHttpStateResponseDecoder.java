/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.agent.control.HostProcessingGate;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionGrant;
import net.fhirfactory.harmonia.kybernetes.api.domain.PermissionScope;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import net.fhirfactory.harmonia.kybernetes.api.domain.SystemReadiness;

/**
 * Owns the exact Central-to-Agent state document schema and its security-sensitive application to host authority.
 * Transport status mapping remains in {@link KybernetesHttpStateClient}; this decoder validates all state evidence
 * before installing or withdrawing permission.
 */
final class KybernetesHttpStateResponseDecoder {
    private final Clock clock;

    /** Binds the trusted host clock used for authority and grant freshness checks. */
    KybernetesHttpStateResponseDecoder(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Validates the closed 16-field response and applies only current, matching authority and permission. */
    AgentStatePollResult applyState(Map<String, Object> response,
                                    ComponentIdentity self, HostProcessingGate gate, long pollSequence) {
        KybernetesHttpStateClient.requireExactKeys(response, Set.of("sourceCentralId", "targetRevision", "targetId",
                "readiness", "operationalStatus", "controlState", "controlEpoch", "stateEpoch",
                "currentStateAuthoritative", "recoveryVerified", "readAt", "validUntil", "requirements",
                "essentialServices", "participantIncarnation", "permissionGrant"));
        String sourceCentralId = KybernetesHttpStateClient.text(response, "sourceCentralId");
        long epoch = KybernetesHttpStateClient.positive(KybernetesHttpStateClient.number(response.get("controlEpoch")));
        long stateEpoch = KybernetesHttpStateClient.number(response.get("stateEpoch"));
        ControlState controlState = ControlState.valueOf(KybernetesHttpStateClient.text(response, "controlState"));
        SystemReadiness readiness = SystemReadiness.valueOf(KybernetesHttpStateClient.text(response, "readiness"));
        OperationalStatus.valueOf(KybernetesHttpStateClient.text(response, "operationalStatus"));
        validateRequirements(response.get("requirements"));
        validateEssentialServices(response.get("essentialServices"));
        boolean reportedAuthoritative = bool(response, "currentStateAuthoritative");
        boolean reportedRecoveryVerified = bool(response, "recoveryVerified");
        Instant readAt = Instant.parse(KybernetesHttpStateClient.text(response, "readAt"));
        Instant validUntil = Instant.parse(KybernetesHttpStateClient.text(response, "validUntil"));
        Instant now = clock.instant();
        boolean freshAuthority = reportedAuthoritative && !readAt.isAfter(now) && validUntil.isAfter(now);
        if (stateEpoch < 0 || KybernetesHttpStateClient.positive(
                KybernetesHttpStateClient.number(response.get("participantIncarnation"))) != self.incarnation()) {
            gate.reportIntegrityFailure();
            return result(AgentStatePollResult.Status.UNVERIFIED, "STATE_IDENTITY_INVALID", sourceCentralId,
                    controlState, readiness, epoch, false, false, null);
        }
        Object revisionValue = response.get("targetRevision");
        Object targetIdValue = response.get("targetId");
        if (revisionValue == null ? targetIdValue != null : !(targetIdValue instanceof String)) {
            gate.reportIntegrityFailure();
            return result(AgentStatePollResult.Status.UNVERIFIED, "STATE_TARGET_INVALID", sourceCentralId,
                    controlState, readiness, epoch, false, false, null);
        }
        if (revisionValue == null) {
            if (!gate.applyNoTarget(epoch, stateEpoch, controlState, freshAuthority, pollSequence)) {
                return result(AgentStatePollResult.Status.UNVERIFIED,
                        freshAuthority ? "AUTHORITY_EPOCH_STALE" : "CURRENT_STATE_UNVERIFIED",
                        sourceCentralId, controlState, readiness, epoch, false, false, null);
            }
            gate.restoreThemisAuthority(true);
            return result(AgentStatePollResult.Status.NO_TARGET, "NO_ACTIVE_TARGET", sourceCentralId,
                    controlState, readiness, epoch, true, false, validUntil);
        }
        long revision = KybernetesHttpStateClient.positive(KybernetesHttpStateClient.number(revisionValue));
        if (!freshAuthority) {
            gate.applyAuthority(revision, epoch, stateEpoch, controlState, false, pollSequence);
            return result(AgentStatePollResult.Status.UNVERIFIED, "CURRENT_STATE_UNVERIFIED", sourceCentralId,
                    controlState, readiness, epoch, false, false, null);
        }
        if (!gate.applyAuthority(revision, epoch, stateEpoch, controlState, true, pollSequence)) {
            if (!gate.isLatestAuthorityPoll(pollSequence)) {
                return result(AgentStatePollResult.Status.UNVERIFIED, "POLL_SUPERSEDED", sourceCentralId,
                        controlState, readiness, epoch, false, false, null);
            }
            gate.beginRejoin();
            return result(AgentStatePollResult.Status.UNVERIFIED, "AUTHORITY_EPOCH_STALE", sourceCentralId,
                    controlState, readiness, epoch, true, false, validUntil);
        }
        gate.restoreThemisAuthority(true);
        Object grantValue = response.get("permissionGrant");
        if (grantValue == null) {
            if (!gate.withdrawGrant(pollSequence, readAt)) {
                return result(AgentStatePollResult.Status.UNVERIFIED,
                        gate.isLatestAuthorityPoll(pollSequence) ? "NEGATIVE_DECISION_STALE" : "POLL_SUPERSEDED",
                        sourceCentralId,
                        controlState, readiness, epoch, false, false, null);
            }
            return result(AgentStatePollResult.Status.NO_GRANT, "NO_PERMISSION_GRANT", sourceCentralId,
                    controlState, readiness, epoch, true, reportedRecoveryVerified, validUntil);
        }
        Map<String, Object> grantFields;
        try {
            grantFields = object(grantValue, "CP-Mesh grant object is invalid");
        } catch (IllegalArgumentException malformed) {
            gate.reportIntegrityFailure();
            return result(AgentStatePollResult.Status.UNVERIFIED, "GRANT_SHAPE_INVALID", sourceCentralId,
                    controlState, readiness, epoch, true, false, validUntil);
        }
        KybernetesHttpStateClient.requireExactKeys(grantFields, Set.of("grantId", "solutionName", "componentConcept",
                "instanceId", "incarnation", "scope", "targetRevision", "controlEpoch", "issuedAt",
                "validUntil", "essentialDesignated"));
        boolean essentialDesignated = bool(grantFields, "essentialDesignated");
        if (!KybernetesHttpStateClient.text(grantFields, "solutionName").equals(self.reference().solutionName())
                || !KybernetesHttpStateClient.text(grantFields, "componentConcept")
                .equals(self.reference().concept().getCanonicalNameWithVersion())
                || !KybernetesHttpStateClient.text(grantFields, "instanceId")
                .equals(self.reference().id().toString())
                || KybernetesHttpStateClient.positive(KybernetesHttpStateClient.number(
                grantFields.get("incarnation"))) != self.incarnation()
                || KybernetesHttpStateClient.positive(KybernetesHttpStateClient.number(
                grantFields.get("targetRevision"))) != revision
                || KybernetesHttpStateClient.positive(KybernetesHttpStateClient.number(
                grantFields.get("controlEpoch"))) != epoch) {
            gate.reportIntegrityFailure();
            return result(AgentStatePollResult.Status.UNVERIFIED, "GRANT_IDENTITY_OR_EPOCH_MISMATCH",
                    sourceCentralId, controlState, readiness, epoch, true, false, validUntil);
        }
        PermissionGrant grant = new PermissionGrant(UUID.fromString(KybernetesHttpStateClient.text(grantFields,
                "grantId")), self, PermissionScope.valueOf(KybernetesHttpStateClient.text(grantFields, "scope")),
                revision, epoch, Instant.parse(KybernetesHttpStateClient.text(grantFields, "issuedAt")),
                Instant.parse(KybernetesHttpStateClient.text(grantFields, "validUntil")), essentialDesignated);
        if (!grant.isCurrentAt(now, revision, epoch)) {
            if (!gate.withdrawGrant(pollSequence, readAt)) {
                return result(AgentStatePollResult.Status.UNVERIFIED,
                        gate.isLatestAuthorityPoll(pollSequence) ? "NEGATIVE_DECISION_STALE" : "POLL_SUPERSEDED",
                        sourceCentralId,
                        controlState, readiness, epoch, false, false, null);
            }
            return result(AgentStatePollResult.Status.NO_GRANT, "GRANT_EXPIRED", sourceCentralId,
                    controlState, readiness, epoch, true, reportedRecoveryVerified, validUntil);
        }
        if (!gate.installGrant(grant, stateEpoch, pollSequence)) {
            if (!gate.withdrawGrant(pollSequence, readAt)) {
                return result(AgentStatePollResult.Status.UNVERIFIED,
                        gate.isLatestAuthorityPoll(pollSequence) ? "NEGATIVE_DECISION_STALE" : "POLL_SUPERSEDED",
                        sourceCentralId,
                        controlState, readiness, epoch, false, false, null);
            }
            return result(AgentStatePollResult.Status.UNVERIFIED,
                    "GRANT_REJECTED_" + gate.lastGrantRejectionReason(), sourceCentralId, controlState, readiness,
                    epoch, true, reportedRecoveryVerified, validUntil);
        }
        return result(AgentStatePollResult.Status.GRANT_INSTALLED, "GRANT_INSTALLED", sourceCentralId,
                controlState, readiness, epoch, true, reportedRecoveryVerified, validUntil);
    }

    private static AgentStatePollResult result(AgentStatePollResult.Status status, String reason,
                                               String centralId, ControlState controlState,
                                               SystemReadiness readiness, long controlEpoch,
                                               boolean authoritative, boolean recoveryVerified,
                                               Instant validUntil) {
        return KybernetesHttpStateClient.pollResult(status, reason, centralId, controlState, readiness,
                controlEpoch, authoritative, recoveryVerified, validUntil);
    }

    /** Validates the Central's closed per-requirement projection instead of silently ignoring malformed rows. */
    private static void validateRequirements(Object value) {
        if (!(value instanceof List<?> rows)) {
            throw new IllegalArgumentException("CP-Mesh requirement list is invalid");
        }
        for (Object rowValue : rows) {
            Map<String, Object> row = object(rowValue,
                    "CP-Mesh requirement row is invalid");
            KybernetesHttpStateClient.requireExactKeys(row, Set.of("requirementId", "componentId", "outcome",
                    "requiredInstances", "verifiedAvailableInstances"));
            KybernetesHttpStateClient.text(row, "requirementId");
            KybernetesHttpStateClient.text(row, "componentId");
            net.fhirfactory.harmonia.kybernetes.api.domain.RequirementOutcome.valueOf(
                    KybernetesHttpStateClient.text(row, "outcome"));
            long required = KybernetesHttpStateClient.positive(
                    KybernetesHttpStateClient.number(row.get("requiredInstances")));
            long available = KybernetesHttpStateClient.number(row.get("verifiedAvailableInstances"));
            if (available < 0 || required < 1) {
                throw new IllegalArgumentException("CP-Mesh requirement counts are invalid");
            }
        }
    }

    /** Validates every essential-service row's closed keys, wire types, enum and bounded time interval. */
    private static void validateEssentialServices(Object value) {
        if (!(value instanceof List<?> services)) {
            throw new IllegalArgumentException("CP-Mesh essential-service list is invalid");
        }
        for (Object serviceValue : services) {
            Map<String, Object> service = object(serviceValue,
                    "CP-Mesh essential-service row is invalid");
            KybernetesHttpStateClient.requireExactKeys(service, Set.of("serviceId", "condition", "functionalMembers",
                    "expectedMembers", "evidenceAuthoritative", "observerCount", "observedAt", "validUntil",
                    "reasonCode"));
            String serviceId = KybernetesHttpStateClient.text(service, "serviceId");
            if (!serviceId.matches("[a-z][a-z0-9-]{0,63}")) {
                throw new IllegalArgumentException("CP-Mesh service identifier is invalid");
            }
            ServiceCondition condition = ServiceCondition.valueOf(
                    KybernetesHttpStateClient.text(service, "condition"));
            long functional = KybernetesHttpStateClient.number(service.get("functionalMembers"));
            long expected = KybernetesHttpStateClient.positive(
                    KybernetesHttpStateClient.number(service.get("expectedMembers")));
            bool(service, "evidenceAuthoritative");
            long observerCount = KybernetesHttpStateClient.number(service.get("observerCount"));
            if (functional < 0 || functional > expected || observerCount < 0
                    || condition == ServiceCondition.AVAILABLE && functional != expected
                    || condition == ServiceCondition.DEGRADED && (functional == 0 || functional == expected)
                    || condition == ServiceCondition.UNAVAILABLE && (functional != 0 || observerCount < 2)) {
                throw new IllegalArgumentException("CP-Mesh service member evidence is invalid");
            }
            Instant observedAt = Instant.parse(KybernetesHttpStateClient.text(service, "observedAt"));
            Instant validUntil = Instant.parse(KybernetesHttpStateClient.text(service, "validUntil"));
            if (!validUntil.isAfter(observedAt) || !KybernetesHttpStateClient.text(service, "reasonCode")
                    .matches("[A-Z][A-Z0-9_]{0,63}")) {
                throw new IllegalArgumentException("CP-Mesh service evidence interval or reason is invalid");
            }
        }
    }

    /** Requires a string-keyed JSON object before a closed nested schema is applied. */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object value, String error) {
        if (!(value instanceof Map<?, ?> map) || map.keySet().stream().anyMatch(key -> !(key instanceof String))) {
            throw new IllegalArgumentException(error);
        }
        return (Map<String, Object>) map;
    }

    /** Requires an actual JSON boolean and never coerces text or numeric values. */
    private static boolean bool(Map<String, Object> fields, String key) {
        Object value = fields.get(key);
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("CP-Mesh response boolean field is invalid");
        }
        return result;
    }
}