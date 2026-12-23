/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.management;

import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import java.util.Objects;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.repository.RevisionEligibilityPendingException;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionVerifier;

/**
 * Dispatches authenticated JGroups management envelopes into transport-independent service contracts. Every operation
 * remains subject to local readiness and service-owned identity, Passport, eligibility and policy checks; protocol
 * membership or an addressed Central name is never treated as an application permission.
 */
public final class CentralManagementEndpoint {
    private final String centralNodeId;
    private final CentralManagementMessageCodec codec;
    private final PolicyRepositoryManagement repositoryManagement;
    private final PassportAuthority passportAuthority;
    private final IdentityRoleAssignmentService roleAssignments;
    private final CentralOperationalGate operationalGate;
    private final PassportVerifier passportVerifier;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final CentralOperationPolicy operationPolicy;
    private final PolicyAdjudicator adjudicator;
    private final DeploymentIdentityAssertionVerifier deploymentIdentityVerifier;

    /**
     * Configures the addressed Central's existing API services and current policy-backed readiness authorizer.
     *
     * @param centralNodeId JGroups identity that must match each request target
     * @param codec strict typed management protocol codec
     * @param repositoryManagement guarded repository management contract
     * @param passportAuthority guarded Passport lifecycle contract
     * @param roleAssignments readiness-guarded Role eligibility lifecycle service
     * @param operationalGate local repository, permission and audit readiness state
     * @param passportVerifier trusted signature, expiry, revocation and epoch verifier
     * @param repositoryStore authoritative current repository source
     * @param repositoryCodec complete repository decoder and digest calculator
     * @param operationPolicy release-governed infrastructure request builder and Core PDP
     * @param deploymentIdentityVerifier independent verifier for withheld-state status requests
     * @throws NullPointerException if a required dependency is absent
     */
    public CentralManagementEndpoint(String centralNodeId, CentralManagementMessageCodec codec,
                                     PolicyRepositoryManagement repositoryManagement,
                                     PassportAuthority passportAuthority,
                                     IdentityRoleAssignmentService roleAssignments,
                                     CentralOperationalGate operationalGate,
                                     PassportVerifier passportVerifier, PolicyRepositoryStore repositoryStore,
                                     PolicyRepositoryCodec repositoryCodec, CentralOperationPolicy operationPolicy,
                                     DeploymentIdentityAssertionVerifier deploymentIdentityVerifier) {
        this.centralNodeId = requireNodeId(centralNodeId);
        this.codec = Objects.requireNonNull(codec, "codec");
        this.repositoryManagement = Objects.requireNonNull(repositoryManagement, "repositoryManagement");
        this.passportAuthority = Objects.requireNonNull(passportAuthority, "passportAuthority");
        this.roleAssignments = Objects.requireNonNull(roleAssignments, "roleAssignments");
        this.operationalGate = Objects.requireNonNull(operationalGate, "operationalGate");
        this.passportVerifier = Objects.requireNonNull(passportVerifier, "passportVerifier");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.operationPolicy = Objects.requireNonNull(operationPolicy, "operationPolicy");
        this.adjudicator = operationPolicy.adjudicator();
        this.deploymentIdentityVerifier = Objects.requireNonNull(deploymentIdentityVerifier,
                "deploymentIdentityVerifier");
    }

    /**
     * Decodes and dispatches one bounded request, returning only a typed response with safe failure classifications.
     *
     * @param bytes prefixed canonical management payload
     * @param response callback for a unicast response to the authenticated source member
     * @throws NullPointerException if payload or callback is absent
     */
    public void handle(byte[] bytes, Consumer<byte[]> response) {
        Objects.requireNonNull(bytes, "bytes");
        Objects.requireNonNull(response, "response");
        CentralManagementMessage message;
        try {
            message = codec.decode(bytes);
        } catch (RuntimeException invalid) {
            return;
        }
        if (!centralNodeId.equals(message.targetCentralId()) || !isRequest(message)) {
            return;
        }
        CentralManagementMessage result;
        try {
            result = dispatch(message);
        } catch (RevisionEligibilityPendingException pending) {
            result = new CentralManagementMessage.Failure(centralNodeId, message.requestId(),
                    "REVISION_ELIGIBILITY_PENDING");
        } catch (CentralAccessDeniedException denied) {
            result = new CentralManagementMessage.Failure(centralNodeId, message.requestId(),
                    "OPERATION_NOT_PERMITTED");
        } catch (IllegalArgumentException invalid) {
            result = new CentralManagementMessage.Failure(centralNodeId, message.requestId(), "REQUEST_INVALID");
        } catch (RuntimeException unavailable) {
            result = new CentralManagementMessage.Failure(centralNodeId, message.requestId(), "AUTHORITY_UNAVAILABLE");
        }
        response.accept(codec.encode(result));
    }

    private CentralManagementMessage dispatch(CentralManagementMessage message) {
        if (message instanceof CentralManagementMessage.LoadRepository request) {
            requireReady();
            RepositoryRevision revision = repositoryManagement.load(request.content(), request.operationId(),
                    request.expectedCurrentRevision(), request.actor());
            return new CentralManagementMessage.RevisionResult(centralNodeId, request.requestId(), revision);
        }
        if (message instanceof CentralManagementMessage.ReadSnapshot request) {
            requireEssential(EssentialOperation.POLICY_SNAPSHOT);
            return new CentralManagementMessage.SnapshotResult(centralNodeId, request.requestId(),
                    repositoryManagement.currentSnapshot(request.requester()));
        }
        if (message instanceof CentralManagementMessage.IssuePassport request) {
            requireReady();
            return new CentralManagementMessage.PassportResult(centralNodeId, request.requestId(),
                    passportAuthority.issue(request.identityEvidence(), request.selectedRoleId(),
                            java.time.Duration.ofSeconds(request.lifetimeSeconds())));
        }
        if (message instanceof CentralManagementMessage.RenewPassport request) {
            requireEssential(EssentialOperation.PASSPORT_RENEWAL);
            return new CentralManagementMessage.PassportResult(centralNodeId, request.requestId(),
                    passportAuthority.renew(request.current(), request.identityEvidence(),
                            java.time.Duration.ofSeconds(request.lifetimeSeconds())));
        }
        if (message instanceof CentralManagementMessage.ChangeSelectedRole request) {
            requireReady();
            return new CentralManagementMessage.PassportResult(centralNodeId, request.requestId(),
                    passportAuthority.changeSelectedRole(request.current(), request.identityEvidence(),
                            request.selectedRoleId(), java.time.Duration.ofSeconds(request.lifetimeSeconds())));
        }
        if (message instanceof CentralManagementMessage.RevokePassport request) {
            requireEssential(EssentialOperation.PASSPORT_REVOCATION);
            passportAuthority.revoke(request.passport(), request.identityEvidence(), request.reasonCode());
            return new CentralManagementMessage.CommandResult(centralNodeId, request.requestId(), true);
        }
        if (message instanceof CentralManagementMessage.AssignRole request) {
            requireReady();
            long epoch = roleAssignments.grant(request.administrator(), request.targetIdentityId(), request.roleId());
            return new CentralManagementMessage.RoleAssignmentResult(centralNodeId, request.requestId(), epoch);
        }
        if (message instanceof CentralManagementMessage.WithdrawRole request) {
            requireReady();
            long epoch = roleAssignments.withdraw(request.administrator(), request.targetIdentityId(), request.roleId(),
                    request.reasonCode());
            return new CentralManagementMessage.RoleAssignmentResult(centralNodeId, request.requestId(), epoch);
        }
        if (message instanceof CentralManagementMessage.Readiness request) {
            // Readiness has its own bounded authority: Passport policy when operational, or a verified deployment
            // assertion while withheld. Do not require processing permission before validating that assertion.
            return new CentralManagementMessage.StatusResult(centralNodeId, request.requestId(), authorizeReadiness(request));
        }
        throw new IllegalArgumentException("management request type is not supported");
    }

    private net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport authorizeReadiness(
            CentralManagementMessage.Readiness request) {
        var local = operationalGate.statusReport();
        if (local.status() == net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralServiceStatus.OPERATIONAL
                && !local.localHold()) {
            if (request.requester() == null) {
                throw new CentralAccessDeniedException("operational status requires a current Passport");
            }
            var verified = passportVerifier.verify(request.requester());
            if (!verified.valid()) {
                throw new CentralAccessDeniedException("readiness request requires a current Passport");
            }
            var stored = repositoryStore.current().orElseThrow(() ->
                    new CentralAccessDeniedException("readiness repository authority is unavailable"));
            PolicyRepositoryContent content = repositoryCodec.decode(stored.canonicalContent());
            var readinessRequest = operationPolicy.centralRequest("centralReadiness");
            var decision = adjudicator.adjudicate(content, stored.revision(),
                    verified.verifiedPassport().orElseThrow().selectedRoleId(), readinessRequest);
            if (decision.outcome() != DecisionOutcome.PERMIT) {
                throw new CentralAccessDeniedException("readiness operation is not permitted");
            }
        } else if (request.deploymentIdentity() == null
                || deploymentIdentityVerifier.verify(request.deploymentIdentity(), centralNodeId).isEmpty()) {
            throw new CentralAccessDeniedException("withheld status requires verified deployment identity");
        }
        return new net.fhirfactory.harmonia.themis.core.management.CentralManagementStatusReport(
                net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus.valueOf(
                        local.status().name()), local.localHold(), local.readinessFacts());
    }

    private void requireReady() {
        if (!operationalGate.permitsNormalOperation()) {
            throw new CentralAccessDeniedException("Central readiness does not permit management operations");
        }
    }

    /** Keeps diagnostics, renewal, revocation and readiness available only under explicit essential permission. */
    private void requireEssential(EssentialOperation operation) {
        if (!operationalGate.permitsEssentialOperation(operation)) {
            throw new CentralAccessDeniedException("Central essential permission does not permit this operation");
        }
    }

    private static boolean isRequest(CentralManagementMessage message) {
        return message instanceof CentralManagementMessage.LoadRepository
                || message instanceof CentralManagementMessage.ReadSnapshot
                || message instanceof CentralManagementMessage.IssuePassport
                || message instanceof CentralManagementMessage.RenewPassport
                || message instanceof CentralManagementMessage.ChangeSelectedRole
                || message instanceof CentralManagementMessage.RevokePassport
                || message instanceof CentralManagementMessage.AssignRole
                || message instanceof CentralManagementMessage.WithdrawRole
                || message instanceof CentralManagementMessage.Readiness;
    }

    private static String requireNodeId(String value) {
        if (value == null || !value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("centralNodeId is malformed");
        }
        return value;
    }
}