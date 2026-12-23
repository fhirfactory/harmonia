/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.management;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;

/**
 * Transport-neutral request and response vocabulary for Themis Central management. The JGroups adapter carries these
 * values but does not confer authority; each request still invokes its owning Central policy/lifecycle service.
 */
public sealed interface CentralManagementMessage permits CentralManagementMessage.LoadRepository,
        CentralManagementMessage.ReadSnapshot, CentralManagementMessage.IssuePassport,
        CentralManagementMessage.RenewPassport, CentralManagementMessage.ChangeSelectedRole,
        CentralManagementMessage.RevokePassport, CentralManagementMessage.AssignRole,
        CentralManagementMessage.WithdrawRole, CentralManagementMessage.Readiness,
        CentralManagementMessage.RevisionResult, CentralManagementMessage.SnapshotResult,
        CentralManagementMessage.PassportResult, CentralManagementMessage.StatusResult,
        CentralManagementMessage.RoleAssignmentResult, CentralManagementMessage.CommandResult,
        CentralManagementMessage.Failure {
    /** @return exact deployment name of the Central that receives or produced this envelope */
    String targetCentralId();

    /** @return correlation identifier used to bind one response to its original bounded request */
    UUID requestId();

    /**
     * Complete policy replacement request, still subject to current Passport policy and expected-head checks.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param operationId stable idempotency key for uncertain-commit reconciliation
     * @param expectedCurrentRevision authoritative head expected by the submitting client
     * @param content full candidate repository, not a patch
     * @param actor signed Passport subject to current authorization
     */
    record LoadRepository(String targetCentralId, UUID requestId, UUID operationId,
                          long expectedCurrentRevision, PolicyRepositoryContent content,
                          SignedPassport actor) implements CentralManagementMessage {
        /** Validates request identity, expected head and complete candidate envelope before transport. */
        public LoadRepository {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(operationId, "operationId");
            Objects.requireNonNull(content, "content");
            Objects.requireNonNull(actor, "actor");
            if (expectedCurrentRevision < 0) {
                throw new IllegalArgumentException("expectedCurrentRevision must be non-negative");
            }
        }
    }

    /**
     * Signed-Passport-authorized request for the current complete committed snapshot.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param requester signed Passport that must authorize repository access
     */
    record ReadSnapshot(String targetCentralId, UUID requestId,
                        SignedPassport requester) implements CentralManagementMessage {
        /** Rejects a missing requester before encoding or dispatch. */
        public ReadSnapshot {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(requester, "requester");
        }
    }

    /**
     * External identity evidence and a single Role request for Central Passport issuance. Evidence is verified by the
     * configured provider adapter and the Role is checked against current repository eligibility.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param identityEvidence bounded provider credential; protected from routine rendering
     * @param selectedRoleId one Role composition root to establish
     * @param lifetimeSeconds requested validity, bounded by protocol and deployment policy
     */
    record IssuePassport(String targetCentralId, UUID requestId, String identityEvidence,
                         String selectedRoleId, long lifetimeSeconds) implements CentralManagementMessage {
        /** Rejects blank evidence, multiple-role text and unbounded validity before transport. */
        public IssuePassport {
            envelope(targetCentralId, requestId);
            requireText(identityEvidence, "identityEvidence", 65_536);
            requireText(selectedRoleId, "selectedRoleId", 128);
            if (lifetimeSeconds <= 0 || lifetimeSeconds > 31_536_000) {
                throw new IllegalArgumentException("lifetimeSeconds is outside the protocol bound");
            }
        }

        @Override
        public String toString() {
            return "IssuePassport{target=" + targetCentralId + ", requestId=" + requestId
                    + ", identityEvidence=redacted, selectedRoleId=" + selectedRoleId + "}";
        }
    }

    /**
     * Current Passport renewal request with fresh external identity evidence.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param current signed Passport predecessor whose currency must still be valid
     * @param identityEvidence fresh external evidence for the same Passport owner
     * @param lifetimeSeconds requested validity, bounded by protocol and deployment policy
     */
    record RenewPassport(String targetCentralId, UUID requestId, SignedPassport current,
                         String identityEvidence, long lifetimeSeconds) implements CentralManagementMessage {
        /** Validates the predecessor, fresh credential presence and validity-duration bound. */
        public RenewPassport {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(current, "current");
            requireText(identityEvidence, "identityEvidence", 65_536);
            if (lifetimeSeconds <= 0 || lifetimeSeconds > 31_536_000) {
                throw new IllegalArgumentException("lifetimeSeconds is outside the protocol bound");
            }
        }

        @Override
        public String toString() {
            return "RenewPassport{target=" + targetCentralId + ", requestId=" + requestId
                    + ", current=redacted, identityEvidence=redacted}";
        }
    }

    /**
     * Selected-Role replacement request for exactly one supplied predecessor Passport. Other independent Passport
     * lifecycles are not implied by this message.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param current signed predecessor whose existing selection is being replaced
     * @param identityEvidence fresh external evidence for the same predecessor identity
     * @param selectedRoleId distinct eligible Role for the replacement
     * @param lifetimeSeconds requested validity, bounded by protocol and deployment policy
     */
    record ChangeSelectedRole(String targetCentralId, UUID requestId, SignedPassport current,
                              String identityEvidence, String selectedRoleId,
                              long lifetimeSeconds) implements CentralManagementMessage {
        /** Validates identity material and a distinct single Role selection before dispatch. */
        public ChangeSelectedRole {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(current, "current");
            requireText(identityEvidence, "identityEvidence", 65_536);
            requireText(selectedRoleId, "selectedRoleId", 128);
            if (lifetimeSeconds <= 0 || lifetimeSeconds > 31_536_000) {
                throw new IllegalArgumentException("lifetimeSeconds is outside the protocol bound");
            }
        }

        @Override
        public String toString() {
            return "ChangeSelectedRole{target=" + targetCentralId + ", requestId=" + requestId
                    + ", current=redacted, identityEvidence=redacted, selectedRoleId=" + selectedRoleId + "}";
        }
    }

    /**
     * Revoke request with a bounded non-sensitive reason identifier.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param passport signed Passport to revoke under its owner’s authenticated identity
     * @param identityEvidence fresh external identity evidence
     * @param reasonCode bounded non-sensitive reason code for audit/evidence
     */
    record RevokePassport(String targetCentralId, UUID requestId, SignedPassport passport,
                          String identityEvidence, String reasonCode) implements CentralManagementMessage {
        /** Validates the target Passport, evidence and safe reason before transport. */
        public RevokePassport {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(passport, "passport");
            requireText(identityEvidence, "identityEvidence", 65_536);
            requireText(reasonCode, "reasonCode", 64);
            if (!reasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("reasonCode has an invalid format");
            }
        }

        @Override
        public String toString() {
            return "RevokePassport{target=" + targetCentralId + ", requestId=" + requestId
                    + ", passport=redacted, identityEvidence=redacted, reasonCode=" + reasonCode + "}";
        }
    }

    /**
     * Administrator Passport request to grant one existing Role to another identity.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param administrator current Passport authorizing the eligibility change
     * @param targetIdentityId provider-qualified identity receiving eligibility
     * @param roleId one existing Role identifier
     */
    record AssignRole(String targetCentralId, UUID requestId, SignedPassport administrator,
                      String targetIdentityId, String roleId) implements CentralManagementMessage {
        /** Rejects malformed identity and Role identifiers before dispatch. */
        public AssignRole {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(administrator, "administrator");
            requireText(targetIdentityId, "targetIdentityId", 128);
            requireText(roleId, "roleId", 128);
        }
    }

    /**
     * Administrator Passport request to withdraw one existing Role from another identity.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param administrator current Passport authorizing the eligibility change
     * @param targetIdentityId provider-qualified identity losing eligibility
     * @param roleId one existing Role identifier
     * @param reasonCode bounded non-sensitive withdrawal reason
     */
    record WithdrawRole(String targetCentralId, UUID requestId, SignedPassport administrator,
                        String targetIdentityId, String roleId, String reasonCode)
            implements CentralManagementMessage {
        /** Rejects malformed actor/target/Role identities and reason codes before dispatch. */
        public WithdrawRole {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(administrator, "administrator");
            requireText(targetIdentityId, "targetIdentityId", 128);
            requireText(roleId, "roleId", 128);
            requireText(reasonCode, "reasonCode", 64);
            if (!reasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("reasonCode has an invalid format");
            }
        }
    }

    /**
     * Local readiness request. A current Passport is used when normal operation is available; otherwise a separate
     * short-lived deployment identity assertion is mandatory. Exactly one identity form is present.
     *
     * @param targetCentralId named Central endpoint for this request
     * @param requestId response-correlation identity
     * @param requester current Passport for the operational status policy, or null when withheld
     * @param deploymentIdentity separately trusted deployment assertion, or null when operational
     */
    record Readiness(String targetCentralId, UUID requestId,
                     SignedPassport requester,
                     SignedDeploymentIdentityAssertion deploymentIdentity)
            implements CentralManagementMessage {
        public Readiness(String targetCentralId, UUID requestId, SignedPassport requester) {
            this(targetCentralId, requestId, requester, null);
        }

        /** Creates a withheld-state status request using only a deployment identity assertion. */
        public Readiness(String targetCentralId, UUID requestId,
                         SignedDeploymentIdentityAssertion deploymentIdentity) {
            this(targetCentralId, requestId, null, deploymentIdentity);
        }

        /** Requires precisely one operational Passport or withheld-state deployment assertion. */
        public Readiness {
            envelope(targetCentralId, requestId);
            if ((requester == null) == (deploymentIdentity == null)) {
                throw new IllegalArgumentException("readiness requires exactly one authorized identity form");
            }
        }
    }

    /** A committed repository-head response after durable operation confirmation. */
    record RevisionResult(String targetCentralId, UUID requestId,
                          RepositoryRevision revision) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param revision exact persisted revision returned after commit */
        public RevisionResult {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(revision, "revision");
        }
    }

    /** Complete signed repository snapshot returned for the authorized current head. */
    record SnapshotResult(String targetCentralId, UUID requestId,
                          SignedSnapshot snapshot) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param snapshot complete signed authority that still requires receiver verification */
        public SnapshotResult {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(snapshot, "snapshot");
        }
    }

    /** Signed Passport returned only after its lifecycle transaction and audit requirements complete. */
    record PassportResult(String targetCentralId, UUID requestId,
                          SignedPassport passport) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param passport signed lifecycle result; callers still verify before use */
        public PassportResult {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(passport, "passport");
        }
    }

    /** Local readiness snapshot, not global processing clearance or downstream audit evidence. */
    record StatusResult(String targetCentralId, UUID requestId,
                        CentralManagementStatusReport status) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param status immutable local status and prerequisite facts */
        public StatusResult {
            envelope(targetCentralId, requestId);
            Objects.requireNonNull(status, "status");
        }
    }

    /** Confirmed durable Role eligibility operation and resulting Passport authority epoch. */
    record RoleAssignmentResult(String targetCentralId, UUID requestId,
                                long authorityEpoch) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param authorityEpoch epoch advanced or retained by the completed transaction */
        public RoleAssignmentResult {
            envelope(targetCentralId, requestId);
            if (authorityEpoch < 0) {
                throw new IllegalArgumentException("authorityEpoch must be non-negative");
            }
        }
    }

    /** Response for a completed no-payload lifecycle command such as revocation. */
    record CommandResult(String targetCentralId, UUID requestId,
                         boolean completed) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param completed true only after the service confirms completion */
        public CommandResult {
            envelope(targetCentralId, requestId);
        }
    }

    /** Safe non-sensitive failure classification; it deliberately excludes exception and identity details. */
    record Failure(String targetCentralId, UUID requestId,
                   String safeReasonCode) implements CentralManagementMessage {
        /** @param targetCentralId responding Central identity @param requestId originating request ID
         * @param safeReasonCode bounded uppercase failure classification */
        public Failure {
            envelope(targetCentralId, requestId);
            if (safeReasonCode == null || !safeReasonCode.matches("[A-Z0-9_]{1,64}")) {
                throw new IllegalArgumentException("safeReasonCode has an invalid format");
            }
        }
    }

    private static void envelope(String targetCentralId, UUID requestId) {
        requireText(targetCentralId, "targetCentralId", 128);
        if (!targetCentralId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("targetCentralId has an invalid format");
        }
        Objects.requireNonNull(requestId, "requestId");
    }

    private static void requireText(String value, String field, int maximumLength) {
        Objects.requireNonNull(value, field);
        if (value.isBlank() || value.length() > maximumLength) {
            throw new IllegalArgumentException(field + " is blank or exceeds its bound");
        }
    }
}